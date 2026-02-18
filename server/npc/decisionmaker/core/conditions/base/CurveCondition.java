/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.decisionmaker.core.conditions.base;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.server.core.asset.type.responsecurve.config.ResponseCurve;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.decisionmaker.core.EvaluationContext;
import com.hypixel.hytale.server.npc.decisionmaker.core.conditions.base.Condition;
import javax.annotation.Nonnull;

public abstract class CurveCondition
extends Condition {
    public static final BuilderCodec<CurveCondition> ABSTRACT_CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.abstractBuilder(CurveCondition.class, (BuilderCodec)BASE_CODEC).appendInherited(new KeyedCodec("Curve", (Codec)Codec.STRING), (condition, s) -> {
        condition.responseCurve = s;
    }, condition -> condition.responseCurve, (condition, parent) -> {
        condition.responseCurve = parent.responseCurve;
    }).documentation("The response curve used to evaluate the condition.").addValidator(Validators.nonNull()).addValidator(ResponseCurve.VALIDATOR_CACHE.getValidator()).add()).afterDecode(condition -> {
        if (condition.responseCurve != null) {
            int index = ResponseCurve.getAssetMap().getIndex((Object)condition.responseCurve);
            condition.responseCurveReference = new ResponseCurve.Reference(index, (ResponseCurve)ResponseCurve.getAssetMap().getAsset(index));
        }
    })).build();
    protected String responseCurve;
    protected ResponseCurve.Reference responseCurveReference;

    protected CurveCondition() {
    }

    public String getResponseCurve() {
        return this.responseCurve;
    }

    @Override
    public double calculateUtility(int selfIndex, ArchetypeChunk<EntityStore> archetypeChunk, Ref<EntityStore> target, CommandBuffer<EntityStore> commandBuffer, EvaluationContext context) {
        ResponseCurve curve = this.responseCurveReference.get();
        if (curve == null) {
            throw new IllegalStateException("No such response curve asset: " + this.responseCurve);
        }
        double input = this.getNormalisedInput(selfIndex, archetypeChunk, target, commandBuffer, context);
        if (input == Double.MAX_VALUE) {
            return 0.0;
        }
        return MathUtil.clamp((double)curve.computeY(input), (double)0.0, (double)1.0);
    }

    @Override
    public int getSimplicity() {
        return 20;
    }

    protected abstract double getNormalisedInput(int var1, ArchetypeChunk<EntityStore> var2, Ref<EntityStore> var3, CommandBuffer<EntityStore> var4, EvaluationContext var5);

    @Override
    @Nonnull
    public String toString() {
        return "CurveCondition{responseCurve=" + this.responseCurve + "} " + super.toString();
    }
}

