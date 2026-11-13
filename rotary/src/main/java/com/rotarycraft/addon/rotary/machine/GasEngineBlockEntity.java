package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.kinetics.RotaryGeneratorBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.FluidHandlers;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class GasEngineBlockEntity extends RotaryGeneratorBlockEntity {

    public static final int FUEL_CAPACITY = 8000;
    public static final int BURN_INTERVAL = 12;
    public static final int FUEL_PER_BURN = 10;

    private final FluidTank tank = new FluidTank(FUEL_CAPACITY,
            stack -> stack.getFluid().isSame(RotaryFluids.ETHANOL.get())) {
        @Override
        protected void onContentsChanged() {
            GasEngineBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler = FluidHandlers.inputOnly(this.tank);

    private boolean enabled = true;
    private boolean running;
    private int burnTimer;
    private int syncCooldown = 20;

    public GasEngineBlockEntity(BlockPos pos, BlockState state) {
        super(RotaryMachines.GAS_ENGINE_BE.get(), pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.GAS_ENGINE;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!this.running) {
            return 0.0F;
        }
        return KineticBlockEntity.convertToDirection(this.generatedRpm(),
                this.getBlockState().getValue(DirectionalKineticBlock.FACING));
    }

    @Override
    public float calculateAddedStressCapacity() {
        if (!this.running) {
            this.lastCapacityProvided = 0.0F;
            return 0.0F;
        }
        return super.calculateAddedStressCapacity();
    }

    public FluidTank tank() {
        return this.tank;
    }

    public boolean isRunningNow() {
        return this.running;
    }

    public boolean isEnabledNow() {
        return this.enabled;
    }

    public float outputRpm() {
        return Math.abs(this.generatedRpm());
    }

    public IFluidHandler getFluidHandler(Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.fluidHandler;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }

        boolean wasRunning = this.running;
        this.running = this.enabled && !this.tank.isEmpty();

        if (this.running) {
            if (++this.burnTimer >= BURN_INTERVAL) {
                this.burnTimer = 0;
                this.tank.drain(FUEL_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
                this.setChanged();
                if (this.tank.isEmpty()) {
                    this.running = false;
                }
            }
        } else {
            this.burnTimer = 0;
        }

        if (wasRunning != this.running) {
            this.onGenerationChanged();
            this.setChanged();
        }
        if (--this.syncCooldown <= 0) {
            this.syncCooldown = 20;
            this.sendData();
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.hasSource() || this.getGeneratedSpeed() > this.getTheoreticalSpeed()) {
            this.updateGeneratedRotation();
        }
    }

    public InteractionResult toggleEnabled(Player player) {
        this.enabled = !this.enabled;
        if (!this.enabled && this.running) {
            this.running = false;
            this.onGenerationChanged();
        }
        this.setChanged();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.translatable(
                    "createrotary.gas_engine." + (this.enabled ? "enabled" : "disabled")), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag tankTag = new CompoundTag();
        this.tank.writeToNBT(registries, tankTag);
        tag.put("Tank", tankTag);
        tag.putBoolean("Enabled", this.enabled);
        tag.putBoolean("Running", this.running);
        tag.putInt("BurnTimer", this.burnTimer);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Tank")) {
            this.tank.readFromNBT(registries, tag.getCompound("Tank"));
        }
        this.enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        this.running = tag.getBoolean("Running");
        this.burnTimer = tag.getInt("BurnTimer");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        FluidStack fuel = this.tank.getFluid();
        tooltip.add(Component.translatable("createrotary.goggles.engine",
                        Component.translatable("createrotary.gas_engine." + (this.enabled ? "enabled" : "disabled")),
                        this.running ? Component.translatable("createrotary.goggles.running")
                                : Component.translatable("createrotary.goggles.stopped"))
                .withStyle(this.running ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        if (!fuel.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.tank",
                            fuel.getHoverName(), fuel.getAmount(), this.tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
        return added;
    }
}
