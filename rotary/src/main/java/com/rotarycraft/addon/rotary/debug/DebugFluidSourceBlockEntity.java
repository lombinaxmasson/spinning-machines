package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class DebugFluidSourceBlockEntity extends BlockEntity implements IFluidHandler {

    private static final Fluid[] FLUIDS = {
            Fluids.WATER,
            Fluids.LAVA,
            RotaryFluids.LUBRICANT.get(),
            RotaryFluids.BIOFUEL.get(),
            RotaryFluids.ETHANOL.get(),
            RotaryFluids.JET_FUEL.get()
    };
    private static final int AMOUNT = 1_000_000;

    private int index;

    public DebugFluidSourceBlockEntity(BlockPos pos, BlockState state) {
        super(DebugBlocks.DEBUG_FLUID_SOURCE_BE.get(), pos, state);
    }

    public void tick() {
        if (this.level == null || this.level.isClientSide || this.level.getGameTime() % 5L != 0L) {
            return;
        }
        FluidStack stack = new FluidStack(FLUIDS[this.index], 1000);
        for (Direction side : Direction.values()) {
            IFluidHandler handler = this.level.getCapability(Capabilities.FluidHandler.BLOCK,
                    this.worldPosition.relative(side), side.getOpposite());
            if (handler != null) {
                handler.fill(stack, FluidAction.EXECUTE);
            }
        }
    }

    public InteractionResult cycle(Player player) {
        this.index = (this.index + 1) % FLUIDS.length;
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.translatable("createrotary.debug_fluid_source.selected",
                            new FluidStack(FLUIDS[this.index], 1).getHoverName())
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return new FluidStack(FLUIDS[this.index], AMOUNT);
    }

    @Override
    public int getTankCapacity(int tank) {
        return AMOUNT;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return false;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return resource.getFluid().isSame(FLUIDS[this.index])
                ? new FluidStack(FLUIDS[this.index], resource.getAmount()) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return new FluidStack(FLUIDS[this.index], maxDrain);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FluidIndex", this.index);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.index = Math.floorMod(tag.getInt("FluidIndex"), FLUIDS.length);
    }
}
