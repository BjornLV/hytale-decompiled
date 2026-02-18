/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.buildertools.scriptedbrushes.operations.sequential.flowcontrol;

import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.BrushConfig;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.BrushConfigCommandExecutor;
import com.hypixel.hytale.builtin.buildertools.scriptedbrushes.operations.system.SequenceBrushOperation;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.common.map.IWeightedMap;
import com.hypixel.hytale.common.map.WeightedMap;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.codec.PairCodec;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class JumpToRandomIndex
extends SequenceBrushOperation {
    public static final BuilderCodec<JumpToRandomIndex> CODEC = ((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(JumpToRandomIndex.class, JumpToRandomIndex::new).append(new KeyedCodec("WeightedListOfIndexNames", (Codec)new ArrayCodec((Codec)PairCodec.IntegerStringPair.CODEC, PairCodec.IntegerStringPair[]::new)), (op, val) -> {
        if (val == null || ((PairCodec.IntegerStringPair[])val).length == 0) {
            op.variableNameArg = null;
        } else {
            WeightedMap.Builder builder = WeightedMap.builder((Object[])new String[0]);
            for (PairCodec.IntegerStringPair pair : val) {
                builder.put((Object)pair.getRight(), pair.getLeft().doubleValue());
            }
            op.variableNameArg = builder.build();
        }
    }, op -> {
        if (op.variableNameArg == null) {
            return new PairCodec.IntegerStringPair[0];
        }
        ArrayList pairs = new ArrayList();
        op.variableNameArg.forEachEntry((str, weight) -> pairs.add(PairCodec.IntegerStringPair.fromPair((Pair)Pair.of((Object)((int)weight), (Object)str))));
        return pairs.toArray(new PairCodec.IntegerStringPair[0]);
    }).documentation("A weighted list of weights and their corresponding index names").add()).documentation("Jump the stack execution to a random location in the stack using the specified weights and saved index names")).build();
    @Nullable
    public IWeightedMap<String> variableNameArg = null;

    public JumpToRandomIndex() {
        super("Jump to Random Stored Index", "Jump the stack execution to a random location in the stack using the specified weights and saved index names", false);
    }

    @Override
    public void modifyBrushConfig(@Nonnull Ref<EntityStore> ref, @Nonnull BrushConfig brushConfig, @Nonnull BrushConfigCommandExecutor brushConfigCommandExecutor, @Nonnull ComponentAccessor<EntityStore> componentAccessor) {
        if (this.variableNameArg == null) {
            return;
        }
        String indexName = (String)this.variableNameArg.get(brushConfig.getRandom());
        brushConfigCommandExecutor.loadOperatingIndex(indexName);
    }
}

