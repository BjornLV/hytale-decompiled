/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.worldgen.cave.shape.distorted;

import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.worldgen.cave.shape.distorted.DistortedShape;
import javax.annotation.Nonnull;

public abstract class AbstractDistortedShape
implements DistortedShape {
    private static final double PITCH_MIN = Math.toRadians(5.0);
    private static final double PITCH_MAX = Math.toRadians(175.0);
    private final int lowBoundX;
    private final int lowBoundY;
    private final int lowBoundZ;
    private final int highBoundX;
    private final int highBoundY;
    private final int highBoundZ;

    public AbstractDistortedShape(@Nonnull Vector3d o, double radiusX, double radiusY, double radiusZ) {
        this.lowBoundX = MathUtil.floor((double)(o.x - radiusX));
        this.lowBoundY = MathUtil.floor((double)(o.y - radiusY));
        this.lowBoundZ = MathUtil.floor((double)(o.z - radiusZ));
        this.highBoundX = MathUtil.ceil((double)(o.x + radiusX));
        this.highBoundY = MathUtil.ceil((double)(o.y + radiusY));
        this.highBoundZ = MathUtil.ceil((double)(o.z + radiusZ));
    }

    public AbstractDistortedShape(@Nonnull Vector3d o, @Nonnull Vector3d v, double width, double height) {
        this.lowBoundX = MathUtil.floor((double)(Math.min(o.x, o.x + v.x) - width));
        this.lowBoundY = MathUtil.floor((double)(Math.min(o.y, o.y + v.y) - height));
        this.lowBoundZ = MathUtil.floor((double)(Math.min(o.z, o.z + v.z) - width));
        this.highBoundX = MathUtil.ceil((double)(Math.max(o.x, o.x + v.x) + width));
        this.highBoundY = MathUtil.ceil((double)(Math.max(o.y, o.y + v.y) + height));
        this.highBoundZ = MathUtil.ceil((double)(Math.max(o.z, o.z + v.z) + width));
    }

    @Override
    public int getLowBoundX() {
        return this.lowBoundX;
    }

    @Override
    public int getLowBoundZ() {
        return this.lowBoundZ;
    }

    @Override
    public int getHighBoundX() {
        return this.highBoundX;
    }

    @Override
    public int getHighBoundZ() {
        return this.highBoundZ;
    }

    @Override
    public int getLowBoundY() {
        return this.lowBoundY;
    }

    @Override
    public int getHighBoundY() {
        return this.highBoundY;
    }

    public static double clampPitch(double pitch) {
        return MathUtil.clamp((double)pitch, (double)PITCH_MIN, (double)PITCH_MAX);
    }
}

