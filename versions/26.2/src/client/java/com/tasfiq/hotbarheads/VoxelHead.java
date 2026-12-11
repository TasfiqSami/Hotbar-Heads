package com.tasfiq.hotbarheads;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;

/**
 * Draws the player's head as a small cube (front, top and side faces) with the
 * outer skin layer as a slightly larger shell around it. The colours come from
 * the live skin pixels; nothing is registered, replaced or edited. If the skin
 * pixels cannot be read, {@link #draw} returns false and the caller falls back
 * to the flat head.
 */
final class VoxelHead {
    /** Minimal rectangle-fill sink so this class works on every Minecraft target. */
    interface Fill {
        void fill(int x0, int y0, int x1, int y1, int argb);
    }

    private static final float K = 0.4F;
    private static Identifier cachedId;
    private static int[] cachedPixels;
    private static boolean failed;

    private VoxelHead() {}

    static boolean failed() {
        return failed;
    }

    static boolean draw(Fill g, Identifier skin, int x, int y, int size, boolean hat) {
        if (failed) return false;
        try {
            int[] px = pixels(skin);
            if (px == null) return false;
            float unit = size / (9.0F + 9.0F * K);
            drawLayer(g, px, x, y, unit, 0.0F, 0);
            if (hat) drawLayer(g, px, x, y, unit, 0.5F, 32);
            return true;
        } catch (Throwable error) {
            failed = true;
            System.err.println("[Hotbar Heads] 3D head disabled: " + error);
            return false;
        }
    }

    private static void drawLayer(Fill g, int[] px, int x, int y, float unit, float off, int du) {
        // Both layers use the same texel grid, so the outer layer sits exactly on the head.
        // The outer layer is only pushed outward by "off", which gives depth without a second, larger head.
        float lo = 0.5F;
        float hi = 8.5F;
        boolean outer = off > 0.0F;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int c = px[(8 + j) * 64 + 8 + du + i];
                if (skip(c, outer)) continue;
                float w = lo - off;
                rect(g, x + sx(lo + i, w, unit), y + sy(lo + j, w, unit),
                        x + sx(lo + i + 1, w, unit), y + sy(lo + j + 1, w, unit),
                        shade(c, 0.90F));
            }
        }
        for (int i = 0; i < 8; i++) {
            for (int r = 0; r < 8; r++) {
                int c = px[r * 64 + 8 + du + i];
                if (skip(c, outer)) continue;
                int d = 7 - r;
                float w0 = lo + d;
                float w1 = w0 + 1.0F;
                float x0 = x + sx(lo + i, (w0 + w1) / 2.0F, unit);
                rect(g, x0, y + sy(lo - off, w1, unit), x0 + unit, y + sy(lo - off, w0, unit), shade(c, 1.00F));
            }
        }
        for (int d = 0; d < 8; d++) {
            for (int j = 0; j < 8; j++) {
                int c = px[(8 + j) * 64 + 16 + du + d];
                if (skip(c, outer)) continue;
                float w0 = lo + d;
                float w1 = w0 + 1.0F;
                float y0 = y + sy(lo + j, (w0 + w1) / 2.0F, unit);
                rect(g, x + sx(hi + off, w0, unit), y0, x + sx(hi + off, w1, unit), y0 + unit, shade(c, 0.72F));
            }
        }
    }

    private static boolean skip(int argb, boolean outer) {
        return outer && (argb >>> 24) < 16;
    }

    private static float sx(float u, float w, float unit) {
        return (u + w * K) * unit;
    }

    private static float sy(float v, float w, float unit) {
        return (v + (9.0F - w) * K) * unit;
    }

    private static void rect(Fill g, float x0, float y0, float x1, float y1, int color) {
        int ix0 = Math.round(x0);
        int ix1 = Math.round(x1);
        int iy0 = Math.round(y0);
        int iy1 = Math.round(y1);
        if (ix1 <= ix0 || iy1 <= iy0) return;
        g.fill(ix0, iy0, ix1, iy1, color);
    }

    private static int shade(int argb, float f) {
        int r = (int) (((argb >> 16) & 0xFF) * f);
        int g = (int) (((argb >> 8) & 0xFF) * f);
        int b = (int) ((argb & 0xFF) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int[] pixels(Identifier skin) {
        if (skin.equals(cachedId) && cachedPixels != null) return cachedPixels;
        Minecraft client = Minecraft.getInstance();
        NativeImage image = null;
        boolean ownsImage = false;
        try {
            AbstractTexture texture = client.getTextureManager().getTexture(skin);
            if (texture instanceof DynamicTexture dynamic) image = dynamic.getPixels();
            if (image == null) {
                try (InputStream in = client.getResourceManager().open(skin)) {
                    image = NativeImage.read(in);
                    ownsImage = true;
                }
            }
            int[] out = new int[64 * 64];
            int w = Math.min(64, image.getWidth());
            int h = Math.min(64, image.getHeight());
            for (int yy = 0; yy < h; yy++) {
                for (int xx = 0; xx < w; xx++) {
                    out[yy * 64 + xx] = image.getPixel(xx, yy);
                }
            }
            cachedId = skin;
            cachedPixels = out;
            return out;
        } catch (Exception error) {
            return null;
        } finally {
            if (ownsImage && image != null) image.close();
        }
    }
}
