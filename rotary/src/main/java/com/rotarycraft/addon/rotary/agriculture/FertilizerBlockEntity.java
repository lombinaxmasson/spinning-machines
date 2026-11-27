package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryMenuHolder;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.rotarycraft.addon.rotary.material.RotaryMaterials;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class FertilizerBlockEntity extends RotaryProcessBlockEntity
        implements RotaryItemFluidAccess, RotaryMenuHolder {

    public static final int INPUT_SLOTS = 18;
    public static final int WATER_CAPACITY = 6000;
    public static final int MAX_RANGE = 16;
    private static final int WATER_PER_ACTION = 5;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(INPUT_SLOTS, 0, 1, 0, false);

    private final MachineInventory inventory = new MachineInventory(INPUT_SLOTS, 0, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return super.isItemValid(slot, stack) && isFertilizer(stack);
        }
    };
    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            FertilizerBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank), List.of(MachineIoMode.INPUT));

    public FertilizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.FERTILIZER;
    }

    public FluidTank waterTank() {
        return this.waterTank;
    }

    public int currentRange() {
        double torque = this.networkTorqueNm();
        if (torque <= 0.0D) {
            return 0;
        }
        int range = (int) (2.0D * (Math.log(torque) / Math.log(2.0D)));
        return Mth.clamp(range, 1, MAX_RANGE);
    }

    public int fertilizerCount() {
        int count = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                count += stack.getCount();
            }
        }
        return count;
    }

    @Override
    public IItemHandler menuInventory() {
        return this.inventory;
    }

    @Override
    public int menuInputSlots() {
        return INPUT_SLOTS;
    }

    @Override
    public int menuOutputSlots() {
        return 0;
    }

    @Override
    public String menuKind() {
        return "fertilizer";
    }

    @Override
    public int menuValue(int index) {
        return switch (index) {
            case 0 -> this.currentRange();
            case 1 -> this.waterTank.getFluidAmount();
            case 2 -> this.fertilizerCount();
            default -> this.isWorkingNow() ? 1 : 0;
        };
    }

    @Override
    public BlockPos menuPos() {
        return this.worldPosition;
    }

    @Override
    public Component menuTitle() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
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
        boolean active = false;
        int range = this.currentRange();
        if (range > 0 && this.waterTank.getFluidAmount() >= WATER_PER_ACTION
                && this.fertilizerCount() > 0 && this.hasEnoughSpeed() && this.hasTorqueHeadroom()) {
            float speed = Math.abs(this.getSpeed());
            float ratio = speed / Math.max(1.0E-4F, this.requiredRpm());
            int updates = Mth.clamp((int) (4.0F * (float) (Math.log(ratio) / Math.log(2.0D)) + 1.0F), 1, 8);
            for (int i = 0; i < updates; i++) {
                if (this.waterTank.getFluidAmount() < WATER_PER_ACTION || this.fertilizerCount() <= 0) {
                    break;
                }
                active |= this.tickRandomPlant(range);
            }
        }
        this.setWorking(active);
    }

    private boolean tickRandomPlant(int range) {
        ServerLevel serverLevel = (ServerLevel) this.level;
        RandomSource random = serverLevel.getRandom();
        int x = this.worldPosition.getX() + random.nextInt(range * 2 + 1) - range;
        int y = this.worldPosition.getY() + random.nextInt(range + 2) - 1;
        int z = this.worldPosition.getZ() + random.nextInt(range * 2 + 1) - range;
        BlockPos target = new BlockPos(x, y, z);
        BlockState state = serverLevel.getBlockState(target);
        if (state.getBlock() instanceof FarmBlock) {
            if (state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                serverLevel.setBlockAndUpdate(target, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE));
                this.consumeWater();
                return true;
            }
            return false;
        }
        if (state.getBlock() instanceof BonemealableBlock growable
                && growable.isValidBonemealTarget(serverLevel, target, state)
                && random.nextFloat() < 0.5F) {
            growable.performBonemeal(serverLevel, random, target, state);
            this.consumeWater();
            if (random.nextInt(4) == 0) {
                this.consumeFertilizer();
            }
            return true;
        }
        return false;
    }

    private void consumeWater() {
        this.waterTank.drain(WATER_PER_ACTION, IFluidHandler.FluidAction.EXECUTE);
        this.setChanged();
    }

    private void consumeFertilizer() {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                this.inventory.consumeInput(i, 1);
                return;
            }
        }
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

    private static boolean isFertilizer(ItemStack stack) {
        return stack.is(Tags.Items.FERTILIZERS)
                || stack.is(RotaryMaterials.COMPOST.get())
                || stack.is(net.minecraft.world.item.Items.BONE_MEAL);
    }

    public boolean tryInsertFertilizer(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || !isFertilizer(held)) {
            return false;
        }
        if (this.level == null || this.level.isClientSide) {
            return true;
        }
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack existing = this.inventory.getStackInSlot(i);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, held)) {
                continue;
            }
            int limit = Math.min(this.inventory.getSlotLimit(i), held.getMaxStackSize());
            int space = limit - existing.getCount();
            if (space <= 0) {
                continue;
            }
            int move = Math.min(held.getCount(), space);
            ItemStack toInsert = held.copyWithCount(move);
            if (!this.inventory.insertItem(i, toInsert, true).isEmpty()) {
                continue;
            }
            this.inventory.insertItem(i, toInsert, false);
            if (!player.getAbilities().instabuild) {
                held.shrink(move);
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
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("createrotary.goggles.fertilizer_range", this.currentRange(), MAX_RANGE)
                .withStyle(ChatFormatting.GRAY));
        if (this.waterTank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_water")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.input_tank",
                            this.waterTank.getFluid().getHoverName(), this.waterTank.getFluidAmount(),
                            this.waterTank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable("createrotary.goggles.fertilizer_count", this.fertilizerCount())
                .withStyle(this.fertilizerCount() > 0 ? ChatFormatting.GRAY : ChatFormatting.RED));
        tooltip.accept(Component.translatable(this.isWorkingNow()
                        ? "createrotary.goggles.fertilizing" : "createrotary.goggles.idle")
                .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }
}
