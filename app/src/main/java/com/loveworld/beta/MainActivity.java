package com.loveworld.beta;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;

import java.security.MessageDigest;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(12, 7, 9);
    private final int PANEL = Color.rgb(29, 12, 17);
    private final int RED = Color.rgb(157, 22, 48);
    private final int LIGHT = Color.rgb(248, 232, 236);
    private SharedPreferences prefs;
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("lw_private_beta", MODE_PRIVATE);
        showStart();
    }

    private void setup() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(26), dp(28), dp(26), dp(24));
        root.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private EditText field(String hint, boolean password) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setHintTextColor(Color.rgb(164, 135, 143));
        e.setTextColor(LIGHT);
        e.setTextSize(16);
        e.setPadding(dp(16), 0, dp(16), 0);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        if (password) e.setInputType(129);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(54));
        lp.bottomMargin = dp(14);
        root.addView(e, lp);
        return e;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52));
        lp.bottomMargin = dp(12);
        root.addView(b, lp);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void brand() {
        space(42);
        TextView heart = text("♥", 58, RED, true);
        root.addView(heart, new LinearLayout.LayoutParams(-1, dp(72)));
        TextView title = text("LOVE WORLD", 29, LIGHT, true);
        title.setLetterSpacing(0.12f);
        root.addView(title);
        TextView sub = text("YOUR LOVE. YOUR WORLD.", 10, Color.rgb(190, 117, 135), true);
        sub.setLetterSpacing(0.22f);
        root.addView(sub);
    }

    private void showStart() {
        setup();
        brand();
        space(54);
        button("Войти", this::showLogin);
        button("Создать аккаунт", this::showRegister);
        space(18);
        root.addView(text("ЗАКРЫТАЯ БЕТА • ВЕРСИЯ 0.1", 11, Color.rgb(160, 119, 130), true));
        space(12);
        root.addView(text("Пока только на этом устройстве", 12, Color.rgb(160, 140, 146), false));
    }

    private void showRegister() {
        setup(); brand(); space(28);
        root.addView(text("Создание аккаунта", 21, LIGHT, true));
        space(20);
        EditText name = field("Твоё имя", false);
        EditText pass = field("Пароль (от 6 символов)", true);
        EditText repeat = field("Повтори пароль", true);
        button("Зарегистрироваться", () -> {
            String n = name.getText().toString().trim();
            String p = pass.getText().toString();
            String r = repeat.getText().toString();
            if (n.length() < 2) { msg("Введи имя (минимум 2 символа)"); return; }
            if (p.length() < 6) { msg("Пароль должен быть не короче 6 символов"); return; }
            if (!p.equals(r)) { msg("Пароли не совпадают"); return; }
            if (prefs.contains("user_hash")) { msg("На этом устройстве аккаунт уже создан. Войди в него."); return; }
            prefs.edit().putString("username", n).putString("user_hash", hash(p)).apply();
            hideKeyboard();
            showHome();
        });
        button("Назад", this::showStart);
    }

    private void showLogin() {
        setup(); brand(); space(28);
        root.addView(text("Вход", 21, LIGHT, true));
        space(20);
        EditText name = field("Твоё имя", false);
        EditText pass = field("Пароль", true);
        button("Войти", () -> {
            String savedName = prefs.getString("username", "");
            String savedHash = prefs.getString("user_hash", "");
            if (savedHash.isEmpty()) { msg("Сначала создай аккаунт на этом устройстве"); return; }
            if (!savedName.equals(name.getText().toString().trim()) || !savedHash.equals(hash(pass.getText().toString()))) {
                msg("Неверное имя или пароль"); return;
            }
            hideKeyboard(); showHome();
        });
        button("Назад", this::showStart);
    }

    private void showHome() {
        setup(); brand(); space(34);
        String n = prefs.getString("username", "Пользователь");
        root.addView(text("Добро пожаловать, " + n + "!", 20, LIGHT, true));
        space(14);
        root.addView(text("ТВОЁ ПРОСТРАНСТВО ДЛЯ ДВОИХ", 11, Color.rgb(190,117,135), true));
        space(28);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(18), dp(24), dp(18), dp(24));
        card.setBackgroundColor(PANEL);
        card.addView(text("♥", 42, RED, true));
        card.addView(text("LOVE WORLD", 20, LIGHT, true));
        card.addView(text("Бета-версия 0.1", 12, Color.rgb(190,117,135), false));
        root.addView(card, new LinearLayout.LayoutParams(-1, dp(170)));
        space(24);
        button("Мой профиль", () -> msg("Профиль будет расширен в следующем обновлении."));
        button("Выйти из аккаунта", this::showStart);
        space(10);
        root.addView(text("Данные аккаунта хранятся только на этом телефоне.", 11, Color.rgb(160,140,146), false));
    }

    private String hash(String s) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
            StringBuilder out = new StringBuilder();
            for (byte b : bytes) out.append(String.format("%02x", b));
            return out.toString();
        } catch (Exception e) { return ""; }
    }

    private void msg(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
        } catch (Exception ignored) {}
    }
}
