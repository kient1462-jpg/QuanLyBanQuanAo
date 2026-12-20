# QuanLyBanQuanAo – Website bán quần áo tích hợp Chatbot AI tư vấn khách hàng

Java 21 · Spring Boot 3.5 · Spring MVC · Spring Data JPA · Spring Security · Thymeleaf · Bootstrap 5 · SQL Server 2022

> **Đọc trước:** mã nguồn **chưa được build bằng Maven và chưa chạy với SQL Server thật**. Xem mục 8 để biết đã kiểm tra những gì. Hãy chạy `mvn test` ngay sau khi tải về.

## 1. Cần cài đặt
| Phần mềm | Ghi chú |
|---|---|
| JDK 21 | Kiểm tra: `java -version` |
| Apache Maven 3.9+ | Kiểm tra: `mvn -version` (phải báo Java 21) |
| SQL Server 2022 (Developer hoặc Express) + SSMS | |
| Visual Studio Code | Cài **Extension Pack for Java** và **Spring Boot Extension Pack**. Nếu VS Code báo đỏ ở getter/setter, kiểm tra hỗ trợ Lombok của extension Java. |
| Git | Không bắt buộc để chạy |

Cần Internet: lần build đầu (tải thư viện), Bootstrap/Chart.js (CDN) và API AI.

## 2. Cấu hình SQL Server
1. Trong SSMS: chuột phải server → **Properties → Security** → chọn **SQL Server and Windows Authentication mode**.
2. **Security → Logins → sa**: đặt mật khẩu, tab **Status** chọn **Enabled**.
3. Mở **SQL Server Configuration Manager → SQL Server Network Configuration → Protocols** → bật **TCP/IP** → tab *IP Addresses* → mục **IPAll**: xóa *TCP Dynamic Ports*, đặt *TCP Port* = `1433`.
4. Khởi động lại dịch vụ SQL Server.

## 3. Tạo database
Tên database là **`QuanLyBanQuanAoMoi`** (đã khai báo sẵn trong các file SQL và trong `application.properties`). Mở và chạy (F5) lần lượt trong SSMS, thư mục `database/`:
1. `01_TaoCoSoDuLieu.sql` (**xóa database cũ cùng tên** rồi tạo mới)
2. `02_TaoBang.sql` – 25 bảng
3. `03_ThemDuLieuMau.sql` – 18 sản phẩm, 254 phân loại, 53 ảnh, đơn hàng, mã giảm giá, tri thức chatbot
4. `04_KiemTraDuLieu.sql` – các truy vấn 4, 5, 6 phải trả về **rỗng**

Muốn nạp lại dữ liệu mẫu thì chạy lại từ file 01. Nếu đã có database từ trước thì chạy thêm riêng `05_ThemAnhChungTu.sql` (ảnh chứng từ chuyển khoản) và `06_ThemQuenMatKhau.sql` (quên mật khẩu).

## 4. Cấu hình ứng dụng
Đổi tên `cauhinh-rieng.properties.mau` thành `cauhinh-rieng.properties` (đặt cùng thư mục `pom.xml`) rồi điền:
```properties
DB_USERNAME=sa
DB_PASSWORD=mật_khẩu_sa_của_bạn
AI_API_KEY=khóa_API_của_bạn
```
File này đã nằm trong `.gitignore`. **Không đưa API key lên GitHub, không chụp vào báo cáo.**

### Email (chức năng Quên mật khẩu)
Khách bấm **Quên mật khẩu?** ở trang đăng nhập, nhập email, hệ thống gửi liên kết đặt lại mật khẩu (hiệu lực 30 phút, dùng một lần).
- **Chưa cấu hình email:** website vẫn chạy bình thường; liên kết đặt lại mật khẩu được **in ra cửa sổ console** (dòng `[CHẠY THỬ] ... Liên kết đặt lại mật khẩu của ...`). Dùng cách này khi chạy thử hoặc bảo vệ đồ án.
- **Gửi email thật (ví dụ Gmail):** bật xác minh 2 bước cho tài khoản Google, tạo **Mật khẩu ứng dụng** (App password), rồi thêm vào `cauhinh-rieng.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=email_của_shop@gmail.com
spring.mail.password=mật_khẩu_ứng_dụng_16_ký_tự
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
# Địa chỉ website trong liên kết gửi cho khách (khi triển khai thật đổi thành tên miền)
app.base-url=http://localhost:8080
```
- Sau khi thêm dependency `spring-boot-starter-mail`, nhớ tải lại Maven (`mvn clean package` hoặc *Reload Project*).

### API AI
- Mặc định dùng **Google Gemini** qua chuẩn tương thích OpenAI. Tạo khóa tại Google AI Studio (https://aistudio.google.com). Hạn mức miễn phí và tên mô hình có thể thay đổi.
- Mặc định `AI_MODEL=gemini-3.8-flash` (tên dùng trong tài liệu https://ai.google.dev/gemini-api/docs/openai khi viết dự án). Nếu log báo lỗi mã 404/400, đổi `AI_MODEL` sang mô hình đang được hỗ trợ.
- Dùng nhà cung cấp khác tương thích OpenAI: đổi `AI_BASE_URL`, `AI_MODEL`, `AI_API_KEY`. Tìm bằng ảnh có AI cần mô hình đọc được ảnh.
- **Để trống `AI_API_KEY`**: website vẫn chạy ở chế độ dự phòng (chọn size, phối đồ, tìm hàng, tra đơn, chính sách, chuyển nhân viên, tìm ảnh bằng thị giác máy tính).

## 5. Chạy chương trình
Mở thư mục `QuanLyBanQuanAo` bằng VS Code, mở Terminal:
```bash
mvn test              # kiểm thử, KHÔNG cần SQL Server
mvn spring-boot:run   # chạy website
```
Truy cập http://localhost:8080. Đóng gói: `mvn clean package` rồi `java -jar target/QuanLyBanQuanAo-1.0.0.jar` (chạy từ thư mục dự án để đọc được cấu hình riêng và thư mục `uploads`).

### Tài khoản mẫu (mật khẩu chung: `123456aA@`)
| Email | Vai trò |
|---|---|
| admin@shop.vn | Admin |
| nhanvien@shop.vn | Nhân viên, được quản lý khách |
| nhanvien2@shop.vn | Nhân viên, không có 2 quyền trên |
| khach@shop.vn | Khách (có đơn đã giao, đang giao, chờ xác nhận) |
| ha@shop.vn | Khách |

Đây là mật khẩu công khai để trình diễn. Đổi ngay nếu đưa website lên mạng.

## 6. Cấu trúc mã nguồn
```
src/main/java/com/quanlybanquanao
 ├─ config/      bảo mật, phân quyền, cấu hình chung
 ├─ controller/  nhận request, trả giao diện hoặc JSON
 ├─ service/     nghiệp vụ (đặt hàng, kho, chatbot...)
 ├─ repository/  truy vấn database
 ├─ entity/      25 lớp ứng với 25 bảng
 ├─ dto/         dữ liệu form/API
 ├─ exception/   xử lý lỗi tập trung
 └─ util/        đọc tiếng Việt, thuật toán chọn size, phân tích ảnh
src/main/resources/templates  giao diện Thymeleaf
src/main/resources/static     CSS, JavaScript, ảnh mẫu (hình vẽ minh họa)
```
Gợi ý đọc code: `DonHangService.datHang` → `KhoService` → `ChatbotService`.

### Chatbot hoạt động thế nào (nên nắm khi bảo vệ)
| Loại câu hỏi | Cách xử lý | AI làm gì |
|---|---|---|
| Khiếu nại, gặp nhân viên | Tạo `YeuCauHoTro`, AI tạm dừng trả lời | Tóm tắt (không có AI thì dùng mẫu) |
| Tra đơn | Chủ đơn đã đăng nhập, hoặc đúng mã đơn + SĐT | **Không dùng AI** |
| Chọn size | Tính từ bảng `KichThuoc` và size của sản phẩm | **Không dùng AI** |
| Phối đồ, tìm hàng | Java chọn sản phẩm còn hàng; tên, giá, ảnh lấy từ SQL | Viết lời giải thích |
| Chính sách, FAQ | Tìm theo từ khóa trong `DuLieuTriThuc` | Diễn đạt câu trả lời |
| Ảnh | So màu và hình dáng với ảnh sản phẩm | Nhận diện loại, màu |

Chống bịa: câu trả lời AI chứa **số tiền** không có trong dữ liệu sẽ bị loại. Số điện thoại, email, mã đơn dạng chuẩn được che trước khi gửi cho AI. Bộ lọc này không che được tên, địa chỉ mà khách tự gõ.

## 7. Kịch bản kiểm tra và trình diễn
| # | Thao tác | Kết quả mong đợi |
|---|---|---|
|1| Chạy 4 file SQL, khởi động ứng dụng | Trang chủ có sản phẩm |
|2| Đăng ký, đăng nhập, thử sai mật khẩu | Thành công / báo lỗi |
|3| Khách vào `/quantri`; nhân viên vào `/quantri` | Bị từ chối |
|4| Admin thêm sản phẩm → tải ảnh → thêm phân loại | Hiện ở trang sản phẩm |
|5| Thêm giỏ, dùng mã `CHAOBAN10`, đặt hàng | Đơn được tạo, tồn kho giảm |
|6| Đặt nhanh khi chưa đăng nhập, tra cứu bằng mã + SĐT | Thấy trạng thái |
|7| Hủy đơn đang chờ | Tồn kho được cộng lại |
|8| Nhân viên: xác nhận → chuẩn bị → đang giao → đã giao | Khách nhận thông báo; doanh thu tăng |
|9| Đơn chuyển khoản: khách gửi mã GD, nhân viên xác nhận | Mới được chuyển "Đang giao" |
|10| Khách yêu cầu trả hàng; nhân viên duyệt → hoàn tất | Cộng kho, chờ hoàn tiền |
|11| Đánh giá sản phẩm đã nhận | Hiện đánh giá; Admin ẩn được |
|12| Chat: `Tư vấn size áo, cao 1m68 nặng 57kg, mặc rộng` | Đề xuất size kèm giải thích |
|13| Chat: `Phối đồ nữ đi làm ngân sách 800k` | Thẻ sản phẩm thật, tổng ≤ 800k |
|14| Bấm 📷 gửi ảnh (thử cả ảnh chụp thật) | Sản phẩm tương tự |
|15| Chat: `Kiểm tra đơn DH-MAU-0002` khi chưa đăng nhập | Yêu cầu xác thực |
|16| Admin sửa phí/chính sách ở tri thức, hỏi lại | Trả lời theo dữ liệu mới (phí tính tiền cấu hình ở `application.properties`) |
|17| Chat: `Tôi muốn khiếu nại`; nhân viên tiếp nhận và trả lời | Khách thấy phản hồi trong khoảng 5 giây khi đang mở chat |
|18| Đặt `AI_API_KEY` sai | Chatbot vẫn trả lời ở chế độ dự phòng |
|19| Tải file không phải JPG/PNG hoặc >5MB | Báo lỗi |

## 8. Tình trạng kiểm tra
**Đã kiểm tra (môi trường viết mã không tải được thư viện Maven, không có SQL Server):**
- Đọc chiều cao/cân nặng/số tiền, chọn size: chạy bằng Java thuần, các ca thử đạt.
- Tìm theo ảnh: 53 ảnh mẫu thu nhỏ đều tìm được ảnh có màu và hình dáng gần trùng. Đây **không phải** phép đo độ chính xác với ảnh chụp thật.
- 102 file Java qua `javac` với **thư viện giả** và getter/setter sinh thay Lombok (bắt lỗi cú pháp, kiểu, gọi sai giữa các file; không đảm bảo đúng API thư viện thật).
- Tên cột của 25 entity khớp file SQL; tên truy vấn repository khớp thuộc tính; liên kết trong giao diện có controller tương ứng (script đối chiếu).
- Lược đồ và dữ liệu mẫu nạp vào **SQLite** sau khi đổi cú pháp: không lỗi khóa ngoại/ràng buộc (bỏ ràng buộc mã màu); truy vấn kiểm tra 4–6 rỗng.
- JavaScript qua kiểm tra cú pháp.

**Chưa kiểm tra:** Maven build, `mvn test` (đã viết nhưng chưa chạy), kết nối SQL Server, hiển thị giao diện Thymeleaf trên trình duyệt, gọi API AI thật.

Nếu gặp lỗi, gửi lại **đoạn log từ dòng `ERROR` đầu tiên** để được sửa.

## 9. Lỗi thường gặp
| Thông báo | Cách xử lý |
|---|---|
| `Login failed for user 'sa'` | Sai mật khẩu, chưa bật sa hoặc Mixed Mode |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | Bật TCP/IP, đặt cổng 1433, khởi động lại SQL Server |
| `Cannot open database` | Chưa chạy file SQL |
| `release version 21 not supported` | `JAVA_HOME` chưa trỏ tới JDK 21 |
| `Port 8080 was already in use` | Đổi `server.port` |
| Giao diện vỡ | Kiểm tra Internet (Bootstrap CDN) |
| Log `API AI trả về mã ...` | Kiểm tra khóa, tên mô hình, hạn mức |

## 10. Giới hạn của phiên bản đồ án
- Chưa có cổng thanh toán trực tuyến. Chuyển khoản được nhân viên đối chiếu thủ công; website chưa hiển thị số tài khoản shop. Khách vãng lai gửi mã giao dịch qua chat.
- Chưa có quên mật khẩu, gửi email, khóa đăng nhập khi sai nhiều lần. Giới hạn tra đơn sai và chống spam chat tính theo phiên, chưa theo IP.
- Chatbot nhận ý định bằng từ khóa, hiểu tốt nhất khi gõ tiếng Việt có dấu. Bộ lọc giá không phát hiện mọi kiểu bịa trong lời văn của AI (ví dụ tên sản phẩm hay chính sách không kèm số tiền); thẻ và danh sách sản phẩm luôn lấy từ database.
- Tìm kiếm từ khóa trên website phân biệt dấu.
- Đổi hàng: nhân viên điều chỉnh kho thủ công. Doanh thu tính cả phí vận chuyển, chỉ gồm đơn đã giao.
- Trước khi triển khai thật cần HTTPS và tài khoản database quyền hạn chế thay cho `sa`.
