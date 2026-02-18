/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.asset.type.ambiencefx.config;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.schema.metadata.Metadata;
import com.hypixel.hytale.codec.schema.metadata.ui.UIEditor;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.common.util.AudioUtil;
import com.hypixel.hytale.protocol.AmbienceTransitionSpeed;
import com.hypixel.hytale.server.core.asset.common.CommonAssetValidator;
import com.hypixel.hytale.server.core.asset.common.SoundFileValidators;
import com.hypixel.hytale.server.core.io.NetworkSerializable;
import javax.annotation.Nonnull;

public class AmbienceFXAmbientBed
implements NetworkSerializable<com.hypixel.hytale.protocol.AmbienceFXAmbientBed> {
    public static final BuilderCodec<AmbienceFXAmbientBed> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(AmbienceFXAmbientBed.class, AmbienceFXAmbientBed::new).appendInherited(new KeyedCodec("Track", (Codec)Codec.STRING), (ambienceFXAmbientBed, s) -> {
        ambienceFXAmbientBed.track = s;
    }, ambienceFXAmbientBed -> ambienceFXAmbientBed.track, (ambienceFXAmbientBed, parent) -> {
        ambienceFXAmbientBed.track = parent.track;
    }).addValidator(Validators.nonNull()).addValidator((Validator)CommonAssetValidator.SOUNDS).addValidator((Validator)SoundFileValidators.STEREO).add()).appendInherited(new KeyedCodec("Volume", (Codec)Codec.FLOAT), (ambienceFXAmbientBed, f) -> {
        ambienceFXAmbientBed.decibels = f.floatValue();
    }, ambienceFXAmbientBed -> Float.valueOf(ambienceFXAmbientBed.decibels), (ambienceFXAmbientBed, parent) -> {
        ambienceFXAmbientBed.decibels = parent.decibels;
    }).metadata((Metadata)new UIEditor((UIEditor.EditorComponent)new UIEditor.FormattedNumber(null, " dB", null))).addValidator(Validators.range((Comparable)Float.valueOf(-100.0f), (Comparable)Float.valueOf(10.0f))).add()).appendInherited(new KeyedCodec("TransitionSpeed", (Codec)new EnumCodec(AmbienceTransitionSpeed.class)), (ambienceFXAmbientBed, e) -> {
        ambienceFXAmbientBed.transitionSpeed = e;
    }, ambienceFXAmbientBed -> ambienceFXAmbientBed.transitionSpeed, (ambienceFXAmbientBed, parent) -> {
        ambienceFXAmbientBed.transitionSpeed = parent.transitionSpeed;
    }).documentation("How quickly to transition to this ambient bed and fade out any ambient beds that are stopping. For fading out stopping ambient beds, faster transitions take priority. Fade-ins are already fast by default.").add()).afterDecode(AmbienceFXAmbientBed::processConfig)).build();
    protected String track;
    protected float decibels = 0.0f;
    protected transient float volume = 1.0f;
    protected AmbienceTransitionSpeed transitionSpeed = AmbienceTransitionSpeed.Default;

    public AmbienceFXAmbientBed(String track, float decibels, AmbienceTransitionSpeed transitionSpeed) {
        this.track = track;
        this.decibels = decibels;
        this.transitionSpeed = transitionSpeed;
    }

    protected AmbienceFXAmbientBed() {
    }

    @Override
    @Nonnull
    public com.hypixel.hytale.protocol.AmbienceFXAmbientBed toPacket() {
        com.hypixel.hytale.protocol.AmbienceFXAmbientBed packet = new com.hypixel.hytale.protocol.AmbienceFXAmbientBed();
        packet.track = this.track;
        packet.volume = this.volume;
        packet.transitionSpeed = this.transitionSpeed;
        return packet;
    }

    public String getTrack() {
        return this.track;
    }

    public float getDecibels() {
        return this.decibels;
    }

    public float getVolume() {
        return this.volume;
    }

    public AmbienceTransitionSpeed getTransitionSpeed() {
        return this.transitionSpeed;
    }

    protected void processConfig() {
        this.volume = AudioUtil.decibelsToLinearGain(this.decibels);
    }

    @Nonnull
    public String toString() {
        return "AmbienceFXAmbientBed{track='" + this.track + "', decibels=" + this.decibels + ", volume=" + this.volume + ", transitionSpeed=" + String.valueOf((Object)this.transitionSpeed) + "}";
    }
}

