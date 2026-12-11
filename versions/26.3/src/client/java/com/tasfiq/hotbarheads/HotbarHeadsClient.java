package com.tasfiq.hotbarheads;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Client HUD overlay. It reads the live skin texture each render and never
 * replaces, edits, or registers a texture of its own. Made by Tasfiq.
 */
public final class HotbarHeadsClient implements ClientModInitializer {
    private static final Identifier HUD_ELEMENT_ID =
            Identifier.fromNamespaceAndPath("hotbar_heads", "player_head_and_ign");
    private static final KeyMapping.Category KEY_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hotbar_heads", "main"));
    private static KeyMapping openSettingsKey;
    private static final int XP_TEXT_TOP_OFFSET = 35;
    private static final int XP_GAP = 3;
    private static final int TEXT_HEIGHT = 9;

    @Override
    public void onInitializeClient() {
        HotbarHeadsConfig.load();

        openSettingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hotbar_heads.open_settings", InputConstants.KEY_H, KEY_CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettingsKey.consumeClick()) {
                client.gui.setScreen(new HotbarHeadsConfigScreen(null));
            }
        });
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                HUD_ELEMENT_ID,
                HotbarHeadsClient::renderHud
        );
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.gui.hud.isHidden()) return;

        boolean showHead = HotbarHeadsConfig.showHead;
        boolean showIgn = HotbarHeadsConfig.showIgn;
        if (!showHead && !showIgn) return;

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        int centerX = screenWidth / 2;
        int headSize = Math.min(HotbarHeadsConfig.headSize, Math.max(8, screenWidth - 16));
        int gap = HotbarHeadsConfig.gap;
        int xpTop = screenHeight - XP_TEXT_TOP_OFFSET + HotbarHeadsConfig.verticalOffset;

        if (showHead && showIgn && HotbarHeadsConfig.inlineHead) {
            renderInline(graphics, client, centerX, screenWidth, headSize, gap, xpTop);
            return;
        }
        int headY = 0;
        int ignY = 0;

        if (showHead && showIgn) {
            headY = xpTop - XP_GAP - TEXT_HEIGHT - gap - headSize;
            ignY = headY + headSize + gap;
        } else if (showHead) {
            headY = xpTop - XP_GAP - headSize;
        } else {
            ignY = xpTop - XP_GAP - TEXT_HEIGHT;
        }

        if (showHead) {
            // Resolve the active skin texture every frame so skin changes are reflected immediately.
            Identifier skinTexture = client.player.getSkin().body().texturePath();
            int headX = centerX - headSize / 2;
            drawHead(graphics, skinTexture, headX, headY, headSize);
        }

        if (showIgn) {
            String ign = client.player.getScoreboardName();
            int maxTextWidth = Math.max(24, screenWidth - 16);
            String visibleIgn = fitText(client, ign, maxTextWidth);
            int textWidth = client.font.width(visibleIgn);
            if (HotbarHeadsConfig.showNameBackground) {
                graphics.fill(centerX - textWidth / 2 - 3, ignY - 1,
                        centerX + textWidth / 2 + 3, ignY + TEXT_HEIGHT, 0x90000000);
            }
            drawCentered(graphics, client, visibleIgn, centerX, ignY);
        }
    }

    /** Head and name on one row: head on the left, name beside it. */
    private static void renderInline(GuiGraphicsExtractor graphics, Minecraft client, int centerX,
                                     int screenWidth, int headSize, int gap, int xpTop) {
        int spacing = gap + 2 + (HotbarHeadsConfig.head3d && VoxelHead.failed() ? depthFor(headSize) : 0);
        int rowHeight = Math.max(headSize, TEXT_HEIGHT);
        int rowTop = xpTop - XP_GAP - rowHeight;
        int maxTextWidth = Math.max(24, screenWidth - 16 - headSize - spacing);
        String visibleIgn = fitText(client, client.player.getScoreboardName(), maxTextWidth);
        int textWidth = client.font.width(visibleIgn);
        int headX = centerX - (headSize + spacing + textWidth) / 2;
        int headY = rowTop + (rowHeight - headSize) / 2;
        int textX = headX + headSize + spacing;
        int textY = rowTop + (rowHeight - TEXT_HEIGHT) / 2;

        Identifier skinTexture = client.player.getSkin().body().texturePath();
        drawHead(graphics, skinTexture, headX, headY, headSize);
        if (HotbarHeadsConfig.showNameBackground) {
            graphics.fill(textX - 2, textY - 1, textX + textWidth + 2, textY + TEXT_HEIGHT, 0x90000000);
        }
        drawCentered(graphics, client, visibleIgn, textX + textWidth / 2, textY);
    }

    /** Draws the head. With "3D head" on, darkened copies behind the face give it a thick, block-like edge. */
    private static void drawHead(GuiGraphicsExtractor graphics, Identifier skinTexture, int x, int y, int size) {
        if (HotbarHeadsConfig.head3d) {
            if (VoxelHead.draw(voxelGfx(graphics), skinTexture, x, y, size, HotbarHeadsConfig.showHatLayer)) return;
            for (int i = depthFor(size); i >= 1; i--) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, skinTexture,
                        x + i, y + i, 8.0F, 8.0F, size, size, 8, 8, 64, 64);
                graphics.fill(x + i, y + i, x + i + size, y + i + size, 0x66000000);
            }
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, skinTexture,
                x, y, 8.0F, 8.0F, size, size, 8, 8, 64, 64);
        if (HotbarHeadsConfig.showHatLayer) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, skinTexture,
                    x, y, 40.0F, 8.0F, size, size, 8, 8, 64, 64);
        }
    }

    private static int depthFor(int size) {
        return Math.max(1, size / 8);
    }

    private static VoxelHead.Gfx voxelGfx(GuiGraphicsExtractor graphics) {
        return new VoxelHead.Gfx() {
            @Override
            public void fill(int x0, int y0, int x1, int y1, int argb) {
                graphics.fill(x0, y0, x1, y1, argb);
            }

            @Override
            public void push(float translateX, float translateY, float scale) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(translateX, translateY);
                graphics.pose().scale(scale, scale);
            }

            @Override
            public void pop() {
                graphics.pose().popMatrix();
            }
        };
    }

    private static void drawCentered(GuiGraphicsExtractor graphics, Minecraft client, String text, int centerX, int y) {
        graphics.centeredText(client.font, text, centerX, y, 0xFFFFFFFF);
    }

    private static String fitText(Minecraft client, String text, int maxWidth) {
        if (client.font.width(text) <= maxWidth) return text;
        String candidate = text;
        while (!candidate.isEmpty() && client.font.width(candidate + "…") > maxWidth) {
            candidate = candidate.substring(0, candidate.length() - 1);
        }
        return candidate.isEmpty() ? "…" : candidate + "…";
    }
}
