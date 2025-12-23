package com.example.resqher;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

public class QRCodeActivity extends AppCompatActivity {

    ImageView ivQRCode;
    private static final int QRwidth = 300;
    private static final int QRheight = 300;
    Bitmap bitmap;
    SharedPreferences preferences;
    String strUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode);

        // Enable edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle("QR Code");

        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        strUsername = preferences.getString("username", "");

        ivQRCode = findViewById(R.id.ivQRCodeQR);

        if (strUsername != null && !strUsername.isEmpty()) {
            try {
                createQRCode();
            } catch (WriterException e) {
                Toast.makeText(QRCodeActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(QRCodeActivity.this, "Username not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void createQRCode() throws WriterException {
        bitmap = textToImageEncode(strUsername);
        ivQRCode.setImageBitmap(bitmap);
    }

    private Bitmap textToImageEncode(String strUsername) throws WriterException {
        BitMatrix bitMatrix;
        bitMatrix = new MultiFormatWriter().encode(strUsername, BarcodeFormat.QR_CODE, QRwidth, QRheight);

        int[] pixels = new int[bitMatrix.getWidth() * bitMatrix.getHeight()];

        for (int x = 0; x < bitMatrix.getWidth(); x++) {
            int offset = x * bitMatrix.getHeight();
            for (int y = 0; y < bitMatrix.getHeight(); y++) {
                pixels[offset + y] = bitMatrix.get(x, y) ? getResources().getColor(R.color.black) : getResources().getColor(R.color.white);
            }
        }

        bitmap = Bitmap.createBitmap(bitMatrix.getWidth(), bitMatrix.getHeight(), Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, bitMatrix.getWidth(), 0, 0, bitMatrix.getWidth(), bitMatrix.getHeight());
        return bitmap;
    }
}
