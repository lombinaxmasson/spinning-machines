package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.common.kinetics.RotaryGeneratorBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class RotaryFuelEngineBlockEntity extends RotaryGeneratorBlockEntity {

    private final FuelEngineSpec spec;
    private final FluidTank fuelTank;
    private final FluidTank coolantTank;
    private final IFluidHandler fluidHandler;

    private boolean enabled = true;
    private boolean running;
    private int burnTimer;
    private int syncCooldown = 20;

    public RotaryFuelEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                       FuelEngineSpec spec) {
        super(type, pos, state);
        this.spec = spec;
        this.fuelTank = new FluidTank(spec.fuelCapacity(), spec.fuelFilter()) {
            @Override
            protected void onContentsChanged() {
                RotaryFuelEngineBlockEntity.this.setChanged();
            }
        };
        this.coolantTank = new FluidTank(spec.coolantCapacity(), spec.coolantFilter()) {
            @Override
            protected void onContentsChanged() {
                RotaryFuelEngineBlockEntity.this.setChanged();
            }
        };
        this.fluidHandler = new InputTanks(this.fuelTank, this.coolantTank, spec.needsCoolant());
    }

    @Override
    protected RotaryProfile profile() {
        return this.spec.profile();
    }

    public FuelEngineSpec spec() {
        return this.spec;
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

    public FluidTank fuelTank() {
        return this.fuelTank;
    }

    public FluidTank coolantTank() {
        return this.coolantTank;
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
        this.running = this.enabled && !this.fuelTank.isEmpty()
                && (!this.spec.needsCoolant() || !this.coolantTank.isEmpty());

        if (this.running) {
            if (++this.burnTimer >= this.spec.burnInterval()) {
                this.burnTimer = 0;
                boolean burnedFuel = this.fuelTank.getFluidAmount() >= this.spec.fuelPerBurn();
                this.fuelTank.drain(this.spec.fuelPerBurn(), IFluidHandler.FluidAction.EXECUTE);
                if (this.spec.needsCoolant()) {
                    boolean cooled = this.coolantTank.getFluidAmount() >= this.spec.coolantPerBurn();
                    this.coolantTank.drain(this.spec.coolantPerBurn(), IFluidHandler.FluidAction.EXECUTE);
                    if (!cooled) {
                        this.running = false;
                    }
                }
                if (!burnedFuel) {
                    this.running = false;
                }
                this.setChanged();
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
        this.sendData();
        if (!this.level.isClientSide) {
            player.displayClientMessage(Component.translatable(
                    "createrotary.engine." + (this.enabled ? "enabled" : "disabled")), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag fuelTag = new CompoundTag();
        this.fuelTank.writeToNBT(registries, fuelTag);
        tag.put("Fuel", fuelTag);
        if (this.spec.needsCoolant()) {
            CompoundTag coolantTag = new CompoundTag();
            this.coolantTank.writeToNBT(registries, coolantTag);
            tag.put("Coolant", coolantTag);
        }
        tag.putBoolean("Enabled", this.enabled);
        tag.putBoolean("Running", this.running);
        tag.putInt("BurnTimer", this.burnTimer);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Fuel")) {
            this.fuelTank.readFromNBT(registries, tag.getCompound("Fuel"));
        }
        if (this.spec.needsCoolant() && tag.contains("Coolant")) {
            this.coolantTank.readFromNBT(registries, tag.getCompound("Coolant"));
        }
        this.enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        this.running = tag.getBoolean("Running");
        this.burnTimer = tag.getInt("BurnTimer");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.engine",
                        Component.translatable("createrotary.engine." + (this.enabled ? "enabled" : "disabled")),
                        this.running ? Component.translatable("createrotary.goggles.running")
                                : Component.translatable("createrotary.goggles.stopped"))
                .withStyle(this.running ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        addTank(tooltip, "createrotary.goggles.tank", this.fuelTank);
        if (this.spec.needsCoolant()) {
            addTank(tooltip, "createrotary.goggles.coolant", this.coolantTank);
        }
        return added;
    }

    private static void addTank(List<Component> tooltip, String key, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable(key, fluid.getHoverName(), fluid.getAmount(), tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static final class InputTanks implements IFluidHandler {

        private final FluidTank fuel;
        private final FluidTank coolant;
        private final boolean hasCoolant;

        private InputTanks(FluidTank fuel, FluidTank coolant, boolean hasCoolant) {
            this.fuel = fuel;
            this.coolant = coolant;
            this.hasCoolant = hasCoolant;
        }

        @Override
        public int getTanks() {
            return this.hasCoolant ? 2 : 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? this.fuel.getFluidInTank(0) : this.coolant.getFluidInTank(0);
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? this.fuel.getTankCapacity(0) : this.coolant.getTankCapacity(0);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? this.fuel.isFluidValid(0, stack)
                    : this.hasCoolant && this.coolant.isFluidValid(0, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            int filled = this.fuel.fill(resource, action);
            if (filled > 0 || !this.hasCoolant) {
                return filled;
            }
            return this.coolant.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
