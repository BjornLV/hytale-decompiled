/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.commandmacro;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import javax.annotation.Nonnull;

public class MacroCommandParameter {
    @Nonnull
    public static final BuilderCodec<MacroCommandParameter> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(MacroCommandParameter.class, MacroCommandParameter::new).append(new KeyedCodec("Name", (Codec)Codec.STRING, true), (macroParameter, name) -> {
        macroParameter.name = name;
    }, macroParameter -> macroParameter.name).add()).append(new KeyedCodec("Description", (Codec)Codec.STRING, true), (macroParameter, description) -> {
        macroParameter.description = description;
    }, macroParameter -> macroParameter.description).add()).append(new KeyedCodec("Requirement", (Codec)new EnumCodec(ParameterRequirement.class), true), (macroParameter, requirement) -> {
        macroParameter.requirement = requirement;
    }, macroParameter -> macroParameter.requirement).add()).append(new KeyedCodec("ArgType", (Codec)new EnumCodec(ArgumentTypeEnum.class)), (macroParameter, argumentType) -> {
        macroParameter.argumentType = argumentType;
    }, macroParameter -> macroParameter.argumentType).add()).append(new KeyedCodec("DefaultValue", (Codec)Codec.STRING), (macroParameter, defaultValue) -> {
        macroParameter.defaultValue = defaultValue;
    }, macroParameter -> macroParameter.defaultValue).add()).append(new KeyedCodec("DefaultValueDescription", (Codec)Codec.STRING), (macroParameter, defaultValueDescription) -> {
        macroParameter.defaultValueDescription = defaultValueDescription;
    }, macroParameter -> macroParameter.defaultValueDescription).add()).build();
    private String name;
    private String description;
    private ParameterRequirement requirement;
    private ArgumentTypeEnum argumentType;
    private String defaultValue;
    private String defaultValueDescription;

    public ParameterRequirement getRequirement() {
        return this.requirement;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public ArgumentTypeEnum getArgumentType() {
        return this.argumentType;
    }

    public String getDefaultValue() {
        return this.defaultValue;
    }

    public String getDefaultValueDescription() {
        return this.defaultValueDescription;
    }

    public static enum ParameterRequirement {
        REQUIRED,
        OPTIONAL,
        DEFAULT,
        FLAG;

    }

    public static enum ArgumentTypeEnum {
        BOOLEAN((ArgumentType<?>)ArgTypes.BOOLEAN),
        INTEGER((ArgumentType<?>)ArgTypes.INTEGER),
        STRING((ArgumentType<?>)ArgTypes.STRING),
        FLOAT((ArgumentType<?>)ArgTypes.FLOAT),
        DOUBLE((ArgumentType<?>)ArgTypes.DOUBLE),
        UUID((ArgumentType<?>)ArgTypes.UUID),
        RELATIVE_DOUBLE_COORD((ArgumentType<?>)ArgTypes.RELATIVE_DOUBLE_COORD),
        RELATIVE_INT_COORD((ArgumentType<?>)ArgTypes.RELATIVE_INT_COORD),
        RELATIVE_INTEGER((ArgumentType<?>)ArgTypes.RELATIVE_INTEGER),
        INT_RANGE(ArgTypes.INT_RANGE),
        RELATIVE_INT_RANGE(ArgTypes.RELATIVE_INT_RANGE),
        VECTOR3I(ArgTypes.VECTOR3I),
        RELATIVE_VECTOR3I(ArgTypes.RELATIVE_VECTOR3I),
        BLOCK_ID(ArgTypes.BLOCK_ID),
        WEIGHTED_BLOCK_TYPE(ArgTypes.WEIGHTED_BLOCK_TYPE),
        BLOCK_PATTERN(ArgTypes.BLOCK_PATTERN),
        BLOCK_MASK(ArgTypes.BLOCK_MASK),
        WORLD((ArgumentType<?>)ArgTypes.WORLD),
        RELATIVE_BLOCK_POSITION(ArgTypes.RELATIVE_BLOCK_POSITION),
        RELATIVE_POSITION(ArgTypes.RELATIVE_POSITION),
        ROTATION(ArgTypes.ROTATION),
        MODEL_ASSET((ArgumentType<?>)ArgTypes.MODEL_ASSET),
        WEATHER_ASSET((ArgumentType<?>)ArgTypes.WEATHER_ASSET),
        INTERACTION_ASSET((ArgumentType<?>)ArgTypes.INTERACTION_ASSET),
        EFFECT_ASSET((ArgumentType<?>)ArgTypes.EFFECT_ASSET),
        ENVIRONMENT_ASSET((ArgumentType<?>)ArgTypes.ENVIRONMENT_ASSET),
        ITEM_ASSET((ArgumentType<?>)ArgTypes.ITEM_ASSET),
        BLOCK_TYPE_ASSET((ArgumentType<?>)ArgTypes.BLOCK_TYPE_ASSET),
        BLOCK_TYPE_KEY((ArgumentType<?>)ArgTypes.BLOCK_TYPE_KEY);

        private final ArgumentType<?> argumentType;

        private ArgumentTypeEnum(ArgumentType<?> argumentType) {
            this.argumentType = argumentType;
        }

        public ArgumentType<?> getArgumentType() {
            return this.argumentType;
        }
    }
}

