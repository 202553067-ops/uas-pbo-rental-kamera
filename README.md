# UAS PBO - Sistem Informasi Rental Kamera

Aplikasi desktop Java (Swing) + MySQL via JDBC.

## Prasyarat
- JDK 17+
- Maven
- MySQL 8 / MariaDB (XAMPP), engine InnoDB

## Konfigurasi database
1. Jalankan MySQL (XAMPP Control Panel > Start).
2. Buat database `rental_kamera`, lalu import `sql/schema.sql`.
3. Salin `src/main/resources/db.properties.example` menjadi `db.properties`, lalu sesuaikan user/password.

## Menjalankan
```
mvn clean package
java -jar target/uas-pbo-rental-kamera-1.0.jar
```

## Akun login (data contoh)
| Username | Password |
|---|---|
| `admin` | `admin123` |
| `kasir` | `kasir123` |
