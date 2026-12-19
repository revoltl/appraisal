package com.ruivo.appraisal.recipe;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum OutputKind implements StringRepresentable {

    ITEM("item"),
    BLOCK("block");

    public static final Codec<OutputKind> CODEC = StringRepresentable.fromEnum(OutputKind::values);

    private final String name;

    OutputKind(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
