package com.ruivo.appraisal.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

import javax.annotation.Nullable;

/**
 * 冷却液配方的流体选择器。支持单个流体与流体标签。
 */
public record FluidSelector(@Nullable Fluid fluid, @Nullable TagKey<Fluid> tag) {

    public static final Codec<FluidSelector> CODEC = Codec.either(
            BuiltInRegistries.FLUID.byNameCodec(),
            TagKey.hashedCodec(Registries.FLUID)
    ).xmap(
            either -> either.map(
                    value -> new FluidSelector(value, null),
                    value -> new FluidSelector(null, value)
            ),
            selector -> selector.tag() != null
                    ? Either.right(selector.tag())
                    : Either.left(selector.fluid())
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidSelector> STREAM_CODEC = StreamCodec.of(
            (buf, selector) -> {
                if (selector.tag() != null) {
                    buf.writeBoolean(true);
                    buf.writeResourceLocation(selector.tag().location());
                } else {
                    buf.writeBoolean(false);
                    buf.writeResourceLocation(BuiltInRegistries.FLUID.getKey(selector.fluid()));
                }
            },
            buf -> buf.readBoolean()
                    ? new FluidSelector(null, TagKey.create(Registries.FLUID, buf.readResourceLocation()))
                    : new FluidSelector(BuiltInRegistries.FLUID.get(buf.readResourceLocation()), null)
    );

    public FluidSelector {
        if ((fluid == null) == (tag == null)) {
            throw new IllegalArgumentException("冷却液输入必须且只能指定流体或流体标签其中之一");
        }
    }

    public boolean test(Fluid value) {
        return tag != null ? value.defaultFluidState().is(tag) : value == fluid;
    }

    public Fluid representativeFluid() {
        if (fluid != null) {
            return fluid;
        }
        var holders = BuiltInRegistries.FLUID.getTag(tag)
                .orElseThrow(() -> new IllegalStateException("冷却液流体标签为空：" + tag.location()));
        var iterator = holders.iterator();
        if (!iterator.hasNext()) {
            throw new IllegalStateException("冷却液流体标签为空：" + tag.location());
        }
        return iterator.next().value();
    }
}
