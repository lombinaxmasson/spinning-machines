package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class ObsidianBlockEntity extends RotaryKineticBlockEntity {

    public static final int OUTPUT_SLOTS = 9;
    public static final int TANK_CAPACITY = 8000;
    public static final int MIN_TEMPERATURE = 500;
    public static final int OBSIDIAN_MIN = 550;
    public static final int OBSIDIAN_MAX = 750;

    private final MachineInventory inventory = new MachineInventory(0, OUTPUT_SLOTS, this::setChanged);
    private final FluidTank waterTank = new FluidTank(TANK_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            ObsidianBlockEntity.this.setChanged();
        }
    };
    private final FluidTank lavaTank = new FluidTank(TANK_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.LAVA)) {
        @Override
        protected void onContentsChanged() {
            ObsidianBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank, this.lavaTank), new FluidTank(0));

    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private float progress;
    private boolean working;
    private int syncCooldown = 10;

    public ObsidianBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.OBSIDIAN;
    }

    @Override
    protected boolean isWorking() {
        return this.working;
    }

    public boolean isWorkingNow() {
        return this.working;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public float progressPercent() {
        return Math.min(1.0F, this.progress / this.operationTicks());
    }

    public FluidTank waterTank() {
        return this.waterTank;
    }

    public FluidTank lavaTank() {
        return this.lavaTank;
    }

    public boolean isOutputBlocked() {
        return this.temperatureCelsius >= MIN_TEMPERATURE && this.hasPower()
                && this.hasIngredientsForOperation() && !this.canStoreProduct();
    }

    public IItemHandler getItemHandler(Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.inventory;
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

        boolean wasWorking = this.working;
        this.working = false;
        this.updateTemperature();

        if (this.temperatureCelsius >= MIN_TEMPERATURE && this.hasPower()
                && this.hasIngredientsForOperation() && this.canStoreProduct()) {
            this.working = true;
            this.progress += 1.0F;
            if (this.progress >= this.operationTicks()) {
                this.finishOperation(this.productForTemperature());
            }
        } else if (this.progress > 0.0F) {
            this.progress = Math.max(0.0F, this.progress - 1.0F);
            if (this.progress <= 0.0F) {
                this.progress = 0.0F;
            }
        }

        if (wasWorking != this.working) {
            this.onWorkingStateChanged();
        }
        if (--this.syncCooldown <= 0) {
            this.syncCooldown = 10;
            this.sendData();
        }
    }

    private void updateTemperature() {
        int ambient = RotaryHeat.AMBIENT_CELSIUS;
        int external = RotaryHeat.scan(this.level, this.worldPosition).temperatureCelsius();
        int target = Math.max(ambient, external);
        int cap = this.waterTank.isEmpty() ? 1000 : 600;
        if (!this.lavaTank.isEmpty()) {
            target = Math.max(target, cap);
        }
        target = Math.min(target, cap);
        this.temperatureCelsius = RotaryHeat.approach(this.temperatureCelsius, target);
    }

    private boolean hasPower() {
        if (!this.hasEnoughSpeed()) {
            return false;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        if (StressImpact.isEnabled()) {
            float needed = RotaryMath.stressBase(this.profile()) * speed;
            float own = this.lastStressApplied * speed;
            return this.capacity + 1.0E-3F >= this.stress - own + needed;
        }
        return true;
    }

    private int operationTicks() {
        double radPerSec = Math.max(1.0D, Math.abs(this.getTheoreticalSpeed()) * 16.0D);
        double ticks = 600.0D - 40.0D * (Math.log(radPerSec) / Math.log(2.0D));
        return (int) Math.max(60.0D, Math.min(600.0D, ticks));
    }

    private boolean hasIngredientsForOperation() {
        return !this.lavaTank.isEmpty() && this.waterTank.getFluidAmount() >= 1000;
    }

    private ItemStack productForTemperature() {
        int temperature = this.temperatureCelsius;
        if (temperature >= OBSIDIAN_MIN && temperature <= OBSIDIAN_MAX) {
            return new ItemStack(Items.OBSIDIAN);
        }
        float chance = 0.0F;
        if (temperature >= MIN_TEMPERATURE && temperature < OBSIDIAN_MIN) {
            chance = 1.0F - (OBSIDIAN_MIN - temperature) / 50.0F;
        } else if (temperature > OBSIDIAN_MAX && temperature <= 900) {
            chance = 1.0F - (temperature - OBSIDIAN_MAX) / 150.0F;
        }
        if (chance > 0.0F && this.level.random.nextFloat() < chance) {
            return new ItemStack(Items.OBSIDIAN);
        }
        return new ItemStack(Items.COBBLESTONE);
    }

    private boolean canStoreProduct() {
        return this.inventory.canFitOutput(new ItemStack(Items.OBSIDIAN))
                && this.inventory.canFitOutput(new ItemStack(Items.COBBLESTONE));
    }

    private void finishOperation(ItemStack product) {
        if (product.is(Items.OBSIDIAN)
                && (this.lavaTank.getFluidAmount() < 1000 || this.waterTank.getFluidAmount() < 2500)) {
            product = new ItemStack(Items.COBBLESTONE);
        }
        if (!this.inventory.canFitOutput(product)) {
            this.progress = this.operationTicks();
            this.working = false;
            return;
        }
        this.inventory.addOutput(product);
        if (product.is(Items.OBSIDIAN)) {
            this.lavaTank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            this.waterTank.drain(2500, IFluidHandler.FluidAction.EXECUTE);
        } else {
            this.waterTank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
        }
        this.progress -= this.operationTicks();
        if (this.progress < 0.0F) {
            this.progress = 0.0F;
        }
        this.setChanged();
        this.sendData();
    }

    public boolean tryExtractOutput(Player player) {
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            ItemStack output = this.inventory.getStackInSlot(i);
            if (output.isEmpty()) {
                continue;
            }
            ItemStack extracted = this.inventory.extractItem(i, output.getCount(), false);
            if (!player.getInventory().add(extracted)) {
                player.drop(extracted, false);
            }
            return true;
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag waterTag = new CompoundTag();
        this.waterTank.writeToNBT(registries, waterTag);
        tag.put("WaterTank", waterTag);
        CompoundTag lavaTag = new CompoundTag();
        this.lavaTank.writeToNBT(registries, lavaTag);
        tag.put("LavaTank", lavaTag);
        tag.putInt("Temperature", this.temperatureCelsius);
        tag.putFloat("Progress", this.progress);
        tag.putBoolean("Working", this.working);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("WaterTank")) {
            this.waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
        if (tag.contains("LavaTank")) {
            this.lavaTank.readFromNBT(registries, tag.getCompound("LavaTank"));
        }
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
        this.progress = tag.getFloat("Progress");
        this.working = tag.getBoolean("Working");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.obsidian_temperature",
                        this.temperatureCelsius, OBSIDIAN_MIN, OBSIDIAN_MAX)
                .withStyle(this.temperatureCelsius >= OBSIDIAN_MIN && this.temperatureCelsius <= OBSIDIAN_MAX
                        ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (this.working) {
            tooltip.add(Component.translatable("createrotary.goggles.working",
                            Math.round(this.progressPercent() * 100.0F))
                    .withStyle(ChatFormatting.GREEN));
        } else if (this.isOutputBlocked()) {
            tooltip.add(Component.translatable("createrotary.goggles.output_full")
                    .withStyle(ChatFormatting.GOLD));
        }
        addTank(tooltip, this.waterTank, ChatFormatting.GRAY);
        addTank(tooltip, this.lavaTank, ChatFormatting.GOLD);
        return added;
    }

    private static void addTank(List<Component> tooltip, FluidTank tank, ChatFormatting color) {
        if (!tank.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.input_tank",
                            tank.getFluid().getHoverName(), tank.getFluidAmount(), tank.getCapacity())
                    .withStyle(color));
        }
    }
}
