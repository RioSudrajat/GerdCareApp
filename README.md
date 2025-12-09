# GERD Care 🛡️

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Status](https://img.shields.io/badge/Status-Production%20Ready-success?style=for-the-badge)

**GERD Care** adalah aplikasi pendamping harian bagi penderita asam lambung (GERD). Aplikasi ini dirancang untuk membantu pengguna membangun gaya hidup sehat melalui pengingat obat/makan, pelacakan gejala harian, dan analisis pola kesehatan otomatis berbasis AI.

---

## ✨ Fitur Utama (Key Features)

### 🧠 Smart Insight Engine (AI)
Menganalisis pola kebiasaan mingguan pengguna dan memberikan wawasan yang dipersonalisasi:
*   🟢 **Puji Kepatuhan**: Saat pengguna menjaga pola hidup sehat.
*   🔴 **Peringatan Dini**: Saat terdeteksi kurang minum air atau gejala memburuk.
*   🟡 **Deteksi Pola**: Mengenali pola gejala yang tidak stabil (erratic).

### 🛡️ Safe Demo Mode
Fitur unik untuk keperluan presentasi/demo:
*   **Dummy Generator**: Membuat data palsu (air/gejala) untuk 7 hari terakhir tanpa menimpa data asli pengguna.
*   **Biased Randomness**: Mensimulasikan skenario "Minggu Sehat", "Minggu Buruk", atau "Acak" untuk menguji respon AI.

### 📊 Health Tracking
*   **Water Tracker**: Target 8 gelas sehari dengan input cepat.
*   **Symptom Log**: Catat kondisi harian dengan 5 skala emoji (😊 - 😫).
*   **History & Charts**: Visualisasi grafik tren mood dan asupan air dlm 7 hari terakhir.
*   **PDF Export**: Cetak laporan medis profesional untuk dibawa ke dokter.

### ⏰ Smart Reminders
*   **Reliable Alarms**: Menggunakan `AlarmManager` + `ForegroundService` agar tetap bunyi walau HP dalam mode tidur (Doze Mode).
*   **Flexible Config**: Edit jam tayang, aktif/nonaktifkan pengingat dengan mudah.

---

## 🛠️ Tech Stack

Dibuat dengan standar pengembangan Android Modern:

*   **Language**: [Kotlin](https://kotlinlang.org/)
*   **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
*   **Local DB**: Room Database (SQLite)
*   **Concurrency**: Coroutines & Flow
*   **UI Components**: XML Layouts, Material Design
*   **Charting**: MPAndroidChart

---

## 🧠 Analisis Human-Computer Interaction (HCI)

Pengembangan UI/UX aplikasi ini didasarkan pada prinsip-prinsip HCI:

1.  **Fitts's Law (Hukum Fitts)**
    *   Target sentuh penting (seperti tombol `+` air minum) dibuat besar dan mudah dijangkau ibu jari (*Thumb Zone*) untuk mempercepat interaksi.

2.  **Hicks's Law (Hukum Hick)**
    *   Pengambilan keputusan dipercepat dengan membatasi opsi input. Contoh: Input gejala hanya menggunakan **5 Emoji**, menghindari kebingungan typing atau slider angka.

3.  **Visibility of System Status**
    *   Setiap aksi penting (Generate Data, Export PDF) selalu memberikan umpan balik berupa *Toast Message* atau perubahan visual state instan.

4.  **Error Prevention**
    *   Fitur "Safe Demo Mode" secara cerdas mengecek ketersediaan slot kosong sebelum mengisi data, mencegah pengguna menimpa data kesehatan asli mereka secara tidak sengaja.

5.  **Recognition vs Recall**
    *   Menggunakan kode warna universal (Hijau=Aman, Merah=Bahaya) pada kartu Insight agar pengguna mengenali status kesehatan tanpa perlu membaca detail teks.

---

## 🚀 Instalasi & Setup

1.  **Clone Repository**
    ```bash
    git clone https://github.com/RioSudrajat/GerdCareApp.git
    ```
2.  **Buka di Android Studio**
    *   File -> Open -> Pilih folder project.
3.  **Sync Gradle**
    *   Tunggu proses download dependency selesai.
4.  **Run**
    *   Jalankan di Emulator atau Device Fisik (Min SDK: 24).

---

## 📄 Lisensi
Proyek ini dikembangkan untuk tujuan edukasi dan portofolio pengembangan aplikasi Android berbasis HCI.

*Built with ❤️ by Antigravity & User*
