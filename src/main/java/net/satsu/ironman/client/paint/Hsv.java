package net.satsu.ironman.client.paint;

final class Hsv {

    float h;
    float s;
    float v;

    int rgb() {
        return toRgb(this.h, this.s, this.v);
    }

    void setRgb(int rgb) {
        float r = (rgb >> 16 & 0xFF) / 255F;
        float g = (rgb >> 8 & 0xFF) / 255F;
        float b = (rgb & 0xFF) / 255F;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;

        this.v = max;
        this.s = max == 0 ? 0 : delta / max;
        if (delta == 0) {
            this.h = 0;
        } else if (max == r) {
            this.h = ((g - b) / delta + (g < b ? 6 : 0)) / 6;
        } else if (max == g) {
            this.h = ((b - r) / delta + 2) / 6;
        } else {
            this.h = ((r - g) / delta + 4) / 6;
        }
    }

    static int toRgb(float h, float s, float v) {
        int i = (int) Math.floor(h * 6);
        float f = h * 6 - i;
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);

        float r;
        float g;
        float b;
        switch (Math.floorMod(i, 6)) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }
}
