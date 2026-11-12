package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.rotary.agriculture.RotaryAgriculture;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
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

    public static void grinder(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("grinder", "Grinding Canola Seeds");
        scene.configureBasePlate(0, 0, 5);

        Selection floor = util.select().fromTo(0, 0, 0, 4, 0, 4);
        scene.world().setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState(), false);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(5);

        BlockPos grinderPos = util.grid().at(2, 1, 2);
        BlockPos shaftPos = grinderPos.above();
        BlockState grinder = RotaryMachines.GRINDER.get().defaultBlockState()
                .setValue(DirectionalKineticBlock.FACING, Direction.UP);
        scene.world().setBlock(grinderPos, grinder, false);
        scene.world().setBlock(shaftPos, AllBlocks.SHAFT.getDefaultState()
                .setValue(ShaftBlock.AXIS, Direction.Axis.Y), false);

        scene.world().showSection(util.select().position(shaftPos), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(grinderPos), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 2, 2), 32);
        scene.effects().rotationDirectionIndicator(shaftPos);
        scene.idle(30);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Rotary machines consume Create stress only while they are working")
                .pointAt(util.vector().blockSurface(grinderPos, Direction.NORTH))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(grinderPos), Pointing.DOWN, 30)
                .withItem(new ItemStack(RotaryAgriculture.CANOLA_SEEDS.get()));
        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Canola Seeds are ground into Lubricant, with Canola Husks as a byproduct")
                .pointAt(util.vector().blockSurface(grinderPos, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(60)
                .text("Lubricant can be pumped out of any side except the shaft")
                .pointAt(util.vector().blockSurface(grinderPos, Direction.EAST))
                .placeNearTarget();
        scene.idle(70);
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
