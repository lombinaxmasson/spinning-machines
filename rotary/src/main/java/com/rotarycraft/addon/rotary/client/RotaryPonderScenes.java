package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import java.util.Locale;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.minecraft.resources.ResourceLocation;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class RotaryPonderScenes {

    private RotaryPonderScenes() {
    }

    public static void processing(SceneBuilder builder, SceneBuildingUtil util, MachineDefinition machine) {
        if (machine.spec().noShaft()) {
            heatOnly(builder, util, machine);
            return;
        }
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(machine.id().getPath(), machine.spec().profile().name());
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = machinePos.above();
        BlockState state = machine.block().get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP);
        scene.world().setBlock(machinePos, state, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);

        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);
        float rpm = Math.max(8.0F, RotaryMath.requiredRpm(machine.spec().profile()));
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), rpm);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Rotary machines consume Create stress only while they are working")
                .pointAt(util.vector().blockSurface(machinePos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text(String.format(Locale.ROOT, "Requires %.0f Nm at %.0f RPM",
                        machine.spec().profile().torqueNm(), RotaryMath.requiredRpm(machine.spec().profile())))
                .pointAt(util.vector().blockSurface(machinePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(60)
                .text("Inputs and outputs use any side except the shaft")
                .pointAt(util.vector().blockSurface(machinePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(70);
        scene.markAsFinished();
    }

    public static void simple(SceneBuilder builder, SceneBuildingUtil util, ResourceLocation id, String title,
                              BlockState state, float rpm) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(id.getPath(), title);
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = machinePos.above();
        scene.world().setBlock(machinePos, state, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);

        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), rpm);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Right-click to configure; goggles show the current ratio and speeds")
                .pointAt(util.vector().blockSurface(machinePos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("RotaryCraft transmissions trade speed for torque while preserving power")
                .pointAt(util.vector().blockSurface(machinePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(60)
                .text("Use the goggles to check the requirements and actual network values")
                .pointAt(util.vector().blockSurface(machinePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(70);
        scene.markAsFinished();
    }

    private static void heatOnly(SceneBuilder builder, SceneBuildingUtil util, MachineDefinition machine) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(machine.id().getPath(), machine.spec().profile().name());
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos heatPos = machinePos.north();
        scene.world().setBlock(machinePos, machine.block().get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.SOUTH), false);
        scene.world().setBlock(heatPos, AllBlocks.BLAZE_BURNER.getDefaultState(), false);
        scene.world().showSection(util.select().position(heatPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("This machine has no shaft: an adjacent heat source supplies its temperature")
                .pointAt(util.vector().blockSurface(heatPos, Direction.UP))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Use the goggles to compare the current temperature with the recipe requirement")
                .pointAt(util.vector().blockSurface(machinePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(70)
                .text("Any side can carry items")
                .pointAt(util.vector().blockSurface(machinePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void thermal(SceneBuilder builder, SceneBuildingUtil util, ResourceLocation id, String title,
                               BlockState state, float rpm, String sourceNote) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(id.getPath(), title);
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = machinePos.above();
        scene.world().setBlock(machinePos, state, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);
        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), rpm);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text(sourceNote)
                .pointAt(util.vector().blockSurface(machinePos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Temperature is shared with adjacent machines and mapped to Create heat levels")
                .pointAt(util.vector().blockSurface(machinePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(70)
                .text("The goggles show the current temperature and the recipe requirement")
                .pointAt(util.vector().blockSurface(machinePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void fluid(SceneBuilder builder, SceneBuildingUtil util, ResourceLocation id, String title,
                             BlockState state, float rpm, String note) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(id.getPath(), title);
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = machinePos.above();
        scene.world().setBlock(machinePos, state, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);
        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), rpm);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text(note)
                .pointAt(util.vector().blockSurface(machinePos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Fluids enter and leave through any side except the shaft")
                .pointAt(util.vector().blockSurface(machinePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(70)
                .text("The goggles show temperature, fluids and progress")
                .pointAt(util.vector().blockSurface(machinePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void custom(SceneBuilder builder, SceneBuildingUtil util, ResourceLocation id, String title,
                              BlockState state, float rpm, String note1, String note2, String note3) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(id.getPath(), title);
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos machinePos = util.grid().at(2, 1, 2);
        scene.world().setBlock(machinePos, state, false);
        if (rpm > 0.0F) {
            BlockPos shaftPos = machinePos.above();
            scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                    .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);
            scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
            scene.idle(5);
            scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
            scene.idle(10);
            scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), rpm);
            scene.effects().rotationDirectionIndicator(shaftPos);
            scene.idle(30);
        } else {
            scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
            scene.idle(10);
        }

        String[] notes = {note1, note2, note3};
        Direction[] sides = {Direction.NORTH, Direction.WEST, Direction.EAST};
        for (int i = 0; i < notes.length; i++) {
            if (i == 1) {
                scene.overlay().showText(80)
                        .attachKeyFrame()
                        .text(notes[i])
                        .pointAt(util.vector().blockSurface(machinePos, sides[i]))
                        .placeNearTarget();
            } else {
                scene.overlay().showText(80)
                        .text(notes[i])
                        .pointAt(util.vector().blockSurface(machinePos, sides[i]))
                        .placeNearTarget();
            }
            scene.idle(90);
        }
        scene.markAsFinished();
    }

    public static void gasEngine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gas_engine", "Gas Engine");
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos enginePos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = enginePos.above();
        BlockState engine = RotaryMachines.GAS_ENGINE.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP);
        scene.world().setBlock(enginePos, engine, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);

        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(enginePos), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), 32);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("The Gas Engine burns Ethanol and turns it into rotational power")
                .pointAt(util.vector().blockSurface(enginePos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(enginePos), Pointing.DOWN, 40)
                .withItem(new ItemStack(RotaryFluids.ETHANOL_BUCKET.get()));
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("It produces 128 Nm at 512 rad/s: 32 RPM with 4096 SU of stress capacity")
                .pointAt(util.vector().blockSurface(enginePos, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(60)
                .text("Right-click the engine to switch it on or off")
                .pointAt(util.vector().blockSurface(enginePos, Direction.EAST))
                .placeNearTarget();
        scene.idle(70);
        scene.markAsFinished();
    }
}
