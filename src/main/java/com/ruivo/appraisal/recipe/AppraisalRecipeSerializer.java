package com.ruivo.appraisal.recipe;

public final class AppraisalRecipeSerializer extends JsonRecipeSerializer<AppraisalRecipe> {
    public AppraisalRecipeSerializer() {
        super(AppraisalRecipe.CODEC, (id,r) -> new AppraisalRecipe(id, r.input(), r.outputs(), r.duration(), r.energy(), r.modes(), r.minLevel(), r.integrations()));
    }
}
