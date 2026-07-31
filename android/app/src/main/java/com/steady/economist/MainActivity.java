package com.steady.economist;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StudyData.validate();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);
        root.setBackgroundColor(Color.rgb(245, 242, 234));

        TextView title = new TextView(this);
        title.setText("稳稳上岸");
        title.setTextSize(34);
        title.setTextColor(Color.rgb(31, 93, 77));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Android 学习应用正在初始化\n106天计划 · 49章考点 · 全本地保存");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.rgb(23, 33, 29));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 24, 0, 0);
        root.addView(subtitle);

        setContentView(root);
    }
}
