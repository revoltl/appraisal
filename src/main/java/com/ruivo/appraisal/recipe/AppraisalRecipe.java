package com.ruivo.appraisal.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ruivo.appraisal.appraisal.AppraisalMode;
import com.ruivo.appraisal.registry.ModRecipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * 鉴定配方。
 *
 * <p>duration 的单位是游戏刻，二十刻为一秒。加工进度按游戏刻推进，所以 {@code /tick rate}
 * 会改变它对应的现实时间，服务器卡顿时实际耗时也会变长。energy 的单位是 FE，即 MinecraftForge
 * 的能量单位，原版没有能量概念。</p>
 *
 * <p>这两个字段供鉴定台与鉴定机读取。放大镜执行的是瞬时鉴定，不读取 duration 与 energy。</p>
 *
 * <p>integrations 列出这份配方允许参与的内置联动。整合包覆盖配方时不写这个字段，
 * 联动整条跳过，配方以数据包里的为准。</p>
 */
public record AppraisalRecipe(net.minecraft.resources.ResourceLocation getId,
        BlockSelector input,
        List<AppraisalOutput> outputs,
        int duration,
        int energy,
        List<AppraisalMode> modes,
        int minLevel,
        List<String> integrations
) implements Recipe<AppraisalRecipeInput> {

    public AppraisalRecipe(BlockSelector input,
        List<AppraisalOutput> outputs,
        int duration,
        int energy,
        List<AppraisalMode> modes,
        int minLevel,
        List<String> integrations) {
        this(new net.minecraft.resources.ResourceLocation("appraisal","generated"), input, outputs, duration, energy, modes, minLevel, integrations);
    }

    public static final MapCodec<AppraisalRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockSelector.CODEC.fieldOf("input").forGetter(AppraisalRecipe::input),
            AppraisalOutput.CODEC.listOf().fieldOf("outputs").forGetter(AppraisalRecipe::outputs),
            Codec.INT.optionalFieldOf("duration", 20).forGetter(AppraisalRecipe::duration),
            Codec.INT.optionalFieldOf("energy", 0).forGetter(AppraisalRecipe::energy),
            AppraisalMode.CODEC.listOf()
                    .optionalFieldOf("modes", List.of(AppraisalMode.DIRECT, AppraisalMode.ADVANCED))
                    .forGetter(AppraisalRecipe::modes),
            Codec.INT.optionalFieldOf("min_level", 0).forGetter(AppraisalRecipe::minLevel),
            Codec.STRING.listOf().optionalFieldOf("integrations", List.of()).forGetter(AppraisalRecipe::integrations)
    ).apply(instance, AppraisalRecipe::new));

    public AppraisalRecipe {
        if (outputs.isEmpty()) {
            throw new IllegalArgumentException("鉴定配方至少需要一个产物");
        }
        if (duration < 0) {
            throw new IllegalArgumentException("鉴定配方的加工时间不能为负");
        }
        if (energy < 0) {
            throw new IllegalArgumentException("鉴定配方的能源消耗不能为负");
        }
        if (minLevel < 0) {
            throw new IllegalArgumentException("鉴定配方的最低等级不能为负");
        }
        outputs = List.copyOf(outputs);
        modes = List.copyOf(modes);
        integrations = List.copyOf(integrations);
        if (modes.isEmpty()) {
            throw new IllegalArgumentException("鉴定配方至少需要允许一种鉴定模式");
        }

        List<AppraisalOutput> resolved = new ArrayList<>(outputs.size());
        for (AppraisalOutput output : outputs) {
            if (output.minLevel() < 0) {
                resolved.add(new AppraisalOutput(output.result(), output.probability(), minLevel));
            } else {
                resolved.add(output);
            }
        }
        outputs = List.copyOf(resolved);
    }

    public boolean allows(AppraisalMode mode) {
        return modes.contains(mode);
    }

    public boolean allowsIntegration(String integration) {
        return integrations.contains(integration);
    }

    public double totalWeight() {
        double total = 0.0D;
        for (AppraisalOutput output : outputs) {
            if (output.probability() > 0.0D) {
                total += output.probability();
            }
        }
        return total;
    }

    @Override
    public boolean matches(AppraisalRecipeInput input, Level level) {
        return this.input.test(input.state());
    }

    @Override
    public ItemStack assemble(AppraisalRecipeInput input, net.minecraft.core.RegistryAccess registries) {
        return new ItemStack(outputs.get(0).result().item().value());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess registries) {
        return new ItemStack(outputs.get(0).result().item().value());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.APPRAISAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.APPRAISAL_TYPE.get();
    }
}
