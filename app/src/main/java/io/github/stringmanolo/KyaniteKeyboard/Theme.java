package io.github.stringmanolo.KyaniteKeyboard;

import android.graphics.Color;

/** Colours of one theme. The layouts never change with the theme. */
final class Theme {
    final String id, name;
    final int bg, key, fn, text, hint, accent, shadow, mark;
    final float radius, markAlpha;
    final int[] edge;

    private Theme(String id, String name, String bg, String key, String fn, String text, String hint, String accent,
                  String shadow, float radius, int mark, float markAlpha, String... edge) {
        this.id = id; this.name = name;
        this.bg = c(bg); this.key = c(key); this.fn = c(fn); this.text = c(text); this.hint = c(hint);
        this.accent = c(accent); this.shadow = c(shadow); this.radius = radius; this.mark = mark; this.markAlpha = markAlpha;
        this.edge = new int[edge.length];
        for (int i = 0; i < edge.length; i++) this.edge[i] = c(edge[i]);
    }

    private static int c(String s) { return Color.parseColor(s); }

    static final Theme[] ALL = {
        new Theme("panel", "Panel", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#62b0ff", "#171614", 5, R.drawable.mark_k, .35f),
        new Theme("samurai", "Samurái", "#070707", "#232323", "#111111", "#f2f2f2", "#b4b4b4", "#4d94ff", "#444444", 2, R.drawable.mark_k, .35f),
        new Theme("kyanite", "Kyanite", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#b9d9f7", "#171614", 5, R.drawable.mark_kyanite, .4f, "#b362b0ff", "#663d8bea"),
        new Theme("dojo", "Dojo", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#e9e5dc", "#171614", 5, R.drawable.mark_dojo, .6f, "#59e9e5dc"),
        new Theme("washi", "Washi", "#e2dccd", "#fffdf7", "#d2cbba", "#1d2330", "#5c606b", "#2b4c8c", "#bdb4a0", 7, R.drawable.mark_washi, .7f),
        new Theme("sargadelos", "Sargadelos", "#eef1f6", "#ffffff", "#d5ddea", "#0b2a6f", "#4a5a82", "#1546a8", "#40000000", 7, R.drawable.mark_sargadelos, .75f, "#1546a8"),
        new Theme("cies", "Illas Cíes", "#e8dfcc", "#fffaf0", "#d6e6e2", "#143f45", "#4c6669", "#08737a", "#40000000", 7, R.drawable.mark_cies, .75f),
        new Theme("bandeira", "Bandeira", "#e6f3fb", "#ffffff", "#cbe4f4", "#10334d", "#4a6578", "#0a6fa8", "#40000000", 7, R.drawable.mark_bandeira, 1f, "#4fb3e8"),
        new Theme("meigas", "Meigas", "#120c1c", "#2a2038", "#1d1629", "#f1ebfa", "#b9abd0", "#6fb8ff", "#40000000", 7, R.drawable.mark_meigas, .75f),
    };

    static Theme byId(String id) {
        for (Theme t : ALL) if (t.id.equals(id)) return t;
        return ALL[0];
    }
}
