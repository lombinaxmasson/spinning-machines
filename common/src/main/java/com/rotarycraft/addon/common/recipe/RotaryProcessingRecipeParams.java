package com.rotarycraft.addon.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.codec.CreateCodecs;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class RotaryProcessingRecipeParams extends ProcessingRecipeParams {

    public static final MapCodec<RotaryProcessingRecipeParams> CODEC =
            paramsCodec(RotaryProcessingRecipeParams::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, RotaryProcessingRecipeParams> STREAM_CODEC =
            paramsStreamCodec(RotaryProcessingRecipeParams::new);

    protected double torqueNm = -1.0D;
    protected double speedRadPerSec = -1.0D;
    protected TimeCurve timeCurve = TimeCurve.LINEAR;
    protected double curveFactor = 0.25D;
    protected int temperatureCelsius = 0;
    protected int temperatureMaxCelsius = 0;
    protected long energyJoules = 0L;

    protected RotaryProcessingRecipeParams() {
        super();
    }

    @SuppressWarnings("deprecation")
    private static <P extends RotaryProcessingRecipeParams> MapCodec<P> paramsCodec(Supplier<P> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.either(CreateCodecs.SIZED_FLUID_INGREDIENT, Ingredient.CODEC).listOf()
                        .fieldOf("ingredients")
                        .forGetter(params -> params.ingredients()),
                Codec.either(FluidStack.CODEC, ProcessingOutput.CODEC).listOf()
                        .fieldOf("results")
                        .forGetter(params -> params.results()),
                Codec.INT.optionalFieldOf("processing_time", 0)
                        .forGetter(params -> params.processingDuration()),
                HeatCondition.CODEC.optionalFieldOf("heat_requirement", HeatCondition.NONE)
                        .forGetter(params -> params.requiredHeat()),
                Codec.DOUBLE.optionalFieldOf("rc_torque", -1.0D)
                        .forGetter(params -> params.torqueNm),
                Codec.DOUBLE.optionalFieldOf("rc_speed", -1.0D)
                        .forGetter(params -> params.speedRadPerSec),
                TimeCurve.CODEC.optionalFieldOf("rc_curve", TimeCurve.LINEAR)
                        .forGetter(params -> params.timeCurve),
                Codec.DOUBLE.optionalFieldOf("rc_curve_factor", 0.25D)
                        .forGetter(params -> params.curveFactor),
                Codec.INT.optionalFieldOf("rc_temperature", 0)
                        .forGetter(params -> params.temperatureCelsius),
                Codec.INT.optionalFieldOf("rc_temperature_max", 0)
                        .forGetter(params -> params.temperatureMaxCelsius),
                Codec.LONG.optionalFieldOf("rc_energy", 0L)
                        .forGetter(params -> params.energyJoules)
        ).apply(instance, (ingredients, results, duration, heat, torque, speed, curve, curveFactor,
                           temperature, temperatureMax, energy) -> {
            P params = factory.get();
            ingredients.forEach(either -> either.ifRight(params.ingredients::add).ifLeft(params.fluidIngredients::add));
            results.forEach(either -> either.ifRight(params.results::add).ifLeft(params.fluidResults::add));
            params.processingDuration = duration;
            params.requiredHeat = heat;
            params.torqueNm = torque;
            params.speedRadPerSec = speed;
            params.timeCurve = curve;
            params.curveFactor = curveFactor;
            params.temperatureCelsius = temperature;
            params.temperatureMaxCelsius = temperatureMax;
            params.energyJoules = energy;
            return params;
        }));
    }

    private static <P extends RotaryProcessingRecipeParams> StreamCodec<RegistryFriendlyByteBuf, P> paramsStreamCodec(
            Supplier<P> factory) {
        return StreamCodec.of(
                (buffer, params) -> params.encode(buffer),
                buffer -> {
                    P params = factory.get();
                    params.decode(buffer);
                    return params;
                });
    }

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        ByteBufCodecs.DOUBLE.encode(buffer, this.torqueNm);
        ByteBufCodecs.DOUBLE.encode(buffer, this.speedRadPerSec);
        ByteBufCodecs.VAR_INT.encode(buffer, this.timeCurve.ordinal());
        ByteBufCodecs.DOUBLE.encode(buffer, this.curveFactor);
        ByteBufCodecs.VAR_INT.encode(buffer, this.temperatureCelsius);
        ByteBufCodecs.VAR_INT.encode(buffer, this.temperatureMaxCelsius);
        ByteBufCodecs.VAR_LONG.encode(buffer, this.energyJoules);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        this.torqueNm = ByteBufCodecs.DOUBLE.decode(buffer);
        this.speedRadPerSec = ByteBufCodecs.DOUBLE.decode(buffer);
        int curve = ByteBufCodecs.VAR_INT.decode(buffer);
        TimeCurve[] curves = TimeCurve.values();
        this.timeCurve = curve >= 0 && curve < curves.length ? curves[curve] : TimeCurve.LINEAR;
        this.curveFactor = ByteBufCodecs.DOUBLE.decode(buffer);
        this.temperatureCelsius = ByteBufCodecs.VAR_INT.decode(buffer);
        this.temperatureMaxCelsius = ByteBufCodecs.VAR_INT.decode(buffer);
        this.energyJoules = ByteBufCodecs.VAR_LONG.decode(buffer);
    }

    public double requiredTorqueNm(double fallback) {
        return this.torqueNm > 0.0D ? this.torqueNm : fallback;
    }

    public double requiredSpeedRadPerSec(double fallback) {
        return this.speedRadPerSec > 0.0D ? this.speedRadPerSec : fallback;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public int temperatureMaxCelsius() {
        return this.temperatureMaxCelsius;
    }

    public long energyJoules() {
        return this.energyJoules;
    }

    public TimeCurve timeCurve() {
        return this.timeCurve;
    }

    public double curveFactor() {
        return this.timeCurve == TimeCurve.LOG
                ? this.curveFactor
                : this.timeCurve.defaultFactor();
    }
}
