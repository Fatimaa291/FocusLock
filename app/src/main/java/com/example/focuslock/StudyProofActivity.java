package com.example.focuslock;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import org.tensorflow.lite.Interpreter;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class StudyProofActivity extends AppCompatActivity {
    static final int SIZE = 224;
    Interpreter tflite;
    List<String> labels = new ArrayList<>();
    ImageView ivPhoto;
    TextView tvResult;

    ActivityResultLauncher<Void> camera = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) classify(bitmap);
            });

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_study_proof);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvResult = findViewById(R.id.tvResult);
        try {
            loadModel();
        } catch (Exception e) {
            tvResult.setText("Model could not be loaded:\n" + e.getMessage());
        }
        findViewById(R.id.btnCapture).setOnClickListener(v -> camera.launch(null));
    }

    void loadModel() throws IOException {
        InputStream in = getAssets().open("model_unquant.tflite");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
        in.close();
        byte[] bytes = bos.toByteArray();

        ByteBuffer model = ByteBuffer.allocateDirect(bytes.length);
        model.order(ByteOrder.nativeOrder());
        model.put(bytes);
        model.rewind();
        tflite = new Interpreter(model);

        BufferedReader r = new BufferedReader(
                new InputStreamReader(getAssets().open("labels.txt")));
        String line;
        while ((line = r.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                labels.add(line.replaceAll("^\\d+\\s*", "").trim());
            }
        }
        r.close();
    }

    void classify(Bitmap photo) {
        if (tflite == null) return;
        Bitmap safe = photo.copy(Bitmap.Config.ARGB_8888, true);
        ivPhoto.setImageBitmap(safe);
        Bitmap scaled = Bitmap.createScaledBitmap(safe, SIZE, SIZE, true);

        ByteBuffer input = ByteBuffer.allocateDirect(4 * SIZE * SIZE * 3);
        input.order(ByteOrder.nativeOrder());
        int[] pixels = new int[SIZE * SIZE];
        scaled.getPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE);
        for (int p : pixels) {
            input.putFloat((((p >> 16) & 0xFF) - 127.5f) / 127.5f);
            input.putFloat((((p >> 8) & 0xFF) - 127.5f) / 127.5f);
            input.putFloat(((p & 0xFF) - 127.5f) / 127.5f);
        }

        int classes = labels.size();
        float[][] out = new float[1][classes];
        tflite.run(input, out);

        StringBuilder sb = new StringBuilder();
        int best = 0;
        for (int i = 0; i < classes; i++) {
            sb.append(labels.get(i)).append(": ")
                    .append(Math.round(out[0][i] * 100)).append("%\n");
            if (out[0][i] > out[0][best]) best = i;
        }
        String label = labels.get(best);
        int percent = Math.round(out[0][best] * 100);

        if (label.equalsIgnoreCase("Study") && percent >= 85) {
            SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
            prefs.edit().putInt("score", prefs.getInt("score", 0) + 10).apply();
            tvResult.setText(sb + "Study material detected\n+10 bonus points!");
        } else {
            tvResult.setText(sb + "Not study material\nNo bonus. Try again.");
        }
    }
}