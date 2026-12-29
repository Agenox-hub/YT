package com.liskovsoft.smartyoutubetv2.common.utils;

import static org.junit.Assert.assertEquals;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

import org.junit.Test;

public class QrCodeHelperTest {
    @Test
    public void codeIsReadable() throws Exception {
        String url = "https://yt.be/activate?user_code=ABC-DEF-GHI&t=12#frag";
        BitMatrix matrix = QrCodeHelper.toMatrix(url);
        int width = matrix.getWidth();
        int[] pixels = new int[width * matrix.getHeight()];

        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = matrix.get(i % width, i / width) ? 0xFF000000 : 0xFFFFFFFF;
        }

        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(width, matrix.getHeight(), pixels)));

        assertEquals(url, new QRCodeReader().decode(bitmap).getText());
    }
}
