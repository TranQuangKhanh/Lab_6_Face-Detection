package com.example.facedetection;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import org.opencv.android.OpenCVLoader;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG     = "FaceDetection";
    private static final int    CAM_REQ = 100;

    private PreviewView      previewView;
    private FaceOverlayView  overlayView;
    private TextView         tvStatus;
    private Button           btnToggle;

    private FaceDetectorHelper detector;
    private ExecutorService    cameraExecutor;
    private boolean            detecting = false;
    private boolean            useFrontCam = true; // bắt đầu bằng camera trước

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        previewView = findViewById(R.id.preview_view);
        overlayView = findViewById(R.id.face_overlay);
        tvStatus    = findViewById(R.id.tv_status);
        btnToggle   = findViewById(R.id.btn_toggle);

        cameraExecutor = Executors.newSingleThreadExecutor();

        // Khởi tạo OpenCV
        if (!OpenCVLoader.initLocal()) {
            tvStatus.setText("OpenCV load failed!");
            Log.e(TAG, "OpenCV init failed");
            return;
        }
        Log.d(TAG, "OpenCV loaded OK");

        // Khởi tạo face detector (load cascade từ assets)
        detector = new FaceDetectorHelper(this);

        // Xin quyền camera
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAM_REQ);
        }

        // Nút bật/tắt detection
        btnToggle.setOnClickListener(v -> {
            detecting = !detecting;
            btnToggle.setText(detecting ? "Stop Detection" : "Start Detection");
            if (!detecting) overlayView.clearFaces();
            tvStatus.setText(detecting ? "Detecting faces..." : "Detection paused");
        });

        // Nút đổi camera trước/sau
        Button btnFlip = findViewById(R.id.btn_flip);
        btnFlip.setOnClickListener(v -> {
            useFrontCam = !useFrontCam;
            btnFlip.setText(useFrontCam ? "Switch to Back" : "Switch to Front");
            startCamera();
        });
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                provider.unbindAll();

                // Preview
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // ImageAnalysis — xử lý từng frame
                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                analysis.setAnalyzer(cameraExecutor, image -> {
                    if (detecting && detector.isReady()) {
                        Bitmap bmp = imageProxyToBitmap(image);
                        if (bmp != null) {
                            detector.detect(bmp, (faces, w, h) ->
                                runOnUiThread(() -> {
                                    overlayView.setFaces(faces, w, h, useFrontCam);
                                    tvStatus.setText(faces.isEmpty()
                                            ? "No face detected"
                                            : faces.size() + " face(s) detected ✅");
                                })
                            );
                        }
                    }
                    image.close();
                });

                // Chọn camera trước hoặc sau
                CameraSelector camSelector = useFrontCam
                        ? CameraSelector.DEFAULT_FRONT_CAMERA
                        : CameraSelector.DEFAULT_BACK_CAMERA;

                provider.bindToLifecycle(this, camSelector, preview, analysis);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Camera start failed: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /** Chuyển ImageProxy (YUV) → Bitmap để OpenCV xử lý */
    private Bitmap imageProxyToBitmap(ImageProxy image) {
        try {
            ImageProxy.PlaneProxy[] planes = image.getPlanes();
            ByteBuffer yBuf  = planes[0].getBuffer();
            ByteBuffer uBuf  = planes[1].getBuffer();
            ByteBuffer vBuf  = planes[2].getBuffer();

            int ySize = yBuf.remaining();
            int uSize = uBuf.remaining();
            int vSize = vBuf.remaining();

            byte[] nv21 = new byte[ySize + uSize + vSize];
            yBuf.get(nv21, 0, ySize);
            vBuf.get(nv21, ySize, vSize);
            uBuf.get(nv21, ySize + vSize, uSize);

            android.graphics.YuvImage yuvImage = new android.graphics.YuvImage(
                    nv21, android.graphics.ImageFormat.NV21,
                    image.getWidth(), image.getHeight(), null);

            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            yuvImage.compressToJpeg(
                    new android.graphics.Rect(0, 0, image.getWidth(), image.getHeight()),
                    80, out);

            byte[] jpegBytes = out.toByteArray();
            return android.graphics.BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length);
        } catch (Exception e) {
            Log.e(TAG, "Bitmap convert error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms,
                                           @NonNull int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        if (req == CAM_REQ && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            tvStatus.setText("Camera permission denied!");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
