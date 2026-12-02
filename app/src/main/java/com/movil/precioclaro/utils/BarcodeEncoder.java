package com.movil.precioclaro.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;

public class BarcodeEncoder {
    private static final String[] PATTERNS = {
        "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213",
        "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132",
        "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211",
        "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
        "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331",
        "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111",
        "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214",
        "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
        "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141",
        "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141",
        "114131", "311141", "411131", "211412", "211214", "211232", "2331112"
    };

    public static Bitmap createBarcode(String text, int width, int height) {
        if (text == null || text.trim().isEmpty()) text = "00000000";
        text = text.trim();

        List<Integer> codes = new ArrayList<>();
        codes.add(104); // Start B

        int checksum = 104;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int codeVal = (c >= 32 && c <= 126) ? (c - 32) : 0;
            codes.add(codeVal);
            checksum += (i + 1) * codeVal;
        }

        checksum = checksum % 103;
        codes.add(checksum);
        codes.add(106); // Stop

        StringBuilder pattern = new StringBuilder();
        for (int code : codes) {
            if (code >= 0 && code < PATTERNS.length) {
                pattern.append(PATTERNS[code]);
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setAntiAlias(false);

        float totalModules = 0;
        for (int i = 0; i < pattern.length(); i++) {
            totalModules += Character.getNumericValue(pattern.charAt(i));
        }

        float moduleWidth = (float) (width - 20) / totalModules;
        float currentX = 10;

        boolean isBar = true;
        for (int i = 0; i < pattern.length(); i++) {
            int w = Character.getNumericValue(pattern.charAt(i));
            float barWidth = w * moduleWidth;

            if (isBar) {
                canvas.drawRect(currentX, 4, currentX + barWidth, height - 4, paint);
            }
            currentX += barWidth;
            isBar = !isBar;
        }

        return bitmap;
    }
}
