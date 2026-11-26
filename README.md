# ifs25043-p6-pbo2026-springboot-cashflow

Studi kasus **P6 — Integrasi AI** untuk praktikum PBO 2026: aplikasi cashflow
(Spring Boot 4 + Vaadin 25 + JDBC PostgreSQL) dengan Clean Architecture,
autentikasi/role, upload bukti, filter & urutan, serta **Generate AI**
(prompt → preview → simpan) memakai endpoint OpenAI-compatible.

- Artifact Maven / nama repo: `ifs25043-p6-pbo2026-springboot-cashflow`
- Package Java: `org.delcom.ifs25043springbootcashflow`
- Branch utama: `main`
- Database runtime: PostgreSQL `pbo2026_cashflow`
- Laporan cakupan: `target/site/jacoco/index.html` (target 100%, khusus
  `**/framework/view/**` dan `**/framework/auth/**` dikecualikan)

---

## 1. Isi paket

| File / folder | Fungsi |
| --- | --- |
| `src/main/java/.../domain/` | Entity (`Transaction`, `TransactionType`, `TransactionTypeFilter`, `SortOption`, `AiGeneratedTransaction`, `User`, `Role`), exception domain, port generik `IRepository<T, ID>`, `IFinanceAiService` |
| `src/main/java/.../usecase/` | `AuthUseCase`, `FinanceUseCase` (termasuk `listTransactions`), `FinanceAiUseCase`, `UserUseCase` — tanpa Vaadin/HTTP |
| `src/main/java/.../adapter/ai/` | `OpenAiFinanceService` (HTTP OpenAI-compatible) dan `InMemoryFinanceAiService` (stub test) |
| `src/main/java/.../adapter/repository/` | Implementasi JDBC + in-memory + `SchemaInitializer` |
| `src/main/java/.../adapter/presenter/` | `FinancePresenter` (format Rupiah, tanggal, notifikasi) |
| `src/main/java/.../framework/` | Vaadin view, `AuthSession`, filter cache statis |
| `src/main/java/.../config/AppConfig.java` | Composition root: wiring repository, use case, AI, presenter, upload |
| `src/test/java/...` | Unit test domain/use case/adapter (HTTP AI memakai `HttpServer` lokal/mock, **tidak** memanggil AI sungguhan) |
| `database/` | SQL + `setup.ps1` untuk menyiapkan database |
| `.env.example` | Contoh konfigurasi (termasuk `OPENAI_*`), aman di-commit |
| `Jenkinsfile` | Pipeline: Checkout → Build & Test (JaCoCo 100%) → Trivy → SonarQube → Quality Gate → Package → Publish → Deploy |
| `sonar-project.properties` | Konfigurasi analisis Java + laporan JaCoCo XML |

---

## 2. Prasyarat

- **JDK 25** (sama dengan versi di `pom.xml`; Jenkins memakai image `eclipse-temurin:25-jdk`).
- **PostgreSQL** berjalan (lokal atau server), dengan hak untuk membuat database.
- Koneksi internet saat build pertama (Maven + Vaadin mengunduh dependency/frontend).
- Kunci API untuk endpoint OpenAI-compatible (opsional untuk menjalankan aplikasi,
  wajib diisi agar tombol Generate AI berhasil).

---

## 3. Menjalankan aplikasi

### 3.1 Siapkan database

Buat database `pbo2026_cashflow` (tabel dibuat otomatis oleh `SchemaInitializer`
saat aplikasi pertama kali start):

```powershell
powershell -ExecutionPolicy Bypass -File database\setup.ps1
```

Atau manual:

```powershell
psql -U postgres -h localhost -p 5432 -d postgres -f database\01-create-database.sql
```

Detail lengkap ada di `database/README.md`.

### 3.2 Isi `.env`

Salin contoh lalu sesuaikan:

```powershell
Copy-Item .env.example .env
```

Isi minimal:

```env
APP_PORT=8080
DB_HOST=localhost
DB_PORT=5432
DB_DATABASE=pbo2026_cashflow
DB_USERNAME=postgres
DB_PASSWORD=postgres
ROOT_USERNAME=admin
ROOT_PASSWORD=admin
UPLOAD_DIR=uploads

OPENAI_ENDPOINT=https://delcom.org/api/v1
OPENAI_KEY=your-api-key
OPENAI_MODEL=gpt-4o-mini
```

Catatan AI:

- `OPENAI_ENDPOINT` boleh diakhiri `/` atau langsung `/chat/completions`
  (keduanya dinormalisasi menjadi `<endpoint>/chat/completions`).
- Contoh endpoint lain: `https://api.openai.com/v1`.
- `OPENAI_KEY` **jangan** di-commit. `.env` sudah masuk `.gitignore`;
  yang ter-track hanya `.env.example`.
- Jika kunci belum tersedia, aplikasi tetap berjalan; tombol Generate AI
  akan menampilkan notifikasi error sampai kunci diisi.

### 3.3 Start

```powershell
.\mvnw.cmd spring-boot:run
```

Buka <http://localhost:8080>. Login awal memakai `ROOT_USERNAME` / `ROOT_PASSWORD`
(default `admin` / `admin`). User biasa bisa mendaftar lewat halaman `/register`.

---

## 4. Cara pakai fitur

1. **Tambah transaksi** — tombol *Tambah Pemasukan* / *Tambah Pengeluaran*.
   Isi keterangan, jumlah (boleh `1.000.000`), dan opsional upload bukti
   (PNG/JPG/WEBP). Klik *Simpan*.
2. **Lihat bukti** — klik thumbnail pada kolom Bukti untuk membuka zoom;
   dialog menyediakan tombol kontrol zoom.
3. **Cari / filter / urut** — kolom pencarian mencari keterangan
   (case-insensitive), combo *Filter Tipe* memilih Semua/Pemasukan/Pengeluaran,
   combo *Urutkan* memilih kriteria. Tanpa pilihan urutan, daftar memakai
   **terbaru di atas** (`NEWEST_FIRST`). Tombol *Muat Ulang* mereset filter.
4. **Generate AI** — klik tombol *Generate AI*, tulis instruksi keuangan
   (mis. "gaji 5 juta, sewa 1,5 juta, makan 250 ribu"), klik *Proses AI*.
   `ProgressBar` tampil saat menunggu; setelah selesai muncul preview
   keterangan/jumlah/tipe. Klik *Tambahkan ke Transaksi* untuk menyimpan
   semua baris preview ke database, lalu daftar dan saldo diperbarui.
5. **Saldo** — kartu ringkasan menampilkan total transaksi, pemasukan,
   pengeluaran, dan saldo (pemasukan − pengeluaran) dalam format `Rp 1,000,000.00`.
6. **Profil** — ubah nama, password, dan foto profil lewat menu avatar.
7. **Admin** — role `ADMIN` membuka menu *Users* dan *User Transactions*
   (transaksi pengguna lain bersifat read-only); admin juga memiliki cashflow
   sendiri. Role `USER` hanya melihat transaksinya sendiri.

---

## 5. Build, test, dan cakupan

```powershell
# Test + cakupan + quality check (JaCoCo 100%)
.\mvnw.cmd -B clean verify

# Versi produksi (menambah Vaadin frontend production build)
.\mvnw.cmd -B clean verify -Pproduction
```

- Hasil test: `target/surefire-reports/`
- Laporan cakupan HTML: `target/site/jacoco/index.html`
- Laporan XML untuk SonarQube: `target/site/jacoco/jacoco.xml`
- Perintah yang dipakai Jenkins: `./mvnw -B clean verify -Pproduction`

---

## 6. Arsitektur ringkas

Dependency mengarah ke dalam:

```
domain  ←  usecase  ←  adapter (ai, repository, presenter)  ←  framework (Vaadin, auth)
                         ↑
                    config/AppConfig (@Bean)
```

- `IRepository<T, ID>` dipakai ulang oleh repository in-memory (unit test)
  dan JDBC PostgreSQL (runtime).
- `IFinanceAiService` berada di domain; `OpenAiFinanceService` dan
  `InMemoryFinanceAiService` berada di adapter.
- `FinanceAiUseCase` hanya memanggil port; tidak mengimpor Vaadin atau HTTP.
- `FinanceView` memanggil AI via `CompletableFuture.supplyAsync(...)`,
  menangkap `UI.getCurrent()`, mengaktifkan `ui.setPollInterval(400)`,
  lalu `ui.access(...)` untuk memperbarui preview dan mematikan polling.

---

## 7. Kirim ke Jenkins Grading & SonarQube Grading (Delcom)

### 7.1 GitHub

1. Buat repository dengan nama **persis** `ifs25043-p6-pbo2026-springboot-cashflow`
   (branch default `main`).
2. `Settings → Webhooks → Add webhook`:
   - Payload URL: `https://jenkins.delcom.org/github-webhook/`
   - Content type: `application/json`
   - Centang SSL verification, pilih **Just the push event**, status **Active**.
3. Pastikan `Jenkinsfile` dan `sonar-project.properties` ikut ter-commit.
   `.env` tidak boleh ter-commit.

### 7.2 Delcom

1. `Domain → Tambah`: isi nama domain/package, simpan.
2. `Website → Tambah`: pilih domain, teknologi sesuai aplikasi
   (Java/Spring Boot/Vaadin), database `postgresql`, lalu **Deploy**.
3. Buka **konfigurasi website** dan salin nilai `URL_REDEPLOY`, `URL_PROGRESS`,
   `DEPLOY_TOKEN`, `WEBSITE_ID`.
4. Isi tab `.env` website dengan `APP_PORT`, `DB_*`, `ROOT_*`, `UPLOAD_DIR`,
   dan `OPENAI_ENDPOINT` / `OPENAI_KEY` / `OPENAI_MODEL` (isi kunci asli di sini,
   bukan di repository). Simpan.

### 7.3 Jenkins

1. `Credentials → Add Credentials` → *Username with password*:
   username GitHub (centang *Treat username as secret*), password = GitHub PAT,
   ID = `github-<username-github>` (mis. `github-naomisimbolon`).
2. `New Item` → nama job **sama dengan nama repo** → tipe **Pipeline**.
3. Configuration:
   - Deskripsi sesuai praktikum P6 Cashflow.
   - Centang *Prepare an environment for the run*, isi properties content dari
     konfigurasi website: `URL_REDEPLOY`, `URL_PROGRESS`, `DEPLOY_TOKEN`,
     `WEBSITE_ID`.
   - Centang *GitHub hook trigger for GITScm polling*.
   - Pipeline definition: *Pipeline script from SCM* → Git → URL
     `https://github.com/<username>/ifs25043-p6-pbo2026-springboot-cashflow.git`
     → credentials di atas → branch `*/main` → script path `Jenkinsfile`.
   - Centang *Lightweight checkout*, simpan.
4. Jalankan build manual pertama kali, lalu cek *Pipeline Overview* hijau.

### 7.4 SonarQube

1. Redirect dari website ke SonarQube, lalu
   `Projects → Create a local project`.
2. Display name dan project key = `ifs25043-p6-pbo2026-springboot-cashflow`,
   main branch = `main`, pilih *Follows the instance's default*, create.
3. `Project Settings → Webhooks → Create`:
   Name = `Jenkins`, URL = `http://cicd-jenkins:8080/sonarqube-webhook/`.

### 7.5 Push & sinkronisasi hasil

```powershell
git init -b main
git add .
git commit -m "feat: P6 cashflow with AI integration"
git remote add origin https://github.com/<username>/ifs25043-p6-pbo2026-springboot-cashflow.git
git push -u origin main
```

Setelah pipeline dan analisis selesai:

1. Buka halaman **Jenkins Grading**, periksa kriteria nama job/repo, lalu klik
   **Sinkronisasi Hasil**.
2. Buka halaman **SonarQube Grading**, periksa kriteria nama proyek, lalu klik
   **Sinkronisasi Hasil**.
3. Buka `Website → Akses` di Delcom untuk memeriksa aplikasi ter-deploy.

> Panduan resmi: file `Padanduan Submit CICD - Jenkins & SonarQube.html`.
> Contoh di panduan memakai ReactJS/Bun; untuk proyek ini gunakan stage Maven,
> `sonar.java.binaries`, dan `sonar.coverage.jacoco.xmlReportPaths` seperti
> di `Jenkinsfile` + `sonar-project.properties` di atas.

---

## 8. Troubleshooting

| Masalah | Solusi |
| --- | --- |
| `Connection refused` saat start | Pastikan PostgreSQL berjalan dan `DB_*` di `.env` sesuai |
| Tabel tidak ada | `SchemaInitializer` membuat tabel otomatis; cek log error koneksi |
| Generate AI gagal | Cek `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL`; pastikan endpoint menerima `/chat/completions` |
| JaCoCo `check` gagal | Lihat baris merah di `target/site/jacoco/index.html`; tambahkan unit test |
| Vaadin frontend lambat | Build produksi memang butuh waktu saat `target` dibersihkan; ulangi dengan sabar |
| Port 8080 dipakai | Ubah `APP_PORT` di `.env` |

---

## 9. Catatan

Proyek P5 (`ifs25043-p5-pbo2026-springboot-cashflow`) sengaja **tidak diubah**
dan hasil perbaikannya tetap valid. Folder ini merupakan salinan terpisah yang
ditambah integrasi AI, filter tipe, urutan default terbaru, dan konfigurasi
grading P6.
