package com.rotarycraft.addon.rotary.transmission;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.TickPriority;

public class RotaryCvtBlockEntity extends RotaryRatioBlockEntity {

    static final float[] RATIOS = {0.25F, 0.5F, 1.0F, 2.0F, 4.0F};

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
        return this.ratio();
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
                formatRatio(this.ratioIndex));
    }

    public InteractionResult configure(Player player, boolean invert) {
        if (this.level == null || this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (invert) {
            this.inverted = !this.inverted;
            this.setChanged();
            this.sendData();
            RotationPropagator.handleRemoved(this.level, this.worldPosition, this);
            this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 1,
                    TickPriority.EXTREMELY_HIGH);
        } else {
            this.stepRatio(1);
        }
        player.displayClientMessage(this.ratioLabel().copy().withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    private void stepRatio(int step) {
        this.setRatioIndex(Math.floorMod(this.ratioIndex + step, RATIOS.length));
    }

    private void setRatioIndex(int index) {
        int clamped = Mth.clamp(index, 0, RATIOS.length - 1);
        if (clamped == this.ratioIndex) {
            return;
        }
        this.ratioIndex = clamped;
        this.setChanged();
        this.sendData();
        if (this.level != null) {
            RotationPropagator.handleRemoved(this.level, this.worldPosition, this);
            this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 1,
                    TickPriority.EXTREMELY_HIGH);
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new RatioValueBehaviour(this));
    }

    static String formatRatio(int index) {
        return String.format(Locale.ROOT, "%.2fx", RATIOS[Mth.clamp(index, 0, RATIOS.length - 1)]);
    }

    public static final class RatioValueBehaviour extends ScrollValueBehaviour {

        public static final BehaviourType<RatioValueBehaviour> TYPE = new BehaviourType<>();
        public static final int SCROLL_ROW = -1;
        private final RotaryCvtBlockEntity cvt;

        private RatioValueBehaviour(RotaryCvtBlockEntity cvt) {
            super(Component.translatable("createrotary.cvt.ratio"), cvt, new ValueBoxTransform.Sided() {
                @Override
                protected Vec3 getSouthLocation() {
                    return new Vec3(0.5D, 0.5D, 1.0D);
                }

                @Override
                protected boolean isSideActive(BlockState state, Direction direction) {
                    return direction.getAxis() != state.getValue(DirectionalKineticBlock.FACING).getAxis();
                }
            });
            this.cvt = cvt;
        }

        @Override
        public BehaviourType<?> getType() {
            return TYPE;
        }

        @Override
        public String formatValue() {
            return formatRatio(this.cvt.ratioIndex);
        }

        public boolean supportsSide(Direction side) {
            return side.getAxis() != this.cvt.sideA().getAxis();
        }

        // The block entity already serializes the ratio under RatioIndex.
        @Override
        public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {}

        @Override
        public void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {}

        @Override
        public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
            return new ValueSettingsBoard(this.label, RATIOS.length - 1, 1, List.of(this.label),
                    new ValueSettingsFormatter(value -> Component.literal(formatRatio(value.value()))));
        }

        @Override
        public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlDown) {
            if (valueSetting.row() == SCROLL_ROW) {
                this.cvt.stepRatio(Integer.signum(valueSetting.value()));
            } else {
                this.cvt.setRatioIndex(valueSetting.value());
            }
            this.playFeedbackSound(this);
        }

        @Override
        public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hit) {
            if (!this.getWorld().isClientSide && this.supportsSide(side)) {
                this.cvt.configure(player, false);
            }
        }

        @Override
        public ValueSettings getValueSettings() {
            return new ValueSettings(0, this.cvt.ratioIndex);
        }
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
        if (tag.contains("RatioIndex")) {
            this.ratioIndex = Mth.clamp(tag.getInt("RatioIndex"), 0, RATIOS.length - 1);
        }
        this.inverted = tag.getBoolean("Inverted");
    }
}
