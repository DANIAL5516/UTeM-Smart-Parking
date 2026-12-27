# UTeM Smart Parking System

Sistem pengurusan parkir pintar berasaskan Java (Maven) dan MySQL/MariaDB untuk membantu pengguna menempah slot parkir, merekod sesi parkir, serta memantau status kawasan parkir secara masa nyata.

## Prasyarat (Prerequisites)
Pastikan perisian berikut telah dipasang pada komputer anda:
- **Java JDK** (Eclipse IDE / VS Code)
- **Maven**
- **XAMPP** (Apache & MySQL / MariaDB)
- **HeidiSQL** atau **phpMyAdmin**

## Cara Memasang & Menjalankan Sistem

### 1. Clone Repository
Muat turun atau clone repository ini ke komputer anda:
```bash

git clone [https://github.com/DANIAL5516/UTeM-Smart-Parking.git](https://github.com/DANIAL5516/UTeM-Smart-Parking.git)

### 2. Import Database (`utem_smart_parking.sql`)
1. Buka **XAMPP Control Panel** dan klik **Start** pada **MySQL**.
2. Buka **HeidiSQL** (atau **phpMyAdmin**).
3. Import fail **`utem_smart_parking.sql`** yang terdapat dalam folder utama projek:
   - **HeidiSQL:** Klik **File → Load SQL file...** → pilih `utem_smart_parking.sql` → tekan **F9 (Execute)**.
   - **phpMyAdmin:** Klik tab **Import** → pilih fail `utem_smart_parking.sql` → klik **Go / Import**.
4. Pastikan database **`utem_smart_parking`** berjaya dicipta bersama 8 jadual: `users`, `vehicles`, `parking_areas`, `parking_slots`, `reservations`, `parking_sessions`, `notifications`, dan `activity_logs`.

### 3. Buka & Jalankan Projek dalam Eclipse
1. Buka **Eclipse IDE**.
2. Klik **File → Import... → Maven → Existing Maven Projects** → klik **Next**.
3. Pilih folder `UTeM-Smart-Parking` dan klik **Finish**.
4. Tunggu Maven selesai memuat turun *dependencies* daripada `pom.xml`.
5. Jalankan fail utama (*Main class*) projek untuk memulakan aplikasi.

## Nota Konfigurasi Database
- **Host:** `localhost` / `127.0.0.1`
- **Port:** `3306`
- **Database:** `utem_smart_parking`
- **Username:** `root`
- **Password:** *(kosong)*

## Ahli Kumpulan
- **Muhammad Danial Bin Muhammad Taib** – *(B032510233)*
- aqil
- shah
