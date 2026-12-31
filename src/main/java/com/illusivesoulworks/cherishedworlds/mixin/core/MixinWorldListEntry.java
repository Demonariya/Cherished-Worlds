/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.FavoritesService;
import com.illusivesoulworks.cherishedworlds.client.StarWidgetRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Renders a clickable favorite star beside every {@link WorldSelectionList.WorldListEntry}
 * and handles toggling, immediate re-sorting, and deletion-button state updates.
 */
@Mixin(WorldSelectionList.WorldListEntry.class)
public abstract class MixinWorldListEntry {

    @Shadow
    @Final
    LevelSummary summary;

    @Shadow
    @Final
    private SelectWorldScreen screen;

    @Unique
    private int cherishedworlds$lastStarX;

    @Unique
    private int cherishedworlds$lastStarY;

    @Inject(method = "extractContent", at = @At("TAIL"))
    private void cherishedworlds$renderWorldStar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        WorldSelectionList.WorldListEntry self = (WorldSelectionList.WorldListEntry) (Object) this;
        int starX = StarWidgetRenderer.computeStarX(self.getContentX(), self.getContentWidth());
        int starY = StarWidgetRenderer.computeStarY(self.getContentY(), self.getContentHeight());
        this.cherishedworlds$lastStarX = starX;
        this.cherishedworlds$lastStarY = starY;

        boolean favorited = FavoritesService.getInstance().isWorldFavorite(this.summary);
        StarWidgetRenderer.renderStar(graphics, starX, starY, favorited, self.isFocused());
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void cherishedworlds$onWorldStarClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == 0 && StarWidgetRenderer.isOverStar(event.x(), event.y(), this.cherishedworlds$lastStarX, this.cherishedworlds$lastStarY)) {
            FavoritesService.getInstance().toggleWorldFavorite(this.summary);
            StarWidgetRenderer.playToggleSound();
            this.screen.updateButtonStatus(this.summary);

            if (this.screen instanceof AccessorSelectWorldScreen screenAccessor) {
                WorldSelectionList list = screenAccessor.cherishedworlds$getList();
                if (list instanceof AccessorWorldSelectionList listAccessor) {
                    List<LevelSummary> levels = listAccessor.cherishedworlds$getCurrentlyDisplayedLevels();
                    if (levels != null) {
                        listAccessor.cherishedworlds$invokeFillLevels("", levels);
                    }
                }
            }

            cir.setReturnValue(true);
        }
    }
}
