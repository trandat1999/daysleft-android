# DaysLeft Android: Kế hoạch triển khai và đưa lên Google Play

*Tài liệu cho Claude Code, đi kèm PLAN.md của bản iOS. Lưu thành PLAN-ANDROID.md. Chỉ bắt đầu khi bản iOS đã có tín hiệu thị trường (xem mục 1).*

## 1. Khi nào làm Android và vì sao

- **Làm sau iOS.** Người dùng iOS ở Mỹ và Anh trả tiền nhiều hơn, và widget màn hình khóa là điểm bán chính của app trên iOS.
- **Điều kiện nên bắt đầu:** bản iOS đã lên store, có người dùng thật, và có ít nhất vài giao dịch trả phí hoặc phản hồi tích cực. Nếu iOS chưa có tín hiệu gì, hãy sửa iOS trước thay vì nhân đôi công sức.
- **Khác biệt lớn cần chấp nhận:** Android không có widget màn hình khóa trên điện thoại như iOS 16+ (một số bản Android mới đang thử lại ở máy tính bảng). Điểm bán trên Android là **widget màn hình chính** và độ tùy biến, nên định vị và ảnh store phải đổi theo.
- **Kỳ vọng doanh thu:** người dùng Android trả tiền ít hơn iOS. Giữ chi phí bảo trì thấp, đừng thêm tính năng riêng cho Android ở v1.

## 2. Tên và định danh

- Folder: `daysleft-android` (repo riêng, cùng thư mục cha với `daysleft-ios`).
- Application ID: `com.<tên-bạn>.daysleft` (giống iOS cho dễ quản lý). Application ID **không đổi được** sau khi lên Google Play.
- Tên hiển thị dùng đúng tên đã chọn cho iOS để thống nhất thương hiệu.

## 3. Tech stack

| Thành phần | Lựa chọn |
| --- | --- |
| Ngôn ngữ | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Widget | Jetpack Glance (App Widgets bằng Compose) |
| Lưu dữ liệu | Room (SQLite) + DataStore cho cài đặt |
| Dependency injection | Hilt (hoặc Koin nếu muốn nhẹ hơn) |
| Tác vụ nền | WorkManager (cập nhật widget lúc nửa đêm, lên lịch nhắc) |
| Thanh toán | RevenueCat SDK (bao Google Play Billing), dùng chung entitlement `pro` với iOS |
| Backup/sync | Android Auto Backup ở v1; đồng bộ chéo thiết bị để sau |
| Test | JUnit + Turbine cho logic, Compose UI test, Robolectric cho widget nếu cần |
| Build | Gradle Kotlin DSL, version catalog (libs.versions.toml) |
| Min SDK | 26 (Android 8.0). Target SDK: luôn theo yêu cầu mới nhất của Google Play (kiểm tra lúc bắt đầu và lúc submit) |

Lý do không dùng Flutter hay React Native: app chủ yếu là widget và logic đơn giản, bản native Kotlin nhẹ hơn và widget Glance chạy ổn định hơn. Không chia sẻ code với iOS, nhưng **chia sẻ đặc tả**: cùng model dữ liệu, cùng danh sách theme, cùng quy tắc tính ngày, cùng bảng giá.

## 4. Cấu trúc thư mục

```
daysleft-android/
  PLAN-ANDROID.md
  CLAUDE.md
  app/
    src/main/java/.../
      data/        # Room: EventEntity, Dao, Database, Repository
      domain/      # DateMath, NextOccurrence, Theme, UseCase
      ui/
        eventlist/ editor/ detail/ themes/ paywall/ settings/ onboarding/
      widget/      # Glance widgets, receivers, WorkManager updater
      billing/     # RevenueCat wrapper, ProState
      notifications/
    src/test/ src/androidTest/
  gradle/libs.versions.toml
```

## 5. Mô hình dữ liệu (khớp bản iOS)

**EventEntity** (Room): id (UUID dạng String), title, targetDate (epoch millis + zoneId), includesTime, mode (countdown, countUp, auto), category, emoji, themeId, backgroundImagePath (lưu file trong thư mục app, không lưu blob vào DB), repeatRule (none, yearly, monthly), notifyOffsets (danh sách ngày, lưu bằng TypeConverter), isPinned, sortOrder, createdAt.

**Theme:** định nghĩa trong code với cùng id và tên như iOS (id: minimal-light, minimal-dark, sunset, polaroid, poster, progress, calendar, neon). Nhờ vậy ảnh marketing và nội dung hai nền tảng đồng nhất.

**Pro state:** lấy từ RevenueCat, cache vào DataStore để widget đọc được mà không cần gọi mạng.

Quy tắc tính ngày phải cho **kết quả giống hệt iOS** với cùng đầu vào. Dùng bộ test case của `DateMath` bên iOS làm nguồn, chuyển sang test Kotlin (java.time: ZonedDateTime, ChronoUnit, Period).

## 6. Các giai đoạn thực hiện

### Giai đoạn A0: Thiết lập project (1 buổi)

1. Tạo project Android Studio (Empty Activity, Compose), cấu hình Gradle, version catalog, Hilt, Room, Glance, WorkManager, RevenueCat.
2. Thiết lập git, `.gitignore`, ký debug.
3. Tạo CLAUDE.md (mục 12).
4. Build chạy được trên emulator.

Tiêu chí hoàn thành: `./gradlew assembleDebug` thành công, app trống chạy được, widget mẫu hiện trong picker của launcher.

Việc bạn phải làm: cài Android Studio, tạo emulator (Pixel, API 34 trở lên).

### Giai đoạn A1: Lõi dữ liệu và logic ngày (3 đến 4 ngày)

1. Room database, Dao, Repository, Flow cho danh sách sự kiện.
2. Port `DateMath` và `NextOccurrence` từ iOS, dùng java.time. Xử lý múi giờ, DST, năm nhuận, sự kiện đã qua, sự kiện hôm nay.
3. Port toàn bộ test case iOS sang JUnit, tối thiểu 25 test.

Tiêu chí hoàn thành: toàn bộ test pass; kết quả khớp bảng đối chiếu với iOS cho cùng bộ đầu vào.

### Giai đoạn A2: Màn hình app chính (1 tuần)

Tương đương Giai đoạn 2 của iOS:

1. Onboarding 3 màn hình (giới thiệu, hướng dẫn thêm widget, xin quyền thông báo đúng lúc).
2. EventList: thẻ sự kiện, sắp xếp, ghim, vuốt để xóa kèm hoàn tác (Snackbar).
3. EventEditor: tên, ngày giờ (Material date/time picker), danh mục, emoji, chế độ đếm, lặp, nhắc.
4. EventDetail: số lớn, phân rã tháng, tuần, ngày; chia sẻ.
5. Giới hạn miễn phí 2 sự kiện, mở Paywall (mock) khi vượt.
6. Chọn ảnh nền bằng Photo Picker (không cần xin quyền đọc bộ nhớ), nén và resize về cạnh dài tối đa khoảng 1000px.
7. Tất cả chuỗi chữ trong `strings.xml` (tiếng Anh), hỗ trợ Dark Theme, font scale lớn, TalkBack (contentDescription).
8. Hỗ trợ edge-to-edge và predictive back.

Tiêu chí hoàn thành: tạo, sửa, xóa, ghim hoạt động; dữ liệu còn sau khi tắt app; không crash với dữ liệu biên.

### Giai đoạn A3: Widget (1,5 đến 2 tuần). Phần quan trọng nhất

1. Dùng **Jetpack Glance**: `GlanceAppWidget` và `GlanceAppWidgetReceiver`. Người dùng chọn sự kiện qua activity cấu hình khi thêm widget, lưu ánh xạ widgetId sang eventId.
2. Kích thước: nhỏ (2x2), vừa (4x2), lớn (4x4 nhiều sự kiện). Dùng `SizeMode.Responsive` để một widget thích ứng nhiều kích thước.
3. **Cập nhật widget** (điểm hay lỗi nhất):
   - Khai báo `updatePeriodMillis` chỉ có ý nghĩa tối thiểu 30 phút và hệ thống có thể trì hoãn; không dựa vào nó.
   - Dùng WorkManager lên lịch một công việc chạy **ngay sau nửa đêm** (theo múi giờ hiện tại) để cập nhật số ngày; lên lịch lại sau mỗi lần chạy và khi múi giờ hoặc ngày giờ hệ thống đổi (nhận broadcast TIMEZONE\_CHANGED, TIME\_SET, DATE\_CHANGED).
   - Với sự kiện còn dưới 24 giờ có hiển thị giờ phút: cập nhật khoảng 30 phút một lần là đủ; không cố cập nhật từng giây. Nếu muốn đồng hồ chạy thật, cân nhắc RemoteViews với Chronometer cho trường hợp riêng này.
   - Sau mỗi lần tạo, sửa, xóa sự kiện hoặc đổi trạng thái Pro, gọi cập nhật tất cả widget.
4. **Theme:** triển khai 8 theme giống iOS (3 miễn phí, 5 premium). Glance có giới hạn về đồ họa nên cần kiểm tra từng theme; theme nào không làm được (ví dụ hiệu ứng phức tạp) thì thay bằng bản tương đương đơn giản hơn và ghi chú lại. Với ảnh nền: render sẵn bitmap kích thước nhỏ rồi đưa vào widget (giới hạn kích thước bitmap của RemoteViews rất chặt).
5. Hỗ trợ bo góc theo launcher, màu động Material You (tuỳ chọn là một theme).
6. Widget phải có trạng thái rỗng và preview đẹp trong picker (`previewLayout` hoặc `generatedPreviews` từ Android 15).

Tiêu chí hoàn thành: thêm được các kích thước lên màn hình chính trên emulator và ít nhất 2 máy thật hãng khác nhau (Samsung và Pixel hoặc Xiaomi, vì launcher mỗi hãng xử lý khác nhau); qua nửa đêm số ngày tự đổi; sửa sự kiện thì widget cập nhật trong vài giây; không crash khi không có sự kiện.

### Giai đoạn A4: Thông báo và chia sẻ (3 đến 4 ngày)

1. Thông báo cục bộ theo `notifyOffsets` bằng WorkManager (một công việc mỗi ngày kiểm tra và đăng thông báo) hoặc AlarmManager không chính xác. **Tránh dùng exact alarm** (`SCHEDULE_EXACT_ALARM`) vì Google Play siết quy định; nhắc theo ngày không cần chính xác đến từng phút.
2. Android 13 trở lên cần xin quyền `POST_NOTIFICATIONS` lúc chạy; tạo notification channel riêng.
3. Lên lịch lại sau khi khởi động lại máy (BOOT\_COMPLETED) và sau khi cập nhật app.
4. Chia sẻ ảnh: render CountdownView thành Bitmap (tỷ lệ 9:16 và vuông), lưu qua MediaStore hoặc dùng FileProvider và Intent chia sẻ hệ thống. Gắn nhẹ tên app ở góc.

Tiêu chí hoàn thành: nhận được thông báo đúng ngày sau khi khởi động lại máy; ảnh chia sẻ đúng theme.

### Giai đoạn A5: Thanh toán Google Play (1 tuần)

1. Tạo sản phẩm trong Play Console: subscription **monthly** và **yearly** (có free trial), sản phẩm một lần **lifetime** (in-app product không tiêu hao). Cấu hình trên RevenueCat với entitlement `pro`, dùng chung với iOS.
2. Giá tham khảo: monthly 2,99 USD, yearly 19,99 USD, lifetime 29,99 USD. Giữ tương đồng iOS, có thể giảm nhẹ nếu dữ liệu cho thấy Android nhạy giá hơn. Hiển thị giá lấy từ store, không hard-code.
3. Paywall: nổi bật gói yearly, nút Restore Purchases, link Terms và Privacy, mô tả rõ gia hạn tự động và cách hủy (Google yêu cầu minh bạch).
4. Điểm kích hoạt paywall giống iOS: sự kiện thứ 3, theme premium, widget lớn.
5. Cache `isPro` vào DataStore để widget biết trạng thái.
6. Test bằng license testers và nội bộ (internal testing track) trước khi test thật.

Tiêu chí hoàn thành: mua, hủy, hết hạn, khôi phục đều đúng; mua xong mở khóa ngay cả trong widget.

### Giai đoạn A6: Hoàn thiện kỹ thuật (3 đến 5 ngày)

1. Bật R8 (minify) và shrink resources; kiểm tra release build không hỏng widget, Room, RevenueCat (thêm proguard rule nếu cần).
2. Kiểm tra hiệu năng khởi động, bộ nhớ, pin (widget không được đánh thức máy quá nhiều).
3. Màn hình nhỏ, màn hình gập, máy tính bảng: ít nhất layout không vỡ.
4. Ký release bằng **Play App Signing**; xuất App Bundle (.aab), không dùng APK.
5. Cấu hình Crashlytics hoặc dùng Android Vitals trong Play Console để theo dõi crash.

## 7. Đưa ứng dụng lên Google Play

### 7.1 Tài khoản nhà phát triển

- Phí đăng ký một lần khoảng 25 USD. Xác minh danh tính (giấy tờ, địa chỉ, số điện thoại, đôi khi cần thẻ thanh toán).
- **Tài khoản cá nhân mới tạo thường phải chạy closed testing với một số lượng người test tối thiểu trong khoảng 14 ngày liên tục trước khi được xin quyền phát hành production.** Quy định này đã thay đổi theo thời gian, nên hãy xem trang Help của Google Play Console tại thời điểm làm để biết con số chính xác. Bắt đầu tìm người test ngay từ Giai đoạn A3 để không bị nghẽn.
- Tài khoản nhận tiền: tạo hồ sơ thanh toán (payments profile) và khai báo thuế (với người ngoài Mỹ, điền biểu mẫu thuế cho thu nhập từ Mỹ theo hướng dẫn của Google). Tham khảo kế toán hoặc chuyên gia thuế về nghĩa vụ thuế cá nhân tại Việt Nam.

### 7.2 Các track thử nghiệm

1. **Internal testing:** tối đa 100 tester, không cần duyệt, dùng ngay để test thanh toán.
2. **Closed testing:** nhóm tester theo yêu cầu của Google (xem 7.1). Mời bạn bè, người trong nhóm Reddit, Facebook; giữ liên lạc để họ không rút khỏi test giữa chừng.
3. **Production:** sau khi đủ điều kiện, nộp xin phát hành. Có thể dùng staged rollout (ví dụ 20 phần trăm rồi tăng dần).

### 7.3 Hồ sơ store (Store listing)

- Tên (tối đa 30 ký tự), mô tả ngắn (80 ký tự), mô tả đầy đủ (4000 ký tự) có từ khóa tự nhiên: countdown, widget, days until, anniversary.
- Icon 512x512 PNG; **feature graphic 1024x500** (bắt buộc); ảnh chụp màn hình điện thoại tối thiểu 2 ảnh, nên làm 6 đến 8 ảnh nhấn mạnh widget màn hình chính.
- Danh mục: Tools hoặc Lifestyle. Chọn Tools nếu đối thủ chính ở đó.
- Link Privacy Policy công khai (cùng trang với iOS).
- Video giới thiệu YouTube (tùy chọn).

### 7.4 Khai báo bắt buộc trong Play Console

- **Data safety:** khai báo đúng dữ liệu thu thập. Nếu app không thu thập gì ngoài dữ liệu mua hàng qua RevenueCat và crash log, khai báo cho khớp thực tế, kể cả dữ liệu mà SDK bên thứ ba thu thập.
- **Content rating:** làm bảng câu hỏi IARC.
- **Target audience:** chọn nhóm 13+ hoặc 18+ để tránh yêu cầu Families Policy khắt khe (không nhắm vào trẻ em).
- **Ads declaration:** khai báo không có quảng cáo.
- **App access:** không cần đăng nhập, ghi rõ.
- **Khai báo quyền nhạy cảm:** nếu không dùng exact alarm hay quyền nhạy cảm khác thì không cần form; đừng thêm quyền không cần thiết.
- Khai báo gói thuê bao đúng, hiển thị điều khoản gia hạn trong app.

### 7.5 Checklist trước khi nộp production

- Target SDK đạt yêu cầu mới nhất của Google Play.
- Xuất bằng .aab, đã bật Play App Signing.
- Pre-launch report của Play Console không có crash nghiêm trọng.
- Tên và ảnh store không dùng thương hiệu hay hình của bên khác, không hứa tính năng không có.
- Policy về Subscriptions và Billing: có nút khôi phục, mô tả rõ, không lừa người dùng.
- Tất cả khai báo (mục 7.4) hoàn tất, trạng thái app không còn cảnh báo đỏ.

## 8. Rủi ro và cách xử lý

| Rủi ro | Cách xử lý |
| --- | --- |
| Widget không cập nhật trên một số hãng (Xiaomi, Oppo, Samsung tiết kiệm pin) | Cập nhật bằng WorkManager và broadcast thời gian; thêm hướng dẫn trong app để người dùng bật tự khởi động hoặc loại khỏi tiết kiệm pin; test trên nhiều hãng |
| Bị kẹt ở bước closed testing | Chuẩn bị tester sớm, nhắc họ giữ cài app đủ số ngày |
| Theme không làm được trong Glance | Có phương án thay thế đơn giản, ghi chú khác biệt với iOS |
| Bị từ chối vì khai báo dữ liệu hoặc subscription | Rà soát kỹ mục 7.4 và 7.5, đọc đúng chính sách hiện hành |
| Người dùng Android trả tiền ít | Cân nhắc giá thấp hơn nhẹ và gói lifetime nổi bật; không đầu tư tính năng riêng quá sớm |
| Chi phí bảo trì hai nền tảng | Giữ một bộ đặc tả chung, cùng lịch phát hành theme và tính năng |

## 9. Việc chỉ bạn làm được

- Đăng ký Google Play Console, xác minh danh tính, thiết lập thanh toán và thuế.
- Tạo subscription và in-app product trong Play Console, kết nối với RevenueCat (service account credentials).
- Test trên máy thật nhiều hãng, tìm tester cho closed testing.
- Thiết kế icon, feature graphic, ảnh store; viết lại mô tả theo từng thị trường.
- Nhấn nút nộp và theo dõi phản hồi từ Google.

## 10. Thứ tự ưu tiên khi thiếu thời gian

Giữ lại theo thứ tự: (1) lõi dữ liệu và DateMath khớp iOS, (2) widget nhỏ và vừa chạy ổn định, (3) paywall và RevenueCat, (4) thông báo, (5) widget lớn và theme premium còn lại, (6) chia sẻ ảnh. Cắt từ dưới lên.

## 11. Prompt khởi động cho Claude Code

> Đọc PLAN-ANDROID.md và CLAUDE.md. Ngoài ra tham khảo PLAN.md và mã nguồn Shared/Utilities/DateMath.swift cùng các test của bản iOS ở thư mục ../daysleft-ios để đảm bảo logic ngày giờ cho kết quả giống hệt. Bắt đầu với Giai đoạn A0. Trước khi viết code, tóm tắt hiểu biết, các giả định và việc tôi phải làm thủ công. Sau khi tôi đồng ý mới thực hiện. Khi xong, chạy build và test, báo cáo đối chiếu tiêu chí hoàn thành, và không sang giai đoạn tiếp theo cho đến khi tôi xác nhận.

## 12. Nội dung gợi ý cho CLAUDE.md

**Quy tắc làm việc:**

- Giao diện bằng tiếng Anh, trao đổi với tôi bằng tiếng Việt, comment trong code bằng tiếng Anh.
- Làm từng giai đoạn theo PLAN-ANDROID.md; commit nhỏ, thông điệp rõ ràng (Conventional Commits).
- Không thêm thư viện ngoài danh sách tech stack nếu chưa hỏi.
- Không commit keystore, mật khẩu, service account JSON. Dùng `local.properties` hoặc biến môi trường và đã gitignore. Khóa public SDK của RevenueCat đặt trong một file cấu hình có ghi chú.
- Logic ngày giờ phải có unit test và phải khớp bộ test của iOS.
- Không hard-code giá tiền; lấy từ RevenueCat.
- Không dùng exact alarm và không xin quyền không cần thiết.
- Không cập nhật widget quá thường xuyên; dùng WorkManager theo mốc nửa đêm.
- Trước khi báo hoàn thành: chạy `./gradlew testDebugUnitTest lintDebug assembleDebug`, nêu rõ những gì chưa kiểm chứng được (ví dụ cần máy thật).
- Gặp lựa chọn thiết kế không rõ thì hỏi tôi.

**Lệnh thường dùng:**

- Build debug: `./gradlew assembleDebug`
- Unit test: `./gradlew testDebugUnitTest`
- Lint: `./gradlew lintDebug`
- Xuất bundle release: `./gradlew bundleRelease`
