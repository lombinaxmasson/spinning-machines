package com.rotarycraft.addon.rotary.transmission;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;

public class RotaryCvtBlockEntity extends RotaryRatioBlockEntity {

    private static final float[] RATIOS = {0.25F, 0.5F, 1.0F, 2.0F, 4.0F};

    private int ratioIndex = 2;
    private boolean inverted;

    public RotaryCvtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        return this.inverted ? 1.0F / this.ratio() : this.ratio();
    }

    public float ratio() {
        return RATIOS[this.ratioIndex];
    }

    public boolean inverted() {
        return this.inverted;
    }

    @Override
    protected Component ratioLabel() {
        return Component.translatable("createrotary.transmission.cvt",
                String.format(Locale.ROOT, "%.2fx", this.inverted ? 1.0F / this.ratio() : this.ratio()));
    }

    public InteractionResult configure(Player player, boolean invert) {
        if (this.level == null || this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (invert) {
            this.inverted = !this.inverted;
        } else {
            this.ratioIndex = (this.ratioIndex + 1) % RATIOS.length;
        }
        this.setChanged();
        this.sendData();
        RotationPropagator.handleRemoved(this.level, this.worldPosition, this);
        this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 1,
                TickPriority.EXTREMELY_HIGH);
        player.displayClientMessage(this.ratioLabel().copy().withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("RatioIndex", this.ratioIndex);
        tag.putBoolean("Inverted", this.inverted);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        this.ratioIndex = Mth.clamp(tag.getInt("RatioIndex"), 0, RATIOS.length - 1);
        this.inverted = tag.getBoolean("Inverted");
    }
}
