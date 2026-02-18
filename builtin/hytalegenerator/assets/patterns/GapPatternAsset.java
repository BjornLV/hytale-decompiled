/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.hytalegenerator.assets.patterns;

import com.hypixel.hytale.builtin.hytalegenerator.assets.patterns.ConstantPatternAsset;
import com.hypixel.hytale.builtin.hytalegenerator.assets.patterns.PatternAsset;
import com.hypixel.hytale.builtin.hytalegenerator.patterns.GapPattern;
import com.hypixel.hytale.builtin.hytalegenerator.patterns.Pattern;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import java.util.ArrayList;
import javax.annotation.Nonnull;

public class GapPatternAsset
extends PatternAsset {
    @Nonnull
    public static final BuilderCodec<GapPatternAsset> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(GapPatternAsset.class, GapPatternAsset::new, PatternAsset.ABSTRACT_CODEC).append(new KeyedCodec("GapPattern", PatternAsset.CODEC, true), (t, k) -> {
        t.gapPatternAsset = k;
    }, k -> k.gapPatternAsset).add()).append(new KeyedCodec("AnchorPattern", PatternAsset.CODEC, true), (t, k) -> {
        t.anchorPatternAsset = k;
    }, k -> k.anchorPatternAsset).add()).append(new KeyedCodec("GapSize", (Codec)Codec.DOUBLE, true), (t, k) -> {
        t.gapSize = k;
    }, k -> k.gapSize).addValidator(Validators.greaterThanOrEqual((Comparable)Double.valueOf(0.0))).add()).append(new KeyedCodec("AnchorSize", (Codec)Codec.DOUBLE, true), (t, k) -> {
        t.anchorSize = k;
    }, k -> k.anchorSize).addValidator(Validators.greaterThanOrEqual((Comparable)Double.valueOf(0.0))).add()).append(new KeyedCodec("AnchorRoughness", (Codec)Codec.DOUBLE, true), (t, k) -> {
        t.anchorRoughness = k;
    }, k -> k.anchorRoughness).addValidator(Validators.greaterThanOrEqual((Comparable)Double.valueOf(0.0))).add()).append(new KeyedCodec("DepthDown", (Codec)Codec.INTEGER, true), (t, k) -> {
        t.depthDown = k;
    }, k -> k.depthDown).addValidator(Validators.greaterThanOrEqual((Comparable)Integer.valueOf(0))).add()).append(new KeyedCodec("DepthUp", (Codec)Codec.INTEGER, true), (t, k) -> {
        t.depthUp = k;
    }, k -> k.depthUp).addValidator(Validators.greaterThanOrEqual((Comparable)Integer.valueOf(0))).add()).append(new KeyedCodec("Angles", (Codec)new ArrayCodec((Codec)Codec.FLOAT, Float[]::new), true), (t, k) -> {
        t.angles = k;
    }, k -> k.angles).add()).build();
    private PatternAsset gapPatternAsset = new ConstantPatternAsset();
    private PatternAsset anchorPatternAsset = new ConstantPatternAsset();
    private double gapSize = 0.0;
    private double anchorSize = 0.0;
    private double anchorRoughness = 0.0;
    private int depthDown = 0;
    private int depthUp = 0;
    private Float[] angles = new Float[0];

    @Override
    @Nonnull
    public Pattern build(@Nonnull PatternAsset.Argument argument) {
        if (super.isSkipped()) {
            return Pattern.noPattern();
        }
        Pattern gapPattern = this.gapPatternAsset.build(argument);
        Pattern wallPattern = this.anchorPatternAsset.build(argument);
        ArrayList<Float> angleList = new ArrayList<Float>();
        for (Float a : this.angles) {
            if (a == null || Float.isNaN(a.floatValue())) continue;
            a = Float.valueOf(a.floatValue() * 180.0f);
            angleList.add(a);
        }
        return new GapPattern(angleList, this.gapSize, this.anchorSize, this.anchorRoughness, this.depthDown, this.depthUp, gapPattern, wallPattern);
    }

    @Override
    public void cleanUp() {
        this.gapPatternAsset.cleanUp();
        this.anchorPatternAsset.cleanUp();
    }
}

