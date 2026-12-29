package com.liskovsoft.smartyoutubetv2.common.utils;

import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.Color;
import android.util.Base64;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Makes the QR codes on the device: they may have a sign in code, no one else should see it
 */
final class QrCodeHelper {
    private static final int SIZE_PX = 500;

    private QrCodeHelper() {
    }

    /**
     * @return an image that can be loaded by Glide and WebView: "data:image/png;base64,..."
     */
    static String toDataUri(String data) {
        Bitmap bitmap = toBitmap(data);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bitmap.compress(CompressFormat.PNG, 100, output);
        bitmap.recycle();

        return "data:image/png;base64," + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
    }

    private static Bitmap toBitmap(String data) {
        BitMatrix matrix = toMatrix(data);
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        int[] pixels = new int[width * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pixels[y * width + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
            }
        }

        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }

    static BitMatrix toMatrix(String data) {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 2);

        try {
            return new QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, SIZE_PX, SIZE_PX, hints);
        } catch (WriterException e) { // too long
            throw new IllegalArgumentException(e);
        }
    }
}
