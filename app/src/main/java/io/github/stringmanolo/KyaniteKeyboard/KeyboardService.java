package io.github.stringmanolo.KyaniteKeyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

public class KeyboardService extends InputMethodService {
    /** Set by KyaniteAndroid in its terminal and desktop views: they handle the clipboard menu themselves. */
    static final String KYANITE_CLIP = "kyanite.clip";
    static final String COMMAND = "io.github.stringmanolo.kyanite.clip.";

    private KeyboardView view;

    // kept in a field: SharedPreferences only holds listeners weakly
    private final SharedPreferences.OnSharedPreferenceChangeListener changed = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) { if (view != null) view.reload(false); }
    };

    @Override public void onCreate() {
        super.onCreate();
        new Prefs(this).p.registerOnSharedPreferenceChangeListener(changed);
    }

    @Override public View onCreateInputView() {
        view = new KeyboardView(this);
        return view;
    }

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        view.reload(cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME);
        updateShift();
    }

    void updateShift() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo info = getCurrentInputEditorInfo();
        if (view == null || ic == null || info == null) return;
        view.autoShift((info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT && ic.getCursorCapsMode(info.inputType) != 0);
    }

    void type(String s, boolean ctrl, boolean alt) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (ctrl || alt) {
            KeyEvent[] events = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD).getEvents(s.toLowerCase().toCharArray());
            if (events != null) for (KeyEvent e : events) if (!KeyEvent.isModifierKey(e.getKeyCode())) {
                key(e.getKeyCode(), ctrl, alt, false);
                return;
            }
        }
        ic.commitText(s, 1);
    }

    private void send(InputConnection ic, long time, int action, int code, int meta) {
        ic.sendKeyEvent(new KeyEvent(time, SystemClock.uptimeMillis(), action, code, 0, meta,
            KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE));
    }

    /** Presses a key with real modifier key events around it (X11 programs need them). */
    void key(int code, boolean ctrl, boolean alt, boolean shift) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        int[] mods = {ctrl ? KeyEvent.KEYCODE_CTRL_LEFT : 0, alt ? KeyEvent.KEYCODE_ALT_LEFT : 0, shift ? KeyEvent.KEYCODE_SHIFT_LEFT : 0};
        int[] bits = {KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON, KeyEvent.META_ALT_ON | KeyEvent.META_ALT_LEFT_ON,
            KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON};
        long time = SystemClock.uptimeMillis();
        int meta = 0;
        for (int i = 0; i < 3; i++) if (mods[i] != 0) { meta |= bits[i]; send(ic, time, KeyEvent.ACTION_DOWN, mods[i], meta); }
        send(ic, time, KeyEvent.ACTION_DOWN, code, meta);
        send(ic, time, KeyEvent.ACTION_UP, code, meta);
        for (int i = 2; i >= 0; i--) if (mods[i] != 0) { meta &= ~bits[i]; send(ic, time, KeyEvent.ACTION_UP, mods[i], meta); }
    }

    void enter(boolean ctrl, boolean alt) {
        EditorInfo info = getCurrentInputEditorInfo();
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || info == null) return;
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        boolean useAction = !ctrl && !alt && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
            && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED;
        if (useAction) ic.performEditorAction(action); else key(KeyEvent.KEYCODE_ENTER, ctrl, alt, false);
    }

    private boolean password() {
        int t = getCurrentInputEditorInfo().inputType;
        int cls = t & InputType.TYPE_MASK_CLASS, v = t & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_NUMBER) return v == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        return v == InputType.TYPE_TEXT_VARIATION_PASSWORD || v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            || v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
    }

    void clip(String what) {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo info = getCurrentInputEditorInfo();
        if (ic == null || info == null) return;
        if (KYANITE_CLIP.equals(info.privateImeOptions)) {
            ic.performPrivateCommand(COMMAND + what, null);
            return;
        }
        if (what.equals("paste")) {
            ic.performContextMenuAction(android.R.id.paste);
            return;
        }
        CharSequence text = null;
        if (!password()) {
            if (what.equals("copy")) text = ic.getSelectedText(0);
            else {
                ExtractedText all = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (all != null) text = all.text;
                else {
                    CharSequence a = ic.getTextBeforeCursor(100000, 0), b = ic.getSelectedText(0), c = ic.getTextAfterCursor(100000, 0);
                    text = "" + (a == null ? "" : a) + (b == null ? "" : b) + (c == null ? "" : c);
                }
            }
        }
        if (text == null || text.length() == 0) {
            Toast.makeText(this, R.string.nothing, Toast.LENGTH_SHORT).show();
            return;
        }
        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("", text));
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }
}
