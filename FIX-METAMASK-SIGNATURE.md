# Hướng Dẫn Fix Lỗi Xác Thực Chữ Ký MetaMask

## 🔧 Những Thay Đổi Đã Thực Hiện

### 1. Backend - UserService.java
✅ **Cải thiện hàm `verifyWalletSignature()`**:
- Thêm debug logs chi tiết để theo dõi quá trình verification
- Sửa lại cách parse signature bytes (r, s, v)
- Normalize giá trị v đúng cách (< 27 thì + 27)
- Thử recover address với cả 2 recovery ID (0 và 1)
- So sánh address case-insensitive

### 2. Frontend - register.html
✅ **Cải thiện hàm `registerWithMetaMask()`**:
- Thêm console.log để debug
- Format message rõ ràng hơn
- Kiểm tra độ dài signature
- Hiển thị thông tin chi tiết về lỗi

### 3. Test Tools
✅ **Tạo trang test riêng**: `/test-metamask`
- Test ký message
- Hiển thị chi tiết wallet, message, signature
- Test verification với backend
- Xem kết quả realtime

---

## 🚀 Cách Chạy Và Test

### Bước 1: Khởi động ứng dụng
```bash
# Chạy trực tiếp
mvn spring-boot:run

# Hoặc dùng file bat
run-app.bat
```

### Bước 2: Truy cập trang test
Mở trình duyệt và vào:
```
http://localhost:8080/test-metamask
```

### Bước 3: Test signature
1. Click nút "Test Sign Message"
2. MetaMask sẽ popup yêu cầu ký
3. Ký message
4. Xem kết quả trên trang

### Bước 4: Kiểm tra console logs
**Trên Server (Terminal):**
```
========== VERIFY SIGNATURE DEBUG ==========
Wallet Address: 0x1234...
Message: Đăng ký tài khoản...
Signature: 0xabcd...
Signature length: 132
Full message: \x19Ethereum Signed Message:\n...
Message hash: 0x...
V (raw): 27
V (normalized): 27
Recovered address (recId=0): 0x1234...
✅ SIGNATURE VERIFIED SUCCESSFULLY!
```

**Trên Browser Console (F12):**
```
Wallet Address: 0x1234...
Message to sign: Đăng ký tài khoản...
Signature: 0xabcd...
Signature length: 132
```

---

## 🐛 Debug Khi Vẫn Lỗi

### Nếu vẫn báo "Xác thực chữ ký không hợp lệ"

#### 1. Kiểm tra Signature Length
- **Đúng**: 132 ký tự (bao gồm "0x")
- **Sai**: < 132 hoặc > 132

#### 2. Kiểm tra Message Format
Message phải **CHÍNH XÁC GIỐNG NHAU** giữa:
- Frontend (khi ký)
- Backend (khi verify)

#### 3. Kiểm tra Wallet Address Format
- Phải có "0x" ở đầu
- Phải là 42 ký tự (0x + 40 hex chars)
- Ví dụ: `0x1234567890123456789012345678901234567890`

#### 4. Xem Server Logs
Trong terminal/console của Spring Boot, tìm dòng:
```
========== VERIFY SIGNATURE DEBUG ==========
```

Kiểm tra:
- ✅ Wallet Address có đúng không?
- ✅ Message có đúng không?
- ✅ Signature length = 132?
- ✅ Recovered address có khớp với wallet address không?

---

## 📝 Giải Thích Kỹ Thuật

### Personal Sign Flow
```
1. Frontend tạo message: "Đăng ký..."
2. MetaMask nhận message
3. MetaMask thêm prefix: "\x19Ethereum Signed Message:\n" + length + message
4. MetaMask hash với Keccak256
5. MetaMask ký với private key → signature (65 bytes)
6. Backend nhận signature
7. Backend tạo lại message với cùng prefix
8. Backend hash với Keccak256
9. Backend recover public key từ signature
10. Backend tính address từ public key
11. So sánh với wallet address gửi lên
```

### Signature Structure (65 bytes)
```
[0-31]   r (32 bytes) - Phần đầu của chữ ký ECDSA
[32-63]  s (32 bytes) - Phần cuối của chữ ký ECDSA  
[64]     v (1 byte)   - Recovery ID (27 hoặc 28)
```

---

## ✅ Test Cases

### Test Case 1: Đăng ký mới
1. Vào `/test-metamask`
2. Click "Test Sign Message"
3. Ký trong MetaMask
4. Kết quả mong đợi: ✅ SIGNATURE VERIFIED SUCCESSFULLY!

### Test Case 2: Đăng ký thật
1. Vào `/register`
2. Click "Đăng ký với MetaMask"
3. Ký trong MetaMask
4. Điền thông tin đầy đủ
5. Submit form
6. Kết quả mong đợi: Redirect đến `/login` với thông báo thành công

### Test Case 3: Đăng ký trùng wallet
1. Đăng ký lần 1 thành công
2. Đăng ký lần 2 với cùng wallet
3. Kết quả mong đợi: "Ví MetaMask này đã được đăng ký!"

---

## 🔍 Common Issues

### Issue 1: "MetaMask not installed"
**Solution**: Cài đặt MetaMask extension cho Chrome/Firefox/Edge

### Issue 2: "User denied signature"
**Solution**: User đã click "Reject" trong MetaMask popup. Thử lại.

### Issue 3: "Invalid signature length"
**Nguyên nhân**: Signature bị truncate hoặc sai format
**Solution**: 
- Kiểm tra form có hidden input cho signature không
- Kiểm tra max length của input field
- Xem browser console để check signature value

### Issue 4: "Address mismatch"
**Nguyên nhân**: Message khác nhau giữa frontend và backend
**Solution**:
- In ra message ở cả 2 bên
- Đảm bảo không có ký tự lạ (space, newline)
- Đảm bảo encoding đúng (UTF-8)

---

## 📞 Support

Nếu vẫn gặp lỗi sau khi làm theo hướng dẫn:

1. Copy toàn bộ output từ server console
2. Copy toàn bộ output từ browser console (F12)
3. Chụp màn hình lỗi
4. Gửi thông tin trên để được hỗ trợ

---

## 🎯 Expected Output (Success)

### Server Console:
```
========== VERIFY SIGNATURE DEBUG ==========
Wallet Address: 0xYourAddress
Message: Đăng ký tài khoản bầu cử với ví: 0xYourAddress
Thời gian: 2025-12-12T...
Signature: 0xabcdef...
Signature length: 132
Full message: \x19Ethereum Signed Message:\n123Đăng ký...
Message hash: 0x123abc...
V (raw): 27
V (normalized): 27
Recovered address (recId=0): 0xYourAddress
✅ SIGNATURE VERIFIED SUCCESSFULLY!
```

### Browser Console:
```
Wallet Address: 0xYourAddress
Message to sign: Đăng ký tài khoản bầu cử với ví: 0xYourAddress
Thời gian: 2025-12-12T...
Signature: 0xabcdef...
Signature length: 132
```

### UI:
```
✅ Kết nối MetaMask thành công! Vui lòng điền thông tin để hoàn tất đăng ký.
```

---

**Good luck! 🚀**

