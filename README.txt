╔══════════════════════════════════════════════════════════╗
║         FaceDetection — Hướng dẫn Setup                 ║
╚══════════════════════════════════════════════════════════╝

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BƯỚC 1 — Tải file cascade (BẮT BUỘC)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  File detect khuôn mặt cần tải thủ công:
  https://github.com/opencv/opencv/raw/master/data/haarcascades/haarcascade_frontalface_default.xml

  Sau khi tải, copy vào:
  app/src/main/assets/haarcascade_frontalface_default.xml

  (Tạo thư mục assets nếu chưa có)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BƯỚC 2 — Mở project & Build
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  VS Code → File → Open Folder → FaceDetection

  Terminal:
    Windows:   .\gradlew installDebug
    Mac/Linux: ./gradlew installDebug

  OpenCV 4.9.0 tự tải qua Maven — KHÔNG cần cài SDK tay!

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
BƯỚC 3 — Cấp quyền Camera
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  App tự hỏi quyền khi khởi động lần đầu → nhấn Allow

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CÁCH DÙNG APP
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  1. Mở app → camera trước bật sẵn
  2. Nhấn "Start Detection" → hình chữ nhật xanh
     xuất hiện quanh khuôn mặt real-time
  3. Nhấn "Switch to Back" → đổi camera sau
  4. Nhấn "Stop Detection" → dừng

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CẤU TRÚC FILE QUAN TRỌNG
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  FaceDetection/
  ├── app/src/main/
  │   ├── assets/
  │   │   └── haarcascade_frontalface_default.xml  ← TỰ TẢI
  │   ├── java/com/example/facedetection/
  │   │   ├── MainActivity.java       ← camera + UI
  │   │   ├── FaceDetectorHelper.java ← OpenCV detect
  │   │   └── FaceOverlayView.java    ← vẽ hình chữ nhật
  │   └── res/layout/activity_main.xml
  └── app/build.gradle  ← OpenCV 4.9.0 qua Maven
