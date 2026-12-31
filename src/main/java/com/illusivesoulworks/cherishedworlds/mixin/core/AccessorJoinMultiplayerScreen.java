/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Provides invoker access to {@link JoinMultiplayerScreen}'s private {@code refreshServerList()} method.
 */
@Mixin(JoinMultiplayerScreen.class)
public interface AccessorJoinMultiplayerScreen {

    @Invoker("refreshServerList")
    void cherishedworlds$invokeRefreshServerList();
}
