package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.common.recipe.RotaryRecipeInput;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

public class ObsidianBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int OUTPUT_SLOTS = 9;
    public static final int TANK_CAPACITY = 8000;
    public static final int MIN_TEMPERATURE = 500;
    public static final int OBSIDIAN_MIN = 550;
    public static final int OBSIDIAN_MAX = 750;
    private static final MachineSideConfig SIDES =
            MachineSideConfig.defaults(0, OUTPUT_SLOTS, 2, 0, false);

    private final MachineInventory inventory = new MachineInventory(0, OUTPUT_SLOTS, this::setChanged);
    private final FluidTank waterTank = new FluidTank(TANK_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            ObsidianBlockEntity.this.setChanged();
        }
    };
    private final FluidTank lavaTank = new FluidTank(TANK_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.LAVA)) {
        @Override
        protected void onContentsChanged() {
            ObsidianBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank, this.lavaTank), new FluidTank(0));

    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private List<RecipeHolder<RotaryProcessingRecipe>> recipes;
    private int recipeRefresh;

    public ObsidianBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.OBSIDIAN;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public FluidTank waterTank() {
        return this.waterTank;
    }

    public FluidTank lavaTank() {
        return this.lavaTank;
    }

    public boolean isOutputBlocked() {
        RotaryProcessingRecipe recipe = this.selectedRecipe();
        return this.hasPower() && recipe != null && !this.canStoreResults(recipe);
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
        this.updateTemperature();
        if (--this.recipeRefresh <= 0) {
            this.refreshRecipes();
        }
        super.processServerTick();
    }

    @Override
    protected boolean canProcess() {
        if (this.temperatureCelsius < MIN_TEMPERATURE || this.lavaTank.isEmpty()) {
            return false;
        }
        RotaryProcessingRecipe recipe = this.selectedRecipe();
        return this.hasPower() && recipe != null && this.canStoreResults(recipe);
    }

    @Override
    protected float processDuration() {
        return this.operationTicks();
    }

    @Override
    protected boolean processOnce() {
        RotaryProcessingRecipe recipe = this.selectedRecipe();
        if (recipe == null) {
            return false;
        }
        ItemStack product = this.selectOutput(recipe);
        if (product.isEmpty() || !this.inventory.canFitOutput(product)) {
            return false;
        }
        for (SizedFluidIngredient ingredient : recipe.getFluidIngredients()) {
            if (this.fluidAmount(ingredient) < ingredient.amount()) {
                return false;
            }
        }
        for (SizedFluidIngredient ingredient : recipe.getFluidIngredients()) {
            this.drainIngredient(ingredient);
        }
        this.inventory.addOutput(product);
        this.setChanged();
        return true;
    }

    private void updateTemperature() {
        int ambient = RotaryHeat.AMBIENT_CELSIUS;
        int external = RotaryHeat.scan(this.level, this.worldPosition).temperatureCelsius();
        int target = Math.max(ambient, external);
        int cap = this.waterTank.isEmpty() ? 1000 : 600;
        if (!this.lavaTank.isEmpty()) {
            target = Math.max(target, cap);
        }
        target = Math.min(target, cap);
        this.temperatureCelsius = RotaryHeat.approach(this.temperatureCelsius, target);
    }

    private boolean hasPower() {
        if (!this.hasEnoughSpeed()) {
            return false;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        if (StressImpact.isEnabled()) {
            float needed = RotaryMath.stressBase(this.profile()) * speed;
            float own = this.lastStressApplied * speed;
            return this.capacity + 1.0E-3F >= this.stress - own + needed;
        }
        return true;
    }

    private int operationTicks() {
        double radPerSec = Math.max(1.0D, Math.abs(this.getTheoreticalSpeed()) * 16.0D);
        double ticks = 600.0D - 40.0D * (Math.log(radPerSec) / Math.log(2.0D));
        return (int) Math.max(60.0D, Math.min(600.0D, ticks));
    }

    @SuppressWarnings("unchecked")
    private void refreshRecipes() {
        this.recipeRefresh = 20;
        if (this.level == null) {
            this.recipes = List.of();
            return;
        }
        RecipeType<RotaryProcessingRecipe> type =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) RotaryMachines.OBSIDIANIZING.rawType();
        this.recipes = this.level.getRecipeManager().getAllRecipesFor(type);
    }

    private RotaryProcessingRecipe selectedRecipe() {
        if (this.level == null) {
            return null;
        }
        if (this.recipes == null) {
            this.refreshRecipes();
        }
        RotaryRecipeInput input = new RotaryRecipeInput(List.of(),
                List.of(this.waterTank.getFluid(), this.lavaTank.getFluid()));
        for (RecipeHolder<RotaryProcessingRecipe> holder : this.recipes) {
            RotaryProcessingRecipe recipe = holder.value();
            if (recipe.matchesTemperature(this.temperatureCelsius) && recipe.matchesFluids(input)) {
                return recipe;
            }
        }
        return null;
    }

    private boolean canStoreResults(RotaryProcessingRecipe recipe) {
        List<ProcessingOutput> results = recipe.getRollableResults();
        if (results.isEmpty()) {
            return false;
        }
        for (ProcessingOutput output : results) {
            if (!this.inventory.canFitOutput(output.getStack())) {
                return false;
            }
        }
        return true;
    }

    private ItemStack selectOutput(RotaryProcessingRecipe recipe) {
        List<ProcessingOutput> results = recipe.getRollableResults();
        if (results.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (results.size() == 1) {
            return results.get(0).getStack().copy();
        }
        float total = 0.0F;
        for (ProcessingOutput output : results) {
            total += Math.max(0.0F, output.getChance());
        }
        if (total <= 0.0F) {
            return results.get(0).getStack().copy();
        }
        float roll = this.level.random.nextFloat() * total;
        for (ProcessingOutput output : results) {
            roll -= Math.max(0.0F, output.getChance());
            if (roll < 0.0F) {
                return output.getStack().copy();
            }
        }
        return results.get(results.size() - 1).getStack().copy();
    }

    private int fluidAmount(SizedFluidIngredient ingredient) {
        for (FluidTank tank : List.of(this.waterTank, this.lavaTank)) {
            if (ingredient.test(tank.getFluid())) {
                return tank.getFluidAmount();
            }
        }
        return 0;
    }

    private boolean drainIngredient(SizedFluidIngredient ingredient) {
        for (FluidTank tank : List.of(this.waterTank, this.lavaTank)) {
            if (ingredient.test(tank.getFluid()) && tank.getFluidAmount() >= ingredient.amount()) {
                tank.drain(ingredient.amount(), IFluidHandler.FluidAction.EXECUTE);
                return true;
            }
        }
        return false;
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
        CompoundTag waterTag = new CompoundTag();
        this.waterTank.writeToNBT(registries, waterTag);
        tag.put("WaterTank", waterTag);
        CompoundTag lavaTag = new CompoundTag();
        this.lavaTank.writeToNBT(registries, lavaTag);
        tag.put("LavaTank", lavaTag);
        tag.putInt("Temperature", this.temperatureCelsius);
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
        if (tag.contains("LavaTank")) {
            this.lavaTank.readFromNBT(registries, tag.getCompound("LavaTank"));
        }
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.obsidian_temperature",
                        this.temperatureCelsius, OBSIDIAN_MIN, OBSIDIAN_MAX)
                .withStyle(this.temperatureCelsius >= OBSIDIAN_MIN && this.temperatureCelsius <= OBSIDIAN_MAX
                        ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (this.isWorkingNow()) {
            tooltip.add(Component.translatable("createrotary.goggles.working",
                            Math.round(this.progressPercent() * 100.0F))
                    .withStyle(ChatFormatting.GREEN));
        } else if (this.isOutputBlocked()) {
            tooltip.add(Component.translatable("createrotary.goggles.output_full")
                    .withStyle(ChatFormatting.GOLD));
        }
        addTank(tooltip, this.waterTank, ChatFormatting.GRAY);
        addTank(tooltip, this.lavaTank, ChatFormatting.GOLD);
        return added;
    }

    private static void addTank(List<Component> tooltip, FluidTank tank, ChatFormatting color) {
        if (!tank.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.input_tank",
                            tank.getFluid().getHoverName(), tank.getFluidAmount(), tank.getCapacity())
                    .withStyle(color));
        }
    }
}
