package com.ruivo.appraisal.recipe;

import com.google.gson.*;
import com.mojang.serialization.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import java.util.function.BiFunction;

class JsonRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
    static final Codec<Ingredient> INGREDIENT = Codec.PASSTHROUGH.xmap(
            d -> Ingredient.fromJson(d.convert(JsonOps.INSTANCE).getValue()),
            v -> new Dynamic<>(JsonOps.INSTANCE,v.toJson()));
    static final Codec<ItemStack> OUTPUT = Codec.PASSTHROUGH.xmap(d -> {
        JsonObject obj=d.convert(JsonOps.INSTANCE).getValue().getAsJsonObject().deepCopy();
        if(obj.has("id"))obj.add("item",obj.remove("id"));
        return ShapedRecipe.itemStackFromJson(obj);
    }, v -> {
        JsonObject obj=new JsonObject();
        obj.addProperty("id",net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(v.getItem()).toString());
        obj.addProperty("count",v.getCount());
        return new Dynamic<>(JsonOps.INSTANCE,obj);
    });
    private final Codec<T> codec;
    private final BiFunction<ResourceLocation,T,T> identify;
    JsonRecipeSerializer(MapCodec<T> codec,BiFunction<ResourceLocation,T,T> identify){
        this.codec=codec.codec();
        this.identify=identify;
    }
    @Override public T fromJson(ResourceLocation id, JsonObject json){
        return identify.apply(id,codec.parse(JsonOps.INSTANCE,json).getOrThrow(false,
                msg->{throw new JsonParseException(id+": "+msg);}));
    }
    @Override public T fromNetwork(ResourceLocation id,FriendlyByteBuf buf){
        return fromJson(id, JsonParser.parseString(buf.readUtf(1048576)).getAsJsonObject());
    }
    @Override public void toNetwork(FriendlyByteBuf buf,T recipe){
        buf.writeUtf(codec.encodeStart(JsonOps.INSTANCE,recipe).getOrThrow(false,
                msg->{throw new IllegalArgumentException(msg);}).toString(),1048576);
    }
}
