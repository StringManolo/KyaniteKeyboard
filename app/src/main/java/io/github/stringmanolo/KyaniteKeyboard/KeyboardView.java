package io.github.stringmanolo.KyaniteKeyboard;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.SparseArray;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/** Draws the whole keyboard and turns touches into calls to {@link KeyboardService}. */
final class KeyboardView extends View {
    private static final int OFF = 0, ONCE = 1, LOCK = 2;
    private static final String[] MENU = {"copy", "paste", "all"};

    private final KeyboardService ime;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;
    private Prefs prefs;
    private Theme theme;
    private List<List<Key>> rows;
    private int page = Key.LETTERS, shift = OFF, ctrl = OFF, alt = OFF;
    private long lastShift;
    private boolean menu, manualShift; // auto capitals must not turn arrows into Shift+arrows

    private final class Touch implements Runnable {
        Key key;
        float downX, x;
        boolean done, popup, repeating;
        final RectF popupBox = new RectF();

        /** Long press, and auto repeat for delete and the arrows. */
        @Override public void run() {
            if (done) return;
            if (repeats(key)) { repeating = true; fire(key, null); postDelayed(this, 50); }
            else if (key.type == Key.CTRL || key.type == Key.ALT) { setMod(key.type, LOCK); done = true; }
            else if (key.alts.length() > 0) {
                popup = true;
                float w = Math.max(key.box.width(), 36 * dp) * key.alts.length();
                float left = Math.max(0, Math.min(key.box.centerX() - w / 2, getWidth() - w));
                float top = Math.max(0, key.box.top - key.box.height() - 6 * dp);
                popupBox.set(left, top, left + w, top + key.box.height());
            }
            invalidate();
        }
    }

    private final SparseArray<Touch> touches = new SparseArray<Touch>();

    KeyboardView(KeyboardService ime) {
        super(ime);
        this.ime = ime;
        dp = getResources().getDisplayMetrics().density;
        reload(false);
    }

    void reload(boolean symbols) {
        prefs = new Prefs(getContext());
        theme = Theme.byId(prefs.theme());
        page = symbols ? Key.SYMBOLS : Key.LETTERS;
        shift = ctrl = alt = OFF;
        menu = false;
        cancelAll();
        rebuild();
    }

    void autoShift(boolean on) {
        if (shift != LOCK) { shift = on ? ONCE : OFF; manualShift = false; invalidate(); }
    }

    private void rebuild() {
        rows = Key.build(prefs.gboard(), page, prefs.extraKeys());
        requestLayout();
        if (getWidth() > 0) place(getWidth());
        invalidate();
    }

    private boolean landscape() { return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE; }
    private float rowHeight(List<Key> row) {
        boolean extra = row.get(0).extra;
        return dp * (landscape() ? (extra ? 28 : 34) : (extra ? 36 : 46));
    }

    @Override protected void onMeasure(int wSpec, int hSpec) {
        float h = 13 * dp - 5 * dp;
        for (List<Key> r : rows) h += rowHeight(r) + 5 * dp;
        setMeasuredDimension(MeasureSpec.getSize(wSpec), (int) h);
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) { place(w); }

    private void place(int width) {
        float y = 5 * dp, gap = 4 * dp;
        for (List<Key> row : rows) {
            float total = 0;
            for (Key k : row) total += k.weight;
            float unit = (width - 6 * dp - gap * (row.size() - 1)) / total, x = 3 * dp, h = rowHeight(row);
            for (Key k : row) {
                k.box.set(x, y, x + unit * k.weight, y + h);
                x += unit * k.weight + gap;
            }
            y += h + 5 * dp;
        }
    }

    // ------------------------------------------------------------------ drawing

    private static int alpha(int color, int a) { return (color & 0x00ffffff) | (a << 24); }

    private void box(Canvas c, RectF r, int color) {
        paint.setColor(color);
        c.drawRoundRect(r, theme.radius * dp, theme.radius * dp, paint);
    }

    private void text(Canvas c, String s, float x, float cy, float size, int color) {
        paint.setColor(color);
        paint.setTextSize(size * dp);
        paint.setTextAlign(Paint.Align.CENTER);
        c.drawText(s, x, cy - (paint.ascent() + paint.descent()) / 2, paint);
    }

    private void icon(Canvas c, int res, float cx, float cy, int tint, float opacity) {
        Drawable d = getContext().getDrawable(res).mutate();
        int w = d.getIntrinsicWidth(), h = d.getIntrinsicHeight();
        d.setBounds((int) (cx - w / 2f), (int) (cy - h / 2f), (int) (cx + w / 2f), (int) (cy + h / 2f));
        if (tint != 0) d.setTint(tint);
        d.setAlpha((int) (255 * opacity));
        d.draw(c);
    }

    @Override protected void onDraw(Canvas c) {
        c.drawColor(theme.bg);
        if (theme.edge.length == 1) {
            paint.setColor(theme.edge[0]);
            c.drawRect(0, 0, getWidth(), 2 * dp, paint);
        } else if (theme.edge.length == 2) {
            paint.setColor(0xffffffff);
            paint.setShader(new LinearGradient(0, 0, getWidth() * .5f, 0, theme.edge, new float[] {.76f, .77f}, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, getWidth() * .5f, 2 * dp, paint);
            paint.setShader(null);
        }
        for (List<Key> row : rows) for (Key k : row) draw(c, k);
        for (int i = 0; i < touches.size(); i++) {
            Touch t = touches.valueAt(i);
            if (t.popup && !t.done) drawPopup(c, t);
        }
        if (menu) drawMenu(c);
    }

    private boolean pressed(Key k) {
        for (int i = 0; i < touches.size(); i++) if (touches.valueAt(i).key == k && !touches.valueAt(i).done) return true;
        return false;
    }

    private void draw(Canvas c, Key k) {
        RectF r = k.box;
        boolean on = (k.type == Key.SHIFT && shift == LOCK) || (k.type == Key.CTRL && ctrl != OFF) || (k.type == Key.ALT && alt != OFF);
        if (k.extra) box(c, r, alpha(theme.hint, 22));
        else {
            box(c, new RectF(r.left, r.top + 2 * dp, r.right, r.bottom), theme.shadow);
            box(c, new RectF(r.left, r.top, r.right, r.bottom - 2 * dp), k.fn ? theme.fn : theme.key);
        }
        if (k.type == Key.ENTER) box(c, r, alpha(theme.accent, 36));
        if (on) box(c, r, alpha(theme.accent, 90));
        if (pressed(k)) box(c, r, alpha(theme.text, 50));
        float cx = r.centerX(), cy = r.centerY() - dp;
        if (k.type == Key.SPACE) {
            icon(c, theme.mark, cx, cy, 0, theme.markAlpha);
            text(c, "‹", r.left + 12 * dp, cy, 14, alpha(theme.text, 76));
            text(c, "›", r.right - 12 * dp, cy, 14, alpha(theme.text, 76));
        } else if (k.type == Key.SHIFT) icon(c, R.drawable.ic_shift, cx, cy, shift == OFF ? theme.text : theme.accent, 1);
        else if (k.type == Key.BACK) icon(c, R.drawable.ic_back, cx, cy, theme.text, 1);
        else if (k.type == Key.ENTER) icon(c, R.drawable.ic_enter, cx, cy, theme.accent, 1);
        else {
            String s = shift != OFF && k.type == Key.CHAR && page == Key.LETTERS ? k.label.toUpperCase() : k.label;
            float size = k.extra ? 12 : s.length() > 1 ? 13 : 20;
            text(c, s, cx, cy, size, k.extra ? theme.hint : theme.text);
        }
        if (k.hint.length() > 0) text(c, k.hint, r.right - 7 * dp, r.top + 9 * dp, 10, theme.hint);
    }

    private int choice(Touch t) {
        int n = t.key.alts.length();
        return Math.max(0, Math.min(n - 1, (int) ((t.x - t.popupBox.left) / (t.popupBox.width() / n))));
    }

    private void drawPopup(Canvas c, Touch t) {
        box(c, t.popupBox, theme.fn);
        float w = t.popupBox.width() / t.key.alts.length();
        for (int i = 0; i < t.key.alts.length(); i++) {
            float left = t.popupBox.left + i * w;
            if (i == choice(t)) box(c, new RectF(left, t.popupBox.top, left + w, t.popupBox.bottom), alpha(theme.accent, 110));
            String s = t.key.alts.substring(i, i + 1);
            text(c, shift != OFF ? s.toUpperCase() : s, left + w / 2, t.popupBox.centerY(), 20, theme.text);
        }
    }

    private RectF menuBox() { return new RectF(10 * dp, 4 * dp, getWidth() - 10 * dp, 54 * dp); }

    private void drawMenu(Canvas c) {
        RectF r = menuBox();
        paint.setColor(theme.shadow);
        c.drawRoundRect(new RectF(r.left, r.top + 3 * dp, r.right, r.bottom + 3 * dp), 25 * dp, 25 * dp, paint);
        paint.setColor(theme.fn);
        c.drawRoundRect(r, 25 * dp, 25 * dp, paint);
        int[] names = {R.string.copy_selection, R.string.paste, R.string.copy_all};
        for (int i = 0; i < 3; i++) text(c, getContext().getString(names[i]), r.left + r.width() * (i + .5f) / 3, r.centerY(), 13, theme.text);
    }

    // ------------------------------------------------------------------ touch

    private static boolean repeats(Key k) { return k.type == Key.BACK || k.type == Key.CODE; }

    private Key find(float x, float y) {
        Key best = null;
        float dist = Float.MAX_VALUE;
        for (List<Key> row : rows) for (Key k : row) {
            float dx = Math.max(0, Math.max(k.box.left - x, x - k.box.right));
            float dy = Math.max(0, Math.max(k.box.top - y, y - k.box.bottom));
            if (dx * dx + dy * dy < dist) { dist = dx * dx + dy * dy; best = k; }
        }
        return best;
    }

    private void cancelAll() {
        for (int i = 0; i < touches.size(); i++) { touches.valueAt(i).done = true; removeCallbacks(touches.valueAt(i)); }
        touches.clear();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            if (menu) {
                menu = false;
                RectF r = menuBox();
                if (r.contains(e.getX(i), e.getY(i))) ime.clip(MENU[Math.min(2, (int) ((e.getX(i) - r.left) / (r.width() / 3)))]);
                invalidate();
                return true;
            }
            // fast typing: the earlier finger is written before the new one
            List<Touch> earlier = new ArrayList<Touch>();
            for (int n = 0; n < touches.size(); n++) earlier.add(touches.valueAt(n));
            for (Touch t : earlier) if (!t.done && !t.popup && (t.key.type == Key.CHAR || t.key.type == Key.SPACE)) finish(t);
            Touch t = new Touch();
            t.key = find(e.getX(i), e.getY(i));
            t.downX = t.x = e.getX(i);
            touches.put(id, t);
            if (prefs.vibrate()) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (repeats(t.key)) fire(t.key, null);
            postDelayed(t, 350);
        } else if (action == MotionEvent.ACTION_MOVE) {
            for (int n = 0; n < e.getPointerCount(); n++) {
                Touch t = touches.get(e.getPointerId(n));
                if (t == null || t.done) continue;
                t.x = e.getX(n);
                if (t.key.type == Key.SPACE && Math.abs(t.x - t.downX) > 36 * dp) {
                    t.done = true;
                    removeCallbacks(t);
                    menu = true;
                }
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            Touch t = touches.get(id);
            if (t != null) {
                t.x = e.getX(i);
                if (!t.done) finish(t);
                touches.remove(id);
            }
        } else if (action == MotionEvent.ACTION_CANCEL) cancelAll();
        invalidate();
        return true;
    }

    private void finish(Touch t) {
        t.done = true;
        removeCallbacks(t);
        if (t.popup) fire(t.key, t.key.alts.substring(choice(t), choice(t) + 1));
        else if (!repeats(t.key)) fire(t.key, null);
    }

    private void setMod(int type, int state) {
        if (type == Key.CTRL) ctrl = state; else alt = state;
    }

    private void fire(Key k, String chosen) {
        if (k.type == Key.CTRL) ctrl = ctrl == OFF ? ONCE : OFF;
        else if (k.type == Key.ALT) alt = alt == OFF ? ONCE : OFF;
        else if (k.type == Key.SHIFT) {
            long now = System.currentTimeMillis();
            shift = shift == ONCE && now - lastShift < 350 ? LOCK : shift == OFF ? ONCE : OFF;
            lastShift = now;
            manualShift = shift != OFF;
        } else if (k.type == Key.SYM) { page = Key.SYMBOLS; rebuild(); }
        else if (k.type == Key.ABC) { page = Key.LETTERS; rebuild(); }
        else if (k.type == Key.ALTPAGE) { page = page == Key.SYMBOLS ? Key.SYMBOLS2 : Key.SYMBOLS; rebuild(); }
        else {
            boolean c = ctrl != OFF, a = alt != OFF;
            if (k.type == Key.BACK) ime.key(android.view.KeyEvent.KEYCODE_DEL, c, a, false);
            else if (k.type == Key.CODE) ime.key(k.code, c, a, shift != OFF && manualShift);
            else if (k.type == Key.ENTER) ime.enter(c, a);
            else {
                String s = chosen != null ? chosen : k.label;
                if (shift != OFF && page == Key.LETTERS) s = s.toUpperCase();
                ime.type(s, c, a);
            }
            if (ctrl == ONCE) ctrl = OFF;
            if (alt == ONCE) alt = OFF;
            if (shift == ONCE) shift = OFF;
            if (k.type == Key.CHAR || k.type == Key.SPACE || k.type == Key.ENTER) ime.updateShift();
        }
        invalidate();
    }

    @Override protected void onDetachedFromWindow() {
        cancelAll();
        super.onDetachedFromWindow();
    }
}
