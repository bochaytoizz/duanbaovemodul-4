# 🐲 App Từ Vựng Tiếng Nhật IT

App học từ vựng tiếng Nhật IT giao diện tiếng Việt cute Gen Z, linh vật bé rồng mint.
Project **Java 17 + Spring Boot 3 + Spring Security + JPA + H2**, dùng **Gradle**
để mở bằng **IntelliJ IDEA** và chạy ngay.

## Chạy app trong IntelliJ IDEA (Gradle)

1. Giải nén file ZIP vào một **thư mục mới** (đừng chép đè lên project cũ).
2. Mở IntelliJ IDEA → **File → Open** → chọn thư mục `app-tu-vung-tieng-nhat-it`
   (thư mục chứa trực tiếp file `build.gradle`), hoặc chọn chính file `build.gradle`
   → **Open as Project**.
3. Nếu IntelliJ hỏi, chọn **Trust Project**. Nếu có thông báo **Load Gradle Project**,
   bấm vào để IntelliJ nạp project Gradle.
4. Chờ IntelliJ/Gradle tải thư viện xong (góc dưới bên phải hết quay;
   cửa sổ **Gradle** ở cạnh phải hiện project `app-tu-vung-tieng-nhat-it`).
5. Kiểm tra JDK: **File → Project Structure → Project SDK** chọn **JDK 17 trở lên**
   (chưa có thì bấm **Add SDK → Download JDK**, chọn bản 17 hoặc 21).
6. Mở file `src/main/java/com/hieu/tuvung/TuVungApplication.java`,
   bấm nút **Run** (tam giác xanh).
7. Chờ console hiện dòng `Tomcat started on port 8081` rồi mở trình duyệt:
   **http://localhost:8081**

Chạy bằng terminal cũng được (trong thư mục project):

```bash
./gradlew bootRun
```

Trên Windows dùng `gradlew.bat bootRun`.

## Nếu báo lỗi cổng (Port 8081 was already in use)

Nghĩa là một bản app cũ vẫn đang chạy và giữ cổng 8081.

1. Trong IntelliJ, bấm nút **Stop** (hình vuông đỏ) ở cửa sổ Run để tắt hẳn app cũ.
   Nếu có nhiều tab Run, tắt hết.
2. Bấm **Run** lại một lần duy nhất.
3. Vẫn lỗi thì đổi cổng: mở `src/main/resources/application.properties`,
   sửa `server.port=8081` thành `server.port=8082`, lưu lại, chạy lại
   và vào http://localhost:8082.

## Nếu mở localhost:8081 bị Whitelabel Error Page (404)

Lỗi này nghĩa là server đã chạy nhưng không tìm thấy trang chủ —
thường do IntelliJ chưa nhận đúng cấu trúc Gradle/resources của project.
Làm lần lượt các bước sau rồi chạy lại:

1. **Mở đúng thư mục:** đóng project, mở lại bằng **File → Open** và chọn đúng
   thư mục `app-tu-vung-tieng-nhat-it` — thư mục chứa trực tiếp file `build.gradle`
   (đừng mở thư mục cha bên ngoài, đừng mở riêng thư mục `src`).
   Nếu IntelliJ hỏi, chọn **Trust Project** / **Load Gradle Project**.
2. **Reload Gradle:** mở cửa sổ **Gradle** (cạnh phải) → bấm nút
   **Reload All Gradle Projects** (hai mũi tên vòng), chờ tải xong.
3. **Đánh dấu Resources Root:** chuột phải thư mục `src/main/resources`
   → **Mark Directory as → Resources Root**.
   (Tương tự, `src/main/java` phải là **Sources Root**.)
4. **Xoá bản build cũ:** tắt app, xoá thư mục `build/`, `.gradle/` và `out/`
   trong project (nếu có), rồi **Build → Rebuild Project**.
5. **Chạy lại** `TuVungApplication` và kiểm tra cửa sổ Run/Console có dòng
   `Tomcat started on port 8081` rồi mới mở http://localhost:8081
   (bấm Ctrl+F5 / Cmd+Shift+R để trình duyệt tải lại, tránh cache cũ).
6. Vẫn lỗi thì chạy thử bằng terminal trong thư mục project: `./gradlew bootRun`
   — nếu cách này mở được trang thì vấn đề nằm ở cấu hình IntelliJ,
   hãy làm lại bước 1–4.

## Dùng app

- **Bước 1:** Tạo tài khoản bằng email + mật khẩu (hoặc đăng nhập nếu đã có).
  Tài khoản mới được tặng sẵn **48 từ mẫu** thuộc 6 chủ đề.
- **Bước 2:** Điền tên hiển thị.
- Học 5 từ hôm nay, ôn tập từ chưa thuộc, sổ từ (tìm kiếm/lọc/thêm-sửa-xoá/yêu thích),
  quiz 10 câu có combo, thống kê 7 ngày + lịch 30 ngày + huy hiệu, phát âm tiếng Nhật,
  giao diện sáng/tối.
- Không có tài khoản demo sẵn — bạn tự tạo tài khoản của mình ở Bước 1 nhé.
  Dữ liệu mỗi tài khoản riêng: sổ từ, tiến độ, XP, lịch học.

## Dữ liệu & reset database

- Database H2 lưu thành file trong thư mục `data/` của project nên tắt app mở lại vẫn còn dữ liệu.
- Muốn xoá sạch làm lại từ đầu: tắt app, xoá thư mục `data/`, chạy lại.
- Xem database khi học: http://localhost:8081/h2-console
  (JDBC URL: `jdbc:h2:file:./data/tuvungdb`, User: `sa`, Password: để trống).

## Cấu trúc thư mục

```
build.gradle                    # Khai báo plugin Spring Boot + thư viện (Gradle)
settings.gradle                 # Tên project Gradle
gradlew / gradlew.bat           # Gradle Wrapper: chạy Gradle không cần cài sẵn
src/main/java/com/hieu/tuvung/
├── TuVungApplication.java      # Điểm khởi động, bấm Run ở đây
├── config/
│   ├── SecurityConfig.java     # Spring Security: BCrypt, session, phân quyền URL
│   └── WebConfig.java          # Đăng ký rõ file tĩnh (index.html, app.js, assets...)
├── controller/
│   ├── HomeController.java     # Trang chủ "/" trả index.html
│   ├── AuthController.java     # API đăng ký / đăng nhập / hồ sơ
│   └── WordController.java     # API từ vựng / học tập / thống kê
├── service/SeedService.java    # 48 từ mẫu cho tài khoản mới
├── entity/                     # AppUser, Word, StudyLog (bảng database)
├── repository/                 # Spring Data JPA
└── dto/Dtos.java               # Dữ liệu trao đổi JSON với frontend
src/main/resources/
├── application.properties      # Cổng 8081, database H2
└── static/                     # Frontend: index.html, style.css, app.js, assets/mascot.gif
```

## Gợi ý học tiếp từ project này

1. **JWT:** thay session cookie bằng JWT (đúng video Spring Boot 3 + Spring Security 6 bạn đang học):
   thêm thư viện `jjwt` vào `build.gradle`, tạo `JwtAuthenticationFilter`,
   endpoint đăng nhập trả token.
2. **OAuth2 Google thật:** thêm `spring-boot-starter-oauth2-client` vào `build.gradle`,
   tạo OAuth Client trên Google Cloud Console, khai báo
   `spring.security.oauth2.client.registration.google.*`
   trong `application.properties`, rồi mới thêm nút "Đăng nhập bằng Google".
   (App hiện tại cố ý không làm nút Google/Facebook giả.)
3. **Database thật:** đổi H2 sang MySQL/PostgreSQL chỉ bằng cách sửa
   `application.properties` và thêm driver tương ứng trong `build.gradle`.
4. **Import từ vựng:** thêm endpoint nhận file `.tsv` (Từ ⭾ Nghĩa ⭾ Furigana)
   để nạp bộ từ Corodomo của bạn vào app.

## Lưu ý bảo mật khi học

- Mật khẩu được băm **BCrypt**, không lưu dạng gốc.
- CSRF đang tắt cho đơn giản khi chạy local cùng origin.
  Đưa lên mạng thật thì bật lại CSRF hoặc dùng JWT + HTTPS.
