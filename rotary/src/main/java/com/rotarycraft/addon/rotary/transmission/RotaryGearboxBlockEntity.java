package com.rotarycraft.addon.rotary.transmission;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;

public class RotaryGearboxBlockEntity extends RotaryRatioBlockEntity {

    private boolean inverted;

    public RotaryGearboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private Direction sideA() {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return this.inverted ? facing : facing.getOpposite();
    }

    private Direction sideB() {
        return this.sideA().getOpposite();
    }

    @Override
    protected boolean isSideA(Direction face) {
        return face == this.sideA();
    }

    @Override
    protected boolean isSideB(Direction face) {
        return face == this.sideB();
    }

    @Override
    protected float ratioBOverA() {
        return this.ratio();
    }

    public int ratio() {
        return RotaryGearboxBlock.ratioFor(this.getBlockState());
    }

    public boolean inverted() {
        return this.inverted;
    }

    @Override
    protected Component ratioLabel() {
        return Component.translatable("createrotary.transmission.gearbox",
                Integer.toString(this.ratio()));
    }

    public InteractionResult configure(Player player, boolean invert) {
        if (this.level == null || this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        RotationPropagator.handleRemoved(this.level, this.worldPosition, this);
        if (invert) {
            this.inverted = !this.inverted;
            this.setChanged();
            this.sendData();
        } else {
            BlockState state = this.getBlockState();
            int next = state.getValue(RotaryGearboxBlock.RATIO) % 4 + 1;
            this.level.setBlock(this.worldPosition, state.setValue(RotaryGearboxBlock.RATIO, next), Block.UPDATE_ALL);
        }
        this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 1,
                TickPriority.EXTREMELY_HIGH);
        player.displayClientMessage(this.ratioLabel().copy().withStyle(net.minecraft.ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Inverted", this.inverted);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.inverted = tag.getBoolean("Inverted");
    }
}
