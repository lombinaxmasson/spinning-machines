package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public abstract class RotaryFueledHeatSourceBlockEntity extends RotaryHeatSourceBlockEntity {

    protected final MachineInventory inventory;
    protected int burnTimeRemaining;
    protected int burnTimeTotal;
    protected int fuelTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;

    protected RotaryFueledHeatSourceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.inventory = new MachineInventory(1, 1, this::onInventoryChanged) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return super.isItemValid(slot, stack)
                        && (slot != 0 || RotaryFueledHeatSourceBlockEntity.this.isFuel(stack));
            }
        };
    }

    private void onInventoryChanged() {
        this.setChanged();
    }

    protected abstract int fuelTemperature(int burnTicks);

    protected int burnTicksFor(ItemStack stack) {
        return stack.getBurnTime(null);
    }

    protected boolean isFuel(ItemStack stack) {
        return this.burnTicksFor(stack) > 0;
    }

    @Override
    protected void serverTick() {
        if (!this.hasEnoughSpeed()) {
            this.targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
            return;
        }
        if (this.burnTimeRemaining > 0) {
            this.burnTimeRemaining--;
            this.targetTemperatureCelsius = this.fuelTemperatureCelsius;
            this.setChanged();
            return;
        }
        if (this.consumeFuel()) {
            this.targetTemperatureCelsius = this.fuelTemperatureCelsius;
        } else {
            this.targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
        }
    }

    private boolean consumeFuel() {
        ItemStack fuel = this.inventory.getStackInSlot(0);
        if (fuel.isEmpty()) {
            return false;
        }
        int burnTicks = this.burnTicksFor(fuel);
        if (burnTicks <= 0) {
            return false;
        }
        ItemStack single = fuel.copyWithCount(1);
        ItemStack remainder = single.getCraftingRemainingItem();
        if (!remainder.isEmpty() && !this.inventory.canFitOutput(remainder)) {
            return false;
        }
        this.inventory.consumeInput(0, 1);
        if (!remainder.isEmpty()) {
            this.inventory.addOutput(remainder);
        }
        this.burnTimeRemaining = burnTicks;
        this.burnTimeTotal = burnTicks;
        this.fuelTemperatureCelsius = this.fuelTemperature(burnTicks);
        this.setChanged();
        return true;
    }

    @Override
    protected boolean isHeatingActive() {
        return this.hasEnoughSpeed()
                && (this.burnTimeRemaining > 0 || this.temperatureCelsius > RotaryHeat.AMBIENT_CELSIUS);
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.inventory;
    }

    @Override
    public ItemInteractionResult tryInsertFuel(Player player, InteractionHand hand, Direction side) {
        if (side != null && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || !this.isFuel(held)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (this.level == null || this.level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack fuel = this.inventory.getStackInSlot(0);
        int slotLimit = Math.min(this.inventory.getSlotLimit(0), held.getMaxStackSize());
        if (!fuel.isEmpty()
                && (!ItemStack.isSameItemSameComponents(fuel, held) || fuel.getCount() >= slotLimit)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ItemStack single = held.copyWithCount(1);
        if (!this.inventory.insertItem(0, single, true).isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        this.inventory.insertItem(0, single, false);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult tryExtractOutput(Player player) {
        ItemStack output = this.inventory.getStackInSlot(1);
        if (output.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (this.level == null || this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack extracted = this.inventory.extractItem(1, output.getCount(), false);
        if (!player.getInventory().add(extracted)) {
            player.drop(extracted, false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        tag.putInt("BurnTime", this.burnTimeRemaining);
        tag.putInt("BurnTimeTotal", this.burnTimeTotal);
        tag.putInt("FuelTemperature", this.fuelTemperatureCelsius);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.burnTimeRemaining = tag.getInt("BurnTime");
        this.burnTimeTotal = tag.getInt("BurnTimeTotal");
        this.fuelTemperatureCelsius = tag.contains("FuelTemperature")
                ? tag.getInt("FuelTemperature") : RotaryHeat.AMBIENT_CELSIUS;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (this.burnTimeRemaining > 0) {
            tooltip.add(Component.literal(String.format(Locale.ROOT, "Fuel: %d%% (%d °C)",
                            Math.round(100.0F * this.burnTimeRemaining / Math.max(1, this.burnTimeTotal)),
                            this.fuelTemperatureCelsius))
                    .withStyle(ChatFormatting.GOLD));
        } else {
            ItemStack fuel = this.inventory.getStackInSlot(0);
            if (!fuel.isEmpty()) {
                tooltip.add(Component.literal("Fuel: " + fuel.getHoverName().getString())
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        return added;
    }
}
