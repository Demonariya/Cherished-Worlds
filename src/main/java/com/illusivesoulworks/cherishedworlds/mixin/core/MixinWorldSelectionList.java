/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.FavoritesService;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Moves favorited single-player worlds to the top of {@link WorldSelectionList},
 * ordered by last-played date descending, while preserving the relative order of
 * non-favorited worlds.
 */
@Mixin(WorldSelectionList.class)
public abstract class MixinWorldSelectionList {

    @Inject(method = "fillLevels", at = @At("HEAD"))
    private void cherishedworlds$sortFavoriteWorlds(String filter, List<LevelSummary> levels, CallbackInfo ci) {
        if (levels != null && levels.size() > 1) {
            FavoritesService.getInstance().sortWorlds(levels);
        }
    }
}
