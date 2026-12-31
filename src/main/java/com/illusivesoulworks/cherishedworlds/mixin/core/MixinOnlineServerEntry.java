/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.FavoritesService;
import com.illusivesoulworks.cherishedworlds.client.StarWidgetRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Renders a clickable favorite star beside every {@link ServerSelectionList.OnlineServerEntry}
 * and triggers immediate list refresh when toggled.
 */
@Mixin(ServerSelectionList.OnlineServerEntry.class)
public abstract class MixinOnlineServerEntry {

    @Shadow
    @Final
    private JoinMultiplayerScreen screen;

    @Shadow
    @Final
    private ServerData serverData;

    @Unique
    private int cherishedworlds$lastStarX;

    @Unique
    private int cherishedworlds$lastStarY;

    @Inject(method = "extractContent", at = @At("TAIL"))
    private void cherishedworlds$renderServerStar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ServerSelectionList.OnlineServerEntry self = (ServerSelectionList.OnlineServerEntry) (Object) this;
        int starX = StarWidgetRenderer.computeStarX(self.getContentX(), self.getContentWidth());
        int starY = StarWidgetRenderer.computeStarY(self.getContentY(), self.getContentHeight());
        this.cherishedworlds$lastStarX = starX;
        this.cherishedworlds$lastStarY = starY;

        boolean favorited = FavoritesService.getInstance().isServerFavorite(this.serverData);
        StarWidgetRenderer.renderStar(graphics, starX, starY, favorited, self.isFocused());
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void cherishedworlds$onServerStarClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == 0 && StarWidgetRenderer.isOverStar(event.x(), event.y(), this.cherishedworlds$lastStarX, this.cherishedworlds$lastStarY)) {
            FavoritesService.getInstance().toggleServerFavorite(this.serverData);
            StarWidgetRenderer.playToggleSound();
            if (this.screen instanceof AccessorJoinMultiplayerScreen accessor) {
                accessor.cherishedworlds$invokeRefreshServerList();
            }
            cir.setReturnValue(true);
        }
    }
}
