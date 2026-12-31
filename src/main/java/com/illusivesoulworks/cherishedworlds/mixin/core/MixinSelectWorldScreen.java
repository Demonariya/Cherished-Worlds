/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import com.illusivesoulworks.cherishedworlds.client.WorldSelectionHelper;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.world.level.storage.LevelSummary;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Disables the Delete button whenever a favorited single-player world is selected,
 * and restores normal button behavior when an unfavorited world is selected.
 */
@Mixin(SelectWorldScreen.class)
public abstract class MixinSelectWorldScreen {

    @Inject(method = "updateButtonStatus", at = @At("TAIL"))
    private void cherishedworlds$protectFavoriteDeletion(@Nullable LevelSummary summary, CallbackInfo ci) {
        WorldSelectionHelper.applyDeleteProtection((SelectWorldScreen) (Object) this, summary);
    }
}
