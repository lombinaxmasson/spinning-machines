package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class AggregatorBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int WATER_CAPACITY = 128000;
    public static final int MAX_TEMPERATURE = 100;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(0, 0, 0, 1, false);

    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            AggregatorBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank), List.of(MachineIoMode.OUTPUT));

    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private float humidity;

    public AggregatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.AGGREGATOR;
    }

    public FluidTank waterTank() {
        return this.waterTank;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public float humidity() {
        return this.humidity;
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        return null;
    }

    @Override
    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, SIDES);
    }

    @Override
    protected boolean canProcess() {
        return false;
    }

    @Override
    protected boolean processOnce() {
        return false;
    }

    @Override
    protected void processServerTick() {
        if (this.level == null) {
            return;
        }
        int target = RotaryHeat.scan(this.level, this.worldPosition).temperatureCelsius();
        int temperature = RotaryHeat.approach(this.temperatureCelsius, target);
        if (temperature != this.temperatureCelsius) {
            this.temperatureCelsius = temperature;
            this.setChanged();
        }
        this.humidity = this.level.getBiome(this.worldPosition).value()
                .getModifiedClimateSettings().downfall();
        boolean active = false;
        if (this.temperatureCelsius < MAX_TEMPERATURE && this.humidity > 0.0F
                && this.waterTank.getFluidAmount() < this.waterTank.getCapacity()
                && this.hasEnoughSpeed() && this.hasTorqueHeadroom()) {
            int amount = Math.max(1, (int) (this.humidity * Math.abs(this.getSpeed()) / 32.0F));
            if (this.waterTank.fill(new FluidStack(Fluids.WATER, amount),
                    IFluidHandler.FluidAction.EXECUTE) > 0) {
                active = true;
            }
        }
        this.setWorking(active);
    }

    private boolean hasTorqueHeadroom() {
        if (!StressImpact.isEnabled()) {
            return true;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        float needed = RotaryMath.stressBase(this.requiredTorqueNm(), this.requiredSpeedRadPerSec()) * speed;
        float own = this.lastStressApplied * speed;
        return this.capacity + 1.0E-3F >= this.stress - own + needed;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag waterTag = new CompoundTag();
        this.waterTank.writeToNBT(registries, waterTag);
        tag.put("WaterTank", waterTag);
        tag.putInt("Temperature", this.temperatureCelsius);
        tag.putFloat("Humidity", this.humidity);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("WaterTank")) {
            this.waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
        this.humidity = tag.getFloat("Humidity");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("createrotary.goggles.aggregator_humidity",
                        String.format(Locale.ROOT, "%.0f", this.humidity * 100.0F))
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                .withStyle(this.temperatureCelsius < MAX_TEMPERATURE ? ChatFormatting.GRAY : ChatFormatting.RED));
        if (!this.waterTank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.output_tank",
                            this.waterTank.getFluid().getHoverName(), this.waterTank.getFluidAmount(),
                            this.waterTank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable(this.isWorkingNow()
                        ? "createrotary.goggles.condensing" : "createrotary.goggles.idle")
                .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }
}
