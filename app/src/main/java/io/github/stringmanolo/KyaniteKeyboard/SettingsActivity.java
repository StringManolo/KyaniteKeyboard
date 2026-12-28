package io.github.stringmanolo.KyaniteKeyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private LinearLayout page;
    private Prefs prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = new Prefs(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        page.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);

        button(R.string.enable, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); }
        });
        button(R.string.choose, new View.OnClickListener() {
            @Override public void onClick(View v) { ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker(); }
        });
        label(R.string.layout);
        spinner(new String[] {"Hacker's Keyboard", "Gboard"}, prefs.gboard() ? 1 : 0, new Picked() {
            @Override public void pick(int i) { prefs.p.edit().putBoolean("gboard", i == 1).apply(); }
        });
        label(R.string.theme);
        String[] names = new String[Theme.ALL.length];
        int selected = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = Theme.ALL[i].name;
            if (Theme.ALL[i].id.equals(prefs.theme())) selected = i;
        }
        spinner(names, selected, new Picked() {
            @Override public void pick(int i) { prefs.p.edit().putString("theme", Theme.ALL[i].id).apply(); }
        });
        check(R.string.extra_keys, "extra", prefs.extraKeys());
        check(R.string.vibrate, "vibrate", prefs.vibrate());
        EditText test = new EditText(this);
        test.setHint(R.string.try_here);
        page.addView(test);
    }

    private interface Picked { void pick(int i); }

    private void label(int text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setPadding(0, 24, 0, 0);
        page.addView(t);
    }

    private void button(int text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(click);
        page.addView(b);
    }

    private void spinner(String[] items, int selected, final Picked picked) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items));
        s.setSelection(selected);
        s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int i, long id) { picked.pick(i); }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        });
        page.addView(s);
    }

    private void check(int text, final String key, boolean on) {
        CheckBox c = new CheckBox(this);
        c.setText(text);
        c.setChecked(on);
        c.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean v) { prefs.p.edit().putBoolean(key, v).apply(); }
        });
        page.addView(c);
    }
}
