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
        new Theme("securitydojo", "Security Dojo", "#3c3b37", "#57564f", "#46453f", "#f2f1f0", "#c9c7bf", "#f2a35c", "#171614", 5, R.drawable.mark_k, 0.45f),
        new Theme("panel", "Panel", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#62b0ff", "#171614", 5, R.drawable.mark_k, .35f),
        new Theme("samurai", "Samurái", "#070707", "#232323", "#111111", "#f2f2f2", "#b4b4b4", "#4d94ff", "#444444", 2, R.drawable.mark_k, .35f),
        new Theme("kyanite", "Kyanite", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#b9d9f7", "#171614", 5, R.drawable.mark_kyanite, .4f, "#b362b0ff", "#663d8bea"),
        new Theme("dojo", "道場", "#2b2a27", "#4a4944", "#37362f", "#ffffff", "#c9c7bf", "#e9e5dc", "#171614", 5, R.drawable.mark_dojo, .6f, "#59e9e5dc"),
        new Theme("washi", "Washi", "#e2dccd", "#fffdf7", "#d2cbba", "#1d2330", "#5c606b", "#2b4c8c", "#bdb4a0", 7, R.drawable.mark_washi, .7f),
        new Theme("sargadelos", "Sargadelos", "#eef1f6", "#ffffff", "#d5ddea", "#0b2a6f", "#4a5a82", "#1546a8", "#40000000", 7, R.drawable.mark_sargadelos, .75f, "#1546a8"),
        new Theme("cies", "Illas Cíes", "#e8dfcc", "#fffaf0", "#d6e6e2", "#143f45", "#4c6669", "#08737a", "#40000000", 7, R.drawable.mark_cies, .75f),
        new Theme("bandeira", "Bandeira", "#e6f3fb", "#ffffff", "#cbe4f4", "#10334d", "#4a6578", "#0a6fa8", "#40000000", 7, R.drawable.mark_bandeira, 1f, "#4fb3e8"),
        new Theme("meigas", "Meigas", "#120c1c", "#2a2038", "#1d1629", "#f1ebfa", "#b9abd0", "#6fb8ff", "#40000000", 7, R.drawable.mark_meigas, .75f),
        new Theme("lagoa", "Lagoa", "#d8d4c4", "#fffef8", "#c9d8f5", "#10245a", "#4a5a82", "#0a5be0", "#40000000", 5, R.drawable.mark_wave, 0.75f),
        new Theme("cristal", "Cristal", "#0e141c", "#2a3543", "#1a222d", "#ffffff", "#a9bccd", "#35d69a", "#05080c", 8, R.drawable.mark_k, 0.45f),
        new Theme("fluido", "Fluido", "#eaeef4", "#ffffff", "#d5dbe4", "#1a1a1a", "#5c6280", "#3d4fc0", "#40000000", 7, R.drawable.mark_k, 0.6f),
        new Theme("mareira", "Mareira", "#211733", "#44335f", "#31244a", "#fdeef0", "#b7a3c4", "#f58a6b", "#120c1c", 10, R.drawable.mark_wave, 0.75f),
        new Theme("pergameo", "Pergameo", "#cccccc", "#eeeeee", "#bbbbbb", "#000000", "#444444", "#4a5f86", "#555555", 2, R.drawable.mark_k, 0.6f),
        new Theme("toxo", "Toxo", "#1d1220", "#3b2a3e", "#2e1e30", "#fbeede", "#b39cae", "#f2b81e", "#0c060d", 7, R.drawable.mark_k, 0.5f),
        new Theme("brote", "Brote", "#e4edd9", "#fdfff8", "#c8dabb", "#1f2a1a", "#56664a", "#47663b", "#40000000", 13, R.drawable.mark_k, 0.6f),
        new Theme("nacre", "Nacre", "#232548", "#4a4c70", "#34365a", "#ffffff", "#bdbbe0", "#7fe0d6", "#0a0b1c", 8, R.drawable.mark_k, 0.45f),
        new Theme("faro", "Faro", "#0d1728", "#1d2d47", "#16233a", "#eaf0fa", "#94a6c0", "#ffd76a", "#050a14", 10, R.drawable.mark_star, 0.8f),
        new Theme("ardora", "Ardora", "#06121d", "#11293a", "#0c1d2b", "#e4fbf8", "#7ea9b0", "#4ff2e0", "#02080d", 12, R.drawable.mark_wave, 0.8f),
        new Theme("beirado", "Beirado", "#15161b", "#23252d", "#1b1c22", "#f4efe8", "#9c9aa2", "#f0a24e", "#08090b", 6, R.drawable.mark_k, 0.45f),
        new Theme("constela", "Constela", "#08141c", "#132a33", "#0e2029", "#e6fff2", "#8fb8a8", "#6cf2a8", "#030a0e", 10, R.drawable.mark_star, 0.8f),
        new Theme("caballeros", "Caballeros", "#0a0a0b", "#1e1e20", "#131315", "#ececec", "#8a8a8c", "#e86820", "#000000", 9, R.drawable.mark_shield, 0.8f),
        new Theme("mago", "Mago", "#0c0b0e", "#201c26", "#15131a", "#f3e8c8", "#a89e80", "#c99a3c", "#000000", 9, R.drawable.mark_sigil, 0.85f),
    };

    static Theme byId(String id) {
        for (Theme t : ALL) if (t.id.equals(id)) return t;
        return ALL[0];
    }
}
