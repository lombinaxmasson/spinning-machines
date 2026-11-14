package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.common.recipe.RotaryRecipeInput;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

public class RotaryProcessingBlockEntity extends RotaryKineticBlockEntity {

    private static final int MAX_PROGRESS_FACTOR = 64;

    private final MachineSpec spec;
    protected final MachineInventory inventory;
    protected final FluidTank inputTank;
    private final List<FluidTank> extraInputTanks;
    protected final FluidTank outputTank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    private RecipeHolder<RotaryProcessingRecipe> recipe;
    private ResourceLocation lastRecipeId;
    private float progress;
    private float duration;
    private boolean working;
    private boolean hasRecipe;
    private boolean recipeDirty = true;
    private int syncCooldown = 10;
    private double activeTorqueNm;
    private double activeSpeedRadPerSec;
    private HeatCondition requiredHeat = HeatCondition.NONE;
    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private int targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private int requiredTemperatureCelsius;

    public RotaryProcessingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineSpec spec) {
        super(type, pos, state);
        this.spec = spec;
        this.inventory = new MachineInventory(spec.inputSlots(), spec.outputSlots(), this::onInventoryChanged);
        List<MachineSpec.TankSpec> tankSpecs = spec.inputTanks();
        this.inputTank = this.createInputTank(tankSpecs.get(0));
        List<FluidTank> extras = new ArrayList<>();
        for (int i = 1; i < tankSpecs.size(); i++) {
            extras.add(this.createInputTank(tankSpecs.get(i)));
        }
        this.extraInputTanks = List.copyOf(extras);
        this.outputTank = new FluidTank(spec.outputTankCapacity()) {
            @Override
            protected void onContentsChanged() {
                RotaryProcessingBlockEntity.this.setChanged();
            }
        };
        this.itemHandler = this.inventory;
        this.fluidHandler = new MachineFluidHandler(this.allInputTanks(), this.outputTank);
        this.duration = spec.defaultDurationTicks();
        this.activeTorqueNm = spec.profile().torqueNm();
        this.activeSpeedRadPerSec = spec.profile().ratedSpeedRadPerSec();
    }

    private FluidTank createInputTank(MachineSpec.TankSpec tankSpec) {
        return new FluidTank(tankSpec.capacity(), tankSpec.filter()) {
            @Override
            protected void onContentsChanged() {
                RotaryProcessingBlockEntity.this.markRecipeDirty();
            }
        };
    }

    @Override
    protected RotaryProfile profile() {
        return this.spec.profile();
    }

    @Override
    public double requiredTorqueNm() {
        return this.activeTorqueNm;
    }

    @Override
    public double requiredSpeedRadPerSec() {
        return this.activeSpeedRadPerSec;
    }

    @Override
    protected boolean isWorking() {
        return this.working;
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

    public boolean hasEnoughSpeedNow() {
        return this.spec.noShaft() || this.hasEnoughSpeed();
    }

    public boolean hasTorqueHeadroomNow() {
        return this.spec.noShaft() || this.hasTorqueHeadroom();
    }

    public boolean isOutputBlockedNow() {
        return this.hasRecipe && !this.working && this.progress >= this.duration
                && this.canOperate() && this.hasHeatNow() && this.hasEnoughTemperatureNow();
    }

    public boolean hasHeatNow() {
        return this.requiredHeat == HeatCondition.NONE
                || this.requiredHeat.testBlazeBurner(this.scanHeatLevel());
    }

    public boolean hasEnoughTemperatureNow() {
        return this.temperatureCelsius >= this.requiredTemperatureCelsius;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public int requiredTemperatureCelsius() {
        return this.requiredTemperatureCelsius;
    }

    public boolean isHeatOnly() {
        return this.spec.noShaft();
    }

    private HeatLevel scanHeatLevel() {
        if (this.level == null || this.worldPosition == null) {
            return HeatLevel.NONE;
        }
        return RotaryHeat.scan(this.level, this.worldPosition).level();
    }

    public FluidTank inputTank() {
        return this.inputTank;
    }

    public FluidTank outputTank() {
        return this.outputTank;
    }

    public List<FluidTank> allInputTanks() {
        List<FluidTank> tanks = new ArrayList<>();
        tanks.add(this.inputTank);
        tanks.addAll(this.extraInputTanks);
        return tanks;
    }

    public IItemHandler getItemHandler(Direction side) {
        if (!this.spec.noShaft() && side != null
                && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.itemHandler;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        if (!this.spec.noShaft() && side != null
                && side == this.getBlockState().getValue(DirectionalKineticBlock.FACING)) {
            return null;
        }
        return this.fluidHandler;
    }

    @Override
    public float calculateStressApplied() {
        if (this.spec.noShaft()) {
            this.lastStressApplied = 0.0F;
            return 0.0F;
        }
        return super.calculateStressApplied();
    }

    private boolean canOperate() {
        return this.spec.noShaft()
                ? true
                : this.hasEnoughSpeed() && this.hasTorqueHeadroom();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide) {
            return;
        }

        RotaryHeat.Info heat = RotaryHeat.scan(this.level, this.worldPosition);
        this.targetTemperatureCelsius = heat.temperatureCelsius();
        this.temperatureCelsius = RotaryHeat.approach(this.temperatureCelsius, this.targetTemperatureCelsius);

        if (this.recipeDirty || this.level.getGameTime() % 20L == 0L) {
            this.refreshRecipe();
        }

        boolean wasWorking = this.working;
        this.working = false;

        if (this.recipe != null && this.canOperate() && this.hasHeatNow() && this.hasEnoughTemperatureNow()) {
            RotaryProcessingRecipe active = this.recipe.value();
            float ratio = this.spec.noShaft()
                    ? 1.0F
                    : Math.abs(this.getSpeed()) / Math.max(1.0E-4F, this.requiredRpm());
            float factor = Math.min(active.timeCurve().progressPerTick(ratio, active.curveFactor()),
                    MAX_PROGRESS_FACTOR);
            if (factor > 0.0F) {
                this.working = true;
                this.progress += factor;

                int guard = 0;
                while (this.progress >= this.duration && guard++ < 16) {
                    if (!this.processOnce()) {
                        this.progress = this.duration;
                        this.working = false;
                        break;
                    }
                    this.progress -= this.duration;
                }
                if (guard >= 16) {
                    this.progress = Math.min(this.progress, this.duration);
                }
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

    private RotaryProcessingRecipe activeRecipe() {
        return this.recipe == null ? null : this.recipe.value();
    }

    private void onInventoryChanged() {
        this.setChanged();
        this.markRecipeDirty();
    }

    private void markRecipeDirty() {
        this.recipeDirty = true;
        this.setChanged();
    }

    @SuppressWarnings("unchecked")
    private void refreshRecipe() {
        this.recipeDirty = false;
        if (this.level == null) {
            return;
        }

        RotaryRecipeInput input = new RotaryRecipeInput(this.inputStacks(), this.inputFluidStacks());
        RecipeType<RotaryProcessingRecipe> type =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) this.spec.recipeType().rawType();
        RecipeHolder<RotaryProcessingRecipe> found = this.level.getRecipeManager()
                .getRecipeFor(type, input, this.level)
                .orElse(null);

        this.hasRecipe = found != null;
        if (found == null) {
            this.recipe = null;
            this.lastRecipeId = null;
            this.progress = 0.0F;
            this.duration = this.spec.defaultDurationTicks();
            this.activeTorqueNm = this.spec.profile().torqueNm();
            this.activeSpeedRadPerSec = this.spec.profile().ratedSpeedRadPerSec();
            this.requiredHeat = HeatCondition.NONE;
            this.requiredTemperatureCelsius = 0;
            return;
        }

        if (this.lastRecipeId == null || !this.lastRecipeId.equals(found.id())) {
            this.progress = 0.0F;
        }
        this.recipe = found;
        this.lastRecipeId = found.id();
        int time = found.value().getProcessingDuration();
        this.duration = Math.max(1, time > 0 ? time : this.spec.defaultDurationTicks());

        RotaryProfile profile = this.spec.profile();
        this.activeTorqueNm = Math.max(profile.torqueNm(), found.value().requiredTorqueNm(profile.torqueNm()));
        this.activeSpeedRadPerSec = Math.max(profile.ratedSpeedRadPerSec(),
                found.value().requiredSpeedRadPerSec(profile.ratedSpeedRadPerSec()));
        this.requiredHeat = found.value().getRequiredHeat();
        this.requiredTemperatureCelsius = Math.max(0, found.value().requiredTemperatureCelsius());
    }

    private List<ItemStack> inputStacks() {
        List<ItemStack> stacks = new ArrayList<>(this.inventory.inputSlots());
        for (int i = 0; i < this.inventory.inputSlots(); i++) {
            stacks.add(this.inventory.getStackInSlot(i));
        }
        return stacks;
    }

    private List<FluidStack> inputFluidStacks() {
        List<FluidStack> stacks = new ArrayList<>();
        for (FluidTank tank : this.allInputTanks()) {
            stacks.add(tank.getFluid());
        }
        return stacks;
    }

    private boolean processOnce() {
        RotaryProcessingRecipe processing = this.activeRecipe();
        if (processing == null) {
            return false;
        }

        RotaryRecipeInput recipeInput = new RotaryRecipeInput(this.inputStacks(), this.inputFluidStacks());
        int[] matchedSlots = processing.matchItemSlots(recipeInput);
        if (matchedSlots == null || !processing.matchesFluids(recipeInput)) {
            return false;
        }

        List<ItemStack> rolledResults = processing.rollResults(this.level.getRandom());
        if (!this.inventory.canFitOutputs(rolledResults)) {
            return false;
        }

        FluidTank simulated = new FluidTank(this.outputTank.getCapacity());
        simulated.setFluid(this.outputTank.getFluid().copy());
        for (FluidStack fluid : processing.getFluidResults()) {
            if (simulated.fill(fluid, IFluidHandler.FluidAction.SIMULATE) != fluid.getAmount()) {
                return false;
            }
        }

        for (int slot : matchedSlots) {
            this.inventory.consumeInput(slot, 1);
        }
        for (SizedFluidIngredient ingredient : processing.getFluidIngredients()) {
            if (!this.drainFluidIngredient(ingredient)) {
                return false;
            }
        }

        for (ItemStack stack : rolledResults) {
            this.inventory.addOutput(stack);
        }
        for (FluidStack fluid : processing.getFluidResults()) {
            this.outputTank.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
        }

        this.setChanged();
        this.sendData();
        this.markRecipeDirty();
        return true;
    }

    private boolean drainFluidIngredient(SizedFluidIngredient ingredient) {
        for (FluidTank tank : this.allInputTanks()) {
            if (ingredient.test(tank.getFluid()) && tank.getFluidAmount() >= ingredient.amount()) {
                tank.drain(ingredient.amount(), IFluidHandler.FluidAction.EXECUTE);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag inputTag = new CompoundTag();
        this.inputTank.writeToNBT(registries, inputTag);
        tag.put("InputTank", inputTag);
        CompoundTag outputTag = new CompoundTag();
        this.outputTank.writeToNBT(registries, outputTag);
        tag.put("OutputTank", outputTag);
        CompoundTag extraTag = new CompoundTag();
        for (int i = 0; i < this.extraInputTanks.size(); i++) {
            CompoundTag tankTag = new CompoundTag();
            this.extraInputTanks.get(i).writeToNBT(registries, tankTag);
            extraTag.put("Tank" + i, tankTag);
        }
        tag.put("ExtraInputTanks", extraTag);
        tag.putFloat("Progress", this.progress);
        tag.putFloat("Duration", this.duration);
        tag.putBoolean("Working", this.working);
        tag.putBoolean("HasRecipe", this.hasRecipe);
        tag.putDouble("ActiveTorque", this.activeTorqueNm);
        tag.putDouble("ActiveSpeed", this.activeSpeedRadPerSec);
        tag.putInt("RequiredHeat", this.requiredHeat.ordinal());
        tag.putInt("Temperature", this.temperatureCelsius);
        tag.putInt("RequiredTemperature", this.requiredTemperatureCelsius);
        if (this.lastRecipeId != null) {
            tag.putString("RecipeId", this.lastRecipeId.toString());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("InputTank")) {
            this.inputTank.readFromNBT(registries, tag.getCompound("InputTank"));
        }
        if (tag.contains("OutputTank")) {
            this.outputTank.readFromNBT(registries, tag.getCompound("OutputTank"));
        }
        if (tag.contains("ExtraInputTanks")) {
            CompoundTag extraTag = tag.getCompound("ExtraInputTanks");
            for (int i = 0; i < this.extraInputTanks.size(); i++) {
                String key = "Tank" + i;
                if (extraTag.contains(key)) {
                    this.extraInputTanks.get(i).readFromNBT(registries, extraTag.getCompound(key));
                }
            }
        }
        this.progress = tag.getFloat("Progress");
        this.duration = tag.contains("Duration") ? tag.getFloat("Duration") : this.spec.defaultDurationTicks();
        this.working = tag.getBoolean("Working");
        this.hasRecipe = tag.getBoolean("HasRecipe");
        this.activeTorqueNm = tag.contains("ActiveTorque")
                ? tag.getDouble("ActiveTorque") : this.spec.profile().torqueNm();
        this.activeSpeedRadPerSec = tag.contains("ActiveSpeed")
                ? tag.getDouble("ActiveSpeed") : this.spec.profile().ratedSpeedRadPerSec();
        int heatOrdinal = tag.getInt("RequiredHeat");
        this.requiredHeat = heatOrdinal >= 0 && heatOrdinal < HeatCondition.values().length
                ? HeatCondition.values()[heatOrdinal] : HeatCondition.NONE;
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
        this.requiredTemperatureCelsius = tag.getInt("RequiredTemperature");
        if (tag.contains("RecipeId")) {
            this.lastRecipeId = ResourceLocation.tryParse(tag.getString("RecipeId"));
        }
        if (!clientPacket) {
            this.recipeDirty = true;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = this.spec.noShaft() || super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!this.spec.noShaft()) {
            tooltip.add(Component.translatable("createrotary.goggles.requirement",
                            number(this.requiredTorqueNm()), number(this.requiredRpm()))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("createrotary.goggles.actual",
                            number(this.networkTorqueNm()), number(Math.abs(this.getTheoreticalSpeed())))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        if (this.requiredTemperatureCelsius > 0) {
            tooltip.add(Component.translatable("createrotary.goggles.temperature",
                            this.temperatureCelsius, this.requiredTemperatureCelsius)
                    .withStyle(this.hasEnoughTemperatureNow() ? ChatFormatting.GRAY : ChatFormatting.RED));
        } else if (this.temperatureCelsius > RotaryHeat.AMBIENT_CELSIUS) {
            tooltip.add(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                    .withStyle(ChatFormatting.GRAY));
        }

        if (!this.hasRecipe) {
            tooltip.add(Component.translatable("createrotary.goggles.no_recipe")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (!this.spec.noShaft() && !this.hasEnoughSpeed()) {
            tooltip.add(Component.translatable("createrotary.goggles.too_slow")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasHeatNow()) {
            tooltip.add(Component.translatable("createrotary.goggles.needs_heat")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasEnoughTemperatureNow()) {
            tooltip.add(Component.translatable("createrotary.goggles.needs_temperature",
                            this.requiredTemperatureCelsius)
                    .withStyle(ChatFormatting.RED));
        } else if (!this.spec.noShaft() && !this.hasTorqueHeadroom()) {
            tooltip.add(Component.translatable("createrotary.goggles.low_torque")
                    .withStyle(ChatFormatting.RED));
        } else if (this.progress >= this.duration && !this.working) {
            tooltip.add(Component.translatable("createrotary.goggles.output_full")
                    .withStyle(ChatFormatting.GOLD));
        } else if (this.working) {
            int percent = Math.round(this.progressPercent() * 100.0F);
            tooltip.add(Component.translatable("createrotary.goggles.working", percent)
                    .withStyle(ChatFormatting.GREEN));
        }
        addTankTooltip(tooltip, "createrotary.goggles.input_tank", this.inputTank);
        for (FluidTank tank : this.extraInputTanks) {
            addTankTooltip(tooltip, "createrotary.goggles.input_tank", tank);
        }
        addTankTooltip(tooltip, "createrotary.goggles.output_tank", this.outputTank);
        return added;
    }

    private static void addTankTooltip(List<Component> tooltip, String key, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable(key, fluid.getHoverName(), fluid.getAmount(), tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
