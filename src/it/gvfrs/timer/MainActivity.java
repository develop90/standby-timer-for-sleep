package it.gvfrs.timer;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView current;
    private EditText custom;
    private int minutes;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        minutes = getSharedPreferences("timer",0).getInt("minutes",60);
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(70, 24, 70, 24); l.setGravity(Gravity.CENTER);
        TextView title = new TextView(this); title.setText("Standby Timer for Sleep"); title.setTextSize(26); l.addView(title);
        current = new TextView(this); current.setTextSize(20); l.addView(current); update();
        LinearLayout presets = new LinearLayout(this); presets.setGravity(Gravity.CENTER);
        for (int n : new int[]{30, 60, 90, 120}) {
            Button b1 = new Button(this); b1.setText(n + " min");
            b1.setOnClickListener(v -> save(n)); presets.addView(b1);
        }
        l.addView(presets);
        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER);
        custom = new EditText(this); custom.setSingleLine(true); custom.setInputType(InputType.TYPE_CLASS_NUMBER);
        custom.setHint("Minuti"); custom.setTextSize(18);
        row.addView(custom, new LinearLayout.LayoutParams(300, -2));
        Button apply = new Button(this); apply.setText("Imposta minuti");
        apply.setOnClickListener(v -> {
            try {
                int value = Integer.parseInt(custom.getText().toString().trim());
                if (value < 1 || value > 10080) throw new NumberFormatException();
                save(value);
                Toast.makeText(this, "Timer impostato: " + value + " min", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                custom.setError("Inserisci da 1 a 10080 minuti");
                custom.requestFocus();
            }
        });
        row.addView(apply); l.addView(row);
        Button settings = new Button(this); settings.setText("Servizio di accessibilità");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(settings);
        TextView note = new TextView(this); note.setText("All'avviso premi un tasto per continuare; altrimenti la riproduzione va in pausa."); note.setTextSize(16); l.addView(note);
        setContentView(l);
    }
    private void save(int value) {
        minutes=value; getSharedPreferences("timer",0).edit().putInt("minutes",value).apply();
        update(); TimerService.resetIfRunning();
    }
    private void update() { current.setText("Tempo di inattività: " + minutes + " minuti"); }
}
