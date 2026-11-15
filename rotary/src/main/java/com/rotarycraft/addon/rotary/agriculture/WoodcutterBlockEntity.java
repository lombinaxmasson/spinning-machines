package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class WoodcutterBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int INPUT_SLOTS = 1;
    public static final int OUTPUT_SLOTS = 9;
    public static final int SCAN_RADIUS = 3;
    public static final int SCAN_DEPTH = 7;
    public static final int SCAN_HEIGHT = 15;
    public static final int MAX_TREE_BLOCKS = 512;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(INPUT_SLOTS, OUTPUT_SLOTS, 0, 0, false);

    private final MachineInventory inventory = new MachineInventory(INPUT_SLOTS, OUTPUT_SLOTS, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.is(ItemTags.SAPLINGS) && super.isItemValid(slot, stack);
        }
    };
    private final Deque<BlockPos> queue = new ArrayDeque<>();

    private BlockPos basePos;
    private int remainingCount;
    private int scanCooldown;
    private int soundCooldown;

    public WoodcutterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.WOODCUTTER;
    }

    public int remainingBlocks() {
        return this.remainingCount;
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
    }

    @Override
    public IFluidHandler getFluidHandler(Direction side) {
        return null;
    }

    @Override
    protected boolean canProcess() {
        return !this.queue.isEmpty() && this.hasEnoughSpeed() && this.hasTorqueHeadroom();
    }

    @Override
    protected float processDuration() {
        return 40.0F;
    }

    @Override
    protected float progressPerTick() {
        float ratio = Math.abs(this.getSpeed()) / Math.max(1.0E-4F, this.requiredRpm());
        return Mth.clamp(ratio, 0.25F, 8.0F);
    }

    @Override
    protected void processServerTick() {
        if (this.level == null) {
            return;
        }
        if (this.queue.isEmpty() && --this.scanCooldown <= 0) {
            this.scanCooldown = 20;
            this.scanTree();
        }
        super.processServerTick();
    }

    @Override
    protected boolean processOnce() {
        if (this.level == null) {
            return false;
        }
        BlockPos target = this.queue.pollFirst();
        this.remainingCount = this.queue.size();
        if (target == null) {
            return false;
        }
        BlockState state = this.level.getBlockState(target);
        if (state.isAir() || (!state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES))) {
            return true;
        }
        boolean base = target.equals(this.basePos);
        List<ItemStack> drops = Block.getDrops(state, (ServerLevel) this.level, target, this);
        this.level.removeBlock(target, false);
        for (ItemStack drop : drops) {
            this.collectDrop(drop);
        }
        if (base) {
            this.replant(target);
        }
        this.playCutSound(state);
        this.setChanged();
        return true;
    }

    private void scanTree() {
        Direction back = this.getBlockState().getValue(DirectionalKineticBlock.FACING).getOpposite();
        Direction side = back.getAxis().isVertical() ? Direction.EAST : back.getClockWise();
        Direction up = back.getAxis().isVertical() ? Direction.NORTH : Direction.UP;
        List<BlockPos> candidates = new ArrayList<>();
        for (int depth = 1; depth <= SCAN_DEPTH; depth++) {
            for (int lateral = -SCAN_RADIUS; lateral <= SCAN_RADIUS; lateral++) {
                for (int vertical = -2; vertical <= SCAN_HEIGHT; vertical++) {
                    BlockPos pos = this.worldPosition.relative(back, depth)
                            .relative(side, lateral)
                            .relative(up, vertical);
                    if (this.level.getBlockState(pos).is(BlockTags.LOGS)) {
                        candidates.add(pos);
                    }
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(pos -> pos.distSqr(this.worldPosition)));
        for (BlockPos seed : candidates) {
            if (this.collectTree(seed)) {
                return;
            }
        }
    }

    private boolean collectTree(BlockPos seed) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        List<BlockPos> logs = new ArrayList<>();
        List<BlockPos> leaves = new ArrayList<>();
        open.add(seed);
        visited.add(seed);
        while (!open.isEmpty() && logs.size() + leaves.size() < MAX_TREE_BLOCKS) {
            BlockPos pos = open.pollFirst();
            BlockState state = this.level.getBlockState(pos);
            if (!state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES)) {
                continue;
            }
            if (state.is(BlockTags.LOGS)) {
                logs.add(pos);
            } else {
                leaves.add(pos);
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = pos.offset(dx, dy, dz);
                        if (!visited.add(next)) {
                            continue;
                        }
                        BlockState nextState = this.level.getBlockState(next);
                        if (nextState.is(BlockTags.LOGS) || nextState.is(BlockTags.LEAVES)) {
                            open.add(next);
                        }
                    }
                }
            }
        }
        if (logs.isEmpty() || leaves.isEmpty()) {
            return false;
        }
        Comparator<BlockPos> lowest = Comparator
                .comparingInt((BlockPos pos) -> pos.getY())
                .thenComparingDouble(pos -> pos.distSqr(this.worldPosition));
        this.basePos = logs.stream().min(lowest).orElse(null);
        Comparator<BlockPos> byHeight = Comparator.comparingInt((BlockPos pos) -> pos.getY());
        leaves.sort(byHeight.reversed());
        logs.sort(byHeight);
        this.queue.clear();
        this.queue.addAll(leaves);
        this.queue.addAll(logs);
        this.remainingCount = this.queue.size();
        return true;
    }

    private void collectDrop(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remaining = stack.copy();
        if (remaining.is(ItemTags.SAPLINGS)) {
            remaining = this.inventory.insertItem(0, remaining, false);
        }
        if (remaining.isEmpty()) {
            return;
        }
        if (this.inventory.canFitOutput(remaining)) {
            this.inventory.addOutput(remaining);
        } else {
            Block.popResource(this.level, this.worldPosition.above(), remaining);
        }
    }

    private void replant(BlockPos pos) {
        ItemStack saplingStack = this.inventory.getStackInSlot(0);
        if (saplingStack.isEmpty() || !saplingStack.is(ItemTags.SAPLINGS)) {
            return;
        }
        Block sapling = Block.byItem(saplingStack.getItem());
        if (sapling == Blocks.AIR) {
            return;
        }
        BlockState saplingState = sapling.defaultBlockState();
        if (!saplingState.canSurvive(this.level, pos)) {
            return;
        }
        this.level.setBlockAndUpdate(pos, saplingState);
        this.inventory.consumeInput(0, 1);
    }

    private void playCutSound(BlockState state) {
        if (--this.soundCooldown > 0) {
            return;
        }
        this.soundCooldown = 4;
        this.level.playSound(null, this.worldPosition,
                state.is(BlockTags.LEAVES) ? SoundEvents.GRASS_BREAK : SoundEvents.WOOD_BREAK,
                SoundSource.BLOCKS, 0.4F, 1.0F);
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

    public boolean tryInsertItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || !held.is(ItemTags.SAPLINGS)) {
            return false;
        }
        if (this.level == null || this.level.isClientSide) {
            return true;
        }
        ItemStack existing = this.inventory.getStackInSlot(0);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, held)) {
            return false;
        }
        int limit = Math.min(this.inventory.getSlotLimit(0), held.getMaxStackSize());
        int space = limit - existing.getCount();
        if (space <= 0) {
            return false;
        }
        int move = Math.min(held.getCount(), space);
        ItemStack toInsert = held.copyWithCount(move);
        if (!this.inventory.insertItem(0, toInsert, true).isEmpty()) {
            return false;
        }
        this.inventory.insertItem(0, toInsert, false);
        if (!player.getAbilities().instabuild) {
            held.shrink(move);
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Remaining", this.remainingCount);
        if (!clientPacket) {
            tag.put("Inventory", this.inventory.serializeNBT(registries));
            long[] queuePositions = new long[this.queue.size()];
            int index = 0;
            for (BlockPos pos : this.queue) {
                queuePositions[index++] = pos.asLong();
            }
            tag.putLongArray("Tree", queuePositions);
            if (this.basePos != null) {
                tag.putLong("BasePos", this.basePos.asLong());
            }
            tag.putInt("ScanCooldown", this.scanCooldown);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.remainingCount = tag.getInt("Remaining");
        if (clientPacket) {
            return;
        }
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.queue.clear();
        for (long packed : tag.getLongArray("Tree")) {
            this.queue.addLast(BlockPos.of(packed));
        }
        this.basePos = tag.contains("BasePos") ? BlockPos.of(tag.getLong("BasePos")) : null;
        this.remainingCount = this.queue.size();
        this.scanCooldown = tag.getInt("ScanCooldown");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        if (this.remainingCount <= 0) {
            tooltip.accept(Component.translatable("createrotary.goggles.no_tree")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.woodcutter_remaining", this.remainingCount)
                    .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            int percent = Math.round(this.progressPercent() * 100.0F);
            tooltip.accept(Component.translatable("createrotary.goggles.working", percent)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (!this.hasEnoughSpeed()) {
            tooltip.accept(Component.translatable("createrotary.goggles.too_slow")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasTorqueHeadroom()) {
            tooltip.accept(Component.translatable("createrotary.goggles.low_torque")
                    .withStyle(ChatFormatting.RED));
        }
        this.addPausedProgress(tooltip);
    }
}
