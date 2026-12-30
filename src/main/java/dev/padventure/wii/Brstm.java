package dev.padventure.wii;

import static dev.padventure.wii.Arc.*;

/** The Wii's music files. */
public final class Brstm {
    public final int rate, channels, loop; public final short[] pcm;
    /** at most two channels, the first ones; loop is the moment it starts over from, or -1 */
    public Brstm(byte[] b) {
        if (u32(b, 0) != 0x5253544D) throw new IllegalArgumentException("not a music file");
        int h = u32(b, 16) + 8, a = h + u32(b, h + 4), c = h + u32(b, h + 20), all = u8(b, a + 2), n = Math.min(2, all), total = u32(b, a + 12), data = u32(b, a + 16), blocks = u32(b, a + 20), size = u32(b, a + 24), per = u32(b, a + 28), last = u32(b, a + 40), lastN = u32(b, a + 36); rate = u16(b, a + 4); channels = n; loop = u8(b, a + 1) != 0 ? u32(b, a + 8) : -1;
        if (u8(b, a) != 2 || n < 1 || total < 1 || total > 48000 * 900 || blocks < 1 || per < 1) throw new IllegalArgumentException("a kind of music that can't be read"); pcm = new short[total * n];
        for (int ch = 0; ch < n; ch++) {
            int info = h + u32(b, c + 8 + ch * 8), k = h + u32(b, info + 4), h1 = s16(b, k + 36), h2 = s16(b, k + 38), o = 0; int[] co = new int[16]; for (int i = 0; i < 16; i++) co[i] = s16(b, k + i * 2);
            for (int q = 0; q < blocks && o < total; q++) {
                boolean end = q == blocks - 1; int at = data + q * size * all + ch * (end ? last : size), samples = end ? lastN : per;
                for (int s = 0; s < samples && o < total; s += 14, at += 8) { int f = u8(b, at), sh = 1 << (f & 15), p = f >> 4 & 7, c1 = co[p * 2], c2 = co[p * 2 + 1]; for (int i = 0; i < 14 && s + i < samples && o < total; i++) { int v = u8(b, at + 1 + i / 2); v = i % 2 == 0 ? v >> 4 : v & 15; if (v > 7) v -= 16; int x = (v * sh << 11) + 1024 + c1 * h1 + c2 * h2 >> 11; x = Math.max(-32768, Math.min(32767, x)); h2 = h1; h1 = x; pcm[o++ * n + ch] = (short) x; } }
            }
        }
    }
}
