/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.mixin.core;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Provides access to {@link SelectWorldScreen}'s delete button and world list widget.
 */
@Mixin(SelectWorldScreen.class)
public interface AccessorSelectWorldScreen {

    @Accessor("deleteButton")
    Button cherishedworlds$getDeleteButton();

    @Accessor("list")
    WorldSelectionList cherishedworlds$getList();
}
