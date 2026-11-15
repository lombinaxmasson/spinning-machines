package com.rotarycraft.addon.rotary.special;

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
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class PileDriverBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int OUTPUT_SLOTS = 9;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(0, OUTPUT_SLOTS, 0, 0, false);

    private final MachineInventory inventory = new MachineInventory(0, OUTPUT_SLOTS, this::setChanged);
    private int depth;
    private boolean blocked;

    public PileDriverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.PILE_DRIVER;
    }

    public int depth() {
        return this.depth;
    }

    public boolean isBlocked() {
        return this.blocked;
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
    protected void processServerTick() {
        if (this.level != null && this.blocked && !this.layerHasBedrock()) {
            this.blocked = false;
            this.setChanged();
        }
        super.processServerTick();
    }

    @Override
    protected boolean canProcess() {
        return this.level != null && !this.blocked
                && this.layerY() >= this.level.getMinBuildHeight()
                && this.hasEnoughSpeed() && this.hasTorqueHeadroom();
    }

    @Override
    protected float processDuration() {
        return 40.0F;
    }

    @Override
    protected float progressPerTick() {
        float ratio = Math.abs(this.getSpeed()) / Math.max(1.0E-4F, this.requiredRpm());
        return Math.min(ratio, 8.0F);
    }

    @Override
    protected boolean processOnce() {
        if (this.level == null) {
            return false;
        }
        int layerY = this.layerY();
        if (layerY < this.level.getMinBuildHeight()) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel) this.level;
        boolean any = false;
        boolean hitBedrock = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = new BlockPos(this.worldPosition.getX() + dx, layerY,
                        this.worldPosition.getZ() + dz);
                BlockState state = serverLevel.getBlockState(pos);
                if (state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA)
                        || state.is(Blocks.BUBBLE_COLUMN)) {
                    continue;
                }
                if (state.is(Blocks.BEDROCK)) {
                    hitBedrock = true;
                    continue;
                }
                if (state.getDestroySpeed(serverLevel, pos) < 0.0F
                        || serverLevel.getBlockEntity(pos) != null) {
                    continue;
                }
                any = true;
                Block converted = this.conversion(state.getBlock());
                if (converted != null) {
                    serverLevel.setBlockAndUpdate(pos, converted.defaultBlockState());
                } else {
                    List<ItemStack> drops = Block.getDrops(state, serverLevel, pos,
                            serverLevel.getBlockEntity(pos));
                    serverLevel.removeBlock(pos, false);
                    for (ItemStack drop : drops) {
                        this.collectDrop(drop);
                    }
                }
            }
        }
        if (hitBedrock) {
            this.blocked = true;
            this.setChanged();
            return true;
        }
        this.depth++;
        this.blocked = false;
        this.setChanged();
        return true;
    }

    private int layerY() {
        return this.worldPosition.getY() - 1 - this.depth;
    }

    private boolean layerHasBedrock() {
        if (this.level == null) {
            return false;
        }
        int layerY = this.layerY();
        if (layerY < this.level.getMinBuildHeight()) {
            return false;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (this.level.getBlockState(new BlockPos(this.worldPosition.getX() + dx, layerY,
                        this.worldPosition.getZ() + dz)).is(Blocks.BEDROCK)) {
                    return true;
                }
            }
        }
        return false;
    }

    private Block conversion(Block block) {
        if (block == Blocks.STONE) {
            return Blocks.COBBLESTONE;
        }
        if (block == Blocks.DEEPSLATE) {
            return Blocks.COBBLED_DEEPSLATE;
        }
        if (block == Blocks.STONE_BRICKS) {
            return Blocks.CRACKED_STONE_BRICKS;
        }
        if (block == Blocks.DEEPSLATE_BRICKS) {
            return Blocks.CRACKED_DEEPSLATE_BRICKS;
        }
        if (block == Blocks.DEEPSLATE_TILES) {
            return Blocks.CRACKED_DEEPSLATE_TILES;
        }
        if (block == Blocks.NETHER_BRICKS) {
            return Blocks.CRACKED_NETHER_BRICKS;
        }
        if (block == Blocks.POLISHED_BLACKSTONE_BRICKS) {
            return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
        }
        return null;
    }

    private void collectDrop(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (this.inventory.canFitOutput(stack)) {
            this.inventory.addOutput(stack);
        } else {
            Block.popResource(this.level, this.worldPosition.above(), stack);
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
        tag.putInt("Depth", this.depth);
        tag.putBoolean("Blocked", this.blocked);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.depth = tag.getInt("Depth");
        this.blocked = tag.getBoolean("Blocked");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("createrotary.goggles.pile_driver_depth", this.depth)
                .withStyle(ChatFormatting.GRAY));
        if (this.blocked) {
            tooltip.accept(Component.translatable("createrotary.goggles.bedrock_blocked")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable(this.isWorkingNow()
                            ? "createrotary.goggles.driving" : "createrotary.goggles.idle")
                    .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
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
