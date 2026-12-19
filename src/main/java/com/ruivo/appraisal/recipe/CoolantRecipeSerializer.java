package com.ruivo.appraisal.recipe;

public final class CoolantRecipeSerializer extends JsonRecipeSerializer<CoolantRecipe> {
    public CoolantRecipeSerializer() {
        super(CoolantRecipe.CODEC, (id,r) -> new CoolantRecipe(id, r.fluid(), r.efficiency()));
    }
}
