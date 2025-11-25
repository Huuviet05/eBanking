# 🏦 VKU eBanking - Hệ thống Banking với Login/Register

## ✨ Tính năng mới

### 🔐 Xác thực người dùng

-  ✅ **Đăng nhập** với username/password
-  ✅ **Đăng ký** tài khoản mới
-  ✅ Mỗi user có tài khoản riêng
-  ✅ Bảo mật mật khẩu

### 💳 Chức năng Banking

-  ✅ Xem thông tin tài khoản cá nhân
-  ✅ Nạp tiền vào tài khoản
-  ✅ Rút tiền từ tài khoản
-  ✅ Chuyển khoản cho người khác
-  ✅ Nhận thông báo realtime khi có tiền vào

### 🎨 Giao diện

-  ✅ Màn hình đăng nhập đẹp mắt (gradient purple)
-  ✅ Màn hình đăng ký với validation đầy đủ
-  ✅ Dashboard cá nhân sau khi đăng nhập
-  ✅ Responsive và professional

## 🚀 Cách chạy

### 1. Start Server

Mở terminal/cmd:

```cmd
cd eBanking-Server
mvn clean compile exec:java
```

### 2. Start Client

Mở terminal/cmd khác:

```cmd
cd eBanking-Client
mvn clean javafx:run
```

## 👤 Tài khoản Demo

| Username   | Password | Họ tên       | Số dư      |
| ---------- | -------- | ------------ | ---------- |
| nguyenvana | 123456   | Nguyen Van A | 5,000,000  |
| tranthib   | 123456   | Tran Thi B   | 10,000,000 |
| levanc     | 123456   | Le Van C     | 7,500,000  |

## 📝 Hướng dẫn sử dụng

### Đăng nhập

1. Nhập username: `nguyenvana`
2. Nhập password: `123456`
3. Click "Đăng nhập"

### Đăng ký tài khoản mới

1. Click "Đăng ký ngay" từ màn hình đăng nhập
2. Điền đầy đủ thông tin:
   -  Họ và tên (VD: Nguyen Van D)
   -  Tên đăng nhập (tối thiểu 4 ký tự)
   -  Mật khẩu (tối thiểu 6 ký tự)
   -  Email (phải có @)
   -  Số điện thoại (10-11 số)
3. Click "Đăng ký"
4. Tài khoản mới sẽ có **50,000 VND** ban đầu

### Nạp tiền

1. Nhập số tiền muốn nạp
2. Click "Nạp tiền"

### Rút tiền

1. Nhập số tiền muốn rút
2. Click "Rút tiền"
3. Lưu ý: Số dư phải đủ

### Chuyển khoản

1. Nhập số tài khoản người nhận (VD: 10002)
2. Nhập số tiền
3. Nhập nội dung (tùy chọn)
4. Click "Chuyển khoản"

### Test Callback (Thông báo realtime)

1. **Máy 1**: Đăng nhập user `nguyenvana` (TK: 10001)
2. **Máy 2**: Đăng nhập user `tranthib` (TK: 10002)
3. **Máy 1**: Chuyển tiền cho TK `10002`
4. **Máy 2**: Sẽ nhận thông báo ngay lập tức! 🎉

## 🔧 Chạy từ IntelliJ IDEA

### Cách 1: Maven Terminal

```cmd
# Terminal 1 - Server
cd eBanking-Server
mvn exec:java

# Terminal 2 - Client
cd eBanking-Client
mvn javafx:run
```

### Cách 2: Run Configuration

Xem file `INTELLIJ_SETUP.md` để cấu hình chi tiết.

## 📊 Cấu trúc dữ liệu

### Account Object

```java
{
  "accountNumber": "10001",
  "accountHolder": "Nguyen Van A",
  "username": "nguyenvana",
  "password": "123456",
  "email": "nguyenvana@gmail.com",
  "balance": 5000000,
  "phoneNumber": "0901234567",
  "createdDate": "2024-11-16"
}
```

### File lưu trữ

-  `eBanking-Server/accounts.json` - Lưu tất cả tài khoản

## 🎯 Điểm khác biệt với phiên bản cũ

| Tính năng      | Trước           | Sau                   |
| -------------- | --------------- | --------------------- |
| Login          | ❌ Không có     | ✅ Username/Password  |
| Register       | ❌ Không có     | ✅ Đăng ký mới        |
| UI             | Query tài khoản | Login → Dashboard     |
| Bảo mật        | ❌ Không        | ✅ Password           |
| Tự động tạo TK | ❌ Không        | ✅ Tự động sinh số TK |
| Tiền khởi tạo  | Không           | 50,000 VND            |

## 🔐 Bảo mật

-  ✅ Password được lưu trữ (Production nên hash)
-  ✅ Validation đầu vào
-  ✅ Username unique
-  ✅ Session management qua RMI callback

## 📱 Screenshots Flow

```
Login Screen
    ↓ [Đăng nhập thành công]
Banking Dashboard
    ├─ Xem số dư
    ├─ Nạp tiền
    ├─ Rút tiền
    ├─ Chuyển khoản
    └─ Đăng xuất → Login Screen

Login Screen
    ↓ [Click Đăng ký]
Register Screen
    ↓ [Đăng ký thành công]
Login Screen (với thông báo)
```

## 🎨 Màu sắc theme

-  **Login**: Purple gradient (#667eea → #764ba2)
-  **Header**: Blue gradient (#1e3c72 → #2a5298)
-  **Success**: Green (#4CAF50)
-  **Warning**: Orange (#f39c12)
-  **Error**: Red (#e74c3c)

## 💡 Tips

1. **Quên mật khẩu**: Sửa trong file `accounts.json`
2. **Reset dữ liệu**: Xóa file `accounts.json` và restart server
3. **Thêm tiền test**: Dùng chức năng nạp tiền
4. **Test nhiều user**: Mở nhiều cửa sổ client

---

**© 2024 VKU eBanking** - Đồ án Lập trình Mạng với Java RMI
