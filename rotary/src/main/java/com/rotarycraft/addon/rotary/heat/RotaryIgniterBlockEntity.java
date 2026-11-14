package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class RotaryIgniterBlockEntity extends RotaryFueledHeatSourceBlockEntity {

    public RotaryIgniterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.IGNITER;
    }

    @Override
    protected int burnTicksFor(ItemStack stack) {
        if (stack.is(Items.BLAZE_POWDER)) {
            return 2400;
        }
        return super.burnTicksFor(stack);
    }

    @Override
    protected int fuelTemperature(int burnTicks) {
        return Mth.clamp(200 + burnTicks / 4, 400, 2500);
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (this.level == null || !this.hasEnoughSpeed()) {
            return;
        }
        if (this.temperatureCelsius < 280 || this.level.getGameTime() % 10L != 0L) {
            return;
        }
        this.igniteArea();
    }

    private void igniteArea() {
        RandomSource random = this.level.random;
        int attempts = 1 + this.temperatureCelsius / 200;
        for (int i = 0; i < attempts; i++) {
            BlockPos target = this.worldPosition.offset(random.nextInt(5) - 2,
                    random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (!this.level.getBlockState(target).isAir()) {
                continue;
            }
            BlockPos below = target.below();
            BlockState belowState = this.level.getBlockState(below);
            if (belowState.isFlammable(this.level, below, Direction.UP)) {
                this.level.setBlock(target, BaseFireBlock.getState(this.level, target), 3);
            }
        }

        AABB area = new AABB(this.worldPosition).inflate(3.0D, 2.0D, 3.0D);
        int fireTicks = Math.min(200, this.temperatureCelsius / 20);
        for (Entity entity : this.level.getEntities(null, area)) {
            entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks(), fireTicks));
        }
    }
}
