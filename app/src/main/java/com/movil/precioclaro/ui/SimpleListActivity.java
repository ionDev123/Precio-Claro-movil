package com.movil.precioclaro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.precioclaro.R;

public abstract class SimpleListActivity extends AppCompatActivity {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText(getTitleText());
        title.setTextSize(22);
        title.setTextColor(getResources().getColor(R.color.text, getTheme()));
        root.addView(title);

        Button back = new Button(this);
        back.setText("Volver");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        setContentView(root);
        loadContent();
    }

    protected abstract String getTitleText();
    protected abstract void loadContent();

    protected void clearItems() {
        if (list != null) list.removeAllViews();
    }

    protected void addView(android.view.View view) {
        if (list != null) list.addView(view);
    }

    protected void addItem(String primary, String secondary) {
        TextView item = new TextView(this);
        item.setText(primary + "\n" + secondary);
        item.setTextSize(16);
        item.setTextColor(getResources().getColor(R.color.text, getTheme()));
        item.setPadding(16, 16, 16, 16);
        list.addView(item);
    }
}
