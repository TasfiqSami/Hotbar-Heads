package com.tasfiq.hotbarheads;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.util.Arrays;

/**
 * Draws the player's head as a small rotated 3D model. The base head is a cube
 * and every visible pixel of the outer skin layer becomes a block that stands out
 * from it. The model is rasterised in software from the live skin pixels and
 * drawn as rows of coloured rectangles, so nothing is registered, replaced or
 * edited. If the skin pixels cannot be read, {@link #draw} returns false and the
 * caller falls back to the flat head.
 */
final class VoxelHead {
    /** Minimal drawing sink so this class works on every Minecraft target. */
    interface Gfx {
        void fill(int x0, int y0, int x1, int y1, int argb);

        void push(float translateX, float translateY, float scale);

        void pop();
    }

    /** Virtual pixels per GUI pixel. */
    private static final int SS = 3;
    /** How far the outer-layer blocks stand out from the head, in skin pixels. */
    private static final double THICKNESS = 0.9;

    private static final double YAW = Math.toRadians(28.0);
    private static final double PITCH = Math.toRadians(22.0);
    private static final double CY = Math.cos(YAW);
    private static final double SY = Math.sin(YAW);
    private static final double CP = Math.cos(PITCH);
    private static final double SP = Math.sin(PITCH);

    private static final double LIGHT_LEN = Math.sqrt(0.35 * 0.35 + 0.75 * 0.75 + 0.55 * 0.55);
    private static final double LX = -0.35 / LIGHT_LEN;
    private static final double LY = -0.75 / LIGHT_LEN;
    private static final double LZ = -0.55 / LIGHT_LEN;

    private static final int FRONT = 0;
    private static final int TOP = 1;
    private static final int LEFT = 2;
    private static final int RIGHT = 3;
    private static final int[] UV_U = {8, 8, 16, 0};
    private static final int[] UV_V = {8, 0, 8, 8};

    private static Identifier cachedId;
    private static int[] cachedPixels;
    private static int[] builtPixels;
    private static int builtSize = -1;
    private static boolean builtHat;
    private static int[] runs = new int[0];
    private static int runCount;
    private static boolean failed;

    private VoxelHead() {}

    static boolean failed() {
        return failed;
    }

    static boolean draw(Gfx g, Identifier skin, int x, int y, int size, boolean hat) {
        if (failed) return false;
        try {
            int[] px = pixels(skin);
            if (px == null) return false;
            if (px != builtPixels || size != builtSize || hat != builtHat) {
                build(px, size, hat);
                builtPixels = px;
                builtSize = size;
                builtHat = hat;
            }
            g.push(x, y, 1.0F / SS);
            for (int k = 0; k < runCount; k++) {
                int o = k * 4;
                g.fill(runs[o], runs[o + 1], runs[o + 2], runs[o + 1] + 1, runs[o + 3]);
            }
            g.pop();
            return true;
        } catch (Throwable error) {
            failed = true;
            System.err.println("[Hotbar Heads] 3D head disabled: " + error);
            return false;
        }
    }

    private static void build(int[] px, int size, boolean hat) {
        Raster raster = new Raster(px, size * SS, hat);
        raster.render();
        int w = raster.w;
        int h = raster.h;
        int[] out = new int[256];
        int count = 0;
        for (int yy = 0; yy < h; yy++) {
            int xx = 0;
            while (xx < w) {
                int c = raster.color[yy * w + xx];
                if (c == 0) {
                    xx++;
                    continue;
                }
                int start = xx;
                while (xx < w && raster.color[yy * w + xx] == c) xx++;
                if ((count + 1) * 4 > out.length) out = Arrays.copyOf(out, out.length * 2);
                int o = count * 4;
                out[o] = start;
                out[o + 1] = yy;
                out[o + 2] = xx;
                out[o + 3] = c;
                count++;
            }
        }
        runs = out;
        runCount = count;
    }

    /** One software render of the head into a small colour buffer. */
    private static final class Raster {
        final int[] px;
        final int w;
        final int h;
        final boolean hat;
        final int[] color;
        final float[] depth;
        double scale;
        double ox;
        double oy;

        Raster(int[] px, int side, boolean hat) {
            this.px = px;
            this.w = side;
            this.h = side;
            this.hat = hat;
            this.color = new int[side * side];
            this.depth = new float[side * side];
            Arrays.fill(depth, Float.MAX_VALUE);

            double e = 4.0 + (hat ? THICKNESS : 0.0);
            double minX = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxY = -Double.MAX_VALUE;
            double[] r = new double[3];
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    for (int sz = -1; sz <= 1; sz += 2) {
                        rot(sx * e, sy * e, sz * e, r);
                        minX = Math.min(minX, r[0]);
                        maxX = Math.max(maxX, r[0]);
                        minY = Math.min(minY, r[1]);
                        maxY = Math.max(maxY, r[1]);
                    }
                }
            }
            double span = Math.max(maxX - minX, maxY - minY);
            scale = (side - 1) / span;
            ox = (side - (maxX - minX) * scale) / 2.0 - minX * scale;
            oy = (side - (maxY - minY) * scale) / 2.0 - minY * scale;
        }

        static void rot(double x, double y, double z, double[] out) {
            double x2 = x * CY + z * SY;
            double z2 = -x * SY + z * CY;
            out[0] = x2;
            out[1] = y * CP - z2 * SP;
            out[2] = y * SP + z2 * CP;
        }

        /** Face grid coordinates (a across, b down) plus an outward offset to a model-space point. */
        static void pos(int face, double a, double b, double off, double[] out) {
            switch (face) {
                case FRONT -> {
                    out[0] = -4 + a;
                    out[1] = -4 + b;
                    out[2] = -4 - off;
                }
                case TOP -> {
                    out[0] = -4 + a;
                    out[1] = -4 - off;
                    out[2] = 4 - b;
                }
                case LEFT -> {
                    out[0] = 4 + off;
                    out[1] = -4 + b;
                    out[2] = -4 + a;
                }
                default -> {
                    out[0] = -4 - off;
                    out[1] = -4 + b;
                    out[2] = 4 - a;
                }
            }
        }

        int texel(int face, int i, int j, int du) {
            return px[(UV_V[face] + j) * 64 + UV_U[face] + du + i];
        }

        void render() {
            double[][] pts = new double[4][3];
            double[] centre = new double[3];
            double[] origin = new double[3];
            for (int face = 0; face < 4; face++) {
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        pos(face, i, j, 0, pts[0]);
                        pos(face, i + 1, j, 0, pts[1]);
                        pos(face, i + 1, j + 1, 0, pts[2]);
                        pos(face, i, j + 1, 0, pts[3]);
                        quad(pts, texel(face, i, j, 0), origin);
                    }
                }
            }
            if (!hat) return;
            double t = THICKNESS;
            for (int face = 0; face < 4; face++) {
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        int c = texel(face, i, j, 32);
                        if ((c >>> 24) < 16) continue;
                        pos(face, i + 0.5, j + 0.5, t / 2.0, centre);
                        pos(face, i, j, t, pts[0]);
                        pos(face, i + 1, j, t, pts[1]);
                        pos(face, i + 1, j + 1, t, pts[2]);
                        pos(face, i, j + 1, t, pts[3]);
                        quad(pts, c, centre);
                        for (int d = 0; d < 4; d++) {
                            int di = d == 0 ? -1 : d == 1 ? 1 : 0;
                            int dj = d == 2 ? -1 : d == 3 ? 1 : 0;
                            int ni = i + di;
                            int nj = j + dj;
                            if (ni >= 0 && ni < 8 && nj >= 0 && nj < 8
                                    && (texel(face, ni, nj, 32) >>> 24) >= 16) continue;
                            if (di != 0) {
                                int a = di < 0 ? i : i + 1;
                                pos(face, a, j, 0, pts[0]);
                                pos(face, a, j + 1, 0, pts[1]);
                                pos(face, a, j + 1, t, pts[2]);
                                pos(face, a, j, t, pts[3]);
                            } else {
                                int b = dj < 0 ? j : j + 1;
                                pos(face, i, b, 0, pts[0]);
                                pos(face, i + 1, b, 0, pts[1]);
                                pos(face, i + 1, b, t, pts[2]);
                                pos(face, i, b, t, pts[3]);
                            }
                            quad(pts, c, centre);
                        }
                    }
                }
            }
        }

        /** Culls, shades and rasterises one quad. {@code centre} orients its normal away from the solid. */
        void quad(double[][] pts, int argb, double[] centre) {
            double[][] c = new double[4][3];
            for (int k = 0; k < 4; k++) rot(pts[k][0], pts[k][1], pts[k][2], c[k]);
            double ax = c[1][0] - c[0][0];
            double ay = c[1][1] - c[0][1];
            double az = c[1][2] - c[0][2];
            double bx = c[3][0] - c[0][0];
            double by = c[3][1] - c[0][1];
            double bz = c[3][2] - c[0][2];
            double nx = ay * bz - az * by;
            double ny = az * bx - ax * bz;
            double nz = ax * by - ay * bx;
            double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1e-9) return;
            nx /= len;
            ny /= len;
            nz /= len;
            double[] rc = new double[3];
            rot(centre[0], centre[1], centre[2], rc);
            double mx = (c[0][0] + c[1][0] + c[2][0] + c[3][0]) / 4.0 - rc[0];
            double my = (c[0][1] + c[1][1] + c[2][1] + c[3][1]) / 4.0 - rc[1];
            double mz = (c[0][2] + c[1][2] + c[2][2] + c[3][2]) / 4.0 - rc[2];
            if (nx * mx + ny * my + nz * mz < 0) {
                nx = -nx;
                ny = -ny;
                nz = -nz;
            }
            if (nz >= 0) return;

            double light = 0.45 + 0.55 * Math.max(0.0, nx * LX + ny * LY + nz * LZ);
            int r = (int) (((argb >> 16) & 0xFF) * light);
            int g = (int) (((argb >> 8) & 0xFF) * light);
            int b = (int) ((argb & 0xFF) * light);
            int rgb = 0xFF000000 | (r << 16) | (g << 8) | b;

            double[][] s = new double[4][3];
            for (int k = 0; k < 4; k++) {
                s[k][0] = c[k][0] * scale + ox;
                s[k][1] = c[k][1] * scale + oy;
                s[k][2] = c[k][2];
            }
            tri(s[0], s[1], s[2], rgb);
            tri(s[0], s[2], s[3], rgb);
        }

        void tri(double[] a, double[] b, double[] c, int rgb) {
            int minX = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
            int maxX = Math.min(w - 1, (int) Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
            int minY = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
            int maxY = Math.min(h - 1, (int) Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
            double den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1]);
            if (Math.abs(den) < 1e-9) return;
            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    double px0 = x + 0.5;
                    double py0 = y + 0.5;
                    double w0 = ((b[1] - c[1]) * (px0 - c[0]) + (c[0] - b[0]) * (py0 - c[1])) / den;
                    double w1 = ((c[1] - a[1]) * (px0 - c[0]) + (a[0] - c[0]) * (py0 - c[1])) / den;
                    double w2 = 1.0 - w0 - w1;
                    if (w0 >= -1e-6 && w1 >= -1e-6 && w2 >= -1e-6) {
                        float z = (float) (w0 * a[2] + w1 * b[2] + w2 * c[2]);
                        int idx = y * w + x;
                        if (z < depth[idx]) {
                            depth[idx] = z;
                            color[idx] = rgb;
                        }
                    }
                }
            }
        }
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
