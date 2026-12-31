package io.github.stringmanolo.KyaniteKeyboard;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    final SharedPreferences p;
    Prefs(Context c) { p = c.getSharedPreferences("keyboard", Context.MODE_PRIVATE); }
    boolean gboard() { return p.getBoolean("gboard", false); }
    String theme() { return p.getString("theme", "securitydojo"); }
    boolean extraKeys() { return p.getBoolean("extra", true); }
    boolean vibrate() { return p.getBoolean("vibrate", true); }
}
