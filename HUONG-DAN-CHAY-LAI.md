# 🚀 HƯỚNG DẪN CHẠY LẠI ỨNG DỤNG SAU KHI FIX

## ✅ Tất cả các lỗi đã được fix!

### Các lỗi đã giải quyết:
1. ✅ Lỗi Ambiguous Mapping (controller trùng lặp)
2. ✅ Lỗi Signature Verification (MetaMask)
3. ✅ Lỗi Database Schema Mismatch (first_name field)
4. ✅ Tạo tài khoản Admin tự động

---

## 📝 BƯỚC 1: Clean và Compile

Mở terminal/PowerShell trong thư mục project:

```bash
cd D:\HeThongBoPhieu
mvn clean compile
```

**Hoặc** trong IntelliJ:
1. Click vào tab Maven (bên phải)
2. Expand "HeThongBoPhieu"
3. Expand "Lifecycle"
4. Double-click "clean"
5. Double-click "compile"

---

## 🔄 BƯỚC 2: Chạy ứng dụng

### Cách 1: Chạy bằng Maven
```bash
mvn spring-boot:run
```

### Cách 2: Chạy trong IntelliJ
1. Mở file `HeThongBoPhieuApplication.java`
2. Click nút Run (▶️) hoặc nhấn `Shift+F10`

### Cách 3: Chạy bằng batch file (Windows)
```bash
run-app.bat
```

---

## 👀 BƯỚC 3: Kiểm tra Console

Sau khi chạy, bạn sẽ thấy trong console:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.0.0)

... (các dòng khởi động)

========================================
✅ ADMIN ACCOUNT CREATED SUCCESSFULLY!
========================================
Username/Student ID: ADMIN001
Email: admin@hethongbophieu.edu.vn
Password: admin123
Role: ADMIN
========================================
⚠️  PLEASE CHANGE THE PASSWORD AFTER FIRST LOGIN!
========================================

... (các dòng khởi động tiếp)

Tomcat started on port 8080 (http)
Started HeThongBoPhieuApplication in X.XXX seconds
```

**✅ Nếu thấy message "ADMIN ACCOUNT CREATED SUCCESSFULLY!" → Thành công!**

**⚠️ Nếu thấy "Admin account already exists: ADMIN001" → Admin đã tồn tại (OK)**

**❌ Nếu không thấy gì → Có lỗi, xem phần Troubleshooting**

---

## 🧪 BƯỚC 4: Test các chức năng

### Test 1: Đăng nhập Admin ✅

1. Mở trình duyệt: `http://localhost:8080/login`
2. Nhập:
   - **Username:** `ADMIN001`
   - **Password:** `admin123`
3. Click "Đăng nhập"
4. **Kết quả mong đợi:** Chuyển đến `/dashboard` và thấy thông tin admin

**✅ PASS nếu:** Đăng nhập thành công, dashboard hiển thị "Administrator" hoặc "Admin System"

### Test 2: Đăng ký User mới với MetaMask ✅

1. Mở: `http://localhost:8080/register`
2. Click nút "Kết nối với MetaMask"
3. Trong MetaMask popup:
   - Click "Next"
   - Click "Connect"
4. Ký message:
   - Đọc message: "Register account for wallet: 0x..."
   - Click "Sign"
5. Điền form:
   ```
   Họ: Nguyen
   Tên: Van A
   Mã SV: SV001
   Email: nguyenvana@example.com
   SĐT: 0123456789
   Mật khẩu: password123
   ```
6. Click "Đăng ký"
7. **Kết quả mong đợi:** "✅ Đăng ký thành công! Vui lòng đăng nhập."

**✅ PASS nếu:** Không có lỗi "Xác thực chữ ký không hợp lệ" và redirect về login

### Test 3: Đăng nhập User vừa tạo ✅

1. Vào: `http://localhost:8080/login`
2. Nhập:
   - **Username:** `SV001`
   - **Password:** `password123`
3. Click "Đăng nhập"
4. **Kết quả mong đợi:** Chuyển đến dashboard, hiển thị "Nguyen Van A"

**✅ PASS nếu:** Đăng nhập thành công và thông tin hiển thị đúng

### Test 4: Kiểm tra database ✅

Kết nối vào MySQL và chạy query:

```sql
USE hethongbophieu;

SELECT 
    student_id, 
    first_name, 
    last_name, 
    full_name, 
    email, 
    role,
    wallet_address
FROM users;
```

**Kết quả mong đợi:**

| student_id | first_name | last_name | full_name | email | role | wallet_address |
|------------|------------|-----------|-----------|-------|------|----------------|
| ADMIN001 | Admin | System | Administrator | admin@... | ADMIN | 0x000...000 |
| SV001 | Nguyen | Van A | Nguyen Van A | nguyen... | VOTER | 0xf4d...80f |

**✅ PASS nếu:** Cả 3 cột first_name, last_name, full_name đều có giá trị

---

## 🐛 TROUBLESHOOTING

### ❌ Lỗi 1: Admin account không được tạo

**Triệu chứng:**
```
❌ Failed to create admin account: ...
```

**Giải pháp:**
```bash
# Xóa admin cũ trong database
mysql -u root -p
USE hethongbophieu;
DELETE FROM users WHERE student_id = 'ADMIN001';
exit;

# Chạy lại
mvn clean spring-boot:run
```

### ❌ Lỗi 2: Vẫn báo "Field 'first_name' doesn't have a default value"

**Nguyên nhân:** Code chưa được compile lại

**Giải pháp:**
```bash
# Clean toàn bộ
mvn clean

# Compile lại
mvn compile

# Chạy
mvn spring-boot:run
```

### ❌ Lỗi 3: Signature verification failed

**Triệu chứng:** Khi đăng ký báo "Xác thực chữ ký không hợp lệ"

**Giải pháp:**
1. Clear cache trình duyệt (Ctrl+Shift+Delete)
2. Hard reload trang register (Ctrl+F5)
3. Thử lại với ví MetaMask khác
4. Kiểm tra console log để debug

### ❌ Lỗi 4: Port 8080 đã được sử dụng

**Triệu chứng:**
```
Port 8080 is already in use
```

**Giải pháp:**
```powershell
# Tìm process đang dùng port 8080
netstat -ano | findstr :8080

# Kill process (thay PID bằng số process ID)
taskkill /PID <PID> /F

# Hoặc đổi port trong application.properties
echo server.port=8081 >> src/main/resources/application.properties
```

### ❌ Lỗi 5: Cannot connect to database

**Triệu chứng:**
```
Unable to create requested service
Connection refused
```

**Giải pháp:**
1. Kiểm tra MySQL đã chạy chưa:
   ```bash
   # Windows
   services.msc → Tìm MySQL → Start
   
   # Hoặc
   net start MySQL80
   ```

2. Kiểm tra connection trong `application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hethongbophieu
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

---

## 📊 CHECKLIST

Trước khi test, đảm bảo:

- [x] MySQL đang chạy
- [x] Database `hethongbophieu` đã tồn tại
- [x] Bảng `users` có cột `first_name` và `last_name`
- [x] Code đã được compile lại (`mvn clean compile`)
- [x] MetaMask đã cài đặt (cho test đăng ký)
- [x] Port 8080 chưa bị chiếm

---

## 🎯 KẾT QUẢ MONG ĐỢI

### ✅ Thành công khi:

1. Ứng dụng khởi động không có error
2. Console hiển thị "ADMIN ACCOUNT CREATED SUCCESSFULLY"
3. Đăng nhập admin thành công
4. Đăng ký với MetaMask thành công
5. Dashboard hiển thị thông tin đúng
6. Database có đầy đủ first_name, last_name, full_name

### ⚠️ Cảnh báo (OK, không ảnh hưởng):

- "Admin account already exists" - Admin đã có sẵn
- "spring.jpa.open-in-view is enabled" - Config mặc định
- "MySQLDialect does not need to be specified" - Hibernate tự detect

---

## 📞 HỖ TRỢ

Nếu vẫn gặp lỗi:

1. **Xem console log đầy đủ** - Copy toàn bộ error stack trace
2. **Kiểm tra database** - Query để xem dữ liệu
3. **Xem browser console** - F12 → Console tab
4. **Debug với breakpoint** - Đặt breakpoint trong IntelliJ

---

## 🎉 HOÀN THÀNH!

Sau khi test thành công tất cả, bạn đã có:

✅ Hệ thống đăng ký/đăng nhập hoạt động  
✅ Tích hợp MetaMask thành công  
✅ Tài khoản Admin để quản trị  
✅ Database schema đúng chuẩn  

**→ Sẵn sàng phát triển các chức năng tiếp theo!**

---

**Ngày tạo:** 16/12/2025  
**Version:** 1.0  
**Status:** ✅ Ready to test

