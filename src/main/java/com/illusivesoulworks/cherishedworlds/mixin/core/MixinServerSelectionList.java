/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.FavoritesService;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Sorts favorited multiplayer servers to the top of {@link ServerSelectionList}
 * without altering Minecraft's {@code servers.dat} ordering or addresses.
 */
@Mixin(ServerSelectionList.class)
public abstract class MixinServerSelectionList {

    @Shadow
    @Final
    private List<ServerSelectionList.OnlineServerEntry> onlineServers;

    @Inject(method = "refreshEntries", at = @At("HEAD"))
    private void cherishedworlds$sortFavoriteServers(CallbackInfo ci) {
        if (this.onlineServers == null || this.onlineServers.size() < 2) {
            return;
        }
        FavoritesService service = FavoritesService.getInstance();
        this.onlineServers.sort((a, b) -> {
            ServerData dataA = a.getServerData();
            ServerData dataB = b.getServerData();
            boolean favA = service.isServerFavorite(dataA);
            boolean favB = service.isServerFavorite(dataB);
            if (favA != favB) {
                return favA ? -1 : 1;
            }
            if (favA) {
                long timeA = service.getConfig().getServerLastPlayed(FavoritesService.stableServerId(dataA));
                long timeB = service.getConfig().getServerLastPlayed(FavoritesService.stableServerId(dataB));
                return Long.compare(timeB, timeA);
            }
            return 0;
        });
    }
}
