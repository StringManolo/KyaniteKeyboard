package io.github.stringmanolo.KyaniteKeyboard;

import android.graphics.RectF;
import android.view.KeyEvent;
import java.util.ArrayList;
import java.util.List;

final class Key {
    static final int CHAR = 0, SHIFT = 1, BACK = 2, ENTER = 3, SPACE = 4, SYM = 5, ABC = 6, ALTPAGE = 7, CTRL = 8, ALT = 9, CODE = 10;
    static final int LETTERS = 0, SYMBOLS = 1, SYMBOLS2 = 2;

    final String label;
    final int type;
    float weight = 1;
    int code;
    boolean fn, extra;
    String hint = "", alts = "";
    final RectF box = new RectF();

    private Key(String label, int type) { this.label = label; this.type = type; fn = type != CHAR && type != SPACE; }

    private Key w(float w) { weight = w; return this; }

    private static Key ch(String s) { return new Key(s, CHAR); }
    private static Key k(String s, int type) { return new Key(s, type); }
    private static Key code(String s, int code) { Key k = new Key(s, CODE); k.code = code; k.extra = true; return k; }

    private static List<Key> chars(String s) {
        List<Key> r = new ArrayList<Key>();
        for (int i = 0; i < s.length(); i++) r.add(ch(s.substring(i, i + 1)));
        return r;
    }

    private static List<Key> row(Object... items) {
        List<Key> r = new ArrayList<Key>();
        for (Object o : items) {
            if (o instanceof Key) r.add((Key) o);
            else for (Object k : (List<?>) o) r.add((Key) k);
        }
        return r;
    }

    /** Characters offered by a long press. */
    private static String accents(String c) {
        if (c.equals("a")) return "áàäâãª";
        if (c.equals("e")) return "éèëê€";
        if (c.equals("i")) return "íìïî";
        if (c.equals("o")) return "óòöôõº";
        if (c.equals("u")) return "úüùû";
        if (c.equals("n")) return "ñ";
        if (c.equals("c")) return "ç";
        if (c.equals(",")) return ";:'\"";
        if (c.equals(".")) return "?!¿¡…";
        if (c.equals("?")) return "¿";
        if (c.equals("!")) return "¡";
        if (c.equals("-")) return "_¯";
        if (c.equals("(")) return "[{<";
        if (c.equals(")")) return "]}>";
        return "";
    }

    static List<List<Key>> build(boolean gboard, int page, boolean extraKeys) {
        List<List<Key>> rows = new ArrayList<List<Key>>();
        if (extraKeys) {
            Key ctrl = k("CTRL", CTRL), alt = k("ALT", ALT);
            ctrl.extra = alt.extra = true;
            rows.add(row(code("ESC", KeyEvent.KEYCODE_ESCAPE), extra("/"), extra("-"), code("HOME", KeyEvent.KEYCODE_MOVE_HOME),
                code("↑", KeyEvent.KEYCODE_DPAD_UP), code("END", KeyEvent.KEYCODE_MOVE_END), code("PGUP", KeyEvent.KEYCODE_PAGE_UP)));
            rows.add(row(code("TAB", KeyEvent.KEYCODE_TAB), ctrl, alt, code("←", KeyEvent.KEYCODE_DPAD_LEFT),
                code("↓", KeyEvent.KEYCODE_DPAD_DOWN), code("→", KeyEvent.KEYCODE_DPAD_RIGHT), code("PGDN", KeyEvent.KEYCODE_PAGE_DOWN)));
        }
        Key enter = k("↵", ENTER), back = k("⌫", BACK), space = k(" ", SPACE);
        if (page == LETTERS && gboard) {
            List<Key> numbers = chars("1234567890");
            for (Key n : numbers) n.fn = true;
            rows.add(numbers);
            rows.add(chars("qwertyuiop"));
            rows.add(row(chars("asdfghjkl"), back.w(1.5f)));
            Key comma = ch(","), dot = ch(".");
            comma.fn = dot.fn = true;
            rows.add(row(k("⇧", SHIFT).w(1.5f), chars("zxcvbnm"), comma, dot));
            Key left = code("←", KeyEvent.KEYCODE_DPAD_LEFT), down = code("↓", KeyEvent.KEYCODE_DPAD_DOWN),
                up = code("↑", KeyEvent.KEYCODE_DPAD_UP), right = code("→", KeyEvent.KEYCODE_DPAD_RIGHT);
            left.extra = down.extra = up.extra = right.extra = false;
            rows.add(row(k("Ctrl", CTRL), k("Alt", ALT), k("?123", SYM).w(1.2f), space.w(2.8f), left, down, up, right, enter.w(1.3f)));
        } else {
            if (page == LETTERS) {
                List<Key> top = chars("qwertyuiop");
                for (int i = 0; i < 10; i++) top.get(i).hint = String.valueOf((i + 1) % 10);
                rows.add(top);
                rows.add(chars("asdfghjklñ"));
                rows.add(row(k("⇧", SHIFT).w(1.6f), chars("zxcvbnm"), back.w(1.6f)));
            } else if (page == SYMBOLS) {
                rows.add(chars("1234567890"));
                rows.add(chars("@#$%&*-+()"));
                rows.add(row(k("ALT", ALTPAGE).w(1.6f), chars("!\"':;/?"), back.w(1.6f)));
            } else {
                rows.add(chars("~`|•√π÷×{}"));
                Key tab = code("⇥", KeyEvent.KEYCODE_TAB);
                tab.extra = false;
                rows.add(row(tab, chars("£¢€°^_=[]")));
                rows.add(row(k("ALT", ALTPAGE).w(1.6f), chars("™®©¶\\<>"), back.w(1.6f)));
            }
            Key comma = ch(page == SYMBOLS2 ? "„" : ","), dot = ch(page == SYMBOLS2 ? "…" : ".");
            comma.fn = dot.fn = true;
            rows.add(row((page == LETTERS ? k("?123", SYM) : k("ABC", ABC)).w(2), comma, space.w(4.4f), dot, enter.w(2)));
        }
        for (List<Key> r : rows) for (Key key : r) if (key.type == CHAR) {
            key.alts = key.hint + accents(key.label);
            if (key.label.equals("(")) key.hint = "[";
            if (key.label.equals(")")) key.hint = "]";
            if (key.label.equals("-") && !key.extra) key.hint = "¯";
        }
        return rows;
    }

    private static Key extra(String s) { Key k = ch(s); k.extra = true; return k; }
}
