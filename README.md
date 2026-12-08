# 🍕 Tassty - Modern Food Delivery Ecosystem

**Tassty** adalah aplikasi pengiriman makanan *full-stack* yang dibangun dengan **Jetpack Compose**. Aplikasi ini mengusung konsep *High-Performance State Management* dengan menggabungkan **MVVM** dan **MVI**, serta sistem *Hybrid Data* antara **Supabase** (Cloud) dan **Room Database** (Local).

---
[![codecov](https://codecov.io/gh/atifa1110/Tassty/graph/badge.svg?token=xs56mR4pN5)](https://codecov.io/gh/atifa1110/Tassty)

## 🚀 Fitur & Kapabilitas Utama (Core Features)

### 👤 1. Advanced Authentication & Onboarding
- **Multi-stage Account Setup:** Alur registrasi bertahap yang mulus untuk mengatur preferensi awal pengguna (seperti kategori masakan favorit dan alamat utama).
- **Secure Authentication:** Didukung oleh **Supabase Auth** lengkap dengan verifikasi email (*Email Verification*) dan fitur *Forgot Password*.

### 🔍 2. Smart Exploration (Searching & Filtering)
- **Responsive Search & Filtering:** Pencarian restoran dan menu secara *real-time* dengan penanganan kueri yang cepat.
- **Dynamic Caching & Filtering:** Memungkinkan *user* menyaring daftar kuliner berdasarkan kategori dengan performa yang responsif.

### 🛒 3. Offline-First Local Data Management (Room Database)
- **Persistent Cart & Local Storage:** Pengelolaan *Shopping Cart* (keranjang belanja) yang tersimpan secara lokal menggunakan **Room Database**, memastikan data tidak hilang meskipun aplikasi ditutup.
- **Personal Collections & Favorites:** Fitur penyimpanan restoran dan menu favorit secara lokal untuk akses instan tanpa jeda jaringan (*offline-ready*).

### 📦 4. High-Performance Data & Network Layer
- **Offline-First Design (In-Memory Cache):** Halaman utama dirancang dengan *cache* memori untuk navigasi instan bolak-balik antar halaman tanpa perlu memanggil API berulang kali, serta otomatis memuat data segar saat aplikasi dibuka kembali dari awal.
- **Paging 3 Integration:** Optimalisasi pemuatan dataset besar secara efisien untuk mencegah *memory overload* pada *list* menu dan restoran.

### 🧹 5. Background Database Maintenance (WorkManager)
- **Automated Storage Hygiene:** Menggunakan **Jetpack WorkManager** untuk membersihkan data kedaluwarsa secara berkala (seperti *temporary local caches* atau *expired cart data*) guna menjaga performa penyimpanan lokal tetap optimal.
- **HiltWorker Integration:** Penerapan `HiltWorker` untuk mendukung *Dependency Injection* langsung di dalam proses *background worker*.

### 🎟️ 6. Subscription & Smart Voucher Ecosystem
- **Voucher Redemption System:** Sistem klaim dan penerapan diskon/voucher secara dinamis yang langsung terkalkulasi pada halaman *checkout* pembayaran.
- **Subscription Management:** Logika pengelolaan status langganan pengguna untuk akses penawaran atau diskon khusus member yang divalidasi melalui backend.

### 🚚 7. Real-time Ecosystem & Payment
- **Real-time Order Tracking:** Integrasi **Google Maps & Directions API** untuk pelacakan posisi *driver* secara presisi dari restoran ke lokasi *user*.
- **Instant Messaging Systems:** Fitur *chat* *real-time* antara *user* dan *driver* menggunakan **Stream Chat SDK** + **Firebase Cloud Messaging (FCM)** untuk *Push Notifications*.
- **Payment Gateway:** Integrasi **Stripe SDK** untuk transaksi pembayaran yang aman.

### ⭐ 8. Rating & Review System
- **Multi-Target Feedback:** Sistem penilaian dan ulasan terintegrasi untuk mengevaluasi kualitas **Restoran**, **Menu Makanan**, dan Performa **Driver** secara terpisah.
- **Dynamic Rating Calculation:** Kalkulasi rata-rata ulasan yang diperbarui secara *real-time* di sisi backend untuk menampilkan reputasi mitra dan produk secara akurat.

### 🎨 9. UI & Personalization Experience
- **Theme Support:** Antarmuka aplikasi yang adaptif dan responsif dengan dukungan penuh **Dark Mode** dan **Light Mode** untuk kenyamanan visual pengguna.

---

## 🔒 Security & Data Encryption (Enterprise-Grade)

- **Secure Preferences with Google Tink:** Implementasi `SecurePreferences` menggunakan **Google Tink (AEAD)** yang diintegrasikan dengan **Android Keystore (MasterKey)** untuk melakukan enkripsi dan dekripsi data sensitif secara aman berbasis perangkat keras (*hardware-backed*).
- **Encrypted Local Database:** Enkripsi **Room Database** menggunakan **SQLCipher** pada aplikasi Android. *Passphrase* (kata sandi) database disimpan secara aman menggunakan **EncryptedSharedPreferences**.

---

## 🛡️ Robust Error & Response Handling Pattern

Untuk memastikan stabilitas aplikasi dan mencegah *crash*, aplikasi **Tassty** menggunakan custom **Sealed Class Wrapper** bernama `TasstyResponse` guna menangani *network requests* dan *repository states* secara seragam.
- Memastikan *type-safety* yang kuat.
- Manajemen *state* yang bersih dan terstruktur untuk *UI rendering* (**Loading**, **Success**, dan **Error**).

---

## 🏗️ Arsitektur & Modularisasi

Aplikasi ini menerapkan **Clean Architecture** dengan pemisahan modul (**Multi-module**) untuk meningkatkan *maintainability* dan *build speed*:

* **`:app` Module:** Berisi UI Layer utama, ViewModels, Navigasi, serta **Design System & Themes** (Color, Type, Shape) yang mengatur tampilan visual aplikasi.
* **`:core` Module:** *Core engine* aplikasi yang menyediakan fungsionalitas dasar bagi seluruh modul:
    * **`domain`:** Berisi *Business Logic* murni seperti Use Cases, Models, dan Repository Interfaces.
    * **`data`:** Implementasi Repository, integrasi Retrofit/Supabase, dan manajemen **Room Database** (Offline-first).
    * **`di`:** Konfigurasi **Dagger Hilt** untuk manajemen *dependency injection* lintas modul.
    * **`ui`:** Berisi **UI Models** (Data classes khusus untuk tampilan) dan service
  
**State Management:**
- **Hybrid MVI:** Digunakan pada fitur kompleks (seperti Tracking) untuk memastikan *Unidirectional Data Flow* (UDF).
- **MVVM:** Digunakan pada fitur sederhana untuk menjaga efisiensi kode.
- Menggunakan `StateFlow` untuk UI State dan `SharedFlow` untuk *one-time events*.

---

## 🛠️ Tech Stack Ecosystem

### 📱 Mobile (Frontend)
| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin (100%) |
| **UI Framework** | Jetpack Compose |
| **Dependency Injection** | Hilt |
| **Local Database** | Room Database & DataStore |
| **Image Loading** | Coil |

### 🌐 Server (Backend)
| Category | Technology |
| :--- | :--- |
| **Runtime** | Node.js (Express.js) |
| **Deployment** | Vercel (Serverless) |
| **Database** | Supabase (PostgreSQL) |
| **Real-time Engine** | Stream Chat Server SDK & Firebase Admin |
| **Security** | JWT, Rate Limiting, RLS (Row Level Security) |

> **Backend Repository:** [Lihat Backend di GitHub](https://github.com/atifa1110/Tassty-Backend) 🚀

---

## ⚙️ Setup Project

1.  Clone repository ini:
    ```bash
    git clone [https://github.com/atifa1110/Tassty](https://github.com/atifa1110/Tassty)
    ```
2.  Tambahkan API Key di file `local.properties`:
    ```properties
    MAPS_API_KEY=your_google_maps_key
    STREAM_API_KEY=your_stream_key
    STRIPE_PUBLISHABLE_KEY=your_stripe_key
    ```
3.  Pastikan file `google-services.json` (Firebase) sudah berada di folder `/app`.
4.  Sync project dengan Gradle dan jalankan di Android Studio.

---

*Developed with ❤️ by Atifa*
