# GymApp

Ứng dụng quản lý phòng gym nhiều chi nhánh. Client Java Swing gọi backend REST. Backend dùng Spring Data JPA với Hibernate ORM để truy cập MySQL và xác thực license bằng License3j.

## Mở ứng dụng trên Windows

Nhấp đúp `run-client.cmd`. Launcher đọc địa chỉ backend và thời gian chờ từ `.env`, khởi động backend bằng Kiri nếu cần, rồi mở Swing trên Windows. Tài khoản quản lý là `admin / admin`, lấy từ `GYM_DEMO_ADMIN_USER` và `GYM_DEMO_ADMIN_PASSWORD`. Tài khoản demo `platform` (nền tảng), `demo-desk1` (lễ tân) và `demo-pt1` (PT) dùng mật khẩu `123456`.

Nếu mới sao chép mã nguồn và chưa có `.env` hoặc JAR, tạo `.env` từ `.env.example` và dùng JDK 21 với `mvn -pl client package`. Hoặc tạo container để lấy JAR bằng Kiri:

```powershell
kiri compose --profile desktop create --build client
New-Item -ItemType Directory -Force .\client\target
kiri compose --profile desktop cp client:/app/gym-client.jar ./client/target/gym-client.jar
```

## Chạy cả Swing trong container bằng Kiri

Cần Kiri đang chạy và có lệnh `kiri`. Từ PowerShell tại thư mục dự án:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
kiri compose --profile desktop up -d --build --wait
kiri compose --profile desktop ps
```

Nếu mới tạo `.env`, đổi các giá trị mẫu của mật khẩu MySQL, khóa HMAC và mật khẩu VNC trước khi chạy. Mở VNC viewer tại `127.0.0.1`, cổng `GYM_VNC_PORT` và nhập `GYM_VNC_PASSWORD`. Client trong container được dùng để demo. Dùng mật khẩu VNC 8 ký tự và giữ cổng VNC trên localhost.

- Khi bật `GYM_DEMO_ENABLED`, tên phòng gym lấy từ `GYM_DEMO_GYM_NAME`, tên quản lý từ `GYM_DEMO_ADMIN_USER` và mật khẩu nhân viên từ `GYM_DEMO_PASSWORD`. Tài khoản platform lấy từ `GYM_PLATFORM_USER` và `GYM_PLATFORM_PASSWORD`. Các tài khoản mặc định được tạo khi khởi tạo cơ sở dữ liệu.
- Dashboard platform có đại lý, chi nhánh, lịch sử bán, báo cáo doanh thu, tạo quản lý chi nhánh, cấp và thu hồi license.
- Màn **Vé tập ngày** chỉ nhập số điện thoại và chọn cách thanh toán. Gói một ngày, ngày hôm nay và mã hội viên ngày được tạo tự động; xác nhận đã nhận tiền mới cấp mã và QR. **Quét mã ra vào** nhận cùng chuỗi mã từ NFC, QR hoặc nhập tay rồi Enter. **Gói tập** nhận ID các dịch vụ phân cách bằng dấu phẩy.
- Tại **Hội viên**, nhấp chuột phải vào một dòng để xem chi tiết, mua gói, gia hạn hoặc chuyển lên gói cao hơn. Hội viên đang có gói hiệu lực chỉ có thể gia hạn hoặc chuyển gói. Chuyển gói khấu trừ toàn bộ giá trị đã mua của gói cũ và chỉ thu phần chênh lệch. Kỳ mới bắt đầu tại thời điểm chuyển. Nếu đã có kỳ gia hạn trả tiền chờ hiệu lực, xử lý kỳ đó trước khi chuyển.
- Các ô tháng, ngày, giờ và ngày giờ lần lượt nhận `YYYY-MM`, `YYYY-MM-DD`, `HH:mm` và `YYYY-MM-DDTHH:mm`.
- MySQL, khóa demo và lịch sử nằm trong các volume của Compose. `kiri compose --profile desktop stop` dừng các dịch vụ và giữ dữ liệu.

Với đầu đọc tại quầy, mã hội viên là chính `member.id` (ví dụ `2003`), mã nhân viên là `NV` + ID (ví dụ `NV8`). NFC và QR chỉ biểu diễn đúng chuỗi mã đó. Mở Swing trên máy gắn đầu đọc và chọn chế độ bàn phím gửi Enter sau mã. GymApp dùng project Compose `gymapp-windows`, API tại `127.0.0.1:18080` và VNC tại `127.0.0.1:15900`. Hai cổng host lấy từ `GYM_API_PORT` và `GYM_VNC_PORT` trong `.env`. Khi đổi cổng API, cập nhật đồng thời `GYM_CLIENT_NATIVE_API_URL`. Client trong container vẫn dùng `http://backend:8080` vì đây là cổng nội bộ, không chiếm cổng Windows. Nếu cổng host bị ứng dụng khác dùng, chọn cổng còn trống trong `.env` trước khi chạy Compose.

Với tài khoản quản lý chi nhánh, mục **Chi nhánh** mở thẳng trang thông tin phòng tập và thông tin thanh toán. Nút **Chỉnh sửa thông tin** mở biểu mẫu và cập nhật trang sau khi lưu. Tài khoản platform vẫn có bảng quản lý danh sách chi nhánh.

## Bộ lọc theo cột

Giao diện theo vai trò: PT có 3 mục **Chấm công**, **Học viên phụ trách**, **Gói tập và dịch vụ**. Học viên được lọc theo PT đang đăng nhập trước khi tìm kiếm/phân trang; chi tiết chỉ có thông tin tập luyện và dịch vụ trong gói, không có mã vào cửa hoặc lịch sử thanh toán. Nhấp đúp/chuột phải một gói để xem các dịch vụ đi kèm. PT không xem lịch sử ra vào/vé ngày của cả chi nhánh và không bán/gia hạn gói.

Nhân viên trông phòng có **Chấm công**, **Quét mã ra vào**, **Vé tập ngày**, **Thanh toán**, **Hội viên / bán gói**. Báo cáo, nhân sự, thiết bị, sửa chữa và chi phí thuộc tài khoản quản lý. Màn chấm công của PT/nhân viên chỉ ghi và đọc lượt của chính người đăng nhập, có chọn tháng; không nhận mã nhân viên khác từ client. Backend kiểm tra quyền và phạm vi dữ liệu độc lập với việc ẩn menu. Role và cấu trúc DB giữ nguyên.

Các bảng danh mục có nút **Bộ lọc** mở màn tìm kiếm theo từng cột đang hiển thị. Nhập nội dung để tìm kiếm một phần; trạng thái dùng danh sách chọn **Tất cả** hoặc một giá trị. Không cần chọn phép so sánh. Chỉ cột ngày có hai mốc **Từ ngày**, **Đến ngày**, hỗ trợ lịch chọn ngày và nhập dd/mm/yyyy. Có thể bỏ trống một mốc. Cột số, tiền và giờ chỉ có một ô tìm kiếm. Bộ lọc được thực hiện trên backend trước khi phân trang, giữ nguyên khi tải lại hoặc chuyển trang. **Xóa lọc** bỏ các điều kiện cột, giữ ô tìm kiếm. Với hội viên, có thể lọc theo gói, hạn sử dụng, tình trạng gói và trạng thái hoạt động. Các bảng lịch sử mua của một hội viên, 100 đơn thanh toán gần nhất và thống kê thiết bị cũng có bộ lọc trên tập dữ liệu đang hiển thị.

Kiểm tra API bộ lọc trên dữ liệu demo: `pwsh -File tests/catalog-filters.ps1 -BaseUrl http://127.0.0.1:18080`. Bài kiểm tra đọc toàn bộ hội viên, so sánh các điều kiện và kiểm tra giới hạn chi nhánh, không thay đổi dữ liệu.

## Kiến trúc 3 lớp và cấu hình

| Ứng dụng | Presentation | Business | Data access |
| --- | --- | --- | --- |
| Backend | `api` (REST) | `service` (session, role, license, NFC, gói, báo cáo) | `data` (entity, Spring Data repository, JPQL) |
| Swing | `view` (JFrame, JTable, form) | `service` (luồng thao tác) | `data` (HTTP và cookie phiên) |

- Compose truyền biến môi trường riêng cho từng container. Swing chỉ nhận URL API, thời gian chờ và cấu hình hiển thị. Tài khoản MySQL, mật khẩu platform, khóa HMAC và khóa license thuộc backend. MySQL không publish cổng ra máy host.
- Với môi trường qua Internet, đặt backend sau HTTPS, bật `GYM_SECURE_COOKIE=true`, đặt `GYM_DEMO_ENABLED=false` và nhập hai khóa RSA riêng của hệ thống. `GYM_LICENSE_PRIVATE_KEY` nhận Base64 của DER PKCS#8, `GYM_LICENSE_PUBLIC_KEY` nhận Base64 của DER X.509. Chế độ demo sinh khóa một lần vào volume nếu bỏ trống cả hai biến.
- Backend xác thực role và phạm vi chi nhánh từ session. Khi admin platform thu hồi license, các yêu cầu nghiệp vụ tiếp theo phải có license khác còn hiệu lực mới được xử lý. Swing cần kết nối backend để thao tác.
- Danh mục và lịch sử tham chiếu [GymApp-ERD.drawio](GymApp-ERD.drawio). DDL nằm trong [schema.sql](backend/src/main/resources/schema.sql). Seed có 2 đại lý và 7 chi nhánh: CITIGYM gồm Thành Thái, Phổ Quang, Bến Vân Đồn; TIGER GYM gồm Thủ Đức, Bình Thạnh, Gò Vấp, Tân Phú. Bốn chi nhánh TIGER GYM là dữ liệu mô phỏng cho bài tập, không khẳng định là cơ sở thực tế của một thương hiệu. Mỗi chi nhánh có 5 dịch vụ, 5 gói, 6 nhân viên vận hành, 1 quản lý, 2.000 hội viên (khoảng 1.000 đang tập), 8 thiết bị, 13 kỳ chi phí (gồm tháng hiện tại) và license riêng. Tổng cộng 14.000 hội viên và 52 tài khoản seed. Giá gói và chi phí giữa các chi nhánh khác nhau để thử báo cáo.

Tài khoản quản lý lần lượt là `admin`, `admin-b2`, `admin-b3`, dùng chung mật khẩu từ `GYM_DEMO_ADMIN_PASSWORD` (mặc định `admin`). Nhân viên chi nhánh 2 dùng `demo-b2-pt1` đến `demo-b2-pt4`, `demo-b2-desk1`, `demo-b2-desk2`; chi nhánh 3 thay `b2` bằng `b3`. Mật khẩu nhân viên lấy từ `GYM_DEMO_PASSWORD` (mặc định `123456`). Nếu đổi `GYM_DEMO_ADMIN_USER`, tài khoản các chi nhánh sau có dạng `<tên đã cấu hình>-b2`, `-b3`. Tên/địa chỉ chi nhánh tham khảo [danh sách câu lạc bộ CITIGYM](https://citigym.asia/clb); hồ sơ khách, nhân viên, giá, chi phí và giao dịch đều là dữ liệu giả lập.

Chủ chuỗi CITIGYM dùng `citigym-owner / 123456`, chủ chuỗi TIGER GYM dùng `tiger-owner / 123456` (mật khẩu lấy từ `GYM_DEMO_PASSWORD`). Chọn **Toàn chuỗi** hoặc một chi nhánh ở góc trên. Toàn chuỗi có báo cáo tổng hợp, thông tin đại lý, các chi nhánh và lịch sử license; chọn chi nhánh mở thêm các màn quản lý vận hành tại chi nhánh đó. Chủ đại lý tạo/sửa chi nhánh và nhân sự trong chuỗi; chỉ platform được tạo chủ đại lý, cấp hoặc thu hồi license. Platform có thao tác **Tạo chủ đại lý** sau khi tạo đại lý mới.

Quản lý TIGER GYM lần lượt dùng `tiger-admin`, `tiger-admin-b2`, `tiger-admin-b3`, `tiger-admin-b4`, cùng mật khẩu quản lý demo (`admin` mặc định). Nhân viên dùng `tiger-pt1`…`tiger-pt4`, `tiger-desk1`/`tiger-desk2`; các chi nhánh sau thêm `b2-`, `b3-`, `b4-` sau `tiger-`. Bảng tài khoản xuất từ DB có mật khẩu được giữ tại máy chạy demo, không đưa vào kho mã nguồn.

`TENANT_ADMIN` có `tenant_id` và không có `branch_id` cố định. Chi nhánh đang chọn nằm trong session; backend kiểm tra lại quan hệ sở hữu và trạng thái đại lý ở mỗi request. Báo cáo chủ đại lý cộng doanh thu/chi phí các chi nhánh thuộc chuỗi, tính tỷ lệ từ tổng tử số/mẫu số, và vẫn đọc được lịch sử khi một chi nhánh chưa có license hiệu lực. Các thao tác vận hành tại chi nhánh yêu cầu license còn hiệu lực. Báo cáo platform vẫn là doanh thu bán license. Chủ đại lý không chấm công như nhân viên chi nhánh; PT/nhân viên giữ phạm vi đã thiết kế.

## Kiểm tra sau khi khởi động

Seed chi phí gồm **tháng hiện tại và 12 tháng trước**. Mỗi tháng có điện/nước theo mức sử dụng biến thiên, đơn giá mô phỏng, quỹ lương theo tổng lương nhân viên đang hoạt động và chi phí vận hành khác. Quản lý demo được điền lương 12 triệu nếu chưa có; với bộ 7 nhân viên chuẩn, quỹ lương là 54 triệu/tháng. `note` ghi rõ tiền thuê mặt bằng, vệ sinh, internet, vật tư, tiếp thị; số liệu tháng hiện tại là dự kiến. Mỗi chi nhánh có một phiếu bảo dưỡng demo trong tháng hiện tại, không tạo lặp khi seed lại. Đây là dữ liệu mô phỏng, không phải đơn giá điện/nước hoặc báo giá thị trường.

DB mới nhận dữ liệu này ngay khi seed chi nhánh. Với DB demo đã có, đặt `GYM_DEMO_RESEED_COSTS=true` và chạy `kiri compose up -d --no-build --wait --wait-timeout 900 backend` để nạp lại riêng chi phí của DEMO01–DEMO03 và TIGER01–TIGER04. Sau đó đặt lại `false` và chạy lại cùng lệnh. Cờ này mặc định tắt, chỉ có tác dụng khi `GYM_DEMO_ENABLED=true`; không tạo migration và không đổi cấu trúc DB. Lần nạp lại này cập nhật các kỳ chi phí demo, điền lương quản lý demo còn trống và thêm bảo dưỡng còn thiếu; không tạo lại khách, gói, license hoặc thanh toán.

```powershell
Invoke-RestMethod http://127.0.0.1:18080/api/health
kiri compose logs --tail 80 backend
```

Trên giao diện platform, có thể cấp license cho chi nhánh vừa tạo. Dùng một tài khoản chi nhánh đã đăng nhập để thử lại thao tác sau khi thu hồi. Với vé ngày, quét lần đầu tạo lượt, quét lại sau khoảng chống đọc lặp để checkout, rồi quét lần thứ ba để kiểm tra bill đã dùng.

## Thanh toán tiền mặt và QR ngân hàng

Mua, gia hạn, chuyển gói và vé ngày tạo đơn chờ. Tiền mặt mở màn thu tại quầy. Chuyển khoản hiển thị VietQR ngay trong Swing, gồm số tiền và nội dung đơn. Nhân viên kiểm tra tiền đã nhận rồi bấm **Xác nhận đã nhận tiền**. Quét QR hoặc chuyển khoản không tự cấp gói. Gói cũ vẫn có hiệu lực đến khi nhân viên xác nhận chuyển gói.

Vào **Chi nhánh → Chỉnh sửa thông tin**, chọn ngân hàng trong danh sách và nhập số tài khoản, chủ tài khoản. Thông tin này thuộc từng chi nhánh. App không tự tạo tài khoản nhận tiền mẫu. Thiếu thông tin sẽ báo bổ sung trước khi lập đơn chuyển khoản. Thông tin người nhận được giữ theo đơn đang chờ, sửa chi nhánh không đổi QR của đơn đã tạo.

Không cần đăng ký merchant hoặc khóa VNPAY. QR tạo tại máy từ dữ liệu đơn, không gọi dịch vụ tạo ảnh QR và không truy cập giao dịch ngân hàng. Danh sách mã ngân hàng được đóng gói từ [API ngân hàng VietQR](https://www.vietqr.io/api-bank) ngày 17/12/2026. Mã QR dùng định dạng chuyển khoản đến tài khoản NAPAS, mã dịch vụ QRIBFTTA, kiểm tra CRC-16/CCITT-FALSE.

Màn **Thanh toán** mở lại 100 đơn gần nhất. Đóng màn thu tiền giữ đơn chờ; **Hủy đơn** kết thúc đơn. Hết hạn xác nhận thì không cấp gói. Thời hạn đơn lấy từ `GYM_PAYMENT_TTL_MINUTES` trong `.env`. Xác nhận gửi lặp chỉ cấp một gói hoặc một vé. Nếu nhân viên đã xác nhận nhận tiền nhưng điều kiện cấp gói thay đổi, đơn chuyển sang **Cần xử lý** để quản lý giải quyết, không mất dữ liệu đơn hoặc cấp gói một phần.

Việc đồng bộ giao dịch ngân hàng, truy vết tiền vào/ra và sổ dòng tiền để giai đoạn sau. Lịch sử mua gói và doanh thu từ các đơn được nhân viên xác nhận vẫn hoạt động như trước. Những cột VNPAY cũ trong DB được giữ để bảo toàn lịch sử, không tạo đơn VNPAY/thẻ mới. Không còn mở trình duyệt, IPN hay truy vấn cổng thanh toán.
## Mã hội viên ngày và tái sử dụng

Màn **Vé tập ngày** tự chọn gói `DAY_PASS` một ngày đang mở bán, ưu tiên mã `GT0`; các gói một ngày khác chọn theo ID tăng dần. Ngày tập là hôm nay theo múi giờ phòng gym. Chỉ cần số điện thoại và phương thức tiền mặt/chuyển khoản. Mã vào phòng được cấp sau khi nhân viên xác nhận đã nhận tiền; QR thanh toán ngân hàng và QR vào cửa là hai mã riêng.

Mã giả lập có dạng `GN<chi nhánh>-<số thứ tự>`, ví dụ `GN1-000001`. Đây là định danh khách ngày, không tạo người giả trong bảng hội viên chính. Kho mã tận dụng lịch sử vé và dữ liệu đơn thanh toán hiện có, giữ nguyên 15 bảng và toàn bộ cột DB.

- Đơn còn chờ thanh toán giữ chỗ mã đến khi hủy hoặc quá hạn.
- Vé đã trả tiền chưa dùng trong ngày và khách đang check-in giữ mã, không cấp cho người khác.
- Sau checkout, mã trở lại trạng thái trống và được cấp lại trong cùng ngày. Nếu không có mã trống, hệ thống tự tạo mã tiếp theo.
- Mỗi bill có tối đa một bản ghi attendance, gồm một lần vào và một lần ra. Cấp lại cùng mã luôn tạo bill và lượt ra vào mới, không ghi đè lịch sử cũ.
- NFC, QR hoặc nhập tay đều đưa cùng chuỗi mã đến API. Không đăng ký thêm UID vật lý cho hội viên/nhân viên. Cột `nfc_uid` cũ trong member/staff giữ để bảo toàn DB; trong day_pass/attendance và payload đơn, tên cột cũ hiện lưu mã ra vào logic.
- Chi tiết hội viên có **Xem mã vào phòng** để hiện QR chứa chính ID hội viên. Màn **Thanh toán** có thể mở lại bill ngày đã trả tiền để xem mã; mã chỉ hợp lệ với bill/ngày hiện hành theo kiểm tra phía máy chủ.

Kiểm tra luồng cấp mã và giữ lịch sử trên môi trường thử riêng cổng 18089: `pwsh -File tests/access-codes.ps1`. Bài kiểm tra có tạo giao dịch thử, không chạy trên DB đang sử dụng.
## Lớp dữ liệu JPA/Hibernate

Backend dùng `spring-boot-starter-data-jpa`; Hibernate lấy phiên bản đồng bộ từ Spring Boot BOM. Có 15 entity trong `backend/src/main/java/vn/gymapp/backend/data/entity` và 15 Spring Data `JpaRepository` trong `data/repository`, tương ứng đúng 15 bảng đã duyệt. Các FK được ánh xạ bằng quan hệ `@ManyToOne`/`@OneToOne`; `plan_service` và `branch_month_cost` dùng khóa ghép `@IdClass`. Các cột JSON, BLOB, DATE/TIME, DECIMAL và cột sinh được ánh xạ theo schema hiện tại.

Các lớp `Catalog`, `Operations`, `PaymentOrders`, `ReportQueries`, `SeedData` dùng entity/repository và JPQL. `EntityAccess` chuyển entity thành map tại ranh giới dữ liệu để giữ API snake_case cho Swing, không dùng native SQL cho CRUD/nghiệp vụ. Tầng `data` không phụ thuộc `service`. `service.MemberSnapshot` chọn kỳ tập, xác định trạng thái và giữ một cách tính hạn gia hạn dùng chung cho bán/gia hạn, ngừng gói và báo cáo. `Directory` bổ sung các trường tính toán rồi tìm kiếm/lọc/phân trang trên tập dữ liệu của đúng chi nhánh; `Catalog` chỉ đọc dữ liệu và thống kê tham chiếu.

Các truy vấn khóa khi bán gói, cấp mã hoặc ghi lượt dùng `PESSIMISTIC_WRITE` theo chi nhánh. Xác nhận thanh toán cấp quyền tập và cập nhật đơn trong cùng giao dịch JPA. Nếu cấp quyền thất bại, toàn bộ giao dịch rollback; một giao dịch riêng ghi trạng thái cần xử lý sau khi đã giải phóng khóa. Không dùng savepoint/NESTED của JDBC với persistence context Hibernate. Mã đã trả tiền không bị cấp hai lần khi có hai xác nhận đồng thời.

Cấu hình trong `.env`:

```dotenv
GYM_JPA_DDL_AUTO=none
GYM_JPA_OPEN_IN_VIEW=false
GYM_JPA_JDBC_TIME_ZONE=UTC
GYM_JPA_BATCH_SIZE=50
```

`schema.sql` là bản cấu trúc DB duy nhất, chứa đầy đủ bảng, cột và ràng buộc của phiên bản hiện tại, gồm phạm vi 5 role ở `staff_account`. `ddl-auto=none` tắt việc Hibernate tự sửa cấu trúc. Khởi động tạo các bảng chưa tồn tại rồi `Bootstrap` tạo tài khoản platform, hai đại lý/chủ đại lý và từng chi nhánh demo còn thiếu theo mã DEMO01–DEMO03, TIGER01–TIGER04. Mỗi chi nhánh được seed trọn bộ một lần; khởi động lại không đổi hồ sơ, mật khẩu hoặc tạo lại dữ liệu của chi nhánh đã có. Seed flush/clear persistence context mỗi 100 hội viên để không giữ toàn bộ 14.000 hồ sơ trong Hibernate. Hồ sơ Việt Nam và thiết bị được tạo đầy đủ ngay từ đầu. Không có migration `ALTER TABLE`, backfill hoặc lịch sử nâng cấp schema trong ứng dụng. Không trả entity hoặc lazy proxy trực tiếp ra REST.

Khi thay đổi cấu trúc trong giai đoạn bài tập, sửa trực tiếp `schema.sql` và entity theo ERD đã duyệt. DB cũ không được tự nâng cấp. Nếu cần dựng lại toàn bộ dữ liệu demo, chạy các lệnh sau tại thư mục dự án; thao tác này **xóa DB và khóa license demo của riêng project GymApp**, rồi tạo lại từ bản gốc:

```powershell
kiri compose down --volumes
kiri compose up -d --build --wait --wait-timeout 900 db backend
```

Launcher Windows chỉ chạy `client/target/gym-client.jar`, được build từ mã nguồn hiện tại; không chọn các JAR theo từng lần chỉnh sửa.

Kiểm tra trên DB thử riêng cổng 18089:

- `mvn -pl backend test`: kiểm tra quy tắc chọn kỳ, trạng thái, thời điểm bắt đầu/hết hạn gia hạn, kỳ hủy/chuyển gói và khấu trừ.

- `tests/jpa-persistence.ps1`: CRUD ORM, khóa ghép, SET/DECIMAL/ngày giờ, quan hệ sửa máy và xác nhận đồng thời.
- `tests/jpa-parity.ps1 -ReferenceFile <file>`: đối chiếu dữ liệu API và báo cáo với bản JDBC trên cùng dữ liệu.
- Các bài `access-codes.ps1`, `bank-qr.ps1`, `catalog-filters.ps1` vẫn kiểm tra toàn bộ luồng hiện có.
- `tests/multi-branch.ps1`: ba tài khoản quản lý, dữ liệu đầy đủ từng chi nhánh, báo cáo khác nhau và chặn đọc chéo bằng ID/bộ lọc. Bài kiểm tra chỉ đọc dữ liệu, có thể truyền `-BaseUrl http://127.0.0.1:18080` để kiểm tra bản đang chạy.
- `tests/role-workspaces.ps1`: quyền PT/nhân viên, lọc học viên phụ trách, dịch vụ trong gói, chấm công cá nhân và chống đổi mã nhân viên qua API. Chỉ chạy trên DB thử cổng 18089 vì có ghi lượt chấm công.
- `tests/tenant-admin.ps1`: phạm vi hai đại lý, chọn chi nhánh trong session, báo cáo tổng hợp/chi nhánh, tỷ lệ có trọng số, tạo quản lý và vô hiệu hóa phạm vi khi chi nhánh đổi chủ hoặc đại lý ngừng hoạt động. Chỉ chạy trên DB thử cổng 18089 vì có tạo dữ liệu và đổi phạm vi thử.
- `tests/demo-costs.ps1`: chi phí tháng hiện tại, quỹ lương khớp nhân sự, điện/nước, 13 kỳ chi phí, bảo dưỡng không trùng và tổng chi phí toàn chuỗi. Chỉ đọc dữ liệu, có thể truyền `-BaseUrl http://127.0.0.1:18080`.
