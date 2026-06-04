package com.example.facedetection;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom View vẽ hình chữ nhật xanh quanh từng khuôn mặt
 * được phát hiện bởi OpenCV.
 */
public class FaceOverlayView extends View {

    private final Paint boxPaint   = new Paint();
    private final Paint labelPaint = new Paint();
    private List<RectF> faceRects  = new ArrayList<>();

    // Kích thước ảnh gốc từ camera (dùng để scale tọa độ)
    private int imageWidth  = 1;
    private int imageHeight = 1;
    // Camera trước → cần mirror ngang
    private boolean mirrorX = true;

    public FaceOverlayView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);

        boxPaint.setColor(Color.parseColor("#00E676")); // xanh lá neon
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(6f);

        labelPaint.setColor(Color.parseColor("#00E676"));
        labelPaint.setTextSize(40f);
        labelPaint.setStyle(Paint.Style.FILL);
    }

    /** Cập nhật danh sách hình chữ nhật khuôn mặt và kích thước ảnh gốc */
    public void setFaces(List<RectF> rects, int imgW, int imgH, boolean mirror) {
        this.faceRects   = rects;
        this.imageWidth  = imgW;
        this.imageHeight = imgH;
        this.mirrorX     = mirror;
        postInvalidate(); // vẽ lại trên UI thread
    }

    public void clearFaces() {
        faceRects.clear();
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (faceRects == null || faceRects.isEmpty()) return;

        float viewW = getWidth();
        float viewH = getHeight();
        float scaleX = viewW / imageWidth;
        float scaleY = viewH / imageHeight;

        for (int i = 0; i < faceRects.size(); i++) {
            RectF r = faceRects.get(i);

            float left   = r.left   * scaleX;
            float top    = r.top    * scaleY;
            float right  = r.right  * scaleX;
            float bottom = r.bottom * scaleY;

            // Mirror ngang khi dùng camera trước
            if (mirrorX) {
                float tmp = left;
                left  = viewW - right;
                right = viewW - tmp;
            }

            canvas.drawRect(left, top, right, bottom, boxPaint);
            canvas.drawText("Face " + (i + 1), left + 8, top - 10, labelPaint);
        }
    }
}
