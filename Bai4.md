# Bài 4 - Form Đăng ký Nhà bán hàng 3 bước (Wizard Form)

## 1) Phân tích 2 giải pháp truyền dữ liệu qua 3 bước

### Giải pháp 1: Dùng `<input type="hidden">` (Client giữ dữ liệu)
- Ý tưởng: Sau khi submit Bước 1, server trả về Bước 2 kèm toàn bộ dữ liệu Bước 1 dưới dạng hidden input. Tương tự từ Bước 2 sang Bước 3.
- Ưu điểm: Không tốn session RAM phía server.
- Nhược điểm: Người dùng có thể F12 sửa hidden input trước khi submit -> dữ liệu bị giả mạo nếu backend không kiểm tra lại.

### Giải pháp 2: Dùng `@SessionAttributes` trong Controller (Server giữ dữ liệu)
- Ý tưởng: Dùng `@SessionAttributes("merchantForm")` để Spring giữ object form ở session trong suốt 3 bước.
- Ưu điểm: Dữ liệu chính nằm ở server nên an toàn hơn hidden input.
- Nhược điểm: Nếu user bỏ ngang mà không dọn session thì dữ liệu rác có thể tăng RAM.

## 2) So sánh nhanh 2 cách

- Hidden input:
    + Bảo mật: Thấp (dễ sửa bằng F12)
    + Code: Lúc đầu dễ nhưng về sau dài, khó quản lý
    + RAM server: Hầu như không tốn

- @SessionAttributes:
    + Bảo mật: Cao hơn (dữ liệu nằm server)
    + Code: Gọn gàng hơn theo kiểu Spring
    + RAM server: Có thể tăng nếu không xóa session

**Kết luận chọn:** `@SessionAttributes` (Giải pháp 2) vì cân bằng tốt giữa bảo mật và dễ bảo trì.

## 3) Thiết kế luồng đã triển khai

1. `GET /merchant/register/step1`: Nhập thông tin cá nhân.
2. `POST /merchant/register/step1`: Validate cơ bản, hợp lệ thì sang Bước 2.
3. `GET /merchant/register/step2`: Nhập thông tin gian hàng.
4. `POST /merchant/register/step2`: Validate cơ bản, hợp lệ thì sang Bước 3.
5. `GET /merchant/register/step3`: Xác nhận toàn bộ thông tin.
6. `POST /merchant/register/complete`: Lưu DB **1 lần duy nhất**.
7. Sau khi lưu thành công gọi `sessionStatus.setComplete()` để dọn dữ liệu session, tránh tràn RAM.

## 4) Điểm xử lý bẫy tràn RAM

- Đã dọn session ở API hoàn tất: `MerchantRegistrationController.complete(...)`.
- Câu lệnh chính: `sessionStatus.setComplete();`
- Ý nghĩa: Xóa object `merchantForm` khỏi session ngay sau khi ghi DB thành công.