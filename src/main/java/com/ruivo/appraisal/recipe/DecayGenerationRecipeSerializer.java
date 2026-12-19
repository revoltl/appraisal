package com.ruivo.appraisal.recipe;

public final class DecayGenerationRecipeSerializer extends JsonRecipeSerializer<DecayGenerationRecipe> {
    public DecayGenerationRecipeSerializer() {
        super(DecayGenerationRecipe.CODEC, (id,r) -> new DecayGenerationRecipe(id, r.input(), r.output(), r.time()));
    }
}
