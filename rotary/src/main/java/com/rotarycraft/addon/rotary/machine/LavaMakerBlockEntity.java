package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class LavaMakerBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int INPUT_SLOTS = 9;
    public static final int LAVA_CAPACITY = 16000;
    public static final int MAX_TEMPERATURE = 1800;
    private static final MachineSideConfig SIDES =
            MachineSideConfig.defaults(INPUT_SLOTS, 0, 0, 1, false);

    private final MachineInventory inventory = new MachineInventory(INPUT_SLOTS, 0, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return super.isItemValid(slot, stack) && LavaMakerBlockEntity.this.findRecipe(stack) != null;
        }
    };
    private final FluidTank lavaTank = new FluidTank(LAVA_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.LAVA)) {
        @Override
        protected void onContentsChanged() {
            LavaMakerBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.lavaTank), List.of(MachineIoMode.OUTPUT));

    private double energyJoules;
    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private int temperatureTimer = 20;
    private List<RecipeHolder<RotaryProcessingRecipe>> recipes;
    private int recipeRefresh;

    public LavaMakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.LAVA_MAKER;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public double energyJoules() {
        return this.energyJoules;
    }

    public FluidTank lavaTank() {
        return this.lavaTank;
    }

    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
    }

    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, SIDES);
    }

    @Override
    protected void processServerTick() {
        double power = this.availablePower();
        int previousTemperature = this.temperatureCelsius;
        double previousEnergy = this.energyJoules;

        if (--this.temperatureTimer <= 0) {
            this.temperatureTimer = 20;
            this.updateTemperature(power);
            this.meltAdjacentIce();
        }
        if (--this.recipeRefresh <= 0) {
            this.refreshRecipes();
        }

        boolean active = false;
        RotaryProcessingRecipe recipe = this.firstRecipe();
        if (recipe != null && this.temperatureCelsius >= recipe.requiredTemperatureCelsius()) {
            FluidStack output = recipe.getFluidResults().get(0);
            if (this.lavaTank.getFluidAmount() + output.getAmount() <= this.lavaTank.getCapacity()) {
                active = power > 0.0D;
                this.energyJoules += power;
                if (this.energyJoules >= recipe.energyJoules()) {
                    this.melt(recipe);
                }
            }
        } else if (this.energyJoules > 0.0D) {
            this.energyJoules *= 0.85D;
            if (this.energyJoules < 1.0D) {
                this.energyJoules = 0.0D;
            }
        }
        if (this.temperatureCelsius != previousTemperature || this.energyJoules != previousEnergy) {
            this.setChanged();
        }
        this.setWorking(active);
    }

    @Override
    protected boolean canProcess() {
        return false;
    }

    @Override
    protected boolean processOnce() {
        return false;
    }

    private double availablePower() {
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return 0.0D;
        }
        double torque = this.networkTorqueNm();
        if (torque <= 0.0D) {
            return 0.0D;
        }
        if (StressImpact.isEnabled()) {
            float needed = RotaryMath.stressBase(this.profile()) * speed;
            float own = this.lastStressApplied * speed;
            if (this.capacity + 1.0E-3F < this.stress - own + needed) {
                return 0.0D;
            }
        }
        return torque * speed * 16.0D;
    }

    private void updateTemperature(double power) {
        int ambient = RotaryHeat.AMBIENT_CELSIUS;
        if (power > 1.0D) {
            int heat = (int) Math.floor(Math.log(power) / Math.log(2.0D));
            if (heat > 0) {
                this.temperatureCelsius += heat;
            }
        }
        int external = RotaryHeat.scan(this.level, this.worldPosition).temperatureCelsius();
        this.temperatureCelsius = Math.max(this.temperatureCelsius, external);
        if (this.temperatureCelsius > ambient) {
            this.temperatureCelsius -= Math.max(1, (this.temperatureCelsius - ambient) / 64);
        } else {
            this.temperatureCelsius = ambient;
        }
        this.temperatureCelsius = Math.min(MAX_TEMPERATURE, this.temperatureCelsius);
    }

    private void meltAdjacentIce() {
        if (this.temperatureCelsius <= 50) {
            return;
        }
        for (Direction direction : Direction.values()) {
            BlockPos pos = this.worldPosition.relative(direction);
            BlockState state = this.level.getBlockState(pos);
            if (state.is(Blocks.SNOW)) {
                this.level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            } else if (state.is(Blocks.ICE)) {
                this.level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void refreshRecipes() {
        this.recipeRefresh = 20;
        if (this.level == null) {
            this.recipes = List.of();
            return;
        }
        RecipeType<RotaryProcessingRecipe> type =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) RotaryMachines.MELTING.rawType();
        this.recipes = this.level.getRecipeManager().getAllRecipesFor(type);
    }

    private RotaryProcessingRecipe findRecipe(ItemStack stack) {
        if (stack.isEmpty() || this.level == null) {
            return null;
        }
        if (this.recipes == null) {
            this.refreshRecipes();
        }
        for (RecipeHolder<RotaryProcessingRecipe> holder : this.recipes) {
            RotaryProcessingRecipe recipe = holder.value();
            if (recipe.getIngredients().isEmpty() || recipe.getFluidResults().isEmpty()) {
                continue;
            }
            if (recipe.getIngredients().get(0).test(stack)) {
                return recipe;
            }
        }
        return null;
    }

    private RotaryProcessingRecipe firstRecipe() {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            RotaryProcessingRecipe recipe = this.findRecipe(this.inventory.getStackInSlot(i));
            if (recipe != null) {
                return recipe;
            }
        }
        return null;
    }

    private void melt(RotaryProcessingRecipe recipe) {
        Ingredient ingredient = recipe.getIngredients().get(0);
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!ingredient.test(this.inventory.getStackInSlot(i))) {
                continue;
            }
            this.inventory.consumeInput(i, 1);
            this.lavaTank.fill(recipe.getFluidResults().get(0).copy(), IFluidHandler.FluidAction.EXECUTE);
            this.energyJoules -= recipe.energyJoules();
            if (this.energyJoules < 0.0D) {
                this.energyJoules = 0.0D;
            }
            this.setChanged();
            return;
        }
    }

    public ItemInteractionResult tryInsertItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || this.findRecipe(held) == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (this.level == null || this.level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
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
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag lavaTag = new CompoundTag();
        this.lavaTank.writeToNBT(registries, lavaTag);
        tag.put("LavaTank", lavaTag);
        tag.putDouble("Energy", this.energyJoules);
        tag.putInt("Temperature", this.temperatureCelsius);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("LavaTank")) {
            this.lavaTank.readFromNBT(registries, tag.getCompound("LavaTank"));
        }
        this.energyJoules = tag.getDouble("Energy");
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addMeltingTooltip(tooltip::add);
        return added;
    }

    public void addMeltingTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                .withStyle(this.temperatureCelsius >= 600 ? ChatFormatting.RED : ChatFormatting.GRAY));
        RotaryProcessingRecipe recipe = this.firstRecipe();
        if (recipe != null) {
            tooltip.accept(Component.translatable("createrotary.goggles.lava_maker_progress",
                            recipe.requiredTemperatureCelsius(), Math.round(this.energyJoules),
                            recipe.energyJoules())
                    .withStyle(this.temperatureCelsius >= recipe.requiredTemperatureCelsius()
                            ? ChatFormatting.GRAY : ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.no_recipe")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!this.lavaTank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.output_tank",
                            this.lavaTank.getFluid().getHoverName(), this.lavaTank.getFluidAmount(),
                            this.lavaTank.getCapacity())
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
