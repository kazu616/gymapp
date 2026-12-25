# GymApp

## Công cụ

- JDK 21 (thêm Java vào PATH).
- Kiri hoặc Docker Desktop.

## Chạy ứng dụng

Chạy tại thư mục gốc dự án:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
kiri compose --profile desktop create --build client
kiri compose up -d --wait --wait-timeout 900 db backend
New-Item -ItemType Directory -Force client/target
kiri compose cp client:/app/gym-client.jar ./client/target/gym-client.jar
.\run-client.cmd
```

Dùng Docker Desktop: thay `kiri compose` bằng `docker compose`.

Dừng ứng dụng:

```powershell
kiri compose stop
```

## Role và chức năng

| Role | Vai trò / phạm vi | Chức năng |
|---|---|---|
| `PLATFORM_ADMIN` | Quản trị toàn nền tảng | Quản lý đại lý, chi nhánh; tạo chủ đại lý và quản lý chi nhánh; cấp/thu hồi license, xem lịch sử và doanh thu bán license. |
| `TENANT_ADMIN` | Chủ đại lý, các chi nhánh thuộc chuỗi | Cập nhật thông tin đại lý, tạo tài khoản quản lý chi nhánh trong **Các chi nhánh**, quản lý nhân sự, xem giấy phép và báo cáo toàn chuỗi. Chọn một chi nhánh để quản lý vận hành. |
| `BRANCH_ADMIN` | Quản lý một chi nhánh | Quản lý hội viên, PT phụ trách, mua/gia hạn/chuyển gói, vé ngày và xác nhận thanh toán; quét mã, xem lịch sử ra vào; quản lý gói, dịch vụ, nhân viên, thiết bị, sửa chữa, điện nước/chi phí và thông tin chi nhánh; xem license, báo cáo doanh thu/chi phí, gia hạn và chuyển đổi khách ngày. |
| `PT` | Huấn luyện viên tại chi nhánh | Chấm công cá nhân; xem học viên được phân công, gói đang tập và dịch vụ trong gói; tra cứu gói tập và dịch vụ. |
| `ATTENDANT` | Nhân viên trực quầy tại chi nhánh | Chấm công cá nhân; quét mã vào/ra; tiếp nhận, cập nhật hội viên; bán/gia hạn/chuyển gói, phát hành vé ngày và xác nhận thanh toán tiền mặt/chuyển khoản. |

Chức năng vận hành chi nhánh yêu cầu license còn hiệu lực. PT chỉ xem học viên mình phụ trách; nhân viên thao tác trong chi nhánh được phân công.

## Tài khoản mặc định

| Vai trò | Tài khoản | Mật khẩu |
|---|---|---|
| Quản trị nền tảng | `platform` | `123456` |
| Chủ CITIGYM | `citigym-owner` | `123456` |
| Chủ TIGER GYM | `tiger-owner` | `123456` |
| Quản lý CITIGYM (3 chi nhánh) | `admin`, `admin-b2`, `admin-b3` | `admin` |
| Quản lý TIGER GYM (4 chi nhánh) | `tiger-admin`, `tiger-admin-b2`, `tiger-admin-b3`, `tiger-admin-b4` | `admin` |
| PT CITIGYM, chi nhánh 1 | `demo-pt1` đến `demo-pt4` | `123456` |
| Nhân viên CITIGYM, chi nhánh 1 | `demo-desk1`, `demo-desk2` | `123456` |
| PT TIGER GYM, chi nhánh 1 | `tiger-pt1` đến `tiger-pt4` | `123456` |
| Nhân viên TIGER GYM, chi nhánh 1 | `tiger-desk1`, `tiger-desk2` | `123456` |

Nhân viên chi nhánh khác thêm `b2-`, `b3-` hoặc `b4-` sau tiền tố chuỗi, ví dụ `demo-b2-pt1`, `tiger-b4-desk1`. CITIGYM có 3 chi nhánh, TIGER GYM có 4 chi nhánh. Tài khoản/mật khẩu seed có thể thay đổi qua `.env` trước khi khởi tạo DB.

## License

[MIT](LICENSE).
