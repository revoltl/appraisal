package com.ruivo.appraisal.recipe;

public final class NeutronGuideRecipeSerializer extends JsonRecipeSerializer<NeutronGuideRecipe> {
    public NeutronGuideRecipeSerializer() {
        super(NeutronGuideRecipe.CODEC, (id,r) -> new NeutronGuideRecipe(id, r.input(), r.results(), r.time()));
    }
}
