package com.woupeolih.toges.world.biome;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.*;
import net.neoforged.neoforge.common.util.Lazy;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public class TogesBiomeSource extends BiomeSource {
    private static final MapCodec<Holder<Biome>> ENTRY_CODEC = Biome.CODEC.fieldOf("biome");
    public static final MapCodec<Climate.ParameterList<Holder<Biome>>> DIRECT_CODEC =
            Climate.ParameterList.codec(ENTRY_CODEC).fieldOf("biomes");

    private static final MapCodec<Holder<MultiNoiseBiomeSourceParameterList>> PRESET_CODEC =
            MultiNoiseBiomeSourceParameterList.CODEC.fieldOf("preset").withLifecycle(Lifecycle.stable());

    public static final MapCodec<TogesBiomeSource> CODEC =
            Codec.mapEither(DIRECT_CODEC, PRESET_CODEC)
                    .xmap(TogesBiomeSource::new, source -> source.parameters);

    private final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;

    private final Lazy<Climate.ParameterList<Holder<Biome>>> scaledParameterList;

    private int lastX = Integer.MIN_VALUE;
    private int lastZ = Integer.MIN_VALUE;
    @Nullable
    private Climate.TargetPoint cachedTargetPoint;

    public TogesBiomeSource(Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters) {
        super();
        this.parameters = parameters;
        this.scaledParameterList = Lazy.of(() -> {
            Climate.ParameterList<Holder<Biome>> original = parameters();
            return createScaledParameterList(original, 0.85f);
        });
    }

    private static Stream<Holder<Biome>> getBiomesFromParameters(Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters) {
        return parameters.map(
                paramList -> paramList.values().stream().map(Pair::getSecond),
                preset -> preset.value().parameters().values().stream().map(Pair::getSecond)
        );
    }

    public static TogesBiomeSource createFromList(Climate.ParameterList<Holder<Biome>> parameterList) {
        return new TogesBiomeSource(Either.left(parameterList));
    }

    public static TogesBiomeSource createFromPreset(Holder<MultiNoiseBiomeSourceParameterList> preset) {
        return new TogesBiomeSource(Either.right(preset));
    }

    private Climate.ParameterList<Holder<Biome>> parameters() {
        return this.parameters.map(
                Function.identity(),
                preset -> preset.value().parameters()
        );
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.parameters().values().stream().map(Pair::getSecond);
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    public boolean stable(ResourceKey<MultiNoiseBiomeSourceParameterList> key) {
        Optional<Holder<MultiNoiseBiomeSourceParameterList>> optional = this.parameters.right();
        return optional.isPresent() && optional.get().is(key);
    }

    @Override
    public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
        return (quartX, quartY, quartZ) -> this.getNoiseBiome(quartX, quartY, quartZ, sampler);
    }

    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        if (x == lastX && z == lastZ) {
            return scaledParameterList.get().findValue(cachedTargetPoint);
        }

        Climate.TargetPoint originalTarget = sampler.sample(x, y, z);

        Climate.TargetPoint scaledTarget = scaleTargetPointMildly(originalTarget, 0.85f);

        lastX = x;
        lastZ = z;
        cachedTargetPoint = scaledTarget;

        return scaledParameterList.get().findValue(scaledTarget);
    }

    private Climate.TargetPoint scaleTargetPointMildly(Climate.TargetPoint original, float scaleFactor) {
        if (scaleFactor >= 1.0f) {
            return original;
        }

        float temperature = Climate.unquantizeCoord(original.temperature());
        float humidity = Climate.unquantizeCoord(original.humidity());
        float continentalness = Climate.unquantizeCoord(original.continentalness());
        float erosion = Climate.unquantizeCoord(original.erosion());
        float depth = Climate.unquantizeCoord(original.depth());
        float weirdness = Climate.unquantizeCoord(original.weirdness());

        temperature = mildScale(temperature, scaleFactor);
        humidity = mildScale(humidity, scaleFactor);
        continentalness = mildScale(continentalness, scaleFactor);
        erosion = mildScale(erosion, scaleFactor);
        weirdness = mildScale(weirdness, scaleFactor);

        return Climate.target(temperature, humidity, continentalness, erosion, depth, weirdness);
    }
    private float mildScale(float value, float scale) {
        float scaled = value * scale;
        return Math.clamp(scaled, -1.0f, 1.0f);
    }

    private Climate.ParameterList<Holder<Biome>> createScaledParameterList(
            Climate.ParameterList<Holder<Biome>> original, float scaleFactor) {

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> scaledValues =
                original.values().stream()
                        .map(pair -> Pair.of(scaleParameterPoint(pair.getFirst(), scaleFactor), pair.getSecond()))
                        .toList();

        return new Climate.ParameterList<>(scaledValues);
    }

    private Climate.ParameterPoint scaleParameterPoint(Climate.ParameterPoint original, float scaleFactor) {
        Climate.Parameter temperature = expandParameter(original.temperature(), scaleFactor);
        Climate.Parameter humidity = expandParameter(original.humidity(), scaleFactor);
        Climate.Parameter continentalness = expandParameter(original.continentalness(), scaleFactor);
        Climate.Parameter erosion = expandParameter(original.erosion(), scaleFactor);
        Climate.Parameter depth = original.depth();
        Climate.Parameter weirdness = expandParameter(original.weirdness(), scaleFactor);

        return new Climate.ParameterPoint(
                temperature, humidity, continentalness, erosion, depth, weirdness, original.offset()
        );
    }

    private Climate.Parameter expandParameter(Climate.Parameter param, float expandFactor) {
        if (expandFactor <= 1.0f) {
            return param;
        }

        long center = (param.min() + param.max()) / 2;
        long range = (long)((param.max() - param.min()) * expandFactor);
        long newMin = Math.max(Climate.quantizeCoord(-1.0f), center - range / 2);
        long newMax = Math.min(Climate.quantizeCoord(1.0f), center + range / 2);

        return new Climate.Parameter(newMin, newMax);
    }

    @Override
    public void addDebugInfo(BiConsumer<String, String> addFact, BlockPos feetPos, Climate.Sampler sampler) {
    }
}
