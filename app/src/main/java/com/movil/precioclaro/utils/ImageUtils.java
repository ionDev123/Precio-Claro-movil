package com.movil.precioclaro.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;

import com.movil.precioclaro.config.ApiConfig;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;

public final class ImageUtils {
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ImageUtils() {}

    public static void loadImage(ImageView imageView, String imageSource) {
        if (imageView == null) return;

        if (imageSource == null || imageSource.trim().isEmpty()) {
            imageView.setVisibility(View.GONE);
            return;
        }

        String source = imageSource.trim();

        // 1. Base64 Image string
        if (source.startsWith("data:image/") || isBase64(source)) {
            try {
                String cleanBase64 = source;
                if (source.contains(",")) {
                    cleanBase64 = source.substring(source.indexOf(",") + 1);
                }
                byte[] decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    imageView.setVisibility(View.VISIBLE);
                    return;
                }
            } catch (Exception ignored) { }
        }

        // 2. HTTP / HTTPS URL or relative path
        String urlString = source;
        if (!urlString.startsWith("http://") && !urlString.startsWith("https://")) {
            String baseUrl = ApiConfig.BASE_URL.endsWith("/") ? ApiConfig.BASE_URL : ApiConfig.BASE_URL + "/";
            if (urlString.startsWith("/")) urlString = urlString.substring(1);
            urlString = baseUrl + urlString;
        }

        final String finalUrl = urlString;
        imageView.setTag(finalUrl);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                URL url = new URL(finalUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true);
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.connect();
                InputStream input = conn.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                if (bitmap != null) {
                    mainHandler.post(() -> {
                        if (finalUrl.equals(imageView.getTag())) {
                            imageView.setImageBitmap(bitmap);
                            imageView.setVisibility(View.VISIBLE);
                        }
                    });
                } else {
                    mainHandler.post(() -> imageView.setVisibility(View.GONE));
                }
            } catch (Exception ignored) {
                mainHandler.post(() -> imageView.setVisibility(View.GONE));
            }
        });
    }

    private static boolean isBase64(String str) {
        if (str == null || str.length() < 30) return false;
        return str.startsWith("iVBORw0KGgo") || str.startsWith("/9j/") || str.startsWith("PHN2Zy") || str.contains("base64");
    }
}
