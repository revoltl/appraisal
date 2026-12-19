package com.ruivo.appraisal.appraisal;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum AppraisalMode implements StringRepresentable {

    DIRECT("direct"),
    ADVANCED("advanced");

    public static final Codec<AppraisalMode> CODEC = StringRepresentable.fromEnum(AppraisalMode::values);

    private final String name;

    AppraisalMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
