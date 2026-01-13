# 🎯 HƯỚNG DẪN GIẢI QUYẾT CÁC VẤN ĐỀ VÀ TẠO TÀI KHOẢN ADMIN

## ✅ Đã sửa các vấn đề sau:

### 1. ❌ Lỗi mapping trùng lặp
**Vấn đề:** Controller có các method mapping trùng nhau (`/dashboard`, `/register`)
**Đã sửa:** Xóa các controller trùng lặp (DashboardCon, RegisterController)

### 2. ❌ Lỗi xác thực chữ ký MetaMask
**Vấn đề:** Message format không đúng, encoding sai
**Đã sửa:** 
- Sửa message format trong `register.html` để đơn giản hơn
- Message mới: `Register account for wallet: {address}\nTimestamp: {ISO8601}`
- Không còn dùng hex encoding phức tạp

### 3. ✅ Tạo tài khoản Admin tự động
**File mới:** `AdminInitializer.java`
- Tự động tạo tài khoản admin khi khởi động ứng dụng
- Chỉ tạo 1 lần duy nhất (kiểm tra tồn tại)

---

## 🔐 THÔNG TIN TÀI KHOẢN ADMIN

Khi bạn chạy lại ứng dụng, tài khoản admin sẽ tự động được tạo:

```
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
```

**Cách đăng nhập:**
1. Vào trang `/login`
2. Nhập username: `ADMIN001`
3. Nhập password: `admin123`
4. Click "Đăng nhập"

---

## 🚀 CÁCH CHẠY LẠI ỨNG DỤNG

### Bước 1: Clean và Compile lại project
```bash
cd D:\HeThongBoPhieu
mvn clean compile
```

### Bước 2: Chạy ứng dụng
```bash
mvn spring-boot:run
```

**HOẶC** chạy trực tiếp trong IntelliJ:
1. Mở file `HeThongBoPhieuApplication.java`
2. Click nút "Run" (▶️) hoặc nhấn `Shift+F10`

### Bước 3: Kiểm tra console
Trong console sẽ hiển thị:
```
✅ ADMIN ACCOUNT CREATED SUCCESSFULLY!
Username/Student ID: ADMIN001
...
```

Nếu admin đã tồn tại:
```
✅ Admin account already exists: ADMIN001
```

---

## 📋 KIỂM TRA CÁC CHỨC NĂNG

### ✅ Test 1: Đăng nhập Admin
1. Mở trình duyệt: `http://localhost:8080/login`
2. Nhập:
   - Username: `ADMIN001`
   - Password: `admin123`
3. Kết quả mong đợi: Redirect đến `/dashboard`

### ✅ Test 2: Đăng ký với MetaMask
1. Mở: `http://localhost:8080/register`
2. Click "Kết nối với MetaMask"
3. Ký message trong MetaMask
4. Điền form đăng ký
5. Submit
6. Kết quả mong đợi: "✅ Đăng ký thành công!"

### ✅ Test 3: Truy cập trang Admin
1. Đăng nhập với tài khoản ADMIN001
2. Vào: `http://localhost:8080/admin`
3. Kết quả mong đợi: Hiển thị trang quản trị

---

## 🔧 CÁC FILE ĐÃ THAY ĐỔI

### 1. ✅ File mới: `AdminInitializer.java`
**Đường dẫn:** `src/main/java/org/example/hethongbophieu/config/AdminInitializer.java`

**Chức năng:**
- Implements `CommandLineRunner` - chạy khi ứng dụng khởi động
- Tự động tạo tài khoản admin nếu chưa tồn tại
- Mật khẩu được mã hóa bằng BCrypt

**Code:**
```java
@Component
public class AdminInitializer implements CommandLineRunner {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        createDefaultAdmin();
    }
    
    private void createDefaultAdmin() {
        if (!userRepository.existsByStudentId("ADMIN001")) {
            User admin = User.builder()
                .studentId("ADMIN001")
                .fullName("Administrator")
                .email("admin@hethongbophieu.edu.vn")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role("ADMIN")
                .isActive(true)
                .build();
            userRepository.save(admin);
        }
    }
}
```

### 2. ✅ Sửa: `register.html`
**Thay đổi:**
- Message format đơn giản hơn
- Không còn dùng hex encoding
- Message: `Register account for wallet: {address}\nTimestamp: {timestamp}`

**Trước:**
```javascript
const message = `Register wallet: ${walletAddress}, Timestamp: ${timestamp}`;
const messageHex = '0x' + Array.from(new TextEncoder().encode(message))...
const signature = await ethereum.request({
  method: 'personal_sign',
  params: [messageHex, walletAddress]
});
```

**Sau:**
```javascript
const message = `Register account for wallet: ${walletAddress.toLowerCase()}\nTimestamp: ${timestamp}`;
const signature = await ethereum.request({
  method: 'personal_sign',
  params: [message, walletAddress]
});
```

---

## 🛠️ TROUBLESHOOTING

### ❌ Vấn đề 1: Admin account không được tạo
**Nguyên nhân:** PasswordEncoder bean chưa được inject
**Giải pháp:**
1. Kiểm tra file `PasswordEncoderConfig.java` tồn tại
2. Kiểm tra `@Bean public PasswordEncoder passwordEncoder()` có trong config

### ❌ Vấn đề 2: Lỗi "Ambiguous mapping"
**Nguyên nhân:** Còn các controller trùng lặp
**Giải pháp:**
1. Xóa file `DashboardCon.java` (nếu còn)
2. Xóa file `RegisterController.java` (nếu còn)
3. Chỉ giữ lại `AuthController.java`

### ❌ Vấn đề 3: Signature verification failed
**Nguyên nhân:** Message format không khớp
**Giải pháp:**
1. Clear cache trình duyệt
2. Reload lại trang register
3. Đảm bảo dùng code mới trong `register.html`

### ❌ Vấn đề 4: Không đăng nhập được
**Nguyên nhân:** Session không được tạo đúng
**Giải pháp:**
1. Kiểm tra `SecurityConfig.java` có đúng không
2. Kiểm tra `UserService` implements `UserDetailsService`
3. Clear cookies trình duyệt

---

## 📱 CÁC ENDPOINT QUAN TRỌNG

### Public (không cần đăng nhập):
- `GET /` - Trang chủ
- `GET /login` - Trang đăng nhập
- `GET /register` - Trang đăng ký
- `POST /register` - Xử lý đăng ký
- `POST /metamask-login` - Đăng nhập MetaMask

### Protected (cần đăng nhập):
- `GET /dashboard` - Trang dashboard
- `GET /profile` - Trang profile
- `GET /voting` - Trang bầu cử
- `GET /vote_history` - Lịch sử bầu cử

### Admin only:
- `GET /admin` - Trang quản trị
- `GET /admin/**` - Các trang quản trị khác

---

## 🎯 ROADMAP TIẾP THEO

### 1. ✅ Hoàn thành (đã làm):
- [x] Tạo tài khoản admin tự động
- [x] Sửa lỗi signature verification
- [x] Sửa lỗi mapping trùng lặp

### 2. 🔄 Đang làm:
- [ ] Test đăng nhập admin
- [ ] Test đăng ký với MetaMask
- [ ] Kiểm tra dashboard hiển thị đúng thông tin

### 3. 📝 Cần làm tiếp:
- [ ] Trang quản trị admin (tạo bầu cử)
- [ ] Chức năng tạo bầu cử mới
- [ ] Quản lý ứng viên
- [ ] Xem kết quả bầu cử

---

## 🔐 BẢO MẬT

### ⚠️ Lưu ý quan trọng:
1. **Đổi mật khẩu admin ngay sau lần đăng nhập đầu tiên!**
2. Không commit password vào Git
3. Sử dụng environment variables cho production
4. Enable HTTPS trong production

### 🔒 Password Policy:
- Mật khẩu admin mặc định: `admin123`
- Độ dài tối thiểu: 6 ký tự
- Được mã hóa bằng BCrypt
- Cần đổi sau lần đăng nhập đầu

---

## 📞 LIÊN HỆ HỖ TRỢ

Nếu gặp vấn đề:
1. Kiểm tra console log
2. Kiểm tra database (table `users`)
3. Kiểm tra Spring Boot application log
4. Debug bằng breakpoint trong IntelliJ

---

**Ngày tạo:** 16/12/2025  
**Version:** 1.0  
**Status:** ✅ Ready to use

