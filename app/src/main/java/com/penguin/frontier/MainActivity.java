package com.penguin.frontier;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int resources = 0;
    private TextView status;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(25, 55, 65));

        TextView title = new TextView(this);
        title.setText("ПИНГВИНЬЯ ГРАНИЦА");
        title.setTextColor(Color.rgb(255, 211, 106));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        layout.addView(title, new LinearLayout.LayoutParams(-1, 80));

        TextView description = new TextView(this);
        description.setText("Экспедиция начинается! Исследуй остров и собирай ресурсы.");
        description.setTextColor(Color.WHITE);
        description.setTextSize(18);
        description.setGravity(Gravity.CENTER);
        layout.addView(description, new LinearLayout.LayoutParams(-1, 70));

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(20);
        status.setGravity(Gravity.CENTER);
        layout.addView(status, new LinearLayout.LayoutParams(-1, 60));
        updateStatus();

        Button collect = new Button(this);
        collect.setText("СОБРАТЬ РЕСУРСЫ");
        collect.setOnClickListener(v -> { resources++; updateStatus(); });
        layout.addView(collect, new LinearLayout.LayoutParams(280, 64));

        Button map = new Button(this);
        map.setText("СМЕНИТЬ ОСТРОВ");
        map.setOnClickListener(v -> {
            String[] islands = {"Зелёная долина", "Синие ледники", "Красные пустоши", "Туманный архипелаг", "Ночная тайга"};
            int next = (int)(Math.random() * islands.length);
            description.setText("Текущий остров: " + islands[next] + "\nСобирай ресурсы и готовься к экспедиции!");
        });
        layout.addView(map, new LinearLayout.LayoutParams(280, 64));
        setContentView(layout);
    }

    private void updateStatus() {
        status.setText("🐧 Уровень " + (1 + resources / 10) + "     Лом: " + resources);
    }
}
