package com.movil.precioclaro.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
        root.setFitsSystemWindows(true);
        root.setBackgroundColor(getResources().getColor(R.color.background, getTheme()));

        // Header Banner
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundResource(R.drawable.bg_header_gradient);
        header.setPadding(dpToPx(16), dpToPx(28), dpToPx(16), dpToPx(20));

        TextView backBtn = new TextView(this);
        backBtn.setText("← Volver");
        backBtn.setTextColor(Color.WHITE);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        backBtn.setTypeface(null, Typeface.BOLD);
        backBtn.setPadding(dpToPx(8), dpToPx(6), dpToPx(16), dpToPx(6));
        backBtn.setOnClickListener(v -> finish());
        header.addView(backBtn);

        TextView title = new TextView(this);
        title.setText(getTitleText());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        header.addView(title);

        root.addView(header);

        // Content ScrollView
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(120));

        scroll.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
        loadContent();
    }

    protected abstract String getTitleText();
    protected abstract void loadContent();

    protected void clearItems() {
        if (list != null) list.removeAllViews();
    }

    protected void addView(View view) {
        if (list != null) {
            if (view instanceof Button) {
                view.setBackgroundResource(R.drawable.bg_button_primary);
                ((Button) view).setTextColor(Color.WHITE);
                ((Button) view).setTypeface(null, Typeface.BOLD);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(48));
                params.setMargins(0, 0, 0, dpToPx(12));
                view.setLayoutParams(params);
            }
            list.addView(view);
        }
    }

    protected View addItem(String primary, String secondary) {
        return addItem(primary, secondary, null, null, null);
    }

    protected View addItem(String primary, String secondary, String badgeText, String badgeType) {
        return addItem(primary, secondary, badgeText, badgeType, null);
    }

    protected View addItem(String primary, String secondary, String badgeText, String badgeType, String imageUrl) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setElevation(dpToPx(2));
        card.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dpToPx(10));
        card.setLayoutParams(cardParams);

        // Product Thumbnail Image
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            android.widget.ImageView imgView = new android.widget.ImageView(this);
            imgView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            imgView.setBackgroundResource(R.drawable.bg_badge_purple);
            imgView.setClipToOutline(true);
            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(dpToPx(60), dpToPx(60));
            imgParams.setMargins(0, 0, dpToPx(12), 0);
            card.addView(imgView, imgParams);
            com.movil.precioclaro.utils.ImageUtils.loadImage(imgView, imageUrl);
        }

        // Content Layout
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        contentLayout.setLayoutParams(contentParams);

        if (badgeText != null && !badgeText.isEmpty()) {
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView titleView = new TextView(this);
            titleView.setText(primary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            titleView.setTypeface(null, Typeface.BOLD);
            titleView.setTextColor(getResources().getColor(R.color.text, getTheme()));

            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            topRow.addView(titleView, titleParams);

            TextView badge = new TextView(this);
            badge.setText(badgeText);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(null, Typeface.BOLD);
            badge.setPadding(dpToPx(8), dpToPx(3), dpToPx(8), dpToPx(3));

            if ("red".equals(badgeType)) {
                badge.setBackgroundResource(R.drawable.bg_badge_red);
                badge.setTextColor(getResources().getColor(R.color.red, getTheme()));
            } else if ("green".equals(badgeType)) {
                badge.setBackgroundResource(R.drawable.bg_badge_green);
                badge.setTextColor(getResources().getColor(R.color.green, getTheme()));
            } else {
                badge.setBackgroundResource(R.drawable.bg_badge_purple);
                badge.setTextColor(getResources().getColor(R.color.purple, getTheme()));
            }
            topRow.addView(badge);
            contentLayout.addView(topRow);
        } else {
            TextView titleView = new TextView(this);
            titleView.setText(primary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            titleView.setTypeface(null, Typeface.BOLD);
            titleView.setTextColor(getResources().getColor(R.color.text, getTheme()));
            contentLayout.addView(titleView);
        }

        if (secondary != null && !secondary.isEmpty()) {
            TextView subView = new TextView(this);
            subView.setText(secondary);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            subView.setTextColor(getResources().getColor(R.color.muted, getTheme()));
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subParams.setMargins(0, dpToPx(4), 0, 0);
            contentLayout.addView(subView, subParams);
        }

        card.addView(contentLayout);

        if (list != null) list.addView(card);
        return card;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
