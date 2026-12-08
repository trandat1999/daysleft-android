# Quy tắc làm việc

- Giao diện bằng tiếng Anh, trao đổi bằng tiếng Việt, comment trong code bằng tiếng Anh.
- Làm từng giai đoạn theo PLAN-ANDROID.md. Commit nhỏ, thông điệp Conventional Commits, chỉ khi được yêu cầu.
- Không thêm thư viện ngoài tech stack nếu chưa hỏi. Ngoại lệ đang dùng: AndroidX ExifInterface để xoay ảnh người dùng chọn cho đúng chiều.
- Không commit keystore, mật khẩu, service account JSON. Dùng `local.properties` (đã gitignore). Khóa public SDK của RevenueCat đặt trong `local.properties` với ghi chú trong `billing/AppConfig.kt`.
- Logic ngày giờ có unit test và phải khớp bộ test của iOS (`../daysleft-ios`).
- Không hard-code giá tiền. Paywall lấy giá từ RevenueCat.
- Không dùng exact alarm và không xin quyền ngoài thông báo, internet, và nhận boot.
- Không cập nhật widget từng giây. WorkManager chạy ngay sau nửa đêm, và 30 phút một lần chỉ khi có sự kiện còn dưới 24 giờ.
- Trước khi báo hoàn thành: `gradlew testDebugUnitTest lintDebug assembleDebug`. Nêu rõ phần cần máy thật.
- Gặp lựa chọn thiết kế không rõ thì hỏi.

## Lệnh

- Build debug: `gradlew assembleDebug`
- Unit test: `gradlew testDebugUnitTest`
- Lint: `gradlew lintDebug`
- Bundle release: `gradlew bundleRelease` (cần upload keystore trong `local.properties`)

## Khác biệt Glance so với iOS

Sunset dùng bitmap gradient nhỏ. Các theme còn lại là nền đặc cộng màu nhấn, vì Glance không vẽ được hiệu ứng phức tạp. Ảnh nền được thu nhỏ trước khi đưa vào widget.
