/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.client;

import com.illusivesoulworks.cherishedworlds.CherishedWorldsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * Renders the favorite star icon beside world and server list entries using
 * Minecraft 26.4's {@link GuiGraphicsExtractor} and {@link GuiPipeline#TEXTURED}.
 */
public final class StarWidgetRenderer {

    public static final int ICON_SIZE = 16;
    public static final int ICON_MARGIN_RIGHT = 6;

    private static final Identifier STAR_EMPTY = CherishedWorldsMod.id("widget/star_empty");
    private static final Identifier STAR_EMPTY_HIGHLIGHTED = CherishedWorldsMod.id("widget/star_empty_highlighted");
    private static final Identifier STAR_FILLED = CherishedWorldsMod.id("widget/star_filled");
    private static final Identifier STAR_FILLED_HIGHLIGHTED = CherishedWorldsMod.id("widget/star_filled_highlighted");

    private static final Component TOOLTIP_FAVORITE = Component.translatable("cherishedworlds.gui.favorite");
    private static final Component TOOLTIP_UNFAVORITE = Component.translatable("cherishedworlds.gui.unfavorite");

    private StarWidgetRenderer() {
    }

    /**
     * Computes the left X coordinate of the star icon aligned to the right edge of a list row,
     * keeping clear of scrollbar and entry text.
     */
    public static int computeStarX(int entryLeft, int entryWidth) {
        return entryLeft + entryWidth - ICON_SIZE - ICON_MARGIN_RIGHT;
    }

    /**
     * Computes the top Y coordinate vertically centered within a list row.
     */
    public static int computeStarY(int entryTop, int entryHeight) {
        return entryTop + (entryHeight - ICON_SIZE) / 2;
    }

    /**
     * Checks whether the given pointer coordinates are inside the star icon bounds.
     */
    public static boolean isOverStar(double mouseX, double mouseY, int starX, int starY) {
        return mouseX >= starX && mouseX < starX + ICON_SIZE
            && mouseY >= starY && mouseY < starY + ICON_SIZE;
    }

    /**
     * Extracts the star sprite and optional hover tooltip onto the 26.4 {@link GuiGraphicsExtractor}.
     */
    public static void renderStar(
        GuiGraphicsExtractor graphics,
        int starX,
        int starY,
        boolean favorited,
        boolean entryFocused
    ) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        boolean hovered = isOverStar(mouseX, mouseY, starX, starY);
        boolean highlighted = hovered || entryFocused;

        Identifier sprite;
        if (favorited) {
            sprite = highlighted ? STAR_FILLED_HIGHLIGHTED : STAR_FILLED;
        } else {
            sprite = highlighted ? STAR_EMPTY_HIGHLIGHTED : STAR_EMPTY;
        }

        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, starX, starY, ICON_SIZE, ICON_SIZE);

        if (hovered) {
            Minecraft minecraft = Minecraft.getInstance();
            graphics.setTooltipForNextFrame(minecraft.font, favorited ? TOOLTIP_UNFAVORITE : TOOLTIP_FAVORITE, mouseX, mouseY);
        }
    }

    /**
     * Plays the native UI click sound when toggling a favorite.
     * Minecraft 26.4 removed the 2-arg {@code forUI(Holder, float)} overload in favor of
     * {@code forUI(Holder, float pitch, float volume)} (vanilla button volume is {@code 0.25F}).
     */
    public static void playToggleSound() {
        Minecraft.getInstance().getSoundManager().play(
            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F)
        );
    }
}
