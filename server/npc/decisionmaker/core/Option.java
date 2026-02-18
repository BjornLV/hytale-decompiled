/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.npc.decisionmaker.core;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.decisionmaker.core.EvaluationContext;
import com.hypixel.hytale.server.npc.decisionmaker.core.Evaluator;
import com.hypixel.hytale.server.npc.decisionmaker.core.conditions.base.Condition;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.role.Role;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Comparator;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public abstract class Option {
    public static final BuilderCodec<Option> ABSTRACT_CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.abstractBuilder(Option.class).append(new KeyedCodec("Description", (Codec)Codec.STRING), (option, s) -> {
        option.description = s;
    }, option -> option.description).documentation("A friendly description of this option's outcome.").add()).appendInherited(new KeyedCodec("Conditions", Condition.CHILD_ASSET_CODEC_ARRAY), (option, s) -> {
        option.conditions = s;
    }, option -> option.conditions, (option, parent) -> {
        option.conditions = parent.conditions;
    }).documentation("The list of conditions for evaluating this option's utility.").addValidator(Validators.nonNull()).addValidator(Validators.nonEmptyArray()).addValidator((Validator)Condition.VALIDATOR_CACHE.getArrayValidator()).add()).appendInherited(new KeyedCodec("WeightCoefficient", (Codec)Codec.DOUBLE), (option, d) -> {
        option.weightCoefficient = d;
    }, option -> option.weightCoefficient, (option, parent) -> {
        option.weightCoefficient = parent.weightCoefficient;
    }).documentation("An additional weighted ranking that can be used to greatly increase the utility of this option.").addValidator(Validators.greaterThanOrEqual((Comparable)Double.valueOf(1.0))).add()).build();
    protected String description;
    protected String[] conditions;
    protected double weightCoefficient = 1.0;
    protected ConditionReference[] sortedConditions;

    protected Option() {
    }

    public String[] getConditions() {
        return this.conditions;
    }

    public double getWeightCoefficient() {
        return this.weightCoefficient;
    }

    public void sortConditions() {
        this.sortedConditions = new ConditionReference[this.conditions.length];
        for (int i = 0; i < this.conditions.length; ++i) {
            Condition condition = (Condition)Condition.getAssetMap().getAsset((Object)this.conditions[i]);
            if (condition == null) {
                throw new IllegalStateException("Condition '" + this.conditions[i] + "' does not exist!");
            }
            this.sortedConditions[i] = new ConditionReference(Condition.getAssetMap().getIndex((Object)this.conditions[i]), condition);
        }
        Arrays.sort(this.sortedConditions, Comparator.comparingInt(ConditionReference::getSimplicity));
    }

    public void setupNPC(Role role) {
        for (ConditionReference condition : this.sortedConditions) {
            condition.get().setupNPC(role);
        }
    }

    public void setupNPC(Holder<EntityStore> holder) {
        for (ConditionReference condition : this.sortedConditions) {
            condition.get().setupNPC(holder);
        }
    }

    public double calculateUtility(int selfIndex, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk, Ref<EntityStore> target, CommandBuffer<EntityStore> commandBuffer, @Nonnull EvaluationContext context) {
        NPCEntity npcComponent = (NPCEntity)archetypeChunk.getComponent(selfIndex, NPCEntity.getComponentType());
        assert (npcComponent != null);
        UUIDComponent uuidComponent = (UUIDComponent)archetypeChunk.getComponent(selfIndex, UUIDComponent.getComponentType());
        assert (uuidComponent != null);
        double compensationFactor = 1.0 - 1.0 / (double)this.sortedConditions.length;
        double result = 1.0;
        for (ConditionReference reference : this.sortedConditions) {
            Condition condition = reference.get();
            double score = condition.calculateUtility(selfIndex, archetypeChunk, target, commandBuffer, context);
            HytaleLogger.Api logContext = Evaluator.LOGGER.at(Level.FINE);
            if (logContext.isEnabled()) {
                logContext.log("%s with uuid %s: Scored condition %s at %s", (Object)npcComponent.getRoleName(), (Object)uuidComponent.getUuid(), (Object)condition, (Object)score);
            }
            if ((result *= score + (1.0 - score) * compensationFactor * score) != 0.0 && !(result < context.getMinimumUtility())) continue;
            return 0.0;
        }
        return result * this.weightCoefficient;
    }

    @Nonnull
    public String toString() {
        return "Option{description=" + this.description + ", conditions=" + Arrays.toString(this.conditions) + ", sortedConditions=" + Arrays.toString(this.sortedConditions) + ", weightCoefficient=" + this.weightCoefficient + "}";
    }

    private static class ConditionReference {
        private final int index;
        private WeakReference<Condition> reference;

        private ConditionReference(int index, @Nonnull Condition condition) {
            this.index = index;
            this.reference = condition.getReference();
        }

        @Nonnull
        private Condition get() {
            Condition condition = (Condition)this.reference.get();
            if (condition == null) {
                condition = (Condition)Condition.getAssetMap().getAsset(this.index);
                this.reference = condition.getReference();
            }
            return condition;
        }

        private int getSimplicity() {
            return this.get().getSimplicity();
        }
    }
}

