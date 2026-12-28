package io.github.stringmanolo.KyaniteKeyboard;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.os.Binder;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

/** Lets KyaniteAndroid read and change the keyboard's settings. No text ever goes through here. */
public class ConfigProvider extends ContentProvider {
    private boolean allowed() {
        String p = getCallingPackage();
        return Binder.getCallingUid() == Process.myUid() || "io.github.stringmanolo.KyaniteAndroid".equals(p)
            || "io.github.stringmanolo.KyaniteAndroid.debug".equals(p);
    }

    @Override public Bundle call(String method, String arg, Bundle extras) {
        if (!allowed()) throw new SecurityException("Only KyaniteAndroid can configure this keyboard");
        Context c = getContext();
        Prefs prefs = new Prefs(c);
        if ("set".equals(method) && extras != null) {
            if (extras.containsKey("gboard")) prefs.p.edit().putBoolean("gboard", extras.getBoolean("gboard")).apply();
            if (extras.containsKey("theme")) prefs.p.edit().putString("theme", extras.getString("theme")).apply();
            if (extras.containsKey("extra")) prefs.p.edit().putBoolean("extra", extras.getBoolean("extra")).apply();
            if (extras.containsKey("vibrate")) prefs.p.edit().putBoolean("vibrate", extras.getBoolean("vibrate")).apply();
        }
        Bundle r = new Bundle();
        r.putBoolean("gboard", prefs.gboard());
        r.putString("theme", prefs.theme());
        r.putBoolean("extra", prefs.extraKeys());
        r.putBoolean("vibrate", prefs.vibrate());
        String[] ids = new String[Theme.ALL.length], names = new String[Theme.ALL.length];
        for (int i = 0; i < ids.length; i++) { ids[i] = Theme.ALL[i].id; names[i] = Theme.ALL[i].name; }
        r.putStringArray("themeIds", ids);
        r.putStringArray("themeNames", names);
        boolean enabled = false;
        for (InputMethodInfo m : ((InputMethodManager) c.getSystemService(Context.INPUT_METHOD_SERVICE)).getEnabledInputMethodList())
            enabled |= m.getPackageName().equals(c.getPackageName());
        String current = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        r.putBoolean("enabled", enabled);
        r.putBoolean("selected", current != null && current.startsWith(c.getPackageName() + "/"));
        return r;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
