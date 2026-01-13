# 🔧 FIX: Database Schema Mismatch - first_name field

## ❌ Lỗi gốc

```
Field 'first_name' doesn't have a default value
org.springframework.dao.DataIntegrityViolationException: could not execute statement 
[Field 'first_name' doesn't have a default value]
```

## 🔍 Nguyên nhân

Database MySQL có cột `first_name` và `last_name` bắt buộc (NOT NULL), nhưng:
- Entity `User.java` chỉ có field `fullName`
- Khi Hibernate insert, nó không map được `first_name` và `last_name`
- MySQL báo lỗi vì không có default value

## ✅ Giải pháp

### 1. Thêm fields vào User entity

**File:** `src/main/java/org/example/hethongbophieu/entity/User.java`

```java
@Column(name = "first_name", nullable = false, length = 50)
private String firstName;

@Column(name = "last_name", nullable = false, length = 50)
private String lastName;

@Column(nullable = false, length = 100)
private String fullName;
```

### 2. Cập nhật AdminInitializer

**File:** `src/main/java/org/example/hethongbophieu/config/AdminInitializer.java`

```java
User admin = User.builder()
    .studentId(adminStudentId)
    .firstName("Admin")          // ✅ THÊM MỚI
    .lastName("System")          // ✅ THÊM MỚI
    .fullName("Administrator")
    // ... các fields khác
    .build();
```

### 3. Cập nhật UserService.registerUser()

**File:** `src/main/java/org/example/hethongbophieu/service/UserService.java`

```java
User user = User.builder()
    .firstName(firstName)        // ✅ THÊM MỚI
    .lastName(lastName)          // ✅ THÊM MỚI
    .fullName(firstName + " " + lastName)
    // ... các fields khác
    .build();
```

## 🔄 Database Schema

Cấu trúc bảng `users`:

```sql
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,     -- ✅ BẮT BUỘC
    last_name VARCHAR(50) NOT NULL,      -- ✅ BẮT BUỘC
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    wallet_address VARCHAR(42) NOT NULL UNIQUE,
    signature_verification TEXT,
    signed_message TEXT,
    wallet_verified BOOLEAN DEFAULT FALSE,
    wallet_connected_at DATETIME,
    role VARCHAR(20) DEFAULT 'VOTER',
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    department VARCHAR(100),
    year_of_study INT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);
```

## 📝 Mapping giữa Entity và Database

| Entity Field | Database Column | Type | Required |
|-------------|-----------------|------|----------|
| `firstName` | `first_name` | VARCHAR(50) | ✅ YES |
| `lastName` | `last_name` | VARCHAR(50) | ✅ YES |
| `fullName` | `full_name` | VARCHAR(100) | ✅ YES |

## 🎯 Các thay đổi đã thực hiện

### ✅ Files đã sửa:

1. **User.java** - Thêm `firstName` và `lastName`
   - Added `@Column(name = "first_name")` 
   - Added `@Column(name = "last_name")`

2. **AdminInitializer.java** - Set firstName, lastName khi tạo admin
   - `.firstName("Admin")`
   - `.lastName("System")`

3. **UserService.java** - Set firstName, lastName khi register
   - `.firstName(firstName)` (from parameter)
   - `.lastName(lastName)` (from parameter)

## ✅ Kết quả

Sau khi sửa, khi chạy lại ứng dụng:

```
========================================
✅ ADMIN ACCOUNT CREATED SUCCESSFULLY!
========================================
Username/Student ID: ADMIN001
Email: admin@hethongbophieu.edu.vn
Password: admin123
Role: ADMIN
========================================
```

Admin account sẽ được tạo thành công với:
- `first_name` = "Admin"
- `last_name` = "System"
- `full_name` = "Administrator"

## 🧪 Test

### Test 1: Tạo Admin Account
```bash
mvn clean spring-boot:run
```
Kiểm tra console → Thấy message "✅ ADMIN ACCOUNT CREATED SUCCESSFULLY!"

### Test 2: Đăng ký User mới
1. Vào `/register`
2. Điền form với First Name và Last Name
3. Submit
4. Kiểm tra database → User có đầy đủ first_name, last_name, full_name

### Test 3: Query Database
```sql
SELECT student_id, first_name, last_name, full_name, role 
FROM users 
WHERE role = 'ADMIN';
```

Kết quả mong đợi:
```
ADMIN001 | Admin | System | Administrator | ADMIN
```

## 🔒 Lưu ý

### Tại sao cần cả 3 fields?

1. **firstName, lastName** - Để lưu riêng biệt, dễ query, sort
2. **fullName** - Để hiển thị full name trực tiếp (không cần concat)
3. Register form đã có sẵn firstName và lastName input

### Nếu muốn chỉ dùng fullName?

**Option 1:** Sửa database schema (KHÔNG KHUYẾN KHÍCH)
```sql
ALTER TABLE users 
DROP COLUMN first_name,
DROP COLUMN last_name;
```

**Option 2:** Set default value trong database
```sql
ALTER TABLE users 
MODIFY COLUMN first_name VARCHAR(50) DEFAULT '',
MODIFY COLUMN last_name VARCHAR(50) DEFAULT '';
```

**→ Nhưng Option hiện tại (giữ cả 3 fields) là TỐT NHẤT!**

## 📚 Tài liệu liên quan

- [JPA Column Mapping](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#jpa.entity-persistence.saving-entites)
- [Hibernate @Column annotation](https://docs.jboss.org/hibernate/orm/6.2/userguide/html_single/Hibernate_User_Guide.html#basic-column)
- [MySQL Data Types](https://dev.mysql.com/doc/refman/8.0/en/data-types.html)

---

**Status:** ✅ FIXED  
**Date:** 16/12/2025  
**Fixed by:** GitHub Copilot

