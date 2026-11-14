#!/usr/bin/env python3
"""Convert RotaryCraft 1.7.10 Techne-generated Java models to Blockbench .bbmodel.

Reference-only tool: the input files are All-Rights-Reserved. The output is for
comparing shape and proportions while redrawing clean-room models; do not ship
the converted files or their placeholder textures.

Usage (from the addon repo root):
    python art/tools/convert_techne_to_bbmodel.py \
        --src ../reference/RotaryCraft-1.7.10/Models \
        --out art/reference
"""

import argparse
import ast
import base64
import json
import math
import re
import struct
import uuid
import zlib
from pathlib import Path

# ---------------------------------------------------------------------------
# Java model parsing
# ---------------------------------------------------------------------------

CLASS_RE = re.compile(r"public\s+(?:abstract\s+)?class\s+(\w+)")
EXTENDS_RE = re.compile(r"class\s+\w+\s+extends\s+(\w+)")
TEX_SIZE_RE = re.compile(r"textureWidth\s*=\s*(\d+)\s*;\s*textureHeight\s*=\s*(\d+)\s*;")

CREATE_RE = re.compile(
    r"(\w+)\s*=\s*new\s+LODModelPart\s*\(\s*this\s*,\s*(-?\d+)\s*,\s*(-?\d+)\s*\)\s*;"
)
ADDBOX_RE = re.compile(r"(\w+)\.addBox\s*\(([^)]*)\)\s*;")
ROTATION_POINT_RE = re.compile(r"(\w+)\.setRotationPoint\s*\(([^)]*)\)\s*;")
TEXTURE_SIZE_RE = re.compile(r"(\w+)\.setTextureSize\s*\(\s*(\d+)\s*,\s*(\d+)\s*\)\s*;")
MIRROR_RE = re.compile(r"(\w+)\.mirror\s*=\s*(true|false)\s*;")
SET_ROTATION_RE = re.compile(
    r"(?:this\.)?setRotation\s*\(\s*(\w+)\s*,\s*([^,]+?)\s*,\s*([^,]+?)\s*,\s*([^,)]+?)\s*\)\s*;"
)
DIRECT_ROTATION_RE = re.compile(
    r"(\w+)\.rotateAngle([XYZ])\s*=\s*([^;]+?)\s*;"
)


def extract_constructor(text, class_name):
    pattern = re.compile(
        r"(?:public|protected|private)\s+" + re.escape(class_name) + r"\s*\([^)]*\)\s*\{"
    )
    match = pattern.search(text)
    if not match:
        return None
    start = match.end() - 1
    depth = 0
    for i in range(start, len(text)):
        ch = text[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return text[start + 1 : i]
    return None


def eval_number(expr):
    expr = expr.strip()
    expr = re.sub(r"(?<=[0-9.])[fF](?![A-Za-z0-9_])", "", expr)
    tree = ast.parse(expr, mode="eval")

    def walk(node):
        if isinstance(node, ast.Expression):
            return walk(node.body)
        if isinstance(node, ast.Constant) and isinstance(node.value, (int, float)):
            return float(node.value)
        if isinstance(node, ast.UnaryOp):
            value = walk(node.operand)
            if isinstance(node.op, ast.USub):
                return -value
            if isinstance(node.op, ast.UAdd):
                return value
        if isinstance(node, ast.BinOp):
            left, right = walk(node.left), walk(node.right)
            if isinstance(node.op, ast.Add):
                return left + right
            if isinstance(node.op, ast.Sub):
                return left - right
            if isinstance(node.op, ast.Mult):
                return left * right
            if isinstance(node.op, ast.Div):
                return left / right
        raise ValueError("unsupported expression: " + expr)

    return walk(tree)


def split_args(raw):
    return [part.strip() for part in raw.split(",")]


def parse_parts(constructor):
    """Return parts in creation order, honouring the latest assignment of each field."""
    events = []
    for regex, kind in (
        (CREATE_RE, "create"),
        (ADDBOX_RE, "box"),
        (ROTATION_POINT_RE, "pivot"),
        (TEXTURE_SIZE_RE, "texsize"),
        (MIRROR_RE, "mirror"),
        (SET_ROTATION_RE, "rot"),
        (DIRECT_ROTATION_RE, "dirrot"),
    ):
        for match in regex.finditer(constructor):
            events.append((match.start(), kind, match))
    events.sort(key=lambda item: item[0])

    parts = {}
    order = []
    for _, kind, match in events:
        if kind == "create":
            name, u, v = match.group(1), int(match.group(2)), int(match.group(3))
            if name not in parts:
                order.append(name)
            parts[name] = {
                "name": name,
                "uv": [u, v],
                "box": None,
                "pivot": [0.0, 0.0, 0.0],
                "rot": [0.0, 0.0, 0.0],
                "texsize": None,
                "mirror": False,
            }
        elif kind == "box":
            name = match.group(1)
            values = [eval_number(x) for x in split_args(match.group(2))]
            if len(values) != 6:
                raise ValueError("addBox on %s has %d args" % (name, len(values)))
            if name not in parts:
                raise ValueError("addBox for unknown part " + name)
            parts[name]["box"] = values
        elif kind == "pivot":
            name = match.group(1)
            values = [eval_number(x) for x in split_args(match.group(2))]
            if len(values) != 3:
                raise ValueError("setRotationPoint on %s has %d args" % (name, len(values)))
            parts[name]["pivot"] = values
        elif kind == "texsize":
            parts[match.group(1)]["texsize"] = [int(match.group(2)), int(match.group(3))]
        elif kind == "mirror":
            parts[match.group(1)]["mirror"] = match.group(2) == "true"
        elif kind == "rot":
            name = match.group(1)
            parts[name]["rot"] = [eval_number(match.group(i)) for i in (2, 3, 4)]
        elif kind == "dirrot":
            name, axis, value = match.group(1), match.group(2), eval_number(match.group(3))
            parts[name]["rot"]["XYZ".index(axis)] = value

    result = []
    for name in order:
        part = parts[name]
        if part["box"] is None:
            raise ValueError("part %s has no addBox" % name)
        result.append(part)
    return result


# ---------------------------------------------------------------------------
# Coordinate / rotation conversion
# ---------------------------------------------------------------------------


def techne_to_blockbench(part):
    """Convert one LODModelPart into .bbmodel element fields.

    ModelRenderer applies translation by the rotation point, then the box coords,
    then renders with Reika's setupGL (scale 1,-1,-1 plus a fixed offset).
    The resulting mapping is x=8+mx, y=24-my, z=8-mz in 1/16 block units.

    Rotations: ModelRenderer composes Rz*Ry*Rx. The Y/Z flip conjugates that to
    Rz(-rz)*Ry(-ry)*Rx(rx), which is exactly Blockbench's default ZYX Euler
    order, so the angles map directly.
    """
    bx, by, bz, bw, bh, bd = part["box"]
    px, py, pz = part["pivot"]
    x1, x2 = px + bx, px + bx + bw
    y1, y2 = py + by, py + by + bh
    z1, z2 = pz + bz, pz + bz + bd

    bb_from = [8 + x1, 24 - y2, 8 - z2]
    bb_to = [8 + x2, 24 - y1, 8 - z1]
    origin = [8 + px, 24 - py, 8 - pz]

    rx, ry, rz = part["rot"]
    angles = [math.degrees(rx), math.degrees(-ry), math.degrees(-rz)]

    def clean(value, digits=4):
        value = round(value, digits)
        return 0.0 if abs(value) < 1e-6 else value

    element = {
        "name": part["name"],
        "box_uv": True,
        "rescale": False,
        "locked": False,
        "from": [clean(v) for v in bb_from],
        "to": [clean(v) for v in bb_to],
        "autouv": 0,
        "color": 0,
        "origin": [clean(v) for v in origin],
        "uv_offset": [part["uv"][0], part["uv"][1]],
        "type": "cube",
        "uuid": str(uuid.uuid4()),
    }
    rot = [clean(v, 3) for v in angles]
    if any(rot):
        element["rotation"] = rot

    w, h, d = int(bw), int(bh), int(bd)
    u, v = part["uv"]
    element["faces"] = {
        "east": {"uv": [u, v + d, u + d, v + d + h], "texture": 0},
        "north": {"uv": [u + d, v + d, u + d + w, v + d + h], "texture": 0},
        "west": {"uv": [u + d + w, v + d, u + d + w + d, v + d + h], "texture": 0},
        "south": {"uv": [u + d + w + d, v + d, u + d + w + d + w, v + d + h], "texture": 0},
        "up": {"uv": [u + d, v, u + d + w, v + d], "texture": 0},
        "down": {"uv": [u + d + w, v, u + d + w + d, v + d], "texture": 0},
    }
    return element


# ---------------------------------------------------------------------------
# Placeholder texture
# ---------------------------------------------------------------------------


def png_bytes(width, height):
    rows = []
    for y in range(height):
        row = bytearray([0])
        for x in range(width):
            cell = ((x // 8) + (y // 8)) % 2
            color = (196, 196, 196) if cell == 0 else (168, 168, 168)
            if x % 16 == 0 or y % 16 == 0:
                color = (150, 150, 175)
            if x == 0 or y == 0:
                color = (220, 90, 160)
            row += bytes(color)
        rows.append(bytes(row))
    raw = b"".join(rows)

    def chunk(tag, data):
        return (
            struct.pack(">I", len(data))
            + tag
            + data
            + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        )

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    return (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", ihdr)
        + chunk(b"IDAT", zlib.compress(raw, 9))
        + chunk(b"IEND", b"")
    )


def texture_entry(width, height, data):
    encoded = base64.b64encode(data).decode("ascii")
    return {
        "path": "",
        "name": "placeholder_%dx%d.png" % (width, height),
        "folder": "",
        "namespace": "",
        "id": "0",
        "width": width,
        "height": height,
        "uv_width": width,
        "uv_height": height,
        "particle": False,
        "render_mode": "default",
        "visible": True,
        "mode": "bitmap",
        "saved": False,
        "uuid": str(uuid.uuid4()),
        "source": "data:image/png;base64," + encoded,
    }


# ---------------------------------------------------------------------------
# Model loading / writing
# ---------------------------------------------------------------------------


def load_model(path, base_model=None):
    text = path.read_text(encoding="utf-8", errors="ignore")
    class_match = CLASS_RE.search(text)
    if not class_match:
        raise ValueError("no class declaration")
    class_name = class_match.group(1)
    parent = EXTENDS_RE.search(text)
    parent = parent.group(1) if parent else ""

    size = TEX_SIZE_RE.search(text)
    if size:
        texsize = [int(size.group(1)), int(size.group(2))]
    elif base_model:
        texsize = list(base_model["texsize"])
    else:
        texsize = [128, 128]

    constructor = extract_constructor(text, class_name)
    if constructor is None:
        raise ValueError("constructor not found")
    parts = parse_parts(constructor)

    notes = []
    if re.search(r"\b(if|for|while)\s*\(", constructor):
        notes.append("构造器含分支/循环")

    if parent == "ModelGearboxBase":
        if not base_model:
            raise ValueError("ModelGearboxBase not loaded")
        prefixed = []
        for part in base_model["parts"]:
            copy = dict(part)
            copy["name"] = "Base_" + part["name"]
            prefixed.append(copy)
        parts = prefixed + parts
        notes.append("含 ModelGearboxBase 的 %d 个基础部件" % len(prefixed))

    per_part_sizes = {tuple(p["texsize"]) for p in parts if p["texsize"] and tuple(p["texsize"]) != tuple(texsize)}
    if per_part_sizes:
        notes.append("含独立贴图 pass " + ", ".join("%dx%d" % s for s in sorted(per_part_sizes)))

    multi_axis = 0
    for part in parts:
        if sum(1 for v in part["rot"] if abs(v) > 1e-9) >= 2:
            multi_axis += 1
    if multi_axis:
        notes.append("多轴旋转 ×%d" % multi_axis)

    return {
        "class": class_name,
        "parent": parent,
        "texsize": texsize,
        "parts": parts,
        "notes": notes,
        "source": path,
    }


def build_bbmodel(model):
    elements = [techne_to_blockbench(part) for part in model["parts"]]
    width, height = model["texsize"]
    return {
        "meta": {"format_version": "4.5", "model_format": "java_block", "box_uv": True},
        "name": model["class"],
        "parent": "block/block",
        "ambientocclusion": True,
        "front_gui_light": False,
        "variable_placeholders": "",
        "variable_placeholder_buttons": [],
        "resolution": {"width": width, "height": height},
        "elements": elements,
        "outliner": [element["uuid"] for element in elements],
        "textures": [texture_entry(width, height, model["_texture"])],
    }


# ---------------------------------------------------------------------------
# Index
# ---------------------------------------------------------------------------

CATEGORY_NAMES = {
    "": "通用机器",
    "Animated": "动画机器",
    "Animated/ShaftOnly": "传动 / 轴",
    "Engine": "引擎",
    "Turret": "炮塔",
}


def read_existing_status(index_path):
    status = {}
    if not index_path.exists():
        return status
    pattern = re.compile(r"^\|\s*(\[.\])?\s*\|\s*(Model\w+)\s*\|", re.MULTILINE)
    for match in pattern.finditer(index_path.read_text(encoding="utf-8", errors="ignore")):
        status[match.group(2)] = match.group(1) or "[ ]"
    return status


def write_index(out_dir, records):
    index_path = out_dir / "index.md"
    status = read_existing_status(index_path)

    lines = []
    lines.append("# RotaryCraft 模型参考图鉴")
    lines.append("")
    lines.append(
        "由 `art/tools/convert_techne_to_bbmodel.py` 从上层目录的 "
        "`reference/RotaryCraft-1.7.10/Models/*.java` 生成。"
    )
    lines.append("")
    lines.append("## 说明")
    lines.append("")
    lines.append("- 原版模型是 Techne 导出的 Java 盒子模型，这里转成了 Blockbench `.bbmodel`，仅用于对照形状和比例。")
    lines.append("- 坐标已转换到 Minecraft 方块模型空间（Y 向上，底面在 y=0），在 Blockbench 里和游戏内朝向一致。")
    lines.append("- 动画件只导出构造器里的初始姿态（phi=0）；转轴、齿轮、炮塔的运行时旋转不包含在内。")
    lines.append("- 部分模型（管道、散热鳍、炮塔等）的最终朝向由 renderer 额外变换，这里只有模型自身空间里的原始姿态。")
    lines.append("- 贴图是内嵌的占位棋盘格，不是原版贴图；`mirror` 标志已忽略（只影响贴图左右翻转，不影响几何）。")
    lines.append("- UV 偏移保留自原 128×128（或 128×32）图集，方便你对照原纹理坐标重画；占位棋盘格不参与发布。")
    lines.append("- 原版模型和贴图是 All-Rights-Reserved，转换结果只作参考，不要直接发布；请在 Blockbench 里按参考重画。")
    lines.append("- 状态列：`[ ]` = 未重画，`[x]` = 已重画。直接改这个文件即可，重新生成时会保留状态。")
    lines.append("")

    by_category = {}
    for record in records:
        by_category.setdefault(record["category"], []).append(record)

    for category in CATEGORY_NAMES:
        items = by_category.get(category)
        if not items:
            continue
        lines.append("## %s（%d）" % (CATEGORY_NAMES[category], len(items)))
        lines.append("")
        lines.append("| 状态 | 模型类 | 部件 | 备注 | 输出文件 |")
        lines.append("| :---: | --- | ---: | --- | --- |")
        for record in sorted(items, key=lambda r: r["class"].lower()):
            current = status.get(record["class"], "[ ]")
            notes = "；".join(record["notes"]) if record["notes"] else ""
            output = record["output_rel"]
            lines.append(
                "| %s | %s | %d | %s | [%s](%s) |"
                % (current, record["class"], record["parts"], notes, output.rsplit("/", 1)[-1], output)
            )
        lines.append("")

    index_path.write_text("\n".join(lines), encoding="utf-8")
    return index_path


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--src", required=True, help="RotaryCraft Models directory")
    parser.add_argument("--out", required=True, help="output art/reference directory")
    args = parser.parse_args()

    src = Path(args.src).resolve()
    out = Path(args.out).resolve()
    models_dir = out / "models"
    textures_dir = out / "textures"
    models_dir.mkdir(parents=True, exist_ok=True)
    textures_dir.mkdir(parents=True, exist_ok=True)

    base_path = src.parent / "Base" / "ModelGearboxBase.java"
    base_model = load_model(base_path) if base_path.exists() else None

    sources = sorted(src.rglob("*.java"))
    records = []
    errors = []
    seen = {}

    for source in sources:
        try:
            model = load_model(source, base_model)
        except Exception as exc:  # noqa: BLE001 - report and continue
            errors.append((source, str(exc)))
            continue

        if model["class"] in seen:
            errors.append((source, "duplicate class name %s (already from %s)" % (model["class"], seen[model["class"]])))
            continue
        seen[model["class"]] = source

        category = str(source.parent.relative_to(src)).replace("\\", "/")
        if category == ".":
            category = ""

        out_path = models_dir / category / (model["class"] + ".bbmodel")
        out_path.parent.mkdir(parents=True, exist_ok=True)
        model["_texture"] = png_bytes(*model["texsize"])
        out_path.write_text(json.dumps(build_bbmodel(model), ensure_ascii=False, indent=2), encoding="utf-8")

        records.append(
            {
                "class": model["class"],
                "category": category,
                "parts": len(model["parts"]),
                "notes": model["notes"],
                "output_rel": out_path.relative_to(out).as_posix(),
            }
        )

    # Shared placeholder textures (the .bbmodel embeds one, this copy is for browsing).
    sizes = set()
    for source in sources:
        text = source.read_text(encoding="utf-8", errors="ignore")
        match = TEX_SIZE_RE.search(text)
        if match:
            sizes.add((int(match.group(1)), int(match.group(2))))
    if base_model:
        sizes.add(tuple(base_model["texsize"]))
    for width, height in sorted(sizes):
        (textures_dir / ("placeholder_%dx%d.png" % (width, height))).write_bytes(png_bytes(width, height))

    (out / ".gitignore").write_text(
        "# Generated from All-Rights-Reserved reference sources. Do not commit.\n"
        "*\n"
        "!.gitignore\n"
        "!index.md\n",
        encoding="utf-8",
    )

    index_path = write_index(out, records)

    print("models written : %d" % len(records))
    print("errors         : %d" % len(errors))
    for source, message in errors:
        print("  ERROR %s: %s" % (source.name, message))
    print("index          : %s" % index_path)
    print("total parts    : %d" % sum(r["parts"] for r in records))


if __name__ == "__main__":
    main()
