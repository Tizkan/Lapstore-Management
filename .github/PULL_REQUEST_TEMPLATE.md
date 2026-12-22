## Mô tả thay đổi

- Mã Use Case / User Story liên quan: (ví dụ: `UC003`, `US 3.1`)
- Tóm tắt nội dung đã làm:
  -

## Cách kiểm thử

- Lệnh đã chạy: `mvn -B verify`
- Kịch bản đã tự kiểm tra trên trình duyệt:
  -

## Ảnh chụp màn hình (nếu có thay đổi giao diện)

<!-- Dán ảnh chụp màn hình vào đây nếu sửa HTML/CSS -->

## Checklist trước khi gửi review

- [ ] Đã cập nhật mới nhất từ nhánh `develop` và xử lý sạch conflict
- [ ] Chương trình chạy được, `mvn -B verify` không lỗi
- [ ] Đã có unit test JUnit cho phần xử lý mới hoặc phần lỗi vừa sửa
- [ ] Không còn `System.out.println`, code nháp hoặc file dư thừa
- [ ] Không commit mật khẩu, `application-local.properties`, `.env`, `target/`
- [ ] Đúng kiến trúc MVC: `Controller` không chứa nghiệp vụ và không gọi thẳng `Repository`
- [ ] Nếu thay đổi cấu trúc bảng: đã cập nhật `database/schema.sql` và báo cho cả nhóm
