# 🔍 PHÁT HIỆN VẤN ĐỀ CHÍNH!

## ❌ Vấn Đề Tìm Được:

Từ logs bạn gửi:
```
Expected Wallet:     0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f
Recovered Address:   0xc2b216f155b3217675c2c59a1042af9124371439

→ HOÀN TOÀN KHÁC NHAU! ❌
```

**Nguyên nhân:** Message mà MetaMask đã ký **KHÁC HOÀN TOÀN** với message backend đang verify!

## 🔧 Giải Pháp:

### Vấn đề với message cũ:
```javascript
// CŨ - CÓ VẤN ĐỀ:
const message = `Đăng ký tài khoản bầu cử với ví: ${walletAddress}\nThời gian: ${timestamp}`;
```

**Vấn đề:**
1. Có ký tự tiếng Việt (Đ, ă, ế, ử, ...)
2. Có ký tự đặc biệt (`\n` newline)
3. MetaMask có thể encode khác với backend

### Giải pháp mới:
```javascript
// MỚI - ĐƠN GIẢN HƠN:
const timestamp = Date.now();  // Số thay vì ISO string
const message = `Register wallet: ${walletAddress}, Timestamp: ${timestamp}`;

// Convert sang HEX để đảm bảo encoding đúng
const messageHex = '0x' + Array.from(new TextEncoder().encode(message))
  .map(b => b.toString(16).padStart(2, '0'))
  .join('');

// Ký với hex format
const signature = await ethereum.request({
  method: 'personal_sign',
  params: [messageHex, walletAddress]  // HEX format
});
```

**Cải thiện:**
- ✅ Không có ký tự tiếng Việt
- ✅ Không có newline
- ✅ Message đơn giản: chỉ ASCII
- ✅ Dùng hex format để tránh encoding issues
- ✅ Backend và MetaMask sẽ hiểu giống nhau

---

## 🚀 TEST LẠI:

### Bước 1: Khởi động lại server
```bash
mvn spring-boot:run
```

### Bước 2: Vào register page
```
http://localhost:8080/register
```

### Bước 3: Mở F12

### Bước 4: Click "🔍 Test Signature Only (Debug)"

### Bước 5: Kiểm tra logs

**Browser Console - Kỳ vọng:**
```
Message to sign: Register wallet: 0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f, Timestamp: 1733971234567
Message hex: 0x526567697374657220...
Signature: 0x...
```

**Server Console - Kỳ vọng:**
```
--- Trying message variant 0 ---
Test message: Register wallet: 0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f, Timestamp: 1733971234567
Recovered address (variant=0, recId=0): 0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f ✅ KHỚP!
✅ SIGNATURE VERIFIED SUCCESSFULLY!
```

---

## 📊 So Sánh:

### Message Cũ (LỖI):
```
Đăng ký tài khoản bầu cử với ví: 0xf4db...
Thời gian: 2025-12-12T01:49:18.622Z
```
- ❌ Có ký tự Unicode (tiếng Việt)
- ❌ Có `\n` newline
- ❌ Timestamp ISO format phức tạp
- ❌ MetaMask encode khác backend

### Message Mới (ĐÚNG):
```
Register wallet: 0xf4db..., Timestamp: 1733971234567
```
- ✅ Chỉ có ASCII
- ✅ Không có newline
- ✅ Timestamp đơn giản (số)
- ✅ Dùng hex format để đảm bảo
- ✅ MetaMask và backend hiểu giống nhau

---

## 🎯 Kết Quả Mong Đợi:

### Nếu THÀNH CÔNG:
```
Browser: ✅ Signature verification SUCCESS!
Server:  ✅ SIGNATURE VERIFIED SUCCESSFULLY! (variant=0, recId=0)
```

### Recovered Address Sẽ KHỚP:
```
Expected:  0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f
Recovered: 0xf4db7d390ccb781b139f938b9ae9cb3a5771a80f ✅
```

---

## 📝 Tại Sao Lỗi Trước Đây?

### 1. **Encoding Issue**
```
Frontend: "Đăng ký" → UTF-8 bytes → personal_sign
MetaMask: Có thể encode khác
Backend:  "Đăng ký" → UTF-8 bytes → verify
→ KHÁC NHAU! ❌
```

### 2. **Newline Character**
```
`...\nThời gian: ...`

Frontend: \n → 0x0A (LF)
MetaMask: Có thể convert khác
Backend:  \n → 0x0A (LF)
→ KHÁC NHAU! ❌
```

### 3. **Unicode Characters**
```
"Đ" = 0xC490 (UTF-8)
"ă" = 0xC483 (UTF-8)

MetaMask và backend có thể xử lý khác nhau!
```

---

## ✅ Giải Pháp Cuối Cùng:

### 1. **Dùng Message ASCII Đơn Giản**
```javascript
const message = `Register wallet: ${address}, Timestamp: ${Date.now()}`;
```

### 2. **Convert Sang Hex**
```javascript
const messageHex = '0x' + Array.from(new TextEncoder().encode(message))
  .map(b => b.toString(16).padStart(2, '0'))
  .join('');
```

### 3. **Sign Với Hex Format**
```javascript
const signature = await ethereum.request({
  method: 'personal_sign',
  params: [messageHex, walletAddress]
});
```

### 4. **Backend Verify Plain Text**
```java
// Backend nhận plain text message (đã decode từ hex tự động)
verifyWalletSignature(walletAddress, message, signature)
```

---

**KHỞI ĐỘNG LẠI SERVER VÀ TEST NGAY! 🚀**

Lần này recovered address sẽ KHỚP với wallet address!

