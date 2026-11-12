package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public abstract class RotaryProcessingBlockEntity extends RotaryKineticBlockEntity {

    private static final int DEFAULT_DURATION = 160;

    private final RotaryProfile profile;
    private final RecipeType<?> recipeType;
    protected final MachineInventory inventory;
    protected final FluidTank tank;
    private final IFluidHandler fluidHandler;

    private RecipeHolder<? extends StandardProcessingRecipe<RecipeInput>> recipe;
    private float progress;
    private float duration = DEFAULT_DURATION;
    private boolean working;
    private boolean hasRecipe;
    private int syncCooldown = 10;

    protected RotaryProcessingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                          RotaryProfile profile, RecipeType<?> recipeType,
                                          int inputSlots, int outputSlots, int tankCapacity) {
        super(type, pos, state);
        this.profile = profile;
        this.recipeType = recipeType;
        this.inventory = new MachineInventory(inputSlots, outputSlots, this::onInventoryChanged);
        this.tank = new FluidTank(tankCapacity) {
            @Override
            protected void onContentsChanged() {
                RotaryProcessingBlockEntity.this.setChanged();
            }
        };
        this.fluidHandler = FluidHandlers.outputOnly(this.tank);
    }

    @Override
    protected RotaryProfile profile() {
        return this.profile;
    }

    @Override
    protected boolean isWorking() {
        return this.working;
    }

    public float requiredRpm() {
        return RotaryMath.requiredRpm(this.profile);
    }

    public boolean isWorkingNow() {
        return this.working;
    }

    public boolean hasRecipeNow() {
        return this.hasRecipe;
    }

    public float progressPercent() {
        return this.duration <= 0.0F ? 0.0F : Math.min(1.0F, this.progress / this.duration);
    }

    public FluidTank tank() {
        return this.tank;
    }

    public float currentSpeed() {
        return this.getSpeed();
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

        if (this.level.getGameTime() % 20L == 0L) {
            this.refreshRecipe();
        }

        boolean wasWorking = this.working;
        if (this.recipe == null || !this.hasEnoughSpeed()) {
            this.progress = 0.0F;
            this.working = false;
        } else {
            this.working = true;
            float factor = Math.abs(this.getSpeed()) / Math.max(1.0E-4F, RotaryMath.requiredRpm(this.profile));
            factor = Math.min(factor, 64.0F);
            this.progress += factor;

            int guard = 0;
            while (this.progress >= this.duration && guard++ < 16) {
                if (!this.processOnce()) {
                    this.progress = 0.0F;
                    this.working = false;
                    break;
                }
                this.progress -= this.duration;
            }
            if (guard >= 16) {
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

    private void onInventoryChanged() {
        this.setChanged();
        this.refreshRecipe();
    }

    @SuppressWarnings("unchecked")
    private void refreshRecipe() {
        if (this.level == null) {
            return;
        }
        ItemStack input = this.inventory.getStackInSlot(0);
        if (input.isEmpty()) {
            this.recipe = null;
            this.hasRecipe = false;
            return;
        }
        RecipeType<StandardProcessingRecipe<RecipeInput>> type =
                (RecipeType<StandardProcessingRecipe<RecipeInput>>) (RecipeType<?>) this.recipeType;
        this.recipe = this.level.getRecipeManager()
                .getRecipeFor(type, new SingleRecipeInput(input), this.level)
                .orElse(null);
        this.hasRecipe = this.recipe != null;
        if (this.recipe != null) {
            int time = this.recipe.value().getProcessingDuration();
            this.duration = time > 0 ? time : DEFAULT_DURATION;
        }
    }

    private boolean processOnce() {
        if (this.recipe == null) {
            return false;
        }
        StandardProcessingRecipe<RecipeInput> processing = this.recipe.value();
        List<ItemStack> baseItems = processing.getRollableResultsAsItemStacks();
        for (ItemStack stack : baseItems) {
            if (!this.inventory.canFitOutput(stack)) {
                return false;
            }
        }
        for (FluidStack fluid : processing.getFluidResults()) {
            if (this.tank.fill(fluid, IFluidHandler.FluidAction.SIMULATE) != fluid.getAmount()) {
                return false;
            }
        }

        this.inventory.consumeInput(0, 1);
        for (ItemStack stack : processing.rollResults(this.level.getRandom())) {
            this.inventory.addOutput(stack);
        }
        for (FluidStack fluid : processing.getFluidResults()) {
            this.tank.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
        }
        this.setChanged();
        this.sendData();
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag tankTag = new CompoundTag();
        this.tank.writeToNBT(registries, tankTag);
        tag.put("Tank", tankTag);
        tag.putFloat("Progress", this.progress);
        tag.putFloat("Duration", this.duration);
        tag.putBoolean("Working", this.working);
        tag.putBoolean("HasRecipe", this.hasRecipe);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("Tank")) {
            this.tank.readFromNBT(registries, tag.getCompound("Tank"));
        }
        this.progress = tag.getFloat("Progress");
        this.duration = tag.contains("Duration") ? tag.getFloat("Duration") : DEFAULT_DURATION;
        this.working = tag.getBoolean("Working");
        this.hasRecipe = tag.getBoolean("HasRecipe");
        if (!clientPacket) {
            this.refreshRecipe();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!this.hasRecipe) {
            tooltip.add(Component.translatable("createrotary.goggles.no_recipe")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (!this.hasEnoughSpeed()) {
            tooltip.add(Component.translatable("createrotary.goggles.too_slow")
                    .withStyle(ChatFormatting.RED));
        } else {
            int percent = this.duration <= 0.0F ? 0 : Math.round(100.0F * this.progress / this.duration);
            tooltip.add(Component.translatable("createrotary.goggles.working", percent)
                    .withStyle(ChatFormatting.GREEN));
        }
        FluidStack fluid = this.tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.tank",
                            fluid.getHoverName(), fluid.getAmount(), this.tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
        return added;
    }
}
