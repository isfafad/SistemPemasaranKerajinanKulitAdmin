# Toko Kerajinan Kulit Admin (Prima Semesta Alam)

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-Min%20SDK%2024%20%7C%20Target%20SDK%2034-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.9-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![AGP](https://img.shields.io/badge/AGP-8.7.1-3DDC84?logo=androidstudio&logoColor=white)](https://developer.android.com/build)
[![Backend](https://img.shields.io/badge/Backend-Go--API--KerajinanKulit-00ADD8?logo=go&logoColor=white)](https://github.com/isfafad/Go-API-KerajinanKulit)

Aplikasi Android **Admin Panel** untuk **Sistem Pemasaran Kerajinan Kulit (Prima Semesta Alam)**. Aplikasi ini digunakan oleh admin toko untuk mengelola katalog produk kerajinan kulit, memantau dan memproses pesanan masuk (COD & Kirim Paket), memverifikasi bukti pembayaran, mengunggah resi pengiriman, berkomunikasi secara *real-time* dengan pembeli, mencetak struk melalui printer thermal Bluetooth (ESC/POS), hingga mengekspor laporan riwayat penjualan dalam format PDF.

Aplikasi ini terhubung langsung ke layanan backend REST API:
- **Backend Repository:** [isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)

---

## Daftar Isi

- [Fitur Utama](#fitur-utama)
- [Arsitektur & Alur Sistem](#arsitektur--alur-sistem)
- [Tech Stack & Library](#tech-stack--library)
- [Struktur Direktori](#struktur-direktori)
- [Integrasi Backend & Daftar Endpoint API](#integrasi-backend--daftar-endpoint-api)
- [Integrasi Real-Time (Pusher)](#integrasi-real-time-pusher)
- [Integrasi Printer Thermal Bluetooth](#integrasi-printer-thermal-bluetooth)
- [Prasyarat & Instalasi](#prasyarat--instalasi)
- [Konfigurasi Environment](#konfigurasi-environment)
- [Izin Aplikasi (Permissions)](#izin-aplikasi-permissions)
- [Catatan Pengembangan](#catatan-pengembangan)

---

## Fitur Utama

### 1. Autentikasi & Manajemen Akun Admin
- **Login Admin (`LoginActivity`)**: Autentikasi menggunakan email dan password untuk memperoleh token JWT (`Bearer Token`) dan `user_id` yang disimpan secara lokal menggunakan `SharedPreferences`.
- **Profil & Ganti Password (`ProfileFragment`, `ChangePasswordFragment`)**: Admin dapat mengganti kata sandi melalui dialog khusus serta melakukan logout yang otomatis membersihkan sesi token lokal.

### 2. Beranda & Profil Perusahaan (`HomeFragment`)
- Menampilkan informasi profil **Prima Semesta Alam**, keunggulan produk, testimoni pelanggan, serta informasi kontak toko.
- **Pintasan Kategori Produk**: Pilihan kategori unggulan (*Sabuk*, *Dompet*, *Bahan*, *Case*) yang terhubung dengan `SharedProductViewModel` untuk langsung memfilter daftar produk di halaman **Kelola Produk**.
- **Akses Cepat Live Chat**: Membuka ruang percakapan konsultasi/pesanan kustom bersama pelanggan secara *real-time*.

### 3. Manajemen Produk (CRUD + Filter Kategori)
- **Daftar & Filter Produk (`ManageProductFragment`)**: Menampilkan seluruh produk kerajinan kulit dengan filter kategori melalui menu toolbar (*Semua*, *Bahan*, *Case*, *Dompet*, *Sabuk*, *Sandal*, *Sepatu*, *Strap Jam Tangan*, *Tas*, *Topi Kulit*).
- **Tambah Produk (`AddProductActivity`)**: Form lengkap dengan validasi untuk menambahkan nama produk, harga, berat (gram), kategori (dinamis dari API), deskripsi, stok (kontrol +/-), serta unggah gambar produk (`JPG`, `JPEG`, `PNG`, `GIF`) menggunakan Android Photo Picker (`PickVisualMedia`).
- **Edit & Hapus Produk (`EditProductActivity`)**: Memuat data dan gambar produk yang sudah ada dari server, memungkinkan pembaruan data/stok/gambar secara fleksibel (gambar opsional jika tidak diganti), serta penghapusan produk.

### 4. Manajemen Pesanan Masuk (`IncomingOrderFragment`)
Menggunakan `TabLayout` + `ViewPager2` untuk memisahkan pesanan masuk berdasarkan tahapan proses untuk metode pembayaran **COD** maupun **Kirim Paket**:
- **Tab Status**: *Menunggu Pembayaran / Menunggu Pertemuan Janji*, *Verifikasi*, *Pengemasan*, *Pengiriman*, dan *Selesai*.
- **Detail Pesanan Dinamis**: Menampilkan ID pesanan, tanggal, nama & nomor telepon pembeli, metode pembayaran, ongkos kirim, alamat pengiriman, daftar rincian produk (*nested RecyclerView*), total bayar, serta petunjuk **Tindakan yang Dilakukan** sesuai status pesanan saat ini.
- **Verifikasi Bukti Transfer (`ProofUploadActivity`)**: Menampilkan foto bukti transfer yang diunggah pembeli beserta nominal pembayaran. Admin dapat mengonfirmasi status pembayaran sebagai **Valid** atau **Palsu**.
- **Upload Resi Pengiriman (`ReceiptShippingActivity`)**: Khusus pesanan *Kirim Paket*, admin dapat menginput nomor resi dan mengunggah (atau mengganti) foto resi pengiriman dari ekspedisi (`Multipart`).
- **Pemberian Status Akhir Pesanan (`GiveStatusActivity`)**: Admin dapat menetapkan status akhir pesanan sebagai **Diterima** atau **Gagal**. Status bersifat final dan tombol otomatis terkunci setelah status final tersimpan.

### 5. Riwayat Pesanan, Laporan PDF & Cetak Struk (`OrderHistoryFragment`)
- **Riwayat Transaksi Selesai**: Menampilkan daftar riwayat pesanan beserta rincian item yang dibeli.
- **Unduh & Bagikan Laporan Penjualan PDF**: Mengunduh file laporan PDF (`order_history.pdf`) secara *streaming* dari backend (`@Streaming`), menyimpannya ke direktori cache, lalu langsung membuka Android Share Sheet melalui `FileProvider`.
- **Pratinjau & Cetak Struk Thermal (`OneReceiptOrderActivity2`)**: Menampilkan rincian struk (tanggal, waktu, item, ongkir, subtotal, total, metode pembayaran) dan mencetak langsung ke printer thermal 58mm lengkap dengan logo perusahaan.

### 6. Chat Pesanan & Live Chat Real-Time
- **Chat per Pesanan (`ChatActivity`)**: Komunikasi langsung antara admin dan pembeli berdasarkan `id_order`, didukung pembaruan pesan secara *real-time* menggunakan Pusher.
- **Live Chat (`LivechatActivity`)**: Ruang percakapan berbasis `room_id` untuk melayani pertanyaan umum atau permintaan kerajinan kulit kustom.

---

## Arsitektur & Alur Sistem

Aplikasi ini menerapkan pola arsitektur **MVVM (Model-View-ViewModel)** dengan **Repository Pattern** (`DataRepository` sebagai *singleton* dan `ViewModelFactory` untuk injeksi dependensi ke seluruh ViewModel).

```mermaid
flowchart LR
    subgraph Android["Android Admin App (MVVM)"]
        UI["UI Layer\n(Activities, Fragments, Adapters, ViewBinding)"]
        VM["ViewModel Layer\n(LiveData, Coroutines, ViewModelFactory)"]
        REPO["DataRepository\n(Singleton)"]
        API["Retrofit ApiService\n& OkHttp Client"]
        PUSHER["Pusher Client\n(Real-Time Events)"]
        PRINTER["ESC/POS Printer\n(Bluetooth 58mm)"]
    end

    subgraph Backend["Backend & Services"]
        GO["Go-API-KerajinanKulit\n(REST API + PDF + Images)"]
        PCLOUD["Pusher Channels\n(Cluster ap1)"]
    end

    UI <--> VM
    VM <--> REPO
    REPO <--> API
    API <-->|"HTTP/JSON, Multipart, PDF Stream"| GO
    GO -->|"Trigger Event"| PCLOUD
    PCLOUD -->|"new_message"| PUSHER
    PUSHER --> UI
    UI -->|"Bluetooth Socket"| PRINTER
```

---

## Tech Stack & Library

| Kategori | Teknologi / Library | Versi / Keterangan |
| :--- | :--- | :--- |
| **Bahasa Pemrograman** | Kotlin | `1.9.24` (JVM Target `11`) |
| **Android SDK** | Compile & Target SDK / Min SDK | `34` (Android 14) / `24` (Android 7.0) |
| **Build System** | Gradle / Android Gradle Plugin | `8.9` / `8.7.1` (Kotlin DSL + Version Catalog) |
| **UI & Navigasi** | ViewBinding, Material Components, ConstraintLayout, Navigation Component, ViewPager2 | Always Light Mode (`AppCompatDelegate.MODE_NIGHT_NO`) |
| **Lifecycle & Async** | ViewModel, LiveData, Kotlin Coroutines (`kotlinx-coroutines-android`) | `1.7.3` |
| **Networking** | Retrofit 2, Converter Gson, OkHttp Logging Interceptor | `2.9.0` / `4.11.0` |
| **Image Loading** | Coil (`io.coil-kt:coil`) | `2.5.0` |
| **Real-Time Messaging** | Pusher Java Client (`com.pusher:pusher-java-client`) | `2.4.2` |
| **Thermal Printer** | DantSu `ESCPOS-ThermalPrinter-Android` (via JitPack) | `3.3.0` |
| **File Sharing** | AndroidX `FileProvider` | Berbagi laporan PDF dari cache |

---

## Struktur Direktori

```text
app/src/main/java/com/isfa/sistempemasarankerajinankulitadmin/
├── MainActivity.kt                         # Host BottomNavigationView (5 tab utama)
├── data/
│   ├── category/
│   │   └── Category.kt                     # Model kategori cepat di Home
│   ├── repository/
│   │   └── DataRepository.kt               # Single source of truth untuk akses API
│   ├── response/                           # Data class POJO/Gson response dari Go-API
│   │   ├── LoginResponse.kt
│   │   ├── ChangePasswordResponse.kt
│   │   ├── GetAllProductResponse.kt
│   │   ├── GetCategoryProductResponse.kt
│   │   ├── GetCategoryFilterProductResponse.kt
│   │   ├── AddProductResponse.kt
│   │   ├── GetUpdateProductResponse.kt
│   │   ├── UpdateProductResponse.kt
│   │   ├── DeleteProductResponse.kt
│   │   ├── GetIncomingAllOrderResponse.kt
│   │   ├── GetProofOfPaymentResponse.kt
│   │   ├── ConfirmPaymentResponse.kt
│   │   ├── GetReceiptShippingResponse.kt
│   │   ├── UploadReceiptShippingResponse.kt
│   │   ├── GetOrderStatusResponse.kt
│   │   ├── CreateOrderStatusResponse.kt
│   │   ├── GetHistoryOrderResponse.kt
│   │   ├── GetOneReceiptOrderResponse.kt
│   │   ├── ChatResponse.kt
│   │   └── LivechatResponse.kt
│   └── retrofit/
│       ├── ApiConfig.kt                    # Konfigurasi Retrofit, OkHttp & Logging Interceptor
│       └── ApiService.kt                   # Definisi 22 endpoint REST API backend
└── ui/
    ├── MyApplication.kt                    # Inisialisasi aplikasi (force Light Mode)
    ├── ViewModelFactory.kt                 # Factory untuk seluruh ViewModel
    ├── login/                              # LoginActivity & LoginViewModel
    ├── bottomnav/
    │   ├── home/                           # HomeFragment, HomeViewModel, ListCategoryAdapter
    │   ├── manage_product/                 # ManageProductFragment, SharedProductViewModel, Adapter
    │   ├── incoming_order/                 # IncomingOrderFragment, ViewPager2 & OrderListFragment
    │   ├── order_history/                  # OrderHistoryFragment, download PDF & Adapter
    │   └── profile/                        # ProfileFragment, ChangePasswordFragment, ProfileViewModel
    ├── addproduct/                         # AddProductActivity & ViewModel
    ├── editproduct/                        # EditProductActivity & ViewModel
    ├── proofupload/                        # Verifikasi bukti transfer (ProofUploadActivity)
    ├── receipt_shipping/                   # Upload nomor & foto resi (ReceiptShippingActivity)
    ├── givestatus/                         # Penetapan status akhir pesanan (GiveStatusActivity)
    ├── receipt_order/                      # Pratinjau & cetak struk thermal
    │   ├── OneReceiptOrderActivity2.kt     # Activity aktif untuk cetak struk Bluetooth Classic
    │   ├── OneReceiptOrderViewModel.kt
    │   ├── ListDetailReceiptProduct.kt
    │   ├── helper/PrinterUtils2.kt         # ESC/POS 58mm + Floyd-Steinberg dithering logo
    │   ├── mapper/ReceiptMapper.kt         # Mapping response API ke model cetak
    │   └── ble/                            # Implementasi eksperimental BLE/GATT thermal printer
    ├── chat/                               # Chat per pesanan (REST + Pusher)
    └── livechat/                           # Live chat berbasis room (REST + Pusher)
```

---

## Integrasi Backend & Daftar Endpoint API

Aplikasi ini berkomunikasi dengan backend **[Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)**. Hampir seluruh endpoint (kecuali login) menggunakan header autentikasi `Authorization: Bearer <token>`. Aset gambar dari server diakses melalui URL `${BASE_URL}images/<nama_file>`.

### Autentikasi & Profil
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `POST` | `admin/login` | `FormUrlEncoded` (`email`, `password`) | Tidak | Login admin & mendapatkan token |
| `POST` | `admin/getprofile/changepassword` | `FormUrlEncoded` (`old_password`, `new_password`, `confirm_password`) | Ya | Mengubah kata sandi admin |

### Manajemen Produk & Kategori
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `admin/getallproduct` | - | Ya | Mengambil daftar semua produk |
| `GET` | `admin/getallproduct/filter/{id_category}` | Path: `id_category` | Ya | Memfilter produk berdasarkan ID kategori |
| `GET` | `admin/category/product` | - | Ya | Mengambil daftar kategori produk |
| `POST` | `admin/addproduct` | `Multipart` (`nama`, `deskripsi`, `stok`, `berat_gram`, `gambar`, `harga`, `kategori_id`) | Ya | Menambahkan produk baru |
| `GET` | `admin/getupdateproduct/{id_product}` | Path: `id_product` | Ya | Mengambil detail produk untuk halaman edit |
| `PUT` | `admin/updateproduct/{id_product}` | `Multipart` (`nama`, `deskripsi`, `stok`, `berat_gram`, `gambar?`, `harga`, `kategori_id`) | Ya | Memperbarui data produk (gambar opsional) |
| `DELETE` | `admin/deleteproduct/{id_product}` | Path: `id_product` | Ya | Menghapus produk berdasarkan ID |

### Pesanan Masuk, Pembayaran & Pengiriman
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `admin/getincoming/order` | - | Ya | Mengambil seluruh daftar pesanan masuk |
| `GET` | `admin/getincoming/order/getproof/{id_order}` | Path: `id_order` | Ya | Mengambil detail & foto bukti transfer |
| `POST` | `admin/getincoming/order/confirmpayment/{id_order}` | `FormUrlEncoded` (`status`: `Valid` / `Palsu`) | Ya | Konfirmasi validitas bukti pembayaran |
| `GET` | `admin/getincoming/order/getreceiptshipping/{id_order}` | Path: `id_order` | Ya | Mengambil data resi pengiriman pesanan |
| `POST` | `admin/getincoming/order/uploadreceiptshipping/{id_order}` | `Multipart` (`no_resi`, `foto_resi`) | Ya | Mengunggah nomor dan foto resi pengiriman |
| `GET` | `admin/getincoming/order/getgivestatus/{id_order}` | Path: `id_order` | Ya | Mengambil status terkini pesanan |
| `POST` | `admin/getincoming/order/createstatus/{id_order}` | `FormUrlEncoded` (`status`: `Diterima` / `Gagal`) | Ya | Menetapkan status akhir pesanan |

### Riwayat Pesanan, Struk & Laporan PDF
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `admin/gethistory/order` | - | Ya | Mengambil seluruh riwayat pesanan |
| `GET` | `admin/gethistory/order/getreceipt/{id_history}` | Path: `id_history` | Ya | Mengambil data struk untuk satu transaksi |
| `GET` | `admin/gethistory/order/pdf` | `@Streaming` (`ResponseBody`) | Ya | Mengunduh laporan riwayat pesanan (PDF) |

### Chat & Live Chat
| Method | Endpoint | Format Request | Auth | Deskripsi |
| :--- | :--- | :--- | :---: | :--- |
| `GET` | `admin/chat/history/{id_order}` | Path: `id_order` | Ya | Mengambil riwayat chat berdasarkan pesanan |
| `POST` | `admin/send/message/{id_order}` | `FormUrlEncoded` (`message`) | Ya | Mengirim pesan chat ke pembeli pada pesanan |
| `GET` | `admin/livechat/history/{room_id}` | Path: `room_id` | Ya | Mengambil riwayat live chat berdasarkan room |
| `POST` | `admin/send/messagelivechat/{room_id}` | `FormUrlEncoded` (`message`) | Ya | Mengirim pesan ke ruang live chat |

---

## Integrasi Real-Time (Pusher)

Fitur komunikasi *real-time* memanfaatkan **Pusher Channels** (cluster `ap1`) yang dipicu oleh backend Go setiap kali pesan baru masuk:

| Fitur | Activity | Format Channel | Event |
| :--- | :--- | :--- | :--- |
| **Chat Pesanan** | `ChatActivity.kt` | `chat_channel_<userId>` | `new_message` |
| **Live Chat** | `LivechatActivity.kt` | `chat-room-<roomId>` | `new_message` |

Ketika event `new_message` diterima dan cocok dengan `orderId` atau `roomId` yang sedang aktif, aplikasi otomatis memuat ulang daftar percakapan dan menggulirkan `RecyclerView` ke pesan terbaru.

---

## Integrasi Printer Thermal Bluetooth

Fitur cetak struk pada `OneReceiptOrderActivity2.kt` menggunakan library **`ESCPOS-ThermalPrinter-Android`** dengan spesifikasi:
- **Koneksi:** Bluetooth Classic (RFCOMM / SPP) dengan mekanisme *auto-retry* hingga 3 kali percobaan.
- **Ukuran Kertas:** Thermal **58mm** (`203 DPI`, `32 karakter/baris`).
- **Cetak Logo Perusahaan:** Logo `R.drawable.logo_psa` diproses melalui `PrinterUtils2.kt` dengan konversi *grayscale*, penanganan transparansi alpha, deteksi *inverse* otomatis, serta **Floyd-Steinberg dithering** agar hasil cetak hitam-putih pada kertas thermal lebih tajam dan rapi.
- **Perangkat Target Default:** Mencari perangkat Bluetooth yang sudah *paired* dengan nama mengandung `RPP02` atau MAC address yang dikonfigurasi pada `OneReceiptOrderActivity2.kt`.

### Cara Menggunakan Printer Thermal
1. Aktifkan Bluetooth pada perangkat Android dan nyalakan printer thermal 58mm (mis. seri **RPP02**).
2. Lakukan *pairing* printer terlebih dahulu melalui **Pengaturan Bluetooth Android**.
3. Buka menu **History** -> pilih transaksi -> klik **Cetak Struk**.
4. Izinkan akses Bluetooth saat diminta (Android 12+ meminta `BLUETOOTH_CONNECT` dan `BLUETOOTH_SCAN`).
5. Tunggu notifikasi printer terhubung, lalu tekan tombol **Cetak Struk**.

> **Catatan:** Di dalam package `ui/receipt_order/ble/` juga tersedia modul eksperimental `BluetoothLowEnergyConnection.kt` (GATT/BLE) untuk keperluan eksplorasi printer thermal berbasis Bluetooth Low Energy.

---

## Prasyarat & Instalasi

### Prasyarat
- **Android Studio** (disarankan versi Ladybug atau lebih baru yang mendukung AGP `8.7.1` & Gradle `8.9`)
- **JDK 11**
- **Android SDK API 34**
- Server backend **[Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)** sudah berjalan dan dapat diakses oleh perangkat/emulator
- Perangkat Android fisik (minimal Android 7.0 / API 24) atau Android Emulator *(perangkat fisik direkomendasikan untuk menguji cetak Bluetooth)*

### Langkah Instalasi
1. **Clone repository ini:**
   ```bash
   git clone https://github.com/isfafad/SistemPemasaranKerajinanKulitAdmin.git
   cd SistemPemasaranKerajinanKulitAdmin
   ```

2. **Jalankan Backend terlebih dahulu:**
   Ikuti petunjuk instalasi pada repository backend [isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit) hingga server REST API aktif (misalnya pada port `8080`).

3. **Buka project di Android Studio:**
   - Pilih **File -> Open** dan arahkan ke folder `SistemPemasaranKerajinanKulitAdmin`.
   - Tunggu proses **Gradle Sync** selesai (pastikan koneksi internet aktif karena dependensi diambil dari `google()`, `mavenCentral()`, dan `jitpack.io`).

4. **Sesuaikan `BASE_URL` dan konfigurasi lainnya** (lihat bagian [Konfigurasi Environment](#konfigurasi-environment)).

5. **Build & Run:**
   Jalankan langsung melalui tombol **Run** di Android Studio, atau build APK debug melalui terminal:
   ```bash
   # Windows (PowerShell / CMD)
   .\gradlew.bat assembleDebug

   # macOS / Linux
   ./gradlew assembleDebug
   ```

---

## Konfigurasi Environment

Sebelum menjalankan aplikasi di environment Anda sendiri, pastikan beberapa konfigurasi berikut sudah disesuaikan:

1. **Base URL Backend API** — di `app/build.gradle.kts`:
   ```kotlin
   buildTypes {
       release {
           ...
           buildConfigField("String", "BASE_URL", "\"http://<IP_ATAU_DOMAIN_BACKEND>:8080/\"")
       }
       getByName("debug") {
           buildConfigField("String", "BASE_URL", "\"http://<IP_ATAU_DOMAIN_BACKEND>:8080/\"")
       }
   }
   ```
   > **Tips Emulator:** Jika backend berjalan di `localhost:8080` pada mesin yang sama dengan Android Emulator, gunakan `http://10.0.2.2:8080/`. Untuk perangkat fisik dalam satu jaringan Wi-Fi, gunakan IP lokal komputer Anda (mis. `http://192.168.1.x:8080/`).

2. **Konfigurasi Pusher** — di `ChatActivity.kt` dan `LivechatActivity.kt`:
   Sesuaikan `App Key` dan `Cluster` (`ap1`) pada fungsi `setupPusher()` agar cocok dengan kredensial Pusher yang digunakan pada backend `Go-API-KerajinanKulit`.

3. **Konfigurasi Printer Thermal** — di `OneReceiptOrderActivity2.kt`:
   Sesuaikan nilai `printerMAC` atau filter nama perangkat (`RPP02`) pada fungsi `connectToPrinter()` sesuai printer thermal 58mm yang digunakan.

---

## Izin Aplikasi (Permissions)

Izin yang dideklarasikan di `app/src/main/AndroidManifest.xml`:

| Permission | Kegunaan |
| :--- | :--- |
| `INTERNET` | Komunikasi dengan REST API backend dan Pusher real-time |
| `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` (max SDK 32) | Memilih foto produk & foto resi pengiriman dari galeri |
| `WRITE_EXTERNAL_STORAGE` (max SDK 28) | Penyimpanan sementara file pada perangkat Android lawas |
| `BLUETOOTH`, `BLUETOOTH_ADMIN` | Koneksi printer thermal pada Android 11 ke bawah |
| `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN` | Koneksi & pemindaian printer thermal pada Android 12+ (API 31+) |

---

## Catatan Pengembangan

- **Cleartext HTTP Traffic:** `android:usesCleartextTraffic="true"` saat ini diaktifkan pada `AndroidManifest.xml` untuk memudahkan pengembangan dengan server HTTP berbasis IP. Untuk rilis produksi, sangat disarankan menggunakan **HTTPS** dan menonaktifkan *cleartext traffic*.
- **Light Mode Terkunci:** `MyApplication.kt` mengatur `AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)` agar tampilan UI tetap konsisten dalam tema terang.
- **Konfigurasi Keamanan Kredensial:** Untuk kebutuhan produksi, sebaiknya pindahkan konfigurasi `BASE_URL` dan kunci Pusher ke `local.properties` (tidak di-commit ke Git) lalu baca melalui `BuildConfig`.
- **Sinkronisasi Tab & SharedPreferences:**
  - Pada `OrderStatusPagerAdapter.kt`, `getItemCount()` saat ini bernilai `4` sementara terdapat 5 mapping posisi tab (0–4); dapat disesuaikan menjadi `5` apabila tab ke-5 (*Selesai*) ingin ditampilkan langsung di `ViewPager2`.
  - Pada `ChangePasswordFragment.kt`, pembacaan token menggunakan preference `"TokenUserPref"` sedangkan login menyimpan token admin pada `"TokenAdminPref"` — pastikan keduanya diseragamkan saat mengembangkan fitur ganti password lebih lanjut.

---

## Repository Terkait

- **Backend REST API (Go):** [https://github.com/isfafad/Go-API-KerajinanKulit](https://github.com/isfafad/Go-API-KerajinanKulit)
