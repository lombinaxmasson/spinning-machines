package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class SprinklerBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int WATER_CAPACITY = 4000;
    public static final int RANGE = 3;
    private static final int WATER_PER_GROWTH = 10;
    private static final int WATER_PER_HYDRATE = 20;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(0, 0, 1, 0, true);

    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            SprinklerBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank), List.of(MachineIoMode.INPUT));

    private int sprayCooldown = 5;

    public SprinklerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.SPRINKLER;
    }

    public FluidTank waterTank() {
        return this.waterTank;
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
        boolean active = false;
        if (this.waterTank.getFluidAmount() >= WATER_PER_GROWTH && --this.sprayCooldown <= 0) {
            this.sprayCooldown = 5;
            for (int i = 0; i < 2 && this.waterTank.getFluidAmount() >= WATER_PER_GROWTH; i++) {
                active |= this.sprayOnce();
            }
        }
        this.setWorking(active);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level != null && this.level.isClientSide
                && this.waterTank.getFluidAmount() >= WATER_PER_GROWTH) {
            this.spawnParticles();
        }
    }

    private boolean sprayOnce() {
        ServerLevel serverLevel = (ServerLevel) this.level;
        RandomSource random = serverLevel.getRandom();
        int x = this.worldPosition.getX() + random.nextInt(RANGE * 2 + 1) - RANGE;
        int z = this.worldPosition.getZ() + random.nextInt(RANGE * 2 + 1) - RANGE;
        for (int y = this.worldPosition.getY(); y >= this.worldPosition.getY() - 3; y--) {
            BlockPos target = new BlockPos(x, y, z);
            BlockState state = serverLevel.getBlockState(target);
            if (state.isAir()) {
                continue;
            }
            if (state.is(Blocks.FIRE)) {
                if (!serverLevel.getBlockState(target.below()).is(Blocks.NETHERRACK)) {
                    serverLevel.removeBlock(target, false);
                    this.consumeWater(WATER_PER_GROWTH);
                    return true;
                }
                return false;
            }
            if (state.getBlock() instanceof FarmBlock) {
                if (state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                    serverLevel.setBlockAndUpdate(target, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE));
                    this.consumeWater(WATER_PER_HYDRATE);
                    return true;
                }
                return false;
            }
            if (state.getBlock() instanceof BonemealableBlock growable) {
                if (growable.isValidBonemealTarget(serverLevel, target, state)
                        && random.nextFloat() < 0.35F) {
                    growable.performBonemeal(serverLevel, random, target, state);
                    this.consumeWater(WATER_PER_GROWTH);
                    return true;
                }
                return false;
            }
            if (state.isSolid()) {
                return false;
            }
        }
        return false;
    }

    private void consumeWater(int amount) {
        this.waterTank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        this.setChanged();
    }

    private void spawnParticles() {
        RandomSource random = this.level.getRandom();
        double y = this.worldPosition.getY() + 0.9D;
        for (int i = 0; i < 2; i++) {
            double x = this.worldPosition.getX() + 0.5D + (random.nextDouble() - 0.5D) * 1.4D;
            double z = this.worldPosition.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 1.4D;
            this.level.addParticle(random.nextBoolean() ? ParticleTypes.SPLASH : ParticleTypes.FALLING_WATER,
                    x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        CompoundTag waterTag = new CompoundTag();
        this.waterTank.writeToNBT(registries, waterTag);
        tag.put("WaterTank", waterTag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("WaterTank")) {
            this.waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        this.addStatusTooltip(tooltip::add);
        return true;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        int range = RANGE * 2 + 1;
        tooltip.accept(Component.translatable("createrotary.goggles.sprinkler_range", range, range)
                .withStyle(ChatFormatting.GRAY));
        if (this.waterTank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_water")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.input_tank",
                            this.waterTank.getFluid().getHoverName(), this.waterTank.getFluidAmount(),
                            this.waterTank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable(this.isWorkingNow()
                            ? "createrotary.goggles.sprinkling" : "createrotary.goggles.idle")
                    .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
    }
}
