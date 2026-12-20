package com.quanlybanquanao.util;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;

public final class PhanTichAnh {
    private PhanTichAnh() {}
    private static final int N = 120, M = 24;

    public record DacTrung(int mauRGB, boolean[] dang) {}

    public static DacTrung phanTich(BufferedImage goc) {
        BufferedImage a = new BufferedImage(N, N, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = a.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, N, N);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double tl = Math.min((double) N / goc.getWidth(), (double) N / goc.getHeight());
        int w = Math.max(1, (int) (goc.getWidth() * tl)), h = Math.max(1, (int) (goc.getHeight() * tl));
        int x0 = (N - w) / 2, y0 = (N - h) / 2;
        g.drawImage(goc, x0, y0, w, h, null);
        g.dispose();

        ArrayList<Integer> r = new ArrayList<>(), gg = new ArrayList<>(), b = new ArrayList<>();
        for (int x = x0; x < x0 + w; x++) for (int y : new int[]{y0, y0 + h - 1}) them(a.getRGB(x, y), r, gg, b);
        for (int y = y0; y < y0 + h; y++) for (int x : new int[]{x0, x0 + w - 1}) them(a.getRGB(x, y), r, gg, b);
        int nen = (trungVi(r) << 16) | (trungVi(gg) << 8) | trungVi(b);

        boolean[][] vat = new boolean[N][N];
        int dem = 0;
        for (int y = y0; y < y0 + h; y++)
            for (int x = x0; x < x0 + w; x++)
                if (khoangCachRGB(a.getRGB(x, y), nen) > 22) { vat[y][x] = true; dem++; }
        if (dem < w * h * 0.04) {
            for (boolean[] hang : vat) Arrays.fill(hang, false);
            for (int y = y0 + h / 4; y < y0 + h * 3 / 4; y++)
                for (int x = x0 + w / 4; x < x0 + w * 3 / 4; x++) vat[y][x] = true;
        }

        Map<Integer, long[]> nhom = new HashMap<>();
        int minX = N, minY = N, maxX = 0, maxY = 0;
        for (int y = 0; y < N; y++)
            for (int x = 0; x < N; x++) {
                if (!vat[y][x]) continue;
                minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                int c = a.getRGB(x, y);
                int cr = (c >> 16) & 255, cg = (c >> 8) & 255, cb = c & 255;
                long[] v = nhom.computeIfAbsent(((cr >> 5) << 6) | ((cg >> 5) << 3) | (cb >> 5), k -> new long[4]);
                v[0]++; v[1] += cr; v[2] += cg; v[3] += cb;
            }
        long[] lon = nhom.values().stream().max(Comparator.comparingLong(v -> v[0])).orElseThrow();
        int mau = (int) (lon[1] / lon[0]) << 16 | (int) (lon[2] / lon[0]) << 8 | (int) (lon[3] / lon[0]);

        int canh = Math.max(maxX - minX, maxY - minY) + 1;
        int ox = minX - (canh - (maxX - minX + 1)) / 2, oy = minY - (canh - (maxY - minY + 1)) / 2;
        boolean[] dang = new boolean[M * M];
        for (int j = 0; j < M; j++)
            for (int i = 0; i < M; i++) {
                int x = ox + (int) ((i + 0.5) * canh / M), y = oy + (int) ((j + 0.5) * canh / M);
                dang[j * M + i] = x >= 0 && y >= 0 && x < N && y < N && vat[y][x];
            }
        return new DacTrung(mau, dang);
    }

    private static void them(int c, java.util.List<Integer> r, java.util.List<Integer> g, java.util.List<Integer> b) {
        r.add((c >> 16) & 255); g.add((c >> 8) & 255); b.add(c & 255);
    }
    private static int trungVi(java.util.List<Integer> ds) { Collections.sort(ds); return ds.get(ds.size() / 2); }

    public static double khoangCachRGB(int c1, int c2) {
        double[] a = lab(c1), b = lab(c2);
        return Math.sqrt(Math.pow(a[0] - b[0], 2) + Math.pow(a[1] - b[1], 2) + Math.pow(a[2] - b[2], 2));
    }
    private static double[] lab(int c) {
        double r = tuyenTinh((c >> 16) & 255), g = tuyenTinh((c >> 8) & 255), b = tuyenTinh(c & 255);
        double x = f((0.4124 * r + 0.3576 * g + 0.1805 * b) / 0.95047);
        double y = f(0.2126 * r + 0.7152 * g + 0.0722 * b);
        double z = f((0.0193 * r + 0.1192 * g + 0.9505 * b) / 1.08883);
        return new double[]{116 * y - 16, 500 * (x - y), 200 * (y - z)};
    }
    private static double tuyenTinh(int v) {
        double s = v / 255.0;
        return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }
    private static double f(double t) { return t > 0.008856 ? Math.cbrt(t) : 7.787 * t + 16.0 / 116; }

    public static double giongMau(int a, int b) { return Math.max(0, 1 - khoangCachRGB(a, b) / 80.0); }

    public static double giongDang(boolean[] a, boolean[] b) {
        int giao = 0, hop = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] && b[i]) giao++;
            if (a[i] || b[i]) hop++;
        }
        return hop == 0 ? 0 : (double) giao / hop;
    }
}
