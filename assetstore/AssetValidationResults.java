/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.assetstore;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.JsonAsset;
import com.hypixel.hytale.assetstore.MissingAssetException;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.validation.ValidationResults;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.logger.backend.HytaleLoggerBackend;
import com.hypixel.hytale.logger.util.GithubMessageUtil;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AssetValidationResults
extends ValidationResults {
    private Set<Class<? extends JsonAsset>> disabledMissingAssetClasses;

    public AssetValidationResults(ExtraInfo extraInfo) {
        super(extraInfo);
    }

    public void handleMissingAsset(String field, @Nonnull Class<? extends JsonAsset> assetType, Object assetId) {
        if (this.disabledMissingAssetClasses != null && this.disabledMissingAssetClasses.contains(assetType)) {
            return;
        }
        throw new MissingAssetException(field, assetType, assetId);
    }

    public void handleMissingAsset(String field, @Nonnull Class<? extends JsonAsset> assetType, Object assetId, String extra) {
        if (this.disabledMissingAssetClasses != null && this.disabledMissingAssetClasses.contains(assetType)) {
            return;
        }
        throw new MissingAssetException(field, assetType, assetId, extra);
    }

    public void disableMissingAssetFor(Class<? extends JsonAsset> assetType) {
        if (this.disabledMissingAssetClasses == null) {
            this.disabledMissingAssetClasses = new HashSet<Class<? extends JsonAsset>>();
        }
        this.disabledMissingAssetClasses.add(assetType);
    }

    @Override
    public void logOrThrowValidatorExceptions(@Nonnull HytaleLogger logger, @Nonnull String msg) {
        this.logOrThrowValidatorExceptions(logger, msg, null, 0);
    }

    public void logOrThrowValidatorExceptions(@Nonnull HytaleLogger logger, @Nonnull String msg, @Nullable Path path, int lineOffset) {
        if (GithubMessageUtil.isGithub() && this.validatorExceptions != null && !this.validatorExceptions.isEmpty()) {
            for (ValidationResults.ValidatorResultsHolder holder : this.validatorExceptions) {
                ExtraInfo extraInfo;
                String file = "unknown";
                if (path == null && (extraInfo = this.extraInfo) instanceof AssetExtraInfo) {
                    AssetExtraInfo assetExtraInfo = (AssetExtraInfo)extraInfo;
                    path = assetExtraInfo.getAssetPath();
                }
                if (path != null) {
                    file = path.toString();
                }
                for (ValidationResults.ValidationResult result : holder.results()) {
                    HytaleLoggerBackend.rawLog((String)(switch (result.result()) {
                        default -> throw new MatchException(null, null);
                        case ValidationResults.Result.SUCCESS -> "";
                        case ValidationResults.Result.WARNING -> {
                            if (holder.line() == -1) {
                                yield GithubMessageUtil.messageWarning((String)file, (String)result.reason());
                            }
                            yield GithubMessageUtil.messageWarning((String)file, (int)(holder.line() + lineOffset), (int)holder.column(), (String)result.reason());
                        }
                        case ValidationResults.Result.FAIL -> holder.line() == -1 ? GithubMessageUtil.messageError((String)file, (String)result.reason()) : GithubMessageUtil.messageError((String)file, (int)(holder.line() + lineOffset), (int)holder.column(), (String)result.reason());
                    }));
                }
            }
        }
        super.logOrThrowValidatorExceptions(logger, msg);
    }
}

