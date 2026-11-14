package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryKineticBlockEntity;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class LavaMakerBlockEntity extends RotaryKineticBlockEntity {

    public static final int INPUT_SLOTS = 9;
    public static final int LAVA_CAPACITY = 16000;
    public static final int MAX_TEMPERATURE = 1800;

    private record MeltRecipe(ItemStack input, int lavaAmount, int temperature, long energy) {
    }

    private static final List<MeltRecipe> MELT_RECIPES = List.of(
            new MeltRecipe(new ItemStack(Items.STONE), 1000, 1000, 5_200_000L),
            new MeltRecipe(new ItemStack(Items.COBBLESTONE), 500, 1000, 3_120_000L),
            new MeltRecipe(new ItemStack(Items.NETHERRACK), 2000, 600, 480_000L),
            new MeltRecipe(new ItemStack(Items.STONE_BRICKS), 1000, 1200, 4_160_000L));

    private final MachineInventory inventory = new MachineInventory(INPUT_SLOTS, 0, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return super.isItemValid(slot, stack) && LavaMakerBlockEntity.recipeFor(stack) != null;
        }
    };
    private final FluidTank lavaTank = new FluidTank(LAVA_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.LAVA)) {
        @Override
        protected void onContentsChanged() {
            LavaMakerBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(), this.lavaTank);

    private double energyJoules;
    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private int temperatureTimer = 20;
    private int syncCooldown = 10;
    private boolean working;

    public LavaMakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.LAVA_MAKER;
    }

    @Override
    protected boolean isWorking() {
        return this.working;
    }

    public boolean isWorkingNow() {
        return this.working;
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

        boolean wasWorking = this.working;
        this.working = false;
        double power = this.availablePower();

        if (--this.temperatureTimer <= 0) {
            this.temperatureTimer = 20;
            this.updateTemperature(power);
            this.meltAdjacentIce();
        }

        MeltRecipe recipe = this.firstRecipe();
        if (recipe != null && this.temperatureCelsius >= recipe.temperature()) {
            if (this.lavaTank.getFluidAmount() + recipe.lavaAmount() <= this.lavaTank.getCapacity()) {
                this.working = true;
                this.energyJoules += power;
                if (this.energyJoules >= recipe.energy()) {
                    this.melt(recipe);
                }
            }
        } else if (this.energyJoules > 0.0D) {
            this.energyJoules *= 0.85D;
            if (this.energyJoules < 1.0D) {
                this.energyJoules = 0.0D;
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

    private MeltRecipe firstRecipe() {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            MeltRecipe recipe = recipeFor(this.inventory.getStackInSlot(i));
            if (recipe != null) {
                return recipe;
            }
        }
        return null;
    }

    private static MeltRecipe recipeFor(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (MeltRecipe recipe : MELT_RECIPES) {
            if (stack.is(recipe.input().getItem())) {
                return recipe;
            }
        }
        return null;
    }

    private void melt(MeltRecipe recipe) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!this.inventory.getStackInSlot(i).is(recipe.input().getItem())) {
                continue;
            }
            this.inventory.consumeInput(i, 1);
            this.lavaTank.fill(new net.neoforged.neoforge.fluids.FluidStack(Fluids.LAVA, recipe.lavaAmount()),
                    IFluidHandler.FluidAction.EXECUTE);
            this.energyJoules -= recipe.energy();
            if (this.energyJoules < 0.0D) {
                this.energyJoules = 0.0D;
            }
            this.setChanged();
            this.sendData();
            return;
        }
    }

    public ItemInteractionResult tryInsertItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || recipeFor(held) == null) {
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
        tag.putBoolean("Working", this.working);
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
        this.working = tag.getBoolean("Working");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.temperature_only", this.temperatureCelsius)
                .withStyle(this.temperatureCelsius >= 600 ? ChatFormatting.RED : ChatFormatting.GRAY));
        MeltRecipe recipe = this.firstRecipe();
        if (recipe != null) {
            tooltip.add(Component.translatable("createrotary.goggles.lava_maker_progress",
                            recipe.temperature(), Math.round(this.energyJoules), recipe.energy())
                    .withStyle(this.temperatureCelsius >= recipe.temperature()
                            ? ChatFormatting.GRAY : ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("createrotary.goggles.no_recipe")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!this.lavaTank.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.output_tank",
                            this.lavaTank.getFluid().getHoverName(), this.lavaTank.getFluidAmount(),
                            this.lavaTank.getCapacity())
                    .withStyle(ChatFormatting.GOLD));
        }
        return added;
    }
}
