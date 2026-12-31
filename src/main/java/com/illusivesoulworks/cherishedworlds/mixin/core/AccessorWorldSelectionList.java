/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/**
 * Provides access to {@link WorldSelectionList}'s parent screen, cached summaries, and fill method.
 */
@Mixin(WorldSelectionList.class)
public interface AccessorWorldSelectionList {

    @Accessor("screen")
    SelectWorldScreen cherishedworlds$getScreen();

    @Accessor("currentlyDisplayedLevels")
    List<LevelSummary> cherishedworlds$getCurrentlyDisplayedLevels();

    @Invoker("fillLevels")
    void cherishedworlds$invokeFillLevels(String filter, List<LevelSummary> levels);
}
