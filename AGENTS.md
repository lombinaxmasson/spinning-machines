# 工作区执行规则

本文件适用于 `create-rotarycraft-addons` 仓库，是长期执行约定。具体任务细节放在本地计划卡中；卡片本身不进入提交。

## 项目定位

- Minecraft 1.21.1 / NeoForge 21.1.219 / Create 6.0.11 / Java 21。
- 单仓库三模块：`common`（共享模组）、`rotary`（旋转工艺）、`reactor`（反应堆工艺）。
- 目标：净室重做 RotaryCraft / ReactorCraft 为 Create 附属；代码重写，模型贴图重画，不复制原版或第三方反编译代码/资源。
- 参考资料在仓库外的 `../reference/`（原版 1.7.10 源码、反编译移植版、Create 源码）。`docs/rc-machines.md` 是机器与数值参考。

## 架构约束

- `common` 必须是带 `META-INF/neoforge.mods.toml` 的共享模组，不能改回 `FMLModType: LIBRARY` 的 jarJar 库：嵌套库会被 FML 放进 bootstrap 层，看不到 NeoForge/Create 类。
- 应力映射保持：`1 Nm = 1 SU`；速度线性 `1/16 RPM per rad/s`；超过 Create `maxRpm` 用补偿系数；机器应力动态（工作时才计入）。不要改回分段档位表，它会破坏 RC 的扭矩/转速比例。
- 新机器优先继承 `common` 的 `RotaryKineticBlockEntity` / `RotaryGeneratorBlockEntity`，参数用 `RotaryProfile`；配置在 `RotaryKineticsConfig`。
- 先对照 `docs/rc-machines.md` 和 Create 现有机器，避免重复；有重叠时做差异化或直接复用 Create。

## 计划卡

- 位置：`work/<NNN-slug>/`（整个 `work/` 已加入 `.gitignore`，不提交）；每个任务一个目录，计划卡为 `card.md`，截图、日志、探针和临时下载放同目录。
- 编号 `NNN-slug`，一张卡一个完整任务；卡是任务唯一计划来源。
- 开工前读 `work/<NNN-slug>/card.md`；完成后在卡里写状态/结果。被替代或放弃的任务目录可移到 `work/archive/`。
- 卡片结构：标题、状态/依赖/文件范围/平台、背景、目标、不做、设计、步骤、验收、风险、待定、日志、结果。模板见 `work/_template.md`。
- 具体卡片的编号、标题、进度和链接不得进入提交信息、PR 或已跟踪文档（本文件只描述目录和规则）；提交前用 `git status --short --untracked-files=all` 自查。

## 任务执行

- 用户要求开始一张卡、实现功能或修复问题时，按完整验收范围连续推进；不要做成几个基础类或一个小批次就停。
- 内部步骤只是组织方式，不是缩范围、结束执行或反复请求确认的理由。只有真实信息缺口、权限限制、破坏性操作或用户明确暂停才停。
- 先查清依赖、边界和相关实现，集中修改；不要用碎片化执行和反复启动工具代替完成。
- 不擅自降低验收标准，不把未验证写成通过。

## 验证

- 默认单平台（NeoForge 1.21.1）定向验证，与改动相关即可。
- 编译收敛后跑：`./gradlew :common:jar :rotary:jar :reactor:jar`。
- 游戏内验证：`./gradlew :rotary:runClient`，用调试方块/护目镜或真实机器；当前没有 GameTest 时不要假装有。
- 资源/模型改动后可能需要 `F3+T` 或重启客户端；在结果里说明。
- 昂贵验证集中安排；失败先读日志定位再修，不反复重启长测。已通过且未受影响的验证可复用。
- 报告最终改动、验证结果和真实限制。

## Git

- `main` 保持线性、可读；一个提交只做一件事；Conventional Commits：`feat:`、`fix:`、`chore:`、`docs:`。
- 不擅自提交或推送；用户明确授权后再做。普通工作直接在 `main`；大重构、存档/网络/API 变更等危险改动用 `类型/简述` 分支 + PR。
- 提交前检查 `git status --short --untracked-files=all`，确保没有计划卡、`build/`、`run/`、`reference/`、本地配置或密钥。
- 不修改 git 配置；不改写已发布历史。

## 沟通与文档

- 用中文沟通；进度只报有意义的结果、问题或判断。
- 不擅自新建或修改 README、文档、总结、报告；需要时先问。已有文档（含 `docs/rc-machines.md`）不顺手改。
- 完成任务后报告最终改动、验证结果和实际限制，不在完成局部后询问是否继续已授权的任务。
