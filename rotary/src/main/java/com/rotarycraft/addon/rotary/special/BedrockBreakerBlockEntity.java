package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class BedrockBreakerBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int OUTPUT_SLOTS = 9;
    public static final int STAGES = 16;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(0, OUTPUT_SLOTS, 0, 0, false);

    private final MachineInventory inventory = new MachineInventory(0, OUTPUT_SLOTS, this::setChanged);
    private int stage;

    public BedrockBreakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.BEDROCK_BREAKER;
    }

    public int stage() {
        return this.stage;
    }

    public BlockPos targetPos() {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return this.worldPosition.relative(facing.getOpposite());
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
        if (this.level == null) {
            return false;
        }
        BlockPos target = this.targetPos();
        return target.getY() > this.level.getMinBuildHeight()
                && this.level.getBlockState(target).is(Blocks.BEDROCK)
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
        BlockPos target = this.targetPos();
        BlockState state = this.level.getBlockState(target);
        if (!state.is(Blocks.BEDROCK) || target.getY() <= this.level.getMinBuildHeight()) {
            this.stage = 0;
            this.setChanged();
            return false;
        }
        if (this.stage < STAGES - 1) {
            this.stage++;
            this.setChanged();
            this.level.playSound(null, target, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.5F, 0.6F);
            return true;
        }
        this.stage = 0;
        this.level.removeBlock(target, false);
        int count = 1 + this.level.getRandom().nextInt(4);
        this.collectDrop(new ItemStack(RotaryMaterials.BEDROCK_DUST.get(), count));
        this.level.playSound(null, target, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.8F, 0.6F);
        this.setChanged();
        return true;
    }

    private void collectDrop(ItemStack stack) {
        if (this.inventory.canFitOutput(stack)) {
            this.inventory.addOutput(stack);
        } else {
            net.minecraft.world.level.block.Block.popResource(this.level, this.worldPosition.above(), stack);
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
        tag.putInt("Stage", this.stage);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.stage = tag.getInt("Stage");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        BlockPos target = this.targetPos();
        boolean bedrock = this.level != null && this.level.getBlockState(target).is(Blocks.BEDROCK);
        boolean floor = this.level != null && target.getY() <= this.level.getMinBuildHeight();
        if (!bedrock) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_bedrock")
                    .withStyle(ChatFormatting.RED));
        } else if (floor) {
            tooltip.accept(Component.translatable("createrotary.goggles.bedrock_floor")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.breaking_bedrock",
                            Math.round(this.stage * 100.0F / (STAGES - 1)))
                    .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
        if (!this.hasEnoughSpeed()) {
            tooltip.accept(Component.translatable("createrotary.goggles.too_slow")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasTorqueHeadroom()) {
            tooltip.accept(Component.translatable("createrotary.goggles.low_torque")
                    .withStyle(ChatFormatting.RED));
        }
        int dust = 0;
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (stack.is(RotaryMaterials.BEDROCK_DUST.get())) {
                dust += stack.getCount();
            }
        }
        tooltip.accept(Component.translatable("createrotary.goggles.bedrock_dust", dust)
                .withStyle(ChatFormatting.GRAY));
        this.addPausedProgress(tooltip);
    }
}
