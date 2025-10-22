# 📚 Book Library Management - Firebase CRUD

Aplikasi manajemen perpustakaan buku yang modern dan elegan menggunakan Firebase Firestore sebagai database. Aplikasi ini memungkinkan pengguna untuk mengelola koleksi buku dengan fitur **Create, Read, Update, dan Delete (CRUD)** yang lengkap.

## ✨ Fitur Utama

### 🏠 **Dashboard Utama**
- **Card statistik** menampilkan total buku dan buku yang tersedia
- **Search bar** untuk pencarian cepat berdasarkan judul, penulis, atau genre
- **RecyclerView** dengan design card yang menarik untuk menampilkan daftar buku
- **Empty state** yang informatif ketika belum ada buku

### 📖 **Manajemen Buku**
- ✅ **Tambah buku baru** dengan form yang lengkap
- ✅ **Edit informasi buku** yang sudah ada
- ✅ **Hapus buku** dengan konfirmasi dialog
- ✅ **Preview cover buku** dari URL gambar
- ✅ **Rating system** dengan bintang 1-5
- ✅ **Status ketersediaan** (Tersedia/Dipinjam)

### 🔍 **Pencarian Real-time**
- Pencarian berdasarkan **judul buku**
- Pencarian berdasarkan **nama penulis**
- Pencarian berdasarkan **genre**
- Filter otomatis saat mengetik

### 🎨 **Design Modern**
- **Material Design 3** dengan gradient colors
- **Card-based layout** yang clean dan modern
- **Loading states** dan **progress indicators**
- **Responsive design** untuk berbagai ukuran layar

## 🛠️ Teknologi yang Digunakan

- **Kotlin** - Bahasa pemrograman utama
- **Firebase Firestore** - Database NoSQL untuk menyimpan data buku
- **Material Design Components** - UI components yang modern
- **Glide** - Library untuk loading dan caching gambar
- **RecyclerView** - Untuk menampilkan list buku yang efisien
- **ViewBinding** - Untuk binding view yang type-safe

## 📱 Screenshots & Flow Aplikasi

### 1. **Splash Screen & Main Dashboard**
```
┌─────────────────────┐    ┌─────────────────────┐
│   📚 Book Library   │ -> │  📊 Statistics Card │
│                     │    │  🔍 Search Bar      │
│   Loading...        │    │  📚 Books List      │
└─────────────────────┘    └─────────────────────┘
```

### 2. **Add/Edit Book Flow**
```
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│   📚 Books List     │    │   ✏️ Add/Edit Form │    │   ✅ Success        │
│                     │ -> │                     │ -> │                     │
│   [+] FAB Button    │    │   Save / Cancel     │    │   Back to List      │
└─────────────────────┘    └─────────────────────┘    └─────────────────────┘
```

## 🚀 Cara Setup Project

### 1. **Clone Repository**
```bash
git clone [repository-url]
cd firebaseCRUD
```

### 2. **Setup Firebase Project**

#### a. Buat Project Firebase:
1. Kunjungi [Firebase Console](https://console.firebase.google.com/)
2. Klik "Create a project" atau "Add project"
3. Masukkan nama project: `book-library-crud`
4. Enable Google Analytics (opsional)
5. Pilih Analytics account dan klik "Create project"

#### b. Setup Android App:
1. Di Firebase Console, klik "Add app" dan pilih Android
2. Masukkan package name: `edu.unikom.firebasecrud`
3. Masukkan app nickname: `Book Library`
4. Download file `google-services.json`
5. Pindahkan file ke folder `app/` di project Android

#### c. Setup Firestore Database:
1. Di Firebase Console, pilih "Firestore Database"
2. Klik "Create database"
3. Pilih "Start in test mode" (untuk development)
4. Pilih lokasi server terdekat
5. Klik "Done"

#### d. Setup Security Rules (Opsional untuk Production):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /books/{document} {
      allow read, write: if true; // Ubah sesuai kebutuhan security
    }
  }
}
```

### 3. **Build & Run Project**
```bash
./gradlew build
./gradlew installDebug
```

## 📋 Struktur Data

### **Book Model**
```kotlin
data class Book(
    val id: String = "",
    val title: String = "",           // Judul buku
    val author: String = "",          // Penulis
    val description: String = "",     // Deskripsi
    val genre: String = "",           // Genre (Fiksi, Non-Fiksi, dll)
    val publishYear: Int = 0,         // Tahun terbit
    val imageUrl: String = "",        // URL cover buku
    val rating: Float = 0.0f,         // Rating 1-5 bintang
    val isAvailable: Boolean = true,  // Status ketersediaan
    val dateAdded: Long = System.currentTimeMillis() // Timestamp
)
```

### **Firestore Collection Structure**
```
📁 books (collection)
├── 📄 book_id_1 (document)
│   ├── title: "The Great Gatsby"
│   ├── author: "F. Scott Fitzgerald"
│   ├── genre: "Fiksi"
│   ├── rating: 4.5
│   └── ... (other fields)
├── 📄 book_id_2 (document)
│   └── ... (book data)
└── ...
```

## 🎯 Cara Menggunakan Aplikasi

### **1. Melihat Daftar Buku**
- Buka aplikasi, daftar buku akan dimuat otomatis
- Lihat statistik total buku dan buku tersedia di bagian atas
- Scroll untuk melihat semua buku dalam bentuk card

### **2. Mencari Buku**
- Ketik di search bar untuk mencari buku
- Pencarian bekerja untuk judul, penulis, dan genre
- Hasil pencarian muncul secara real-time

### **3. Menambah Buku Baru**
- Tap tombol **FAB (+)** di pojok kanan bawah
- Isi form dengan informasi buku:
  - **Judul*** (wajib)
  - **Penulis*** (wajib)
  - **Deskripsi** (opsional)
  - **Genre*** (pilih dari dropdown)
  - **Tahun Terbit** (opsional)
  - **URL Gambar** (opsional, untuk cover buku)
  - **Rating** (geser rating bar)
  - **Status Ketersediaan** (toggle switch)
- Tap **"Simpan"** untuk menyimpan atau **"Batal"** untuk membatalkan

### **4. Mengedit Buku**
- Tap **menu 3 titik (⋮)** pada card buku
- Pilih **"Edit"**
- Ubah informasi yang diinginkan
- Tap **"Simpan"** untuk menyimpan perubahan

### **5. Menghapus Buku**
- Tap **menu 3 titik (⋮)** pada card buku
- Pilih **"Hapus"**
- Konfirmasi penghapusan pada dialog yang muncul
- Buku akan dihapus dari database

## 🎨 Kustomisasi Theme & Colors

### **Color Palette**
```xml
<!-- Primary Colors -->
<color name="primary_color">#6366F1</color>      <!-- Indigo -->
<color name="primary_dark">#4F46E5</color>       <!-- Indigo Dark -->
<color name="primary_light">#A5B4FC</color>      <!-- Indigo Light -->

<!-- Secondary Colors -->
<color name="secondary_color">#F59E0B</color>    <!-- Amber -->
<color name="success_color">#10B981</color>      <!-- Emerald -->
<color name="error_color">#EF4444</color>        <!-- Red -->

<!-- Gradient Colors -->
<color name="gradient_start">#667EEA</color>     <!-- Blue Gradient -->
<color name="gradient_end">#764BA2</color>       <!-- Purple Gradient -->
```

### **Mengubah Warna Tema**
Edit file `app/src/main/res/values/colors.xml` untuk mengkustomisasi warna sesuai preferensi.

## 🔧 Troubleshooting

### **Masalah Umum & Solusi:**

**1. Error "Default FirebaseApp is not initialized"**
```
Solusi: Pastikan file google-services.json sudah ada di folder app/
```

**2. Build error "Failed to resolve: com.google.firebase"**
```
Solusi: 
- Pastikan Google services plugin sudah ditambahkan
- Sync project dengan Gradle
- Check koneksi internet
```

**3. Data tidak muncul di aplikasi**
```
Solusi:
- Check koneksi internet
- Pastikan Firestore rules mengizinkan read/write
- Check logcat untuk error messages
```

**4. Gambar cover tidak muncul**
```
Solusi:
- Pastikan URL gambar valid dan dapat diakses
- Check permission INTERNET di AndroidManifest.xml
- Gunakan URL HTTPS untuk keamanan
```

## 🚀 Fitur Pengembangan Selanjutnya

### **v2.0 Roadmap:**
- [ ] **User Authentication** dengan Firebase Auth
- [ ] **Offline Support** dengan caching
- [ ] **Image Upload** ke Firebase Storage
- [ ] **Book Categories** dengan filter advanced
- [ ] **Borrowing System** untuk tracking peminjaman
- [ ] **QR Code Scanner** untuk input buku cepat
- [ ] **Export Data** ke PDF/Excel
- [ ] **Dark Mode** theme
- [ ] **Multi-language Support**
- [ ] **Push Notifications** untuk reminder

### **Peningkatan UI/UX:**
- [ ] **Swipe gestures** untuk quick actions
- [ ] **Animations** dan transitions yang smooth
- [ ] **Pull-to-refresh** functionality
- [ ] **Infinite scroll** untuk large datasets
- [ ] **Advanced search filters**

## 👨‍💻 Pengembang

**Developed by:** [Nama Pengembang]  
**Email:** [email@example.com]  
**GitHub:** [github.com/username]

## 📄 Lisensi

```
MIT License

Copyright (c) 2024 Book Library Management

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software.
```

## 🙏 Kontribusi

Kontribusi selalu diterima! Jika Anda ingin berkontribusi:

1. Fork repository ini
2. Buat branch feature (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add some amazing feature'`)
4. Push ke branch (`git push origin feature/amazing-feature`)
5. Buat Pull Request

---

**🌟 Jika aplikasi ini bermanfaat, jangan lupa berikan star di repository ini! 🌟** 