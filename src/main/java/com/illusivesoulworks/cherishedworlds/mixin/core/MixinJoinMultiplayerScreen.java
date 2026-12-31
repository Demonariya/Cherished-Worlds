/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.FavoritesService;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records the last-joined timestamp for multiplayer servers so multiple favorited
 * servers sort by last-played date matching Cherished Worlds' original behavior.
 */
@Mixin(JoinMultiplayerScreen.class)
public abstract class MixinJoinMultiplayerScreen {

    @Inject(method = "join", at = @At("HEAD"))
    private void cherishedworlds$recordServerJoin(ServerData serverData, CallbackInfo ci) {
        FavoritesService.getInstance().recordServerJoined(serverData);
    }
}
