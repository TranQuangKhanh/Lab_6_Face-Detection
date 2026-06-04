package com.example.facedetection;

import android.content.Context;
import android.graphics.*;
import android.util.Log;

import org.opencv.android.Utils;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Dùng OpenCV CascadeClassifier (Haar) để phát hiện khuôn mặt.
 * File cascade XML được copy từ assets vào cache lúc runtime.
 */
public class FaceDetectorHelper {

    private static final String TAG = "FaceDetector";
    private CascadeClassifier classifier;
    private boolean ready = false;

    public interface DetectCallback {
        void onDetected(List<RectF> faces, int imageWidth, int imageHeight);
    }

    public FaceDetectorHelper(Context context) {
        loadCascade(context);
    }

    /**
     * Copy file haarcascade_frontalface_default.xml từ assets
     * vào thư mục cache, rồi load vào CascadeClassifier.
     */
    private void loadCascade(Context context) {
        try {
            InputStream is = context.getAssets().open("haarcascade_frontalface_default.xml");
            File cascadeDir  = context.getDir("cascade", Context.MODE_PRIVATE);
            File cascadeFile = new File(cascadeDir, "haarcascade_frontalface_default.xml");

            FileOutputStream os = new FileOutputStream(cascadeFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) os.write(buffer, 0, bytesRead);
            is.close();
            os.close();

            classifier = new CascadeClassifier(cascadeFile.getAbsolutePath());
            if (classifier.empty()) {
                Log.e(TAG, "Cascade classifier failed to load!");
                ready = false;
            } else {
                Log.d(TAG, "Cascade classifier loaded OK");
                ready = true;
            }
            cascadeDir.delete();
        } catch (IOException e) {
            Log.e(TAG, "Error loading cascade: " + e.getMessage());
        }
    }

    /**
     * Nhận Bitmap từ camera → chuyển sang Mat grayscale → detect khuôn mặt
     * → trả danh sách RectF về callback.
     */
    public void detect(Bitmap bitmap, DetectCallback callback) {
        if (!ready || classifier == null) return;

        // Chuyển Bitmap → Mat BGR
        Mat rgbaMat = new Mat();
        Utils.bitmapToMat(bitmap, rgbaMat);

        // Chuyển sang grayscale
        Mat grayMat = new Mat();
        Imgproc.cvtColor(rgbaMat, grayMat, Imgproc.COLOR_RGBA2GRAY);
        Imgproc.equalizeHist(grayMat, grayMat); // tăng độ tương phản

        // Detect
        MatOfRect faces = new MatOfRect();
        classifier.detectMultiScale(
                grayMat,
                faces,
                1.1,   // scaleFactor
                3,     // minNeighbors
                0,
                new Size(80, 80),  // minSize
                new Size()
        );

        // Chuyển kết quả sang List<RectF>
        List<RectF> faceList = new ArrayList<>();
        for (Rect r : faces.toArray()) {
            faceList.add(new RectF(r.x, r.y, r.x + r.width, r.y + r.height));
        }

        Log.d(TAG, "Detected " + faceList.size() + " face(s)");

        if (callback != null) {
            callback.onDetected(faceList, bitmap.getWidth(), bitmap.getHeight());
        }

        rgbaMat.release();
        grayMat.release();
        faces.release();
    }

    public boolean isReady() { return ready; }
}
