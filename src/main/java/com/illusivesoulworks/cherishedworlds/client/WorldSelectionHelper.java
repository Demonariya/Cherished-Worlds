/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.client;

import com.illusivesoulworks.cherishedworlds.mixin.core.AccessorSelectWorldScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

/**
 * Helper for applying deletion protection on {@link SelectWorldScreen}.
 */
public final class WorldSelectionHelper {

    private static final Component DELETE_PROTECTED_TEXT = Component.translatable("cherishedworlds.gui.delete_protected");

    private WorldSelectionHelper() {
    }

    /**
     * Immediately updates the Delete button's active state and tooltip based on whether
     * the currently selected world is favorited.
     */
    public static void applyDeleteProtection(SelectWorldScreen screen, LevelSummary summary) {
        if (!(screen instanceof AccessorSelectWorldScreen accessor)) {
            return;
        }
        Button deleteButton = accessor.cherishedworlds$getDeleteButton();
        if (deleteButton == null) {
            return;
        }
        if (summary != null && FavoritesService.getInstance().isWorldFavorite(summary)) {
            deleteButton.active = false;
            deleteButton.setTooltip(Tooltip.create(DELETE_PROTECTED_TEXT));
        } else {
            deleteButton.setTooltip(null);
        }
    }
}
