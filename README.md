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
