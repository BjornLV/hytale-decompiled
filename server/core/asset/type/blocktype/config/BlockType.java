/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.server.core.asset.type.blocktype.config;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.AssetUpdateQuery;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.map.BlockTypeAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.codecs.map.EnumMapCodec;
import com.hypixel.hytale.codec.codecs.map.MergedEnumMapCodec;
import com.hypixel.hytale.codec.schema.metadata.Metadata;
import com.hypixel.hytale.codec.schema.metadata.ui.UIDefaultCollapsedState;
import com.hypixel.hytale.codec.schema.metadata.ui.UIEditor;
import com.hypixel.hytale.codec.schema.metadata.ui.UIEditorSectionStart;
import com.hypixel.hytale.codec.schema.metadata.ui.UIPropertyTitle;
import com.hypixel.hytale.codec.schema.metadata.ui.UIRebuildCaches;
import com.hypixel.hytale.codec.store.StoredCodec;
import com.hypixel.hytale.codec.validation.LegacyValidator;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.common.util.ArrayUtil;
import com.hypixel.hytale.common.util.MapUtil;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.protocol.BenchType;
import com.hypixel.hytale.protocol.BlockFlags;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.protocol.BlockTextures;
import com.hypixel.hytale.protocol.Color;
import com.hypixel.hytale.protocol.ColorLight;
import com.hypixel.hytale.protocol.DrawType;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.ModelTexture;
import com.hypixel.hytale.protocol.Opacity;
import com.hypixel.hytale.protocol.RailConfig;
import com.hypixel.hytale.protocol.RailPoint;
import com.hypixel.hytale.protocol.RandomRotation;
import com.hypixel.hytale.protocol.ShaderType;
import com.hypixel.hytale.protocol.ShadingMode;
import com.hypixel.hytale.protocol.Tint;
import com.hypixel.hytale.server.core.asset.common.CommonAssetValidator;
import com.hypixel.hytale.server.core.asset.type.blockbreakingdecal.config.BlockBreakingDecal;
import com.hypixel.hytale.server.core.asset.type.blockhitbox.BlockBoundingBoxes;
import com.hypixel.hytale.server.core.asset.type.blockparticle.config.BlockParticleSet;
import com.hypixel.hytale.server.core.asset.type.blocksound.config.BlockSoundSet;
import com.hypixel.hytale.server.core.asset.type.blocktick.config.RandomTickProcedure;
import com.hypixel.hytale.server.core.asset.type.blocktick.config.TickProcedure;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockFace;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockFaceSupport;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockFlipType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockGathering;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockMovementSettings;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockPlacementSettings;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockSupportsRequiredForType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockTypeTextures;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.CustomModelTexture;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.MergedBlockFaces;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RequiredBlockFaceSupport;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RequiredBlockFaceSupportValidator;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.Rotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.StateData;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.SupportDropType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.VariantRotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.bench.Bench;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.farming.FarmingData;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.mountpoints.RotatedMountPointsArray;
import com.hypixel.hytale.server.core.asset.type.buildertool.config.BlockTypeListAsset;
import com.hypixel.hytale.server.core.asset.type.buildertool.config.PrefabListAsset;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelParticle;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.asset.type.soundevent.validator.SoundEventValidators;
import com.hypixel.hytale.server.core.asset.util.ColorParseUtil;
import com.hypixel.hytale.server.core.codec.ProtocolCodecs;
import com.hypixel.hytale.server.core.io.NetworkSerializable;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.InteractionTypeUtils;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.universe.world.chunk.section.palette.ISectionPalette;
import com.hypixel.hytale.server.core.universe.world.connectedblocks.ConnectedBlockRuleSet;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.util.io.ByteBufUtil;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.ref.SoftReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.logging.Level;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockType
implements JsonAssetWithMap<String, BlockTypeAssetMap<String, BlockType>>,
NetworkSerializable<com.hypixel.hytale.protocol.BlockType> {
    public static final AssetBuilderCodec<String, BlockType> CODEC = ((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)((AssetBuilderCodec.Builder)AssetBuilderCodec.builder(BlockType.class, BlockType::new, (Codec)Codec.STRING, (t, k) -> {
        t.id = k;
    }, t -> t.id, (asset, data) -> {
        asset.data = data;
    }, asset -> asset.data).documentation("The definition for a block in the game. Can only be defined within an **Item** and not standalone.")).appendInherited(new KeyedCodec("Group", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.group = o;
    }, blockType -> blockType.group, (blockType, parent) -> {
        blockType.group = parent.group;
    }).documentation("Sets the group for this block. Used by **BlockSets**.\n\nA group of _\"@Tech\"_ will prevent physics from being automatically applied to the block.").metadata((Metadata)new UIEditor((UIEditor.EditorComponent)new UIEditor.TextField("BlockGroups"))).add()).appendInherited(new KeyedCodec("BlockListAssetId", (Codec)Codec.STRING), (blockType, blockListAssetId) -> {
        blockType.blockListAssetId = blockListAssetId;
    }, blockType -> blockType.blockListAssetId, (blockType, parent) -> {
        blockType.blockListAssetId = parent.blockListAssetId;
    }).addValidator(BlockTypeListAsset.VALIDATOR_CACHE.getValidator()).documentation("The name of a BlockList asset, for use  in builder tool brushes").add()).appendInherited(new KeyedCodec("PrefabListAssetId", (Codec)Codec.STRING), (blockType, prefabListAssetId) -> {
        blockType.prefabListAssetId = prefabListAssetId;
    }, blockType -> blockType.prefabListAssetId, (blockType, parent) -> {
        blockType.prefabListAssetId = parent.prefabListAssetId;
    }).addValidator(PrefabListAsset.VALIDATOR_CACHE.getValidator()).documentation("The name of a PrefabList asset, for use  in builder tool brushes").add()).appendInherited(new KeyedCodec("DrawType", (Codec)new EnumCodec(DrawType.class)), (blockType, o) -> {
        blockType.drawType = o;
    }, blockType -> blockType.drawType, (blockType, parent) -> {
        blockType.drawType = parent.drawType;
    }).addValidator(Validators.nonNull()).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS, UIRebuildCaches.ClientCache.BLOCK_TEXTURES, UIRebuildCaches.ClientCache.MODEL_TEXTURES})).metadata((Metadata)new UIEditorSectionStart("Rendering")).add()).appendInherited(new KeyedCodec("Textures", (Codec)new ArrayCodec(BlockTypeTextures.CODEC, BlockTypeTextures[]::new)), (blockType, o) -> {
        blockType.textures = o;
    }, blockType -> blockType.textures, (blockType, parent) -> {
        blockType.textures = parent.textures;
    }).metadata((Metadata)new UIPropertyTitle("Block Textures")).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS, UIRebuildCaches.ClientCache.BLOCK_TEXTURES})).add()).appendInherited(new KeyedCodec("TextureSideMask", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.textureSideMask = o;
    }, blockType -> blockType.textureSideMask, (blockType, parent) -> {
        blockType.textureSideMask = parent.textureSideMask;
    }).addValidator((Validator)CommonAssetValidator.TEXTURE_ITEM).metadata((Metadata)new UIPropertyTitle("Block Texture Side Mask")).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS, UIRebuildCaches.ClientCache.BLOCK_TEXTURES})).add()).appendInherited(new KeyedCodec("CubeShadingMode", (Codec)new EnumCodec(ShadingMode.class)), (blockType, o) -> {
        blockType.cubeShadingMode = o;
    }, blockType -> blockType.cubeShadingMode, (blockType, parent) -> {
        blockType.cubeShadingMode = parent.cubeShadingMode;
    }).addValidator(Validators.nonNull()).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("CustomModelTexture", (Codec)new ArrayCodec(CustomModelTexture.CODEC, CustomModelTexture[]::new)), (blockType, o) -> {
        blockType.customModelTexture = o;
    }, blockType -> blockType.customModelTexture, (blockType, parent) -> {
        blockType.customModelTexture = parent.customModelTexture;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS, UIRebuildCaches.ClientCache.BLOCK_TEXTURES})).metadata((Metadata)new UIPropertyTitle("Block Model Textures")).add()).appendInherited(new KeyedCodec("CustomModel", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.customModel = o;
    }, blockType -> blockType.customModel, (blockType, parent) -> {
        blockType.customModel = parent.customModel;
    }).addValidator((Validator)CommonAssetValidator.MODEL_ITEM).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).metadata((Metadata)new UIPropertyTitle("Block Model")).add()).appendInherited(new KeyedCodec("BlockBreakingDecalId", (Codec)Codec.STRING), (blockType, s) -> {
        blockType.blockBreakingDecalId = s;
    }, blockType -> blockType.blockBreakingDecalId, (blockType, parent) -> {
        blockType.blockBreakingDecalId = parent.blockBreakingDecalId;
    }).documentation("The block breaking decal defined here defines the decal asset that should be overlaid when this block is damaged").addValidator(BlockBreakingDecal.VALIDATOR_CACHE.getValidator()).add()).appendInherited(new KeyedCodec("Material", (Codec)new EnumCodec(BlockMaterial.class)), (blockType, o) -> {
        blockType.material = o;
    }, blockType -> blockType.material, (blockType, parent) -> {
        blockType.material = parent.material;
    }).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("Opacity", (Codec)new EnumCodec(Opacity.class)), (blockType, o) -> {
        blockType.opacity = o;
    }, blockType -> blockType.opacity, (blockType, parent) -> {
        blockType.opacity = parent.opacity;
    }).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("RequiresAlphaBlending", (Codec)Codec.BOOLEAN), (blockType, o) -> {
        blockType.requiresAlphaBlending = o;
    }, blockType -> blockType.requiresAlphaBlending, (blockType, parent) -> {
        blockType.requiresAlphaBlending = parent.requiresAlphaBlending;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("CustomModelScale", (Codec)Codec.FLOAT), (blockType, o) -> {
        blockType.customModelScale = o.floatValue();
    }, blockType -> Float.valueOf(blockType.customModelScale), (blockType, parent) -> {
        blockType.customModelScale = parent.customModelScale;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("CustomModelAnimation", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.customModelAnimation = o;
    }, blockType -> blockType.customModelAnimation, (blockType, parent) -> {
        blockType.customModelAnimation = parent.customModelAnimation;
    }).addValidator((Validator)CommonAssetValidator.ANIMATION_ITEM_BLOCK).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).metadata((Metadata)new UIPropertyTitle("Block Model Animation")).add()).appendInherited(new KeyedCodec("Light", ProtocolCodecs.COLOR_LIGHT), (blockType, o) -> {
        blockType.light = o;
    }, blockType -> blockType.light, (blockType, parent) -> {
        blockType.light = parent.light;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).metadata((Metadata)new UIPropertyTitle("Block Light")).add()).appendInherited(new KeyedCodec("TickProcedure", TickProcedure.CODEC), (blockType, v) -> {
        blockType.tickProcedure = v;
    }, blockType -> blockType.tickProcedure, (blockType, parent) -> {
        blockType.tickProcedure = parent.tickProcedure;
    }).add()).appendInherited(new KeyedCodec("RandomTickProcedure", RandomTickProcedure.CODEC), (blockType, v) -> {
        blockType.randomTickProcedure = v;
    }, blockType -> blockType.randomTickProcedure, (blockType, parent) -> {
        blockType.randomTickProcedure = parent.randomTickProcedure;
    }).add()).appendInherited(new KeyedCodec("ConnectedBlockRuleSet", ConnectedBlockRuleSet.CODEC), (blockType, connectedBlockRuleSet) -> {
        blockType.connectedBlockRuleSet = connectedBlockRuleSet;
    }, blockType -> blockType.connectedBlockRuleSet, (blockType, parent) -> {
        blockType.connectedBlockRuleSet = parent.connectedBlockRuleSet;
    }).add()).appendInherited(new KeyedCodec("Effect", (Codec)new ArrayCodec((Codec)new EnumCodec(ShaderType.class), ShaderType[]::new)), (blockType, o) -> {
        blockType.effect = o;
    }, blockType -> blockType.effect, (blockType, parent) -> {
        blockType.effect = parent.effect;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("TransitionTexture", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.transitionTexture = o;
    }, blockType -> blockType.transitionTexture, (blockType, parent) -> {
        blockType.transitionTexture = parent.transitionTexture;
    }).addValidator((Validator)CommonAssetValidator.TEXTURE_ITEM).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS, UIRebuildCaches.ClientCache.BLOCK_TEXTURES})).add()).appendInherited(new KeyedCodec("TransitionToGroups", (Codec)new ArrayCodec((Codec)Codec.STRING, String[]::new).metadata((Metadata)new UIEditor((UIEditor.EditorComponent)new UIEditor.TextField("BlockGroups")))), (blockType, o) -> {
        blockType.transitionToGroups = o;
    }, blockType -> blockType.transitionToGroups, (blockType, parent) -> {
        blockType.transitionToGroups = parent.transitionToGroups;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("TransitionToTag", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.transitionToTag = o;
    }, blockType -> blockType.transitionToTag, (blockType, parent) -> {
        blockType.transitionToTag = parent.transitionToTag;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("BlockParticleSetId", (Codec)Codec.STRING), (blockType, s) -> {
        blockType.blockParticleSetId = s;
    }, blockType -> blockType.blockParticleSetId, (blockType, parent) -> {
        blockType.blockParticleSetId = parent.blockParticleSetId;
    }).documentation("The block particle set defined here defines which particles should be spawned when an entity interacts with this block (like when stepping on it for example").addValidator(BlockParticleSet.VALIDATOR_CACHE.getValidator()).metadata((Metadata)new UIEditorSectionStart("Particles")).add()).appendInherited(new KeyedCodec("ParticleColor", (Codec)ProtocolCodecs.COLOR), (blockType, s) -> {
        blockType.particleColor = s;
    }, blockType -> blockType.particleColor, (blockType, parent) -> {
        blockType.particleColor = parent.particleColor;
    }).add()).appendInherited(new KeyedCodec("Particles", ModelParticle.ARRAY_CODEC), (blockType, s) -> {
        blockType.particles = s;
    }, blockType -> blockType.particles, (blockType, parent) -> {
        blockType.particles = parent.particles;
    }).documentation("The particles defined here will be spawned on top of blocks of this type placed in the world.").metadata((Metadata)new UIPropertyTitle("Block Particles")).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).metadata((Metadata)UIDefaultCollapsedState.UNCOLLAPSED).addValidator((Validator)Validators.nonNullArrayElements()).add()).appendInherited(new KeyedCodec("RandomRotation", (Codec)new EnumCodec(RandomRotation.class)), (blockType, o) -> {
        blockType.randomRotation = o;
    }, blockType -> blockType.randomRotation, (blockType, parent) -> {
        blockType.randomRotation = parent.randomRotation;
    }).metadata((Metadata)new UIEditorSectionStart("Rotation")).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("VariantRotation", (Codec)new EnumCodec(VariantRotation.class)), (blockType, o) -> {
        blockType.variantRotation = o;
    }, blockType -> blockType.variantRotation, (blockType, parent) -> {
        blockType.variantRotation = parent.variantRotation;
    }).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("FlipType", (Codec)new EnumCodec(BlockFlipType.class)), (blockType, o) -> {
        blockType.flipType = o;
    }, blockType -> blockType.flipType, (blockType, parent) -> {
        blockType.flipType = parent.flipType;
    }).add()).appendInherited(new KeyedCodec("RotationYawPlacementOffset", (Codec)new EnumCodec(Rotation.class)), (blockType, o) -> {
        blockType.rotationYawPlacementOffset = o;
    }, blockType -> blockType.rotationYawPlacementOffset, (blockType, parent) -> {
        blockType.rotationYawPlacementOffset = parent.rotationYawPlacementOffset;
    }).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("Seats", RotatedMountPointsArray.CODEC), (blockType, o) -> {
        blockType.seats = o;
    }, blockType -> blockType.seats, (blockType, parent) -> {
        blockType.seats = parent.seats;
    }).metadata((Metadata)new UIEditorSectionStart("Behaviour")).documentation("The details of the seats on this block.").add()).appendInherited(new KeyedCodec("Beds", RotatedMountPointsArray.CODEC), (blockType, o) -> {
        blockType.beds = o;
    }, blockType -> blockType.beds, (blockType, parent) -> {
        blockType.beds = parent.beds;
    }).documentation("The details of the beds for this block.").add()).appendInherited(new KeyedCodec("MovementSettings", BlockMovementSettings.CODEC), (blockType, o) -> {
        blockType.movementSettings = o;
    }, blockType -> blockType.movementSettings, (blockType, parent) -> {
        blockType.movementSettings = parent.movementSettings;
    }).add()).appendInherited(new KeyedCodec("Flags", (Codec)((BuilderCodec.Builder)((BuilderCodec.Builder)BuilderCodec.builder(BlockFlags.class, BlockFlags::new).appendInherited(new KeyedCodec("IsUsable", (Codec)Codec.BOOLEAN), (blockFlags, b) -> {
        blockFlags.isUsable = b;
    }, blockFlags -> blockFlags.isUsable, (blockFlags, parent) -> {
        blockFlags.isUsable = parent.isUsable;
    }).add()).appendInherited(new KeyedCodec("IsStackable", (Codec)Codec.BOOLEAN), (blockFlags, b) -> {
        blockFlags.isStackable = b;
    }, blockFlags -> blockFlags.isStackable, (blockFlags, parent) -> {
        blockFlags.isStackable = parent.isStackable;
    }).add()).build()), (blockType, o) -> {
        blockType.flags = o;
    }, blockType -> blockType.flags, (blockType, parent) -> {
        blockType.flags = new BlockFlags(parent.flags);
    }).add()).appendInherited(new KeyedCodec("Bench", Bench.CODEC), (blockType, s) -> {
        blockType.bench = s;
    }, blockType -> blockType.bench, (blockType, parent) -> {
        blockType.bench = parent.bench;
    }).add()).appendInherited(new KeyedCodec("Gathering", BlockGathering.CODEC), (blockType, s) -> {
        blockType.gathering = s;
    }, blockType -> blockType.gathering, (blockType, parent) -> {
        blockType.gathering = parent.gathering;
    }).add()).appendInherited(new KeyedCodec("PlacementSettings", BlockPlacementSettings.CODEC), (blockType, s) -> {
        blockType.placementSettings = s;
    }, blockType -> blockType.placementSettings, (blockType, parent) -> {
        blockType.placementSettings = parent.placementSettings;
    }).add()).appendInherited(new KeyedCodec("Farming", FarmingData.CODEC), (blockType, farming) -> {
        blockType.farming = farming;
    }, blockType -> blockType.farming, (blockType, parent) -> {
        blockType.farming = parent.farming;
    }).add()).appendInherited(new KeyedCodec("IsDoor", (Codec)Codec.BOOLEAN), (blockType, s) -> {
        blockType.isDoor = s;
    }, blockType -> blockType.isDoor, (blockType, parent) -> {
        blockType.isDoor = parent.isDoor;
    }).add()).appendInherited(new KeyedCodec("AllowsMultipleUsers", (Codec)Codec.BOOLEAN), (blockType, b) -> {
        blockType.allowsMultipleUsers = b;
    }, blockType -> blockType.allowsMultipleUsers, (blockType, parent) -> {
        blockType.allowsMultipleUsers = parent.allowsMultipleUsers;
    }).add()).appendInherited(new KeyedCodec("HitboxType", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.hitboxType = o;
    }, blockType -> blockType.hitboxType, (blockType, parent) -> {
        blockType.hitboxType = parent.hitboxType;
    }).addValidator(BlockBoundingBoxes.VALIDATOR_CACHE.getValidator()).add()).appendInherited(new KeyedCodec("InteractionHitboxType", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.interactionHitboxType = o;
    }, blockType -> blockType.interactionHitboxType, (blockType, parent) -> {
        blockType.interactionHitboxType = parent.interactionHitboxType;
    }).addValidator(BlockBoundingBoxes.VALIDATOR_CACHE.getValidator()).add()).appendInherited(new KeyedCodec("InteractionHint", (Codec)Codec.STRING), (blockType, s) -> {
        blockType.interactionHint = s;
    }, blockType -> blockType.interactionHint, (blockType, parent) -> {
        blockType.interactionHint = parent.interactionHint;
    }).documentation("This property allows to specify custom text that will be displayed underneath the crosshair when the player aims at this block. The value of this property should be a reference to a translation. *{key}* will be replaced with the interaction input binding.").add()).appendInherited(new KeyedCodec("DamageToEntities", (Codec)Codec.INTEGER), (blockType, s) -> {
        blockType.damageToEntities = s;
    }, blockType -> blockType.damageToEntities, (blockType, parent) -> {
        blockType.damageToEntities = parent.damageToEntities;
    }).add()).appendInherited(new KeyedCodec("Interactions", (Codec)new EnumMapCodec(InteractionType.class, RootInteraction.CHILD_ASSET_CODEC)), (item, v) -> {
        item.interactions = MapUtil.combineUnmodifiable(item.interactions, v, () -> new EnumMap(InteractionType.class));
    }, item -> item.interactions, (item, parent) -> {
        item.interactions = parent.interactions;
    }).addValidator((Validator)RootInteraction.VALIDATOR_CACHE.getMapValueValidator()).metadata((Metadata)new UIEditorSectionStart("Interactions")).add()).appendInherited(new KeyedCodec("BlockSoundSetId", (Codec)Codec.STRING), (blockType, o) -> {
        blockType.blockSoundSetId = o;
    }, blockType -> blockType.blockSoundSetId, (blockType, parent) -> {
        blockType.blockSoundSetId = parent.blockSoundSetId;
    }).documentation("Sets the **BlockSoundSet** that will be used for this block for various events e.g. placement, breaking").addValidator(BlockSoundSet.VALIDATOR_CACHE.getValidator()).metadata((Metadata)new UIEditorSectionStart("Sounds")).add()).appendInherited(new KeyedCodec("AmbientSoundEventId", (Codec)Codec.STRING), (blockType, s) -> {
        blockType.ambientSoundEventId = s;
    }, blockType -> blockType.ambientSoundEventId, (blockType, parent) -> {
        blockType.ambientSoundEventId = parent.ambientSoundEventId;
    }).addValidator(SoundEvent.VALIDATOR_CACHE.getValidator()).addValidator((Validator)SoundEventValidators.MONO).addValidator((Validator)SoundEventValidators.LOOPING).documentation("A looping ambient sound event that emits from this block when placed in the world or held in-hand.").add()).appendInherited(new KeyedCodec("InteractionSoundEventId", (Codec)Codec.STRING), (blockType, s) -> {
        blockType.interactionSoundEventId = s;
    }, blockType -> blockType.interactionSoundEventId, (blockType, parent) -> {
        blockType.interactionSoundEventId = parent.interactionSoundEventId;
    }).addValidator(SoundEvent.VALIDATOR_CACHE.getValidator()).addValidator((Validator)SoundEventValidators.MONO).addValidator((Validator)SoundEventValidators.ONESHOT).documentation("A oneshot sound event that plays upon interaction with this block.").add()).appendInherited(new KeyedCodec("Looping", (Codec)Codec.BOOLEAN), (blockType, s) -> {
        blockType.isLooping = s;
    }, blockType -> blockType.isLooping, (blockType, parent) -> {
        blockType.isLooping = parent.isLooping;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MODELS})).add()).appendInherited(new KeyedCodec("SupportDropType", SupportDropType.CODEC), (blockType, o) -> {
        blockType.supportDropType = o;
    }, blockType -> blockType.supportDropType, (blockType, parent) -> {
        blockType.supportDropType = parent.supportDropType;
    }).metadata((Metadata)new UIEditorSectionStart("Support")).add()).appendInherited(new KeyedCodec("MaxSupportDistance", (Codec)Codec.INTEGER), (blockType, i) -> {
        blockType.maxSupportDistance = i;
    }, blockType -> blockType.maxSupportDistance, (blockType, parent) -> {
        blockType.maxSupportDistance = parent.maxSupportDistance;
    }).addValidator(Validators.range((Comparable)Integer.valueOf(0), (Comparable)Integer.valueOf(14))).add()).appendInherited(new KeyedCodec("SupportsRequiredFor", (Codec)new EnumCodec(BlockSupportsRequiredForType.class)), (blockType, o) -> {
        blockType.blockSupportsRequiredFor = o;
    }, blockType -> blockType.blockSupportsRequiredFor, (blockType, parent) -> {
        blockType.blockSupportsRequiredFor = parent.blockSupportsRequiredFor;
    }).addValidator(Validators.nonNull()).add()).appendInherited(new KeyedCodec("Support", (Codec)new MergedEnumMapCodec(BlockFace.class, MergedBlockFaces.class, MergedBlockFaces::getComponents, ArrayUtil::combine, (Codec)new ArrayCodec(RequiredBlockFaceSupport.CODEC, RequiredBlockFaceSupport[]::new))), (blockType, o) -> {
        blockType.support = o;
    }, blockType -> blockType.support, (blockType, parent) -> {
        blockType.support = parent.support;
    }).addValidator((LegacyValidator)RequiredBlockFaceSupportValidator.INSTANCE).documentation("A set of \"Required Support\" conditions. If met, the block won't fall off from block physics checks.\n*If this field is empty the block is automatically considered supported.*\n").add()).appendInherited(new KeyedCodec("Supporting", (Codec)new MergedEnumMapCodec(BlockFace.class, MergedBlockFaces.class, MergedBlockFaces::getComponents, ArrayUtil::combine, (Codec)new ArrayCodec(BlockFaceSupport.CODEC, BlockFaceSupport[]::new))), (blockType, o) -> {
        blockType.supporting = o;
    }, blockType -> blockType.supporting, (blockType, parent) -> {
        blockType.supporting = parent.supporting;
    }).add()).documentation("The counter-party to \"Support\". This block offers supporting faces which can match the face requirements of adjacent/nearby blocks.")).appendInherited(new KeyedCodec("IgnoreSupportWhenPlaced", (Codec)Codec.BOOLEAN), (o, i) -> {
        o.ignoreSupportWhenPlaced = i;
    }, o -> o.ignoreSupportWhenPlaced, (o, p) -> {
        o.ignoreSupportWhenPlaced = p.ignoreSupportWhenPlaced;
    }).documentation("Whether when this block is placed by a player that the support requirements should be ignored.").add()).append(new KeyedCodec("Aliases", (Codec)new ArrayCodec((Codec)Codec.STRING, String[]::new)), (blockType, o) -> {
        blockType.aliases = o;
    }, blockType -> blockType.aliases).documentation("Specifies the alternatives names (aliases) for a block type for use in command matching").add()).append(new KeyedCodec("Tint", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintUp = o;
        blockType.tintDown = o;
        blockType.tintNorth = o;
        blockType.tintSouth = o;
        blockType.tintWest = o;
        blockType.tintEast = o;
    }, blockType -> null).metadata((Metadata)new UIEditorSectionStart("Tint")).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintUp", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintUp = o;
    }, blockType -> blockType.tintUp, (blockType, parent) -> {
        blockType.tintUp = parent.tintUp;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintDown", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintDown = o;
    }, blockType -> blockType.tintDown, (blockType, parent) -> {
        blockType.tintDown = parent.tintDown;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintNorth", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintNorth = o;
    }, blockType -> blockType.tintNorth, (blockType, parent) -> {
        blockType.tintNorth = parent.tintNorth;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintSouth", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintSouth = o;
    }, blockType -> blockType.tintSouth, (blockType, parent) -> {
        blockType.tintSouth = parent.tintSouth;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintWest", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintWest = o;
    }, blockType -> blockType.tintWest, (blockType, parent) -> {
        blockType.tintWest = parent.tintWest;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("TintEast", ProtocolCodecs.COLOR_ARRAY), (blockType, o) -> {
        blockType.tintEast = o;
    }, blockType -> blockType.tintEast, (blockType, parent) -> {
        blockType.tintEast = parent.tintEast;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).append(new KeyedCodec("BiomeTint", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintUp = o;
        blockType.biomeTintDown = o;
        blockType.biomeTintNorth = o;
        blockType.biomeTintSouth = o;
        blockType.biomeTintWest = o;
        blockType.biomeTintEast = o;
    }, blockType -> null).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintUp", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintUp = o;
    }, blockType -> blockType.biomeTintUp, (blockType, parent) -> {
        blockType.biomeTintUp = parent.biomeTintUp;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintDown", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintDown = o;
    }, blockType -> blockType.biomeTintDown, (blockType, parent) -> {
        blockType.biomeTintDown = parent.biomeTintDown;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintNorth", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintNorth = o;
    }, blockType -> blockType.biomeTintNorth, (blockType, parent) -> {
        blockType.biomeTintNorth = parent.biomeTintNorth;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintSouth", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintSouth = o;
    }, blockType -> blockType.biomeTintSouth, (blockType, parent) -> {
        blockType.biomeTintSouth = parent.biomeTintSouth;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintWest", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintWest = o;
    }, blockType -> blockType.biomeTintWest, (blockType, parent) -> {
        blockType.biomeTintWest = parent.biomeTintWest;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("BiomeTintEast", (Codec)Codec.INTEGER), (blockType, o) -> {
        blockType.biomeTintEast = o;
    }, blockType -> blockType.biomeTintEast, (blockType, parent) -> {
        blockType.biomeTintEast = parent.biomeTintEast;
    }).metadata((Metadata)new UIRebuildCaches(new UIRebuildCaches.ClientCache[]{UIRebuildCaches.ClientCache.MAP_GEOMETRY})).add()).appendInherited(new KeyedCodec("State", StateData.CODEC), (blockType, s) -> {
        s.copyFrom(blockType.state);
        blockType.state = s;
    }, blockType -> blockType.state, (blockType, parent) -> {
        blockType.state = parent.state;
    }).metadata((Metadata)new UIEditorSectionStart("State")).metadata((Metadata)UIDefaultCollapsedState.UNCOLLAPSED).add()).appendInherited(new KeyedCodec("BlockEntity", (Codec)new StoredCodec(ChunkStore.HOLDER_CODEC_KEY)), (blockType, s) -> {
        blockType.blockEntity = s;
    }, blockType -> blockType.blockEntity, (blockType, parent) -> {
        blockType.blockEntity = parent.blockEntity;
    }).metadata((Metadata)new UIEditorSectionStart("Components")).metadata((Metadata)UIDefaultCollapsedState.UNCOLLAPSED).add()).appendInherited(new KeyedCodec("Rail", ProtocolCodecs.RAIL_CONFIG_CODEC), (o, v) -> {
        o.railConfig = v;
    }, o -> o.railConfig, (o, p) -> {
        o.railConfig = p.railConfig;
    }).add()).afterDecode(BlockType::processConfig)).build();
    public static final String[] EMPTY_ALIAS_LIST = new String[0];
    public static final ValidatorCache<String> VALIDATOR_CACHE;
    public static final String UNKNOWN_TEXTURE = "BlockTextures/Unknown.png";
    public static final ModelTexture[] UNKNOWN_CUSTOM_MODEL_TEXTURE;
    public static final BlockTextures[] UNKNOWN_BLOCK_TEXTURES;
    public static final Map<BlockFace, RequiredBlockFaceSupport[]> REQUIRED_BOTTOM_FACE_SUPPORT;
    public static final BlockFaceSupport[] BLOCK_FACE_SUPPORT_ALL_ARRAY;
    public static final Map<BlockFace, BlockFaceSupport[]> ALL_SUPPORTING_FACES;
    public static final ShaderType[] DEFAULT_SHADER_EFFECTS;
    public static final BlockType DEFAULT_BLOCK_TYPE;
    public static final ISectionPalette.KeySerializer KEY_SERIALIZER;
    public static final ToIntFunction<ByteBuf> KEY_DESERIALIZER;
    public static final String EMPTY_KEY = "Empty";
    public static final String UNKNOWN_KEY = "Unknown";
    public static final String DEBUG_CUBE_KEY = "Debug_Cube";
    public static final String DEBUG_MODEL_KEY = "Debug_Model";
    public static final int EMPTY_ID = 0;
    public static final BlockType EMPTY;
    public static final int UNKNOWN_ID = 1;
    public static final BlockType UNKNOWN;
    public static final int DEBUG_CUBE_ID = 2;
    public static final BlockType DEBUG_CUBE;
    public static final int DEBUG_MODEL_ID = 3;
    public static final BlockType DEBUG_MODEL;
    public static final String TECHNICAL_BLOCK_GROUP = "@Tech";
    private static AssetStore<String, BlockType, BlockTypeAssetMap<String, BlockType>> ASSET_STORE;
    protected AssetExtraInfo.Data data;
    protected String id;
    protected boolean unknown;
    protected String group;
    protected String blockListAssetId;
    protected String prefabListAssetId;
    protected String blockSoundSetId = "EMPTY";
    protected transient int blockSoundSetIndex = 0;
    protected ModelParticle[] particles;
    protected String blockParticleSetId;
    protected String blockBreakingDecalId;
    protected Color particleColor;
    protected TickProcedure tickProcedure;
    private RandomTickProcedure randomTickProcedure;
    protected ShaderType[] effect;
    protected BlockTypeTextures[] textures;
    protected String textureSideMask;
    @Nonnull
    protected ShadingMode cubeShadingMode = ShadingMode.Standard;
    @Nullable
    protected String customModel;
    @Nullable
    protected CustomModelTexture[] customModelTexture;
    protected float customModelScale = 1.0f;
    protected String customModelAnimation;
    @Nonnull
    protected DrawType drawType = DrawType.Cube;
    @Nonnull
    protected BlockMaterial material = BlockMaterial.Empty;
    @Nonnull
    protected Opacity opacity = Opacity.Solid;
    protected boolean requiresAlphaBlending;
    protected Color[] tintUp;
    protected Color[] tintDown;
    protected Color[] tintNorth;
    protected Color[] tintSouth;
    protected Color[] tintWest;
    protected Color[] tintEast;
    protected int biomeTintUp;
    protected int biomeTintDown;
    protected int biomeTintNorth;
    protected int biomeTintSouth;
    protected int biomeTintWest;
    protected int biomeTintEast;
    @Nonnull
    protected BlockSupportsRequiredForType blockSupportsRequiredFor = BlockSupportsRequiredForType.All;
    @Nonnull
    protected RandomRotation randomRotation = RandomRotation.None;
    @Nonnull
    protected VariantRotation variantRotation = VariantRotation.None;
    protected BlockFlipType flipType = BlockFlipType.SYMMETRIC;
    @Nonnull
    protected Rotation rotationYawPlacementOffset = Rotation.None;
    @Nullable
    protected RotatedMountPointsArray seats;
    @Nullable
    protected RotatedMountPointsArray beds;
    protected String transitionTexture;
    protected String[] transitionToGroups;
    protected String transitionToTag;
    protected String hitboxType = "Full";
    protected transient int hitboxTypeIndex = 0;
    @Nullable
    protected String interactionHitboxType;
    protected transient int interactionHitboxTypeIndex = Integer.MIN_VALUE;
    protected ColorLight light;
    protected BlockMovementSettings movementSettings = new BlockMovementSettings();
    protected BlockFlags flags = new BlockFlags(false, true);
    protected String interactionHint;
    protected boolean isTrigger;
    @Deprecated
    protected boolean isDoor;
    protected int damageToEntities;
    protected boolean allowsMultipleUsers = true;
    @Nullable
    protected ConnectedBlockRuleSet connectedBlockRuleSet;
    protected Bench bench;
    protected BlockGathering gathering;
    protected BlockPlacementSettings placementSettings;
    protected StateData state;
    protected String ambientSoundEventId;
    protected transient int ambientSoundEventIndex;
    protected String interactionSoundEventId;
    protected transient int interactionSoundEventIndex;
    protected boolean isLooping;
    protected Holder<ChunkStore> blockEntity;
    protected FarmingData farming;
    protected SupportDropType supportDropType = SupportDropType.BREAK;
    protected int maxSupportDistance;
    @Nullable
    protected Map<BlockFace, RequiredBlockFaceSupport[]> support;
    @Nullable
    protected transient Map<BlockFace, RequiredBlockFaceSupport[]>[] rotatedSupport;
    @Nullable
    protected Map<BlockFace, BlockFaceSupport[]> supporting;
    @Nullable
    protected transient Map<BlockFace, BlockFaceSupport[]>[] rotatedSupporting;
    protected boolean ignoreSupportWhenPlaced;
    protected Map<InteractionType, String> interactions = Collections.emptyMap();
    @Nullable
    protected RailConfig railConfig;
    @Nullable
    protected RailConfig[] rotatedRailConfig;
    protected String[] aliases = EMPTY_ALIAS_LIST;
    @Nullable
    private transient String defaultStateKey;
    @Nullable
    private transient SoftReference<com.hypixel.hytale.protocol.BlockType> cachedPacket;

    @Nullable
    public static BlockType fromString(@Nonnull String input) {
        return (BlockType)BlockType.getAssetMap().getAsset((Object)input);
    }

    public static AssetStore<String, BlockType, BlockTypeAssetMap<String, BlockType>> getAssetStore() {
        if (ASSET_STORE == null) {
            ASSET_STORE = AssetRegistry.getAssetStore(BlockType.class);
        }
        return ASSET_STORE;
    }

    public static BlockTypeAssetMap<String, BlockType> getAssetMap() {
        return (BlockTypeAssetMap)BlockType.getAssetStore().getAssetMap();
    }

    public BlockType() {
    }

    public BlockType(String id) {
        this.id = id;
    }

    public BlockType(@Nonnull BlockType other) {
        this.data = other.data;
        this.id = other.id;
        this.unknown = other.unknown;
        this.group = other.group;
        this.blockSoundSetId = other.blockSoundSetId;
        this.blockSoundSetIndex = other.blockSoundSetIndex;
        this.particles = other.particles;
        this.blockParticleSetId = other.blockParticleSetId;
        this.blockBreakingDecalId = other.blockBreakingDecalId;
        this.particleColor = other.particleColor;
        this.tickProcedure = other.tickProcedure;
        this.effect = other.effect;
        this.textures = other.textures;
        this.textureSideMask = other.textureSideMask;
        this.customModelTexture = other.customModelTexture;
        this.drawType = other.drawType;
        this.material = other.material;
        this.opacity = other.opacity;
        this.requiresAlphaBlending = other.requiresAlphaBlending;
        this.customModel = other.customModel;
        this.customModelScale = other.customModelScale;
        this.customModelAnimation = other.customModelAnimation;
        this.tintUp = other.tintUp;
        this.tintDown = other.tintDown;
        this.tintNorth = other.tintNorth;
        this.tintSouth = other.tintSouth;
        this.tintWest = other.tintWest;
        this.tintEast = other.tintEast;
        this.biomeTintUp = other.biomeTintUp;
        this.biomeTintDown = other.biomeTintDown;
        this.biomeTintNorth = other.biomeTintNorth;
        this.biomeTintSouth = other.biomeTintSouth;
        this.biomeTintWest = other.biomeTintWest;
        this.biomeTintEast = other.biomeTintEast;
        this.randomRotation = other.randomRotation;
        this.variantRotation = other.variantRotation;
        this.flipType = other.flipType;
        this.rotationYawPlacementOffset = other.rotationYawPlacementOffset;
        this.seats = other.seats;
        this.transitionTexture = other.transitionTexture;
        this.transitionToGroups = other.transitionToGroups;
        this.transitionToTag = other.transitionToTag;
        this.hitboxType = other.hitboxType;
        this.hitboxTypeIndex = other.hitboxTypeIndex;
        this.interactionHitboxType = other.interactionHitboxType;
        this.interactionHitboxTypeIndex = other.interactionHitboxTypeIndex;
        this.light = other.light;
        this.movementSettings = other.movementSettings;
        this.flags = other.flags;
        this.interactionHint = other.interactionHint;
        this.isTrigger = other.isTrigger;
        this.damageToEntities = other.damageToEntities;
        this.bench = other.bench;
        this.gathering = other.gathering;
        this.placementSettings = other.placementSettings;
        this.state = other.state;
        this.blockEntity = other.blockEntity;
        this.farming = other.farming;
        this.supportDropType = other.supportDropType;
        this.maxSupportDistance = other.maxSupportDistance;
        this.support = other.support;
        this.supporting = other.supporting;
        this.cubeShadingMode = other.cubeShadingMode;
        this.allowsMultipleUsers = other.allowsMultipleUsers;
        this.interactions = other.interactions;
        this.ambientSoundEventId = other.ambientSoundEventId;
        this.ambientSoundEventIndex = other.ambientSoundEventIndex;
        this.interactionSoundEventId = other.interactionSoundEventId;
        this.interactionSoundEventIndex = other.interactionSoundEventIndex;
        this.isLooping = other.isLooping;
        this.isDoor = other.isDoor;
        this.blockSupportsRequiredFor = other.blockSupportsRequiredFor;
        this.connectedBlockRuleSet = other.connectedBlockRuleSet;
        this.railConfig = other.railConfig;
        this.ignoreSupportWhenPlaced = other.ignoreSupportWhenPlaced;
    }

    /*
     * WARNING - void declaration
     */
    @Override
    @Nonnull
    public com.hypixel.hytale.protocol.BlockType toPacket() {
        IntSet tags;
        Object[] texturePackets;
        int i;
        com.hypixel.hytale.protocol.BlockType cached;
        com.hypixel.hytale.protocol.BlockType blockType = cached = this.cachedPacket == null ? null : this.cachedPacket.get();
        if (cached != null) {
            return cached;
        }
        BlockTypeAssetMap<String, BlockType> blockTypeAssetMap = BlockType.getAssetMap();
        com.hypixel.hytale.protocol.BlockType packet = new com.hypixel.hytale.protocol.BlockType();
        packet.name = this.id;
        Item item = this.getItem();
        if (item != null) {
            packet.item = item.getId();
        }
        packet.unknown = this.unknown;
        if (this.group != null) {
            packet.group = BlockType.getAssetMap().getGroupId(this.group);
        }
        packet.blockSoundSetIndex = this.blockSoundSetIndex;
        packet.blockParticleSetId = this.blockParticleSetId;
        packet.blockBreakingDecalId = this.blockBreakingDecalId;
        packet.particleColor = this.particleColor;
        if (this.support != null) {
            Object2ObjectOpenHashMap supportMap = new Object2ObjectOpenHashMap();
            for (Map.Entry<BlockFace, NetworkSerializable<com.hypixel.hytale.protocol.RequiredBlockFaceSupport>[]> entry : this.support.entrySet()) {
                RequiredBlockFaceSupport[] supports = (RequiredBlockFaceSupport[])entry.getValue();
                com.hypixel.hytale.protocol.RequiredBlockFaceSupport[] requiredBlockFaceSupportArray = new com.hypixel.hytale.protocol.RequiredBlockFaceSupport[supports.length];
                for (i = 0; i < supports.length; ++i) {
                    requiredBlockFaceSupportArray[i] = supports[i].toPacket();
                }
                supportMap.put((Object)entry.getKey().toProtocolBlockNeighbor(), (Object)requiredBlockFaceSupportArray);
            }
            packet.support = supportMap;
        }
        if (this.supporting != null) {
            Object2ObjectOpenHashMap supportingMap = new Object2ObjectOpenHashMap();
            for (Map.Entry<BlockFace, NetworkSerializable<com.hypixel.hytale.protocol.RequiredBlockFaceSupport>[]> entry : this.supporting.entrySet()) {
                BlockFaceSupport[] blockFaceSupports = (BlockFaceSupport[])entry.getValue();
                com.hypixel.hytale.protocol.BlockFaceSupport[] blockFaceSupportArray = new com.hypixel.hytale.protocol.BlockFaceSupport[blockFaceSupports.length];
                for (i = 0; i < blockFaceSupports.length; ++i) {
                    blockFaceSupportArray[i] = blockFaceSupports[i].toPacket();
                }
                supportingMap.put((Object)entry.getKey().toProtocolBlockNeighbor(), (Object)blockFaceSupportArray);
            }
            packet.supporting = supportingMap;
        }
        packet.blockSupportsRequiredFor = switch (this.blockSupportsRequiredFor) {
            default -> throw new MatchException(null, null);
            case BlockSupportsRequiredForType.Any -> com.hypixel.hytale.protocol.BlockSupportsRequiredForType.Any;
            case BlockSupportsRequiredForType.All -> com.hypixel.hytale.protocol.BlockSupportsRequiredForType.All;
        };
        packet.maxSupportDistance = this.maxSupportDistance;
        packet.shaderEffect = this.effect != null && this.effect.length > 0 ? this.effect : DEFAULT_SHADER_EFFECTS;
        if (this.textures != null && this.textures.length > 0) {
            void var7_19;
            int totalWeight = 0;
            for (Iterator<Map.Entry<BlockFace, NetworkSerializable<com.hypixel.hytale.protocol.RequiredBlockFaceSupport>[]>> iterator : this.textures) {
                totalWeight = (int)((float)totalWeight + ((BlockTypeTextures)((Object)iterator)).getWeight());
            }
            texturePackets = new BlockTextures[this.textures.length];
            boolean bl = false;
            while (var7_19 < this.textures.length) {
                texturePackets[var7_19] = this.textures[var7_19].toPacket(totalWeight);
                ++var7_19;
            }
            packet.cubeTextures = texturePackets;
        } else {
            packet.cubeTextures = UNKNOWN_BLOCK_TEXTURES;
        }
        packet.cubeSideMaskTexture = this.textureSideMask;
        packet.cubeShadingMode = this.cubeShadingMode;
        if (this.customModelTexture != null && this.customModelTexture.length > 0) {
            void var7_22;
            int totalWeight = 0;
            for (CustomModelTexture customModelTexture : this.customModelTexture) {
                totalWeight += customModelTexture.getWeight();
            }
            texturePackets = new ModelTexture[this.customModelTexture.length];
            boolean bl = false;
            while (var7_22 < this.customModelTexture.length) {
                texturePackets[var7_22] = this.customModelTexture[var7_22].toPacket(totalWeight);
                ++var7_22;
            }
            packet.modelTexture = texturePackets;
        } else {
            packet.modelTexture = UNKNOWN_CUSTOM_MODEL_TEXTURE;
        }
        packet.drawType = this.drawType;
        packet.requiresAlphaBlending = this.requiresAlphaBlending;
        if (this.customModel != null) {
            packet.model = this.customModel;
        }
        packet.modelScale = this.customModelScale;
        if (this.customModelAnimation != null) {
            packet.modelAnimation = this.customModelAnimation;
        }
        packet.tint = new Tint();
        packet.tint.top = this.tintUp != null && this.tintUp.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintUp[0]) : -1;
        packet.tint.bottom = this.tintDown != null && this.tintDown.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintDown[0]) : -1;
        packet.tint.back = this.tintNorth != null && this.tintNorth.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintNorth[0]) : -1;
        packet.tint.front = this.tintSouth != null && this.tintSouth.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintSouth[0]) : -1;
        packet.tint.left = this.tintWest != null && this.tintWest.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintWest[0]) : -1;
        packet.tint.right = this.tintEast != null && this.tintEast.length > 0 ? ColorParseUtil.colorToARGBInt(this.tintEast[0]) : -1;
        packet.biomeTint = new Tint(this.biomeTintUp, this.biomeTintDown, this.biomeTintSouth, this.biomeTintNorth, this.biomeTintWest, this.biomeTintEast);
        packet.variantRotation = this.variantRotation.toPacket();
        packet.randomRotation = this.randomRotation;
        packet.rotationYawPlacementOffset = this.rotationYawPlacementOffset.toPacket();
        packet.opacity = this.opacity;
        if (this.transitionTexture != null) {
            packet.transitionTexture = this.transitionTexture;
        }
        if (this.transitionToGroups != null && this.transitionToGroups.length > 0) {
            int[] arr = new int[this.transitionToGroups.length];
            for (int i3 = 0; i3 < this.transitionToGroups.length; ++i3) {
                arr[i3] = blockTypeAssetMap.getGroupId(this.transitionToGroups[i3]);
            }
            packet.transitionToGroups = arr;
        }
        packet.transitionToTag = this.transitionToTag != null ? AssetRegistry.getOrCreateTagIndex((String)this.transitionToTag) : Integer.MIN_VALUE;
        packet.material = this.material;
        packet.hitbox = this.hitboxTypeIndex;
        packet.interactionHitbox = this.interactionHitboxTypeIndex;
        packet.light = this.light;
        packet.movementSettings = this.movementSettings.toPacket();
        packet.flags = this.flags;
        packet.interactionHint = this.interactionHint;
        if (this.gathering != null) {
            packet.gathering = this.gathering.toPacket();
        }
        if (this.placementSettings != null) {
            packet.placementSettings = this.placementSettings.toPacket();
        }
        packet.looping = this.isLooping;
        packet.ambientSoundEventIndex = this.ambientSoundEventIndex;
        if (this.particles != null && this.particles.length > 0) {
            packet.particles = new com.hypixel.hytale.protocol.ModelParticle[this.particles.length];
            for (int i4 = 0; i4 < this.particles.length; ++i4) {
                packet.particles[i4] = this.particles[i4].toPacket();
            }
        }
        Object2IntOpenHashMap interactionMap = new Object2IntOpenHashMap();
        for (Map.Entry<InteractionType, String> entry : this.interactions.entrySet()) {
            interactionMap.put((Object)entry.getKey(), RootInteraction.getRootInteractionIdOrUnknown(entry.getValue()));
        }
        packet.interactions = interactionMap;
        if (this.state != null) {
            packet.states = this.state.toPacket(this);
            String def = this.getBlockKeyForState("default");
            if (def != null) {
                packet.states.put("default", BlockType.getAssetMap().getIndex((Object)def));
            }
        }
        if (this.data != null && (tags = this.data.getExpandedTagIndexes()) != null) {
            packet.tagIndexes = tags.toIntArray();
        }
        packet.rail = this.railConfig;
        packet.ignoreSupportWhenPlaced = this.ignoreSupportWhenPlaced;
        if (this.bench != null) {
            packet.bench = this.bench.toPacket();
        }
        if (this.connectedBlockRuleSet != null) {
            packet.connectedBlockRuleSet = this.connectedBlockRuleSet.toPacket(blockTypeAssetMap);
        }
        this.cachedPacket = new SoftReference<com.hypixel.hytale.protocol.BlockType>(packet);
        return packet;
    }

    public String getId() {
        return this.id;
    }

    public AssetExtraInfo.Data getData() {
        return this.data;
    }

    @Nullable
    public Item getItem() {
        if (this.data == null) {
            return null;
        }
        String itemKey = (String)this.data.getContainerKey(Item.class);
        if (itemKey == null) {
            return null;
        }
        return (Item)Item.getAssetMap().getAsset((Object)itemKey);
    }

    public boolean isState() {
        return this.getStateForBlock(this.id) != null;
    }

    @Nullable
    public BlockType getBlockForState(@Nonnull String state) {
        String key = this.getBlockKeyForState(state);
        if (key == null) {
            return null;
        }
        return (BlockType)BlockType.getAssetMap().getAsset((Object)key);
    }

    @Nullable
    public String getBlockKeyForState(@Nonnull String state) {
        String key = state.equals("default") ? this.getDefaultStateKey() : (this.state != null ? this.state.getBlockForState(state) : null);
        return key;
    }

    public String getDefaultStateKey() {
        if (this.defaultStateKey == null) {
            this.defaultStateKey = (String)this.data.getContainerKey(BlockType.class);
        }
        return this.defaultStateKey;
    }

    @Nullable
    public String getStateForBlock(@Nonnull BlockType blockType) {
        return this.getStateForBlock(blockType.getId());
    }

    @Nullable
    public String getStateForBlock(@Nonnull String blockTypeKey) {
        return this.state != null ? this.state.getStateForBlock(blockTypeKey) : null;
    }

    public boolean isUnknown() {
        return this.unknown;
    }

    public String getGroup() {
        return this.group;
    }

    public String getBlockSoundSetId() {
        return this.blockSoundSetId;
    }

    public int getBlockSoundSetIndex() {
        return this.blockSoundSetIndex;
    }

    public ModelParticle[] getParticles() {
        return this.particles;
    }

    public String getBlockParticleSetId() {
        return this.blockParticleSetId;
    }

    public String getBlockBreakingDecalId() {
        return this.blockBreakingDecalId;
    }

    public Color getParticleColor() {
        return this.particleColor;
    }

    public TickProcedure getTickProcedure() {
        return this.tickProcedure;
    }

    public RandomTickProcedure getRandomTickProcedure() {
        return this.randomTickProcedure;
    }

    public ShaderType[] getEffect() {
        return this.effect;
    }

    public BlockTypeTextures[] getTextures() {
        return this.textures;
    }

    public String getTextureSideMask() {
        return this.textureSideMask;
    }

    @Nullable
    public CustomModelTexture[] getCustomModelTexture() {
        return this.customModelTexture;
    }

    public DrawType getDrawType() {
        return this.drawType;
    }

    public BlockMaterial getMaterial() {
        return this.material;
    }

    public Opacity getOpacity() {
        return this.opacity;
    }

    @Nullable
    public String getCustomModel() {
        return this.customModel;
    }

    public float getCustomModelScale() {
        return this.customModelScale;
    }

    public String getCustomModelAnimation() {
        return this.customModelAnimation;
    }

    public Color[] getTintUp() {
        return this.tintUp;
    }

    public Color[] getTintDown() {
        return this.tintDown;
    }

    public Color[] getTintNorth() {
        return this.tintNorth;
    }

    public Color[] getTintSouth() {
        return this.tintSouth;
    }

    public Color[] getTintWest() {
        return this.tintWest;
    }

    public Color[] getTintEast() {
        return this.tintEast;
    }

    public int getBiomeTintUp() {
        return this.biomeTintUp;
    }

    public int getBiomeTintDown() {
        return this.biomeTintDown;
    }

    public int getBiomeTintNorth() {
        return this.biomeTintNorth;
    }

    public int getBiomeTintSouth() {
        return this.biomeTintSouth;
    }

    public int getBiomeTintWest() {
        return this.biomeTintWest;
    }

    public int getBiomeTintEast() {
        return this.biomeTintEast;
    }

    @Nullable
    public ConnectedBlockRuleSet getConnectedBlockRuleSet() {
        return this.connectedBlockRuleSet;
    }

    public BlockSupportsRequiredForType getBlockSupportsRequiredFor() {
        return this.blockSupportsRequiredFor;
    }

    public RandomRotation getRandomRotation() {
        return this.randomRotation;
    }

    @Nonnull
    public VariantRotation getVariantRotation() {
        return this.variantRotation;
    }

    public BlockFlipType getFlipType() {
        return this.flipType;
    }

    public Rotation getRotationYawPlacementOffset() {
        return this.rotationYawPlacementOffset;
    }

    @Nullable
    public RotatedMountPointsArray getSeats() {
        return this.seats;
    }

    @Nullable
    public RotatedMountPointsArray getBeds() {
        return this.beds;
    }

    public String getTransitionTexture() {
        return this.transitionTexture;
    }

    public String[] getTransitionToGroups() {
        return this.transitionToGroups;
    }

    public String getBlockListAssetId() {
        return this.blockListAssetId;
    }

    public String getPrefabListAssetId() {
        return this.prefabListAssetId;
    }

    public String getHitboxType() {
        return this.hitboxType;
    }

    public int getHitboxTypeIndex() {
        return this.hitboxTypeIndex;
    }

    @Nullable
    public String getInteractionHitboxType() {
        return this.interactionHitboxType;
    }

    public int getInteractionHitboxTypeIndex() {
        return this.interactionHitboxTypeIndex;
    }

    public ColorLight getLight() {
        return this.light;
    }

    public BlockMovementSettings getMovementSettings() {
        return this.movementSettings;
    }

    public BlockFlags getFlags() {
        return this.flags;
    }

    public String getInteractionHint() {
        return this.interactionHint;
    }

    public boolean isTrigger() {
        return this.isTrigger;
    }

    public int getDamageToEntities() {
        return this.damageToEntities;
    }

    public Bench getBench() {
        return this.bench;
    }

    public BlockGathering getGathering() {
        return this.gathering;
    }

    public BlockPlacementSettings getPlacementSettings() {
        return this.placementSettings;
    }

    public StateData getState() {
        return this.state;
    }

    public Holder<ChunkStore> getBlockEntity() {
        return this.blockEntity;
    }

    public String getAmbientSoundEventId() {
        return this.ambientSoundEventId;
    }

    public int getAmbientSoundEventIndex() {
        return this.ambientSoundEventIndex;
    }

    public String getInteractionSoundEventId() {
        return this.interactionSoundEventId;
    }

    public int getInteractionSoundEventIndex() {
        return this.interactionSoundEventIndex;
    }

    public boolean isLooping() {
        return this.isLooping;
    }

    public FarmingData getFarming() {
        return this.farming;
    }

    public SupportDropType getSupportDropType() {
        return this.supportDropType;
    }

    public int getMaxSupportDistance() {
        return this.maxSupportDistance;
    }

    public boolean isFullySupportive() {
        return this.supporting == ALL_SUPPORTING_FACES;
    }

    @Nullable
    public Map<BlockFace, RequiredBlockFaceSupport[]> getSupport(int rotationIndex) {
        Map<BlockFace, RequiredBlockFaceSupport[]> rotatedSupportArray;
        if (this.support == null || rotationIndex == 0) {
            return this.support;
        }
        if (this.rotatedSupport == null) {
            this.rotatedSupport = new Map[RotationTuple.VALUES.length];
        }
        if ((rotatedSupportArray = this.rotatedSupport[rotationIndex]) == null) {
            RotationTuple rotation = RotationTuple.get(rotationIndex);
            EnumMap<BlockFace, List> rotatedSupport = new EnumMap<BlockFace, List>(BlockFace.class);
            for (Map.Entry<BlockFace, RequiredBlockFaceSupport[]> entry : this.support.entrySet()) {
                BlockFace blockFace = entry.getKey();
                RequiredBlockFaceSupport[] requiredBlockFaceSupports = entry.getValue();
                BlockFace rotatedBlockFace = BlockFace.rotate(blockFace, rotation.yaw(), rotation.pitch(), rotation.roll());
                for (RequiredBlockFaceSupport requiredBlockFaceSupport : requiredBlockFaceSupports) {
                    if (requiredBlockFaceSupport.isRotated()) {
                        RequiredBlockFaceSupport rotatedRequiredBlockFaceSupport = RequiredBlockFaceSupport.rotate(requiredBlockFaceSupport, rotation.yaw(), rotation.pitch(), rotation.roll());
                        rotatedSupport.computeIfAbsent(rotatedBlockFace, k -> new ObjectArrayList()).add(rotatedRequiredBlockFaceSupport);
                        continue;
                    }
                    rotatedSupport.computeIfAbsent(blockFace, k -> new ObjectArrayList()).add(requiredBlockFaceSupport);
                }
            }
            rotatedSupportArray = new EnumMap<BlockFace, RequiredBlockFaceSupport[]>(BlockFace.class);
            for (Map.Entry<BlockFace, Object> entry : rotatedSupport.entrySet()) {
                rotatedSupportArray.put(entry.getKey(), (RequiredBlockFaceSupport[])((List)entry.getValue()).toArray(RequiredBlockFaceSupport[]::new));
            }
            this.rotatedSupport[rotationIndex] = rotatedSupportArray;
        }
        return rotatedSupportArray;
    }

    @Nullable
    public Map<BlockFace, BlockFaceSupport[]> getSupporting(int rotationIndex) {
        Map<BlockFace, BlockFaceSupport[]> rotatedSupportingArray;
        if (this.supporting == null || rotationIndex == 0) {
            return this.supporting;
        }
        if (this.rotatedSupporting == null) {
            this.rotatedSupporting = new Map[RotationTuple.VALUES.length];
        }
        if ((rotatedSupportingArray = this.rotatedSupporting[rotationIndex]) == null) {
            RotationTuple rotation = RotationTuple.get(rotationIndex);
            if (this.isFullySupportive()) {
                rotatedSupportingArray = ALL_SUPPORTING_FACES;
            } else {
                EnumMap<BlockFace, List> rotatedSupporting = new EnumMap<BlockFace, List>(BlockFace.class);
                for (Map.Entry<BlockFace, BlockFaceSupport[]> entry : this.supporting.entrySet()) {
                    BlockFace blockFace = entry.getKey();
                    BlockFaceSupport[] blockFaceSupports = entry.getValue();
                    BlockFace rotatedBlockFace = BlockFace.rotate(blockFace, rotation.yaw(), rotation.pitch(), rotation.roll());
                    for (BlockFaceSupport blockFaceSupport : blockFaceSupports) {
                        BlockFaceSupport rotatedBlockFaceSupport = BlockFaceSupport.rotate(blockFaceSupport, rotation.yaw(), rotation.pitch(), rotation.roll());
                        rotatedSupporting.computeIfAbsent(rotatedBlockFace, k -> new ObjectArrayList()).add(rotatedBlockFaceSupport);
                    }
                }
                rotatedSupportingArray = new EnumMap<BlockFace, BlockFaceSupport[]>(BlockFace.class);
                for (Map.Entry<BlockFace, Object> entry : rotatedSupporting.entrySet()) {
                    rotatedSupportingArray.put(entry.getKey(), (BlockFaceSupport[])((List)entry.getValue()).toArray(BlockFaceSupport[]::new));
                }
            }
            this.rotatedSupporting[rotationIndex] = rotatedSupportingArray;
        }
        return rotatedSupportingArray;
    }

    public boolean hasSupport() {
        return this.support != null && !this.support.isEmpty() || this.maxSupportDistance > 0;
    }

    public boolean isAllowsMultipleUsers() {
        return this.allowsMultipleUsers;
    }

    public Map<InteractionType, String> getInteractions() {
        return this.interactions;
    }

    @Nullable
    public RailConfig getRailConfig(int rotationIndex) {
        RailConfig rotatedRail;
        if (this.railConfig == null || rotationIndex == 0) {
            return this.railConfig;
        }
        if (this.rotatedRailConfig == null) {
            this.rotatedRailConfig = new RailConfig[RotationTuple.VALUES.length];
        }
        if ((rotatedRail = this.rotatedRailConfig[rotationIndex]) == null) {
            RotationTuple rotation = RotationTuple.get(rotationIndex);
            rotatedRail = this.railConfig.clone();
            for (RailPoint p : rotatedRail.points) {
                Vector3f hyPoint = new Vector3f(p.point.x - 0.5f, p.point.y - 0.5f, p.point.z - 0.5f);
                hyPoint = Rotation.rotate(hyPoint, rotation.yaw(), rotation.pitch(), rotation.roll());
                p.point.x = hyPoint.x + 0.5f;
                p.point.y = hyPoint.y + 0.5f;
                p.point.z = hyPoint.z + 0.5f;
                Vector3f hyNormal = new Vector3f(p.normal.x, p.normal.y, p.normal.z);
                hyNormal = Rotation.rotate(hyNormal, rotation.yaw(), rotation.pitch(), rotation.roll());
                p.normal.x = hyNormal.x;
                p.normal.y = hyNormal.y;
                p.normal.z = hyNormal.z;
            }
            this.rotatedRailConfig[rotationIndex] = rotatedRail;
        }
        return rotatedRail;
    }

    @Deprecated
    public boolean isDoor() {
        return this.isDoor;
    }

    public boolean shouldIgnoreSupportWhenPlaced() {
        return this.ignoreSupportWhenPlaced;
    }

    public boolean canBePlacedAsDeco() {
        return this.ignoreSupportWhenPlaced || this.gathering != null && this.gathering.shouldUseDefaultDropWhenPlaced();
    }

    protected void processConfig() {
        if (this.bench != null) {
            if (this.state == null && this.bench.getType() == BenchType.Processing) {
                this.state = new StateData("processingBench");
            }
            this.flags.isUsable = true;
            if (this.interactionHint == null) {
                this.interactionHint = "server.interactionHints.open";
            }
        } else if (this.state != null && ("container".equalsIgnoreCase(this.state.getId()) || "Door".equalsIgnoreCase(this.state.getId()))) {
            this.flags.isUsable = true;
            if (this.interactionHint == null) {
                this.interactionHint = "server.interactionHints.open";
            }
        } else if (this.gathering != null && this.gathering.isHarvestable()) {
            this.flags.isUsable = true;
            if (this.interactionHint == null) {
                this.interactionHint = "server.interactionHints.gather";
            }
        } else if (this.seats != null && this.seats.size() > 0 && this.interactionHint == null) {
            this.interactionHint = "server.interactionHints.sit";
        }
        if (this.interactions.containsKey((Object)InteractionType.Use)) {
            this.flags.isUsable = true;
            if (this.interactionHint == null) {
                this.interactionHint = "server.interactionHints.generic";
            }
        }
        if (this.flags.isUsable && this.interactionHint == null) {
            this.interactionHint = "server.interactionHints.generic";
        }
        if (this.ambientSoundEventId != null) {
            this.ambientSoundEventIndex = SoundEvent.getAssetMap().getIndex((Object)this.ambientSoundEventId);
        }
        if (this.interactionSoundEventId != null) {
            this.interactionSoundEventIndex = SoundEvent.getAssetMap().getIndex((Object)this.interactionSoundEventId);
        }
        if (this.support == null && this.material == BlockMaterial.Empty && !TECHNICAL_BLOCK_GROUP.equals(this.group)) {
            this.support = REQUIRED_BOTTOM_FACE_SUPPORT;
        }
        if (this.supporting == null && (this.drawType == DrawType.Cube || this.drawType == DrawType.CubeWithModel || this.drawType == DrawType.GizmoCube) && this.material == BlockMaterial.Solid) {
            this.supporting = ALL_SUPPORTING_FACES;
        } else if (this.supporting == null) {
            this.supporting = Collections.emptyMap();
        }
        int n = this.hitboxTypeIndex = this.hitboxType.equals("Full") ? 0 : BlockBoundingBoxes.getAssetMap().getIndex((Object)this.hitboxType);
        if (this.hitboxTypeIndex == Integer.MIN_VALUE) {
            HytaleLogger.getLogger().at(Level.WARNING).log("Unknown hitbox '%s' for block '%s', using default", (Object)this.hitboxType, (Object)this.getId());
            this.hitboxTypeIndex = 0;
        }
        if (this.interactionHitboxType != null) {
            int n2 = this.interactionHitboxTypeIndex = this.interactionHitboxType.equals("Full") ? 0 : BlockBoundingBoxes.getAssetMap().getIndex((Object)this.interactionHitboxType);
            if (this.interactionHitboxTypeIndex == Integer.MIN_VALUE) {
                HytaleLogger.getLogger().at(Level.WARNING).log("Unknown interaction hitbox '%s' for block '%s', using collision hitbox", (Object)this.interactionHitboxType, (Object)this.getId());
                this.interactionHitboxTypeIndex = this.hitboxTypeIndex;
            }
        }
        int n3 = this.blockSoundSetIndex = this.blockSoundSetId.equals("EMPTY") ? 0 : BlockSoundSet.getAssetMap().getIndex((Object)this.blockSoundSetId);
        if (this.blockSoundSetIndex == Integer.MIN_VALUE) {
            HytaleLogger.getLogger().at(Level.WARNING).log("Unknown block sound set '%s' for block '%s', using empty", (Object)this.blockSoundSetId, (Object)this.getId());
            this.blockSoundSetIndex = 0;
        }
        for (InteractionType type : this.interactions.keySet()) {
            if (!InteractionTypeUtils.isCollisionType(type)) continue;
            this.isTrigger = true;
            break;
        }
        if (this.bench != null && !this.interactions.containsKey((Object)InteractionType.Use)) {
            EnumMap<InteractionType, String> interactions = this.interactions.isEmpty() ? new EnumMap<InteractionType, String>(InteractionType.class) : new EnumMap<InteractionType, String>(this.interactions);
            RootInteraction rootInteraction = this.bench.getRootInteraction();
            if (rootInteraction != null) {
                interactions.put(InteractionType.Use, rootInteraction.getId());
            }
            this.interactions = Collections.unmodifiableMap(interactions);
        }
    }

    @Nonnull
    public static BlockType getUnknownFor(String blockTypeKey) {
        return UNKNOWN.clone(blockTypeKey);
    }

    public void getBlockCenter(int rotationIndex, @Nonnull Vector3d outCenter) {
        BlockBoundingBoxes hitboxAsset = (BlockBoundingBoxes)BlockBoundingBoxes.getAssetMap().getAsset(this.hitboxTypeIndex);
        if (hitboxAsset == null) {
            throw new IllegalStateException("Unknown hitbox: " + this.hitboxType);
        }
        BlockBoundingBoxes.RotatedVariantBoxes rotatedHitbox = hitboxAsset.get(rotationIndex);
        Box boundingBox = rotatedHitbox.getBoundingBox();
        outCenter.assign(boundingBox.middleX(), boundingBox.middleY(), boundingBox.middleZ());
    }

    @Nonnull
    public String toString() {
        return "BlockType{id=" + this.id + ", unknown=" + this.unknown + ", group='" + this.group + "', blockSoundSetId='" + this.blockSoundSetId + "', blockSoundSetIndex=" + this.blockSoundSetIndex + ", particles=" + Arrays.toString(this.particles) + ", blockParticleSetId='" + this.blockParticleSetId + "', blockBreakingDecalId='" + this.blockBreakingDecalId + "', particleColor=" + String.valueOf(this.particleColor) + ", effect=" + Arrays.toString((Object[])this.effect) + ", textures=" + Arrays.toString(this.textures) + ", textureSideMask='" + this.textureSideMask + "', cubeShadingMode=" + String.valueOf((Object)this.cubeShadingMode) + ", customModel='" + this.customModel + "', customModelTexture=" + Arrays.toString(this.customModelTexture) + ", customModelScale=" + this.customModelScale + ", customModelAnimation='" + this.customModelAnimation + "', drawType=" + String.valueOf((Object)this.drawType) + ", material=" + String.valueOf((Object)this.material) + ", opacity=" + String.valueOf((Object)this.opacity) + ", requiresAlphaBlending=" + this.requiresAlphaBlending + ", tickProcedure" + String.valueOf(this.tickProcedure) + ", tintUp=" + Arrays.toString(this.tintUp) + ", tintDown=" + Arrays.toString(this.tintDown) + ", tintNorth=" + Arrays.toString(this.tintNorth) + ", tintSouth=" + Arrays.toString(this.tintSouth) + ", tintWest=" + Arrays.toString(this.tintWest) + ", tintEast=" + Arrays.toString(this.tintEast) + ", biomeTintUp=" + this.biomeTintUp + ", biomeTintDown=" + this.biomeTintDown + ", biomeTintNorth=" + this.biomeTintNorth + ", biomeTintSouth=" + this.biomeTintSouth + ", biomeTintWest=" + this.biomeTintWest + ", biomeTintEast=" + this.biomeTintEast + ", randomRotation=" + String.valueOf((Object)this.randomRotation) + ", variantRotation=" + String.valueOf(this.variantRotation) + ", flipType=" + String.valueOf((Object)this.flipType) + ", rotationYawPlacementOffset=" + String.valueOf(this.rotationYawPlacementOffset) + ", transitionTexture='" + this.transitionTexture + "', transitionToGroups=" + Arrays.toString(this.transitionToGroups) + ", hitboxType='" + this.hitboxType + "', hitboxTypeIndex=" + this.hitboxTypeIndex + ", interactionHitboxType='" + this.interactionHitboxType + "', interactionHitboxTypeIndex=" + this.interactionHitboxTypeIndex + ", light=" + String.valueOf(this.light) + ", movementSettings=" + String.valueOf(this.movementSettings) + ", flags=" + String.valueOf(this.flags) + ", interactionHint='" + this.interactionHint + "', isTrigger=" + this.isTrigger + ", damageToEntities=" + this.damageToEntities + ", allowsMultipleUsers=" + this.allowsMultipleUsers + ", bench=" + String.valueOf(this.bench) + ", gathering=" + String.valueOf(this.gathering) + ", placementSettings=" + String.valueOf(this.placementSettings) + ", state=" + String.valueOf(this.state) + ", ambientSoundEventId='" + this.ambientSoundEventId + "', ambientSoundEventIndex='" + this.ambientSoundEventIndex + "', interactionSoundEventId='" + this.interactionSoundEventId + "', interactionSoundEventIndex='" + this.interactionSoundEventIndex + "', isLooping=" + this.isLooping + ", farming=" + String.valueOf(this.farming) + ", supportDropType=" + String.valueOf((Object)this.supportDropType) + ", maxSupportDistance=" + this.maxSupportDistance + ", support=" + String.valueOf(this.support) + ", supporting=" + String.valueOf(this.supporting) + ", interactions=" + String.valueOf(this.interactions) + ", railConfig=" + String.valueOf(this.railConfig) + "}";
    }

    @Nonnull
    public BlockType clone(String newKey) {
        if (this.id != null && this.id.equals(newKey)) {
            return this;
        }
        BlockType blockType = new BlockType(this);
        blockType.id = newKey;
        blockType.cachedPacket = null;
        return blockType;
    }

    public static int getBlockIdOrUnknown(@Nonnull String blockTypeKey, String message, Object ... params) {
        return BlockType.getBlockIdOrUnknown(BlockType.getAssetMap(), blockTypeKey, message, params);
    }

    public static int getBlockIdOrUnknown(@Nonnull BlockTypeAssetMap<String, BlockType> assetMap, @Nonnull String blockTypeKey, String message, Object ... params) {
        int blockId = assetMap.getIndex((Object)blockTypeKey);
        if (blockId == Integer.MIN_VALUE) {
            HytaleLogger.getLogger().at(Level.WARNING).logVarargs(message, params);
            AssetRegistry.getAssetStore(BlockType.class).loadAssets("Hytale:Hytale", Collections.singletonList(BlockType.getUnknownFor(blockTypeKey)), AssetUpdateQuery.DEFAULT_NO_REBUILD);
            int index = assetMap.getIndex((Object)blockTypeKey);
            if (index == Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Unknown key! " + blockTypeKey);
            }
            blockId = index;
        }
        return blockId;
    }

    static {
        StateData.addDefinitions();
        VALIDATOR_CACHE = new ValidatorCache((Validator)new AssetKeyValidator(BlockType::getAssetStore));
        UNKNOWN_CUSTOM_MODEL_TEXTURE = new ModelTexture[]{new ModelTexture(UNKNOWN_TEXTURE, 1.0f)};
        UNKNOWN_BLOCK_TEXTURES = new BlockTextures[]{new BlockTextures(UNKNOWN_TEXTURE, UNKNOWN_TEXTURE, UNKNOWN_TEXTURE, UNKNOWN_TEXTURE, UNKNOWN_TEXTURE, UNKNOWN_TEXTURE, 1.0f)};
        REQUIRED_BOTTOM_FACE_SUPPORT = Collections.unmodifiableMap(new EnumMap<BlockFace, RequiredBlockFaceSupport[]>(BlockFace.class){
            {
                this.put(BlockFace.DOWN, new RequiredBlockFaceSupport[]{new RequiredBlockFaceSupport("Full")});
            }
        });
        BLOCK_FACE_SUPPORT_ALL_ARRAY = new BlockFaceSupport[]{BlockFaceSupport.ALL};
        ALL_SUPPORTING_FACES = Collections.unmodifiableMap(new EnumMap<BlockFace, BlockFaceSupport[]>(BlockFace.class){
            {
                for (BlockFace blockFace : BlockFace.VALUES) {
                    this.put(blockFace, BLOCK_FACE_SUPPORT_ALL_ARRAY);
                }
            }
        });
        DEFAULT_SHADER_EFFECTS = new ShaderType[]{ShaderType.None};
        DEFAULT_BLOCK_TYPE = new BlockType();
        KEY_SERIALIZER = (buf, id) -> {
            String key = ((BlockType)BlockType.getAssetMap().getAssetOrDefault(id, (JsonAssetWithMap)UNKNOWN)).getId();
            ByteBufUtil.writeUTF(buf, key);
        };
        KEY_DESERIALIZER = byteBuf -> {
            String blockType = ByteBufUtil.readUTF(byteBuf);
            return BlockType.getBlockIdOrUnknown(blockType, "Failed to find block '%s' in chunk section!", blockType);
        };
        EMPTY = new BlockType(EMPTY_KEY){
            {
                this.drawType = DrawType.Empty;
                this.material = BlockMaterial.Empty;
                this.opacity = Opacity.Transparent;
                this.group = "Air";
                this.support = Collections.emptyMap();
                this.processConfig();
            }
        };
        UNKNOWN = new BlockType(UNKNOWN_KEY){
            {
                this.unknown = true;
                this.drawType = DrawType.Cube;
                this.material = BlockMaterial.Solid;
                this.processConfig();
            }
        };
        DEBUG_CUBE = new BlockType(DEBUG_CUBE_KEY){
            {
                this.drawType = DrawType.Cube;
                this.material = BlockMaterial.Solid;
                this.variantRotation = VariantRotation.Debug;
                this.textures = new BlockTypeTextures[]{new BlockTypeTextures("BlockTextures/_Debug/Up.png", "BlockTextures/_Debug/Down.png", "BlockTextures/_Debug/North.png", "BlockTextures/_Debug/South.png", "BlockTextures/_Debug/East.png", "BlockTextures/_Debug/West.png", 1)};
                this.processConfig();
            }
        };
        DEBUG_MODEL = new BlockType(DEBUG_MODEL_KEY){
            {
                this.drawType = DrawType.Model;
                this.material = BlockMaterial.Empty;
                this.variantRotation = VariantRotation.Debug;
                this.customModel = "Blocks/_Debug/Model.blockymodel";
                this.customModelTexture = new CustomModelTexture[]{new CustomModelTexture("Blocks/_Debug/Texture.png", 1)};
                this.processConfig();
            }
        };
    }
}

