package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.common.recipe.RotaryRecipeInput;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

public class RotaryProcessingBlockEntity extends RotaryProcessBlockEntity implements RotaryMenuHolder {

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
    private boolean hasRecipe;
    private boolean recipeDirty = true;
    private boolean outputBlocked;
    private List<ItemStack> guaranteedOutputs = List.of();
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
    protected float defaultDuration() {
        return this.spec.defaultDurationTicks();
    }

    public boolean hasRecipeNow() {
        return this.hasRecipe;
    }

    public boolean hasEnoughSpeedNow() {
        return this.spec.noShaft() || this.hasEnoughSpeed();
    }

    public boolean hasTorqueHeadroomNow() {
        return this.spec.noShaft() || this.hasTorqueHeadroom();
    }

    public boolean isOutputBlockedNow() {
        return this.outputBlocked;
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
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, this.spec.sideConfig());
    }

    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, this.spec.sideConfig());
    }

    public ItemInteractionResult tryInsertItem(Player player, InteractionHand hand, Direction side) {
        IItemHandler handler = this.getItemHandler(side);
        if (handler == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || held.getCapability(Capabilities.FluidHandler.ITEM) != null
                || !this.acceptsItem(held)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (this.level == null || this.level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (!handler.isItemValid(slot, held)) {
                continue;
            }
            ItemStack remainder = handler.insertItem(slot, held.copy(), true);
            int moved = held.getCount() - remainder.getCount();
            if (moved <= 0) {
                continue;
            }
            handler.insertItem(slot, held.copyWithCount(moved), false);
            if (!player.getAbilities().instabuild) {
                held.shrink(moved);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public boolean tryExtractOutput(Player player, Direction side) {
        IItemHandler handler = this.getItemHandler(side);
        if (handler == null) {
            return false;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack simulated = handler.extractItem(slot, Integer.MAX_VALUE, true);
            if (simulated.isEmpty()) {
                continue;
            }
            ItemStack extracted = handler.extractItem(slot, simulated.getCount(), false);
            if (extracted.isEmpty()) {
                continue;
            }
            if (!player.getInventory().add(extracted)) {
                player.drop(extracted, false);
            }
            return true;
        }
        return false;
    }

    public boolean hasExtractableOutput(Direction side) {
        IItemHandler handler = this.getItemHandler(side);
        if (handler == null) {
            return false;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (!handler.extractItem(slot, Integer.MAX_VALUE, true).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean tryExtractAllOutputs(Player player) {
        boolean extractedAny = false;
        for (int slot = 0; slot < this.inventory.getSlots(); slot++) {
            if (!this.inventory.mode(slot).canExtract()) {
                continue;
            }
            ItemStack extracted = this.inventory.extractItem(slot, Integer.MAX_VALUE, false);
            if (extracted.isEmpty()) {
                continue;
            }
            if (!player.getInventory().add(extracted)) {
                player.drop(extracted, false);
            }
            extractedAny = true;
        }
        return extractedAny;
    }

    @SuppressWarnings("unchecked")
    private boolean acceptsItem(ItemStack stack) {
        if (this.level == null || this.spec.inputSlots() <= 0) {
            return false;
        }
        RecipeType<RotaryProcessingRecipe> type =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) this.spec.recipeType().rawType();
        for (RecipeHolder<RotaryProcessingRecipe> holder
                : this.level.getRecipeManager().getAllRecipesFor(type)) {
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (ingredient.test(stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public IItemHandler menuInventory() {
        return this.inventory;
    }

    @Override
    public int menuInputSlots() {
        return this.spec.inputSlots();
    }

    @Override
    public int menuOutputSlots() {
        return this.spec.outputSlots();
    }

    @Override
    public String menuKind() {
        return this.spec.id().getPath();
    }

    @Override
    public int menuValue(int index) {
        return switch (index) {
            case 0 -> Math.round(this.progressPercent() * 100.0F);
            case 1 -> this.temperatureCelsius;
            case 2 -> this.working ? 1 : 0;
            default -> this.requiredTemperatureCelsius;
        };
    }

    @Override
    public BlockPos menuPos() {
        return this.worldPosition;
    }

    @Override
    public Component menuTitle() {
        return this.getBlockState().getBlock().getName();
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
    protected void processServerTick() {
        RotaryHeat.Info heat = RotaryHeat.scan(this.level, this.worldPosition);
        this.targetTemperatureCelsius = heat.temperatureCelsius();
        int temperature = RotaryHeat.approach(this.temperatureCelsius, this.targetTemperatureCelsius);
        if (temperature != this.temperatureCelsius) {
            this.temperatureCelsius = temperature;
            this.setChanged();
        }

        if (this.recipeDirty || this.level.getGameTime() % 20L == 0L) {
            this.refreshRecipe();
        }
        super.processServerTick();
    }

    @Override
    protected boolean canProcess() {
        this.outputBlocked = false;
        if (this.recipe == null || !this.canOperate() || !this.hasHeatNow() || !this.hasEnoughTemperatureNow()) {
            return false;
        }
        this.outputBlocked = !this.inventory.canFitOutputs(this.guaranteedOutputs)
                || !this.canFitFluidOutputs(this.recipe.value());
        return !this.outputBlocked;
    }

    @Override
    protected float progressPerTick() {
        if (this.recipe == null) {
            return 0.0F;
        }
        RotaryProcessingRecipe active = this.recipe.value();
        float ratio = this.spec.noShaft()
                ? 1.0F
                : Math.abs(this.getSpeed()) / Math.max(1.0E-4F, this.requiredRpm());
        return Math.min(active.timeCurve().progressPerTick(ratio, active.curveFactor()), MAX_PROGRESS_FACTOR);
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
            this.activeTorqueNm = this.spec.profile().torqueNm();
            this.activeSpeedRadPerSec = this.spec.profile().ratedSpeedRadPerSec();
            this.requiredHeat = HeatCondition.NONE;
            this.requiredTemperatureCelsius = 0;
            return;
        }

        if (this.lastRecipeId == null || !this.lastRecipeId.equals(found.id())) {
            this.progress = 0.0F;
            this.setChanged();
        }
        if (this.recipe != found) {
            this.guaranteedOutputs = found.value().getRollableResults().stream()
                    .filter(output -> output.getChance() >= 1.0F)
                    .map(ProcessingOutput::getStack)
                    .toList();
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

    @Override
    protected boolean processOnce() {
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
        if (!this.inventory.canFitOutputs(rolledResults) || !this.canFitFluidOutputs(processing)) {
            this.outputBlocked = true;
            return false;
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
        this.markRecipeDirty();
        return true;
    }

    private boolean canFitFluidOutputs(RotaryProcessingRecipe recipe) {
        if (recipe.getFluidResults().isEmpty()) {
            return true;
        }
        FluidTank simulated = new FluidTank(this.outputTank.getCapacity());
        simulated.setFluid(this.outputTank.getFluid().copy());
        for (FluidStack fluid : recipe.getFluidResults()) {
            if (simulated.fill(fluid, IFluidHandler.FluidAction.EXECUTE) != fluid.getAmount()) {
                return false;
            }
        }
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
        tag.putBoolean("HasRecipe", this.hasRecipe);
        tag.putBoolean("OutputBlocked", this.outputBlocked);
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
        this.hasRecipe = tag.getBoolean("HasRecipe");
        this.outputBlocked = tag.getBoolean("OutputBlocked");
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
        this.lastRecipeId = tag.contains("RecipeId") ? ResourceLocation.tryParse(tag.getString("RecipeId")) : null;
        if (!clientPacket) {
            this.recipeDirty = true;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = this.spec.noShaft() || super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addProcessingTooltip(tooltip::add);
        return added;
    }

    public void addProcessingTooltip(Consumer<Component> tooltip) {
        if (!this.spec.noShaft()) {
            tooltip.accept(Component.translatable("createrotary.goggles.requirement",
                            number(this.requiredTorqueNm()), number(this.requiredRpm()))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("createrotary.goggles.actual",
                            number(this.networkTorqueNm()), number(Math.abs(this.getTheoreticalSpeed())))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        if (this.requiredTemperatureCelsius > 0) {
            tooltip.accept(Component.translatable("createrotary.goggles.temperature",
                            this.temperatureCelsius, this.requiredTemperatureCelsius)
                    .withStyle(this.hasEnoughTemperatureNow() ? ChatFormatting.GRAY : ChatFormatting.RED));
        } else if (this.temperatureCelsius > RotaryHeat.AMBIENT_CELSIUS) {
            tooltip.accept(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                    .withStyle(ChatFormatting.GRAY));
        }

        if (!this.hasRecipe) {
            tooltip.accept(Component.translatable("createrotary.goggles.no_recipe")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (!this.spec.noShaft() && !this.hasEnoughSpeed()) {
            tooltip.accept(Component.translatable("createrotary.goggles.too_slow")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasHeatNow()) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_heat")
                    .withStyle(ChatFormatting.RED));
        } else if (!this.hasEnoughTemperatureNow()) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_temperature",
                            this.requiredTemperatureCelsius)
                    .withStyle(ChatFormatting.RED));
        } else if (!this.spec.noShaft() && !this.hasTorqueHeadroom()) {
            tooltip.accept(Component.translatable("createrotary.goggles.low_torque")
                    .withStyle(ChatFormatting.RED));
        } else if (this.isOutputBlockedNow()) {
            tooltip.accept(Component.translatable("createrotary.goggles.output_full")
                    .withStyle(ChatFormatting.GOLD));
        } else if (this.working) {
            int percent = Math.round(this.progressPercent() * 100.0F);
            tooltip.accept(Component.translatable("createrotary.goggles.working", percent)
                    .withStyle(ChatFormatting.GREEN));
        }
        this.addPausedProgress(tooltip);
        addTankTooltip(tooltip, "createrotary.goggles.input_tank", this.inputTank);
        for (FluidTank tank : this.extraInputTanks) {
            addTankTooltip(tooltip, "createrotary.goggles.input_tank", tank);
        }
        addTankTooltip(tooltip, "createrotary.goggles.output_tank", this.outputTank);
    }

    private static void addTankTooltip(Consumer<Component> tooltip, String key, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.accept(Component.translatable(key, fluid.getHoverName(), fluid.getAmount(), tank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
