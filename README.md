# SquareClockWidget (Android APK Widget)

Widget đồng hồ kính mờ (glassmorphism) cho màn hình chính Android 12+ (`minSdk = 31`), gồm:
- Nửa trái: Khối đỏ san hô hiển thị Giờ / Phút xếp dọc (`TextClock`).
- Nửa phải: Cụm đồng hồ kim tối giản (`AnalogClock`) với kim giờ viên thuốc đỏ và kim phút đen.
- Viền ngoài: Chấm giây nhảy dứt khoát **1 giây/nấc** chạy bám sát 4 cạnh và 4 góc bo tròn, tự ngủ khi tắt màn hình để không hao pin.

---

## Cách 1: Tự động build file `.apk` bằng GitHub Actions (không cần cài Android Studio)

1. Tạo một Repository mới trên GitHub (Public hoặc Private đều được).
2. Giải nén file `SquareClockWidget.zip` và tải toàn bộ thư mục/file bên trong lên nhánh `main` của repository đó (nhớ giữ nguyên thư mục ẩn `.github/workflows/build-apk.yml`).
3. Chuyển sang tab **Actions** trên GitHub -> chọn workflow **Build SquareClockWidget APK** -> chờ khoảng 1–2 phút hoàn tất -> tải file trong mục **Artifacts (`SquareClockWidget-APK`)**, giải nén là có ngay `SquareClockWidget-v1.0.apk` cài trực tiếp lên điện thoại.

## Cách 2: Build bằng Android Studio

1. Giải nén `SquareClockWidget.zip`.
2. Mở thư mục `SquareClockWidget` bằng **Android Studio** (JDK 17).
3. Chờ Gradle đồng bộ xong rồi chọn **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.

---

## Thiết lập nhanh sau khi cài APK lên điện thoại

1. Mở ứng dụng **Square Clock** -> bấm **1. Thêm Widget ra màn hình chính** (hoặc giữ màn hình chính chọn mục Tiện ích).
2. Bấm **3. Cài đặt Pin** -> đặt mức sử dụng pin sang **Không hạn chế** (và bật Tự khởi chạy nếu máy hỗ trợ) để chấm giây chạy ổn định.
3. Trong cùng màn hình Thông tin ứng dụng, vào **Thông báo** -> tắt kênh *"Chạy kim giây Widget"* để thanh trạng thái luôn gọn sạch.
