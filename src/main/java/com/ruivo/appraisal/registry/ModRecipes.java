package com.ruivo.appraisal.registry;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.recipe.AmethystMagnifyingGlassRecipe;
import com.ruivo.appraisal.recipe.BlackHoleOrbRecipe;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import com.ruivo.appraisal.recipe.AppraisalRecipeSerializer;
import com.ruivo.appraisal.recipe.CoolantRecipe;
import com.ruivo.appraisal.recipe.CoolantRecipeSerializer;
import com.ruivo.appraisal.recipe.DecayGenerationRecipe;
import com.ruivo.appraisal.recipe.DecayGenerationRecipeSerializer;
import com.ruivo.appraisal.recipe.NeutronGuideRecipe;
import com.ruivo.appraisal.recipe.NeutronGuideRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModRecipes {

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, AppraisalMod.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AppraisalMod.MOD_ID);

    public static final RegistryObject<RecipeType<AppraisalRecipe>> APPRAISAL_TYPE =
            TYPES.register("appraisal", () -> RecipeType.simple(
                    new ResourceLocation(AppraisalMod.MOD_ID, "appraisal")));

    public static final RegistryObject<AppraisalRecipeSerializer> APPRAISAL_SERIALIZER =
            SERIALIZERS.register("appraisal", AppraisalRecipeSerializer::new);

    public static final RegistryObject<RecipeType<NeutronGuideRecipe>> NEUTRON_GUIDE_TYPE =
            TYPES.register("neutron_guide", () -> RecipeType.simple(
                    new ResourceLocation(AppraisalMod.MOD_ID, "neutron_guide")));

    public static final RegistryObject<NeutronGuideRecipeSerializer> NEUTRON_GUIDE_SERIALIZER =
            SERIALIZERS.register("neutron_guide", NeutronGuideRecipeSerializer::new);

    public static final RegistryObject<RecipeType<DecayGenerationRecipe>> DECAY_GENERATION_TYPE =
            TYPES.register("decay_generation", () -> RecipeType.simple(
                    new ResourceLocation(AppraisalMod.MOD_ID, "decay_generation")));

    public static final RegistryObject<DecayGenerationRecipeSerializer> DECAY_GENERATION_SERIALIZER =
            SERIALIZERS.register("decay_generation", DecayGenerationRecipeSerializer::new);

    public static final RegistryObject<RecipeType<CoolantRecipe>> COOLANT_TYPE =
            TYPES.register("coolant", () -> RecipeType.simple(
                    new ResourceLocation(AppraisalMod.MOD_ID, "coolant")));

    public static final RegistryObject<CoolantRecipeSerializer> COOLANT_SERIALIZER =
            SERIALIZERS.register("coolant", CoolantRecipeSerializer::new);

    public static final RegistryObject<AmethystMagnifyingGlassRecipe.Serializer>
            AMETHYST_MAGNIFYING_GLASS_SERIALIZER = SERIALIZERS.register("amethyst_magnifying_glass",
                    AmethystMagnifyingGlassRecipe.Serializer::new);

    public static final RegistryObject<BlackHoleOrbRecipe.Serializer>
            BLACK_HOLE_ORB_SERIALIZER = SERIALIZERS.register("black_hole_orb", BlackHoleOrbRecipe.Serializer::new);

    private ModRecipes() {
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);
    }
}
