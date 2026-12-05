# Changelog

Semua perubahan penting pada proyek ini didokumentasikan di file ini.
Format mengikuti [Keep a Changelog](https://keepachangelog.com/id/1.1.0/),
versi mengikuti [Semantic Versioning](https://semver.org/lang/id/).

## [Unreleased]

## [1.0.1] - 2026-12-01

#### Crash Saat Start pada Build Release (R8/ProGuard) — Navigasi Type-Safe

- **Gejala**: Aplikasi normal saat dijalankan dari Android Studio (debug), tetapi langsung
  force close setelah dipasang dari Closed Test / varian `release`:
  `IllegalArgumentException: Cannot find class with name
  "com.monic.app.core.domain.model.TypeCategory"` saat `NavigationStack` pertama kali dibuat.
- **Akar Masalah**: Navigation type-safe mencari kelas argumen route (termasuk enum
  `TypeCategory`) **berdasarkan nama lengkap lewat refleksi**. Pada build release R8
  mengacak nama kelas tersebut. Aturan lama tidak mencakup package `core.domain.model`,
  memakai `allowobfuscation` untuk kelas `@Serializable`, dan hanya `-keepclassmembers`
  pada `core.navigations` (tidak mencegah kelas diganti nama atau dihapus).
- **Penyelesaian** (`app/proguard-rules.pro`):
    - Menambahkan `-keep enum com.monic.app.** { *; }`.
    - Mengganti aturan `allowobfuscation` dengan
      `-keepnames @kotlinx.serialization.Serializable class *`.
    - Mengubah `-keepclassmembers` menjadi `-keep class com.monic.app.core.navigations.** { *; }`.
    - Menambahkan atribut `RuntimeVisibleAnnotations` dan `AnnotationDefault`; menghapus
      atribut `Descriptor` (tidak dikenal) dan `Signature` yang duplikat.
- **Verifikasi**: Jalankan varian `release` secara lokal (`./gradlew installRelease`) dan
  coba seluruh layar yang menerima argumen route sebelum upload ke Closed Test.
- **Catatan**: Enum/kelas baru yang dipakai sebagai argumen route wajib dilindungi aturan
  `-keep` atau `@Keep` (lihat `TROUBLESHOOTING.md` bagian 3).

#### Dokumentasi Troubleshooting

- `TROUBLESHOOTING.md` ditambah panduan build release (reproduksi lokal, membaca
  stack trace dengan `mapping.txt`, perbedaan debug vs Play Store), error
  `Cannot find class with name`, `could not find any NavType`, validasi migrasi Room, dan
  `toRoute()` pada unit test.

### Diubah

#### Default Mode Tema Terang (LIGHT) & Penyelarasan Preferensi Bawaan

- **Mode Tema Bawaan Terang (`LIGHT`)**:
    - Mengubah fallback `themeMode` saat aplikasi pertama kali diinstal dari `"system"` (ikut OS)
      menjadi `"light"` (`AppThemeMode.LIGHT`).
    - Menyelaraskan seluruh lapisan arsitektur: DataStore preference
      mapping ([SettingsPreferencesDataSource.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/core/datasource/local/datastore/SettingsPreferencesDataSource.kt)),
      domain
      model ([AppSettings.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/settings/domain/model/AppSettings.kt)),
      UI
      state ([SettingsState.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/settings/presentation/main/SettingsState.kt)),
      serta fallback
      parser [AppThemeMode.from](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/settings/domain/model/AppThemeMode.kt).
- **Default Switch Notifikasi Master Mati (`false`)**:
    - Mengubah nilai bawaan master switch notifikasi dari `true` (opt-in otomatis) menjadi `false` (
      mati secara bawaan)
      pada [SettingsPreferencesDataSource.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/core/datasource/local/datastore/SettingsPreferencesDataSource.kt), [AppSettings.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/settings/domain/model/AppSettings.kt),
      dan [NotificationSettingsState.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/notification/presentation/edit/NotificationSettingsState.kt).
- **Penyelarasan Warna Aksen & Chip Pemasukan**:
    - Fallback warna aksen DataStore kini secara eksplisit mengarah ke
      `md_theme_light_primary.toHex()` (`#003DFF` / `PrimaryBlue`).
    - Chip ringkasan pemasukan
      pada [BalanceCard.kt](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/java/com/monic/app/feature/dashboard/presentation/ui/components/BalanceCard.kt)
      kini menggunakan warna semantik `MaterialTheme.colorScheme.income` (hijau semantik finansial),
      menggantikan hardcoded `tertiary` (cyan/teal) agar konsisten dengan tema warna aplikasi.

### Diperbaiki

#### Pencegahan Restore Otomatis DataStore oleh Google Cloud Backup (Auto-Backup)

- **Akar Masalah**: Pada perangkat Android fisik (Android 12+ / API 31+), jika akun Google aktif di
  perangkat, OS secara otomatis mencadangkan file DataStore ke Google Cloud. Saat aplikasi
  di-uninstall lalu di-run ulang selama proses development, Google Play Services secara otomatis
  memulihkan (*restore*) file DataStore lama, sehingga preferensi pengujian sebelumnya (misal warna
  tema Teal atau status saklar lama) kembali aktif dan menimpa nilai default kode.
- **Penyelesaian**:
    - Menambahkan `android:allowBackup="false"` pada `<application>`
      di [AndroidManifest.xml](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/AndroidManifest.xml).
    - Menambahkan konfigurasi pengecualian `<exclude domain="sharedpref" path="." />`
      pada [data_extraction_rules.xml](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/res/xml/data_extraction_rules.xml)
      dan [backup_rules.xml](file:///C:/AndroidProject/Compose/NexCashApplication/app/src/main/res/xml/backup_rules.xml)
      guna menjamin DataStore selalu bersih saat aplikasi diinstal ulang.
- **Pembaruan Unit Test**:
    - Menyesuaikan `AppSettingsTest`, `AppThemeModeTest`, `SettingsStateTest`,
      `SettingsViewModelTest`, `FakeSettingsRepository`, dan `NotificationSettingsViewModelTest`
      dengan kontrak default yang baru.

### Ditambahkan

#### Visualisasi Tren Multi-Line & Filter Chip pada Detail Kategori (DetailCategoryScreen)

- **Multi-Line Chart Tren Mingguan**:
    - Mendukung perbandingan tren 7 hari antara transaksi yang dicatat langsung pada Kategori
      Induk (`[Nama Induk] (Langsung)`) dengan transaksi masing-masing sub-kategorinya.
    - Menggunakan palet warna kontras untuk membedakan garis tiap sub-kategori, dilengkapi komponen
      **`TrendChartLegend`** di bawah grafik saat mode multi-line aktif.
    - Formatter marker tooltip interaktif yang menampilkan nama sub-kategori beserta nominal harian
      saat titik grafik disentuh.
- **Filter Chips Interaktif**:
    - Deretan `FilterChip` horizontal di atas grafik: `[Semua]`, `[Total]`,
      `[Nama Induk] (Langsung)`, dan masing-masing sub-kategori.
    - Mode `[Semua]`: Menampilkan multi-line komparasi seluruh lini yang aktif.
    - Mode `[Total]`: Menampilkan 1 garis tunggal konsolidasi (Induk + seluruh sub) dengan aksen
      gradient area fill.
    - Mode Spesifik Sub / Induk: Menampilkan fokus tren garis tunggal kategori yang dipilih.
    - Otomatis disembunyikan jika layar dibuka untuk sub-kategori atau kategori induk tanpa sub guna
      menjaga tampilan tetap ringkas dan minimalis.
- **Pembaruan Query & Domain**:
    - `TransactionDao.getWeeklyTrendByCategories`: Query SQL efisien yang mengelompokkan total
      harian per `dayOfWeek` dan `categoryId` menggunakan filter `category_id IN (:categoryIds)` dan
      `deleted_at IS NULL`.
    - Model domain `WeeklyTrend` diperkaya dengan `totalData`, `directParentSeries`, dan `subSeries`
      bertipe `CategoryWeeklySeries`.
    - `CategoryRepository.getWeeklyTrend` dan `CategoryRepositoryImpl` mendukung pengambilan
      multi-kategori untuk seluruh keluarga kategori.

### Diperbaiki

#### Suara Kustom Notifikasi (res/raw) & Migrasi Notification Channel

- **Akar Masalah**: URI resource audio sebelumnya menyertakan ekstensi `.mp3` (
  `.../raw/warm_success_notification.mp3`), menyebabkan Android `ContentResolver` gagal memetakan
  identifier resource (mengembalikan 0/not found) sehingga suara notifikasi bisu. Selain itu,
  *channel immutability* pada Android 8.0+ mengunci konfigurasi suara lama pada channel yang sudah
  terlanjur dibuat di HP.
- **Perbaikan URI Resource**: Menggunakan compile-time safe Resource ID
  `R.raw.warm_success_notification` dalam skema `android.resource://<package>/<resId>`.
- **Migrasi Channel Immutability**: Memperbarui Channel ID ke versi 2 (`budget_alert_v2`,
  `daily_reminder_v2`), menghapus channel lama yang bisu pada `ensureChannels()`, serta menyetel
  `IMPORTANCE_HIGH` dan `enableVibration(true)` pada kedua channel.
- **Fallback NotificationCompat**: Menambahkan `setSound(soundUri)` dan `setPriority(PRIORITY_HIGH)`
  pada `NotificationCompat.Builder` untuk keandalan di seluruh level API.
- **Sinkronisasi Switch Notifikasi**: Memperbaiki `NotificationSettingsViewModel.MasterToggled` agar
  selalu memperbarui pengaturan master di repository saat saklar dinyalakan.

#### Deteksi Mata Uang Default Berdasarkan Wilayah Perangkat & Sinkronisasi Snapshot

- **Akar Masalah**: Saat bahasa default aplikasi diatur ke Bahasa Inggris (`"en"`), pemanggilan
  `Locale.setDefault(Locale.forLanguageTag("en"))` menghapus kode negara (`country = ""`) pada JVM
  default. Akibatnya `AppCurrency.defaultCurrency()` gagal mendeteksi negara pengguna (Indonesia)
  dan jatuh ke fallback `USD` (`$`), sehingga nominal di Dashboard, Transaksi, Akun, dan Anggaran
  tampil dengan simbol dolar meskipun di Settings terpasang Rupiah.
- **Peningkatan Deteksi Wilayah**:
    - `AppCurrency.defaultCurrency()` memprioritaskan konfigurasi perangkat asli dari
      `Resources.getSystem().configuration.locales[0]` yang tidak terpengaruh oleh bahasa aplikasi.
    - `AppLocale.apply(tag)` mempertahankan kode negara perangkat saat mengubah bahasa aplikasi jika
      tag tidak membawa subtag wilayah (misal: `Locale("en", "ID")`).
- **Sinkronisasi Reaktif Compose Snapshot**:
    - `AppCurrencyHolder.set()` kini dibungkus dengan `Snapshot.withMutableSnapshot` agar mutasi
      state mata uang memicu invalidasi snapshot global secara instan.
    - Koleksi preferensi mata uang di `MyApps.kt` dialirkan pada `Dispatchers.Main.immediate` untuk
      menjamin recomposition seketika pada main thread.
- **Unit Test Komprehensif**: Menambahkan `AppCurrencyTest` untuk menguji deteksi otomatis berbagai
  wilayah (IDR untuk Indonesia, USD untuk AS, SGD untuk Singapura, MYR untuk Malaysia, JPY untuk
  Jepang, GBP untuk Inggris Raya, EUR untuk zona Euro).

### Diubah

#### Layout Menu Bahasa & Mata Uang (SettingsScreen)

- **Standardisasi Two-Line Subtitle**: Nilai aktif pada preferensi **Bahasa** dan **Mata Uang**
  dipindahkan dari slot kanan (`trailingContent`) ke slot **`subtitle`** (`supportingContent` pada
  Material 3 `ListItem`), seragam dengan item `Notifikasi`.
- **Eliminasi Redundansi Teks**: Menghilangkan pengulangan format `"Bahasa (Bahasa Indonesia)"`
  menjadi `"Bahasa Indonesia"`.
- **Pencegahan Text Overload**: Mencegah teks bertumpuk atau terpotong pada layar ponsel, menjadikan
  slot kanan (`trailingContent`) bersih hanya menampilkan ikon panah navigasi `>`.

#### Optimalisasi Kontras Tema Background vs Komponen (ui/theme)

- **Standarisasi Background Layar**: Mengubah `BackgroundLight` dan `md_theme_light_background` dari
  `#FFFFFF` menjadi **`#F8F9FA` (Neutral Soft Gray)**.
- **Komponen Kartu Tetap Putih Murni**: `SurfaceWhite` dan `md_theme_light_surface` tetap
  dipertahankan **`#FFFFFF`**.
- **Efek Elevasi & Kedalaman Visual**: Komponen kartu (Card transaksi, ringkasan anggaran, kotak
  preferensi) kini tampak putih bersih, cerah, dan mengambang (*elevated*) di atas latar belakang
  abu-abu lembut tanpa menyilaukan mata.
- **Penyesuaian SettingsScreen**: Menambahkan `.background(MaterialTheme.colorScheme.surface)` pada
  container kartu grup *Preferensi* dan *Kelola Data*, serta menyelaraskan TopAppBar dengan
  `MaterialTheme.colorScheme.background` agar menyatu mulus dengan dasar layar.

#### Standardisasi Tombol Kembali (AppBackButton)

- Komponen baru **`AppBackButton`** (`core/component/AppBackButton.kt`):
    - Menggunakan ikon standar resmi Material 3 **`Icons.AutoMirrored.Filled.ArrowBack`** (mendukung
      RTL layout).
    - Dilengkapi **`rememberSingleClick`** untuk memproteksi backstack dari double-pop akibat
      penekanan cepat.
    - Memenuhi standar touch target minimum 48dp x 48dp (`IconButton`) dan aksesibilitas deskripsi
      teks terlokalisasi (`common_back`: "Kembali" / "Back").
    - Diterapkan secara seragam di seluruh 17 layar aplikasi (Akun, Anggaran, Kategori, Notifikasi,
      Pengaturan, Transaksi), menggantikan variasi manual sebelumnya (`KeyboardArrowLeft`,
      `ArrowBackIosNew`, dll).

#### Pengayaan Data Layar Detail Akun (DetailAccountScreen)

- **`GetAccountDetailUseCase`** (`feature/account/domain/usecase`):
    - Menghitung agregasi performa finansial akun: `monthlyIncome`, `monthlyExpense`, `netFlow`,
      `assetSharePercent`, dan `totalTransactionsCount`.
- **`MonthlyCashFlowCard`**: Kartu visual arus kas bulan berjalan pada detail akun menampilkan total
  pemasukan, pengeluaran, serta net flow (status Surplus / Defisit).
- **Metrik Portofolio pada `BalanceCard`**: Porsi persentase saldo akun terhadap total seluruh
  aset (`assetSharePercent`) dan total transaksi tercatat.
- **Filter Cepat Mutasi Transaksi**: `FilterChip` (Semua, Masuk, Keluar) untuk menyaring riwayat
  transaksi terakhir pada akun.

#### Dukungan Nilai Negatif pada CurrencyExtension

- `formatCurrency()`: Menempatkan tanda minus sebelum simbol mata uang (`-Rp 50.000` / `-$50,000`).
- `formatCompact()`: Menghasilkan notasi ringkas negatif yang konsisten (`-Rp 50K`, `-Rp 1,5Jt`).
- `parseCurrency()` & `parseCurrencyCompact()`: Mendukung pembacaan angka negatif (tanda minus ASCII
  `-`, Unicode `−`, dan format akuntansi tanda kurung `(...)`).
- Unit test komprehensif `CurrencyExtensionTest` (7 skenario pengujian nilai positif, negatif, nol,
  dan variasi locale ID/US).

### Diubah

#### Komponen UI & Layout Safety

- **`StatistikScreen`**: Baris indikator kesehatan anggaran (`BudgetHealthItem`) kini menggunakan
  `formatCompact()`, `Modifier.weight(1f, fill = false)`, `TextOverflow.Ellipsis`, dan jeda pemisah
  8dp untuk mencegah benturan/overflow teks saat nominal uang berukuran besar.
- **Fintech Compact Typography Tuning**: Penyelarasan peran semantik Material 3 pada komponen list
  item transaksi (`TransactionItem`), kartu anggaran (`BudgetCard`), chip ringkasan (`SummaryChip`),
  dan item akun (`AccountAssetScreen`) ke skala `bodyMedium` (14sp) dan `titleSmall` (14sp Bold)
  agar tata letak finansial padat informasi, rapi, dan proporsional.

- **`SegmentedTypeToggle` jadi generik** (`feature/transaction/presentation/addnew`) dan
  tidak lagi private: sekarang menerima `options: List<ToggleOption<T>>` untuk tipe
  data apa pun, sehingga tab **Alokasi/Realisasi** di `StatistikScreen` memakai komponen
  yang sama dengan toggle **Pengeluaran/Pendapatan** di transaksi (menggantikan
  `SegmentedTabRow`, yang kini dihapus dari `StatistikScreen`).
- Model baru **`ToggleOption<T>`** (`value`, `label`, `icon` opsional,
  `selectedColor`) — chip ikon sudah tidak wajib, indikator pil bergerak berdasarkan
  `selectedIndex` alih-alih nilai enum `TypeCategory`.
- `InteractiveDonutChart`: label persentase digeser keluar (`LabelRadiusOffset`
  12dp → 20dp) supaya tidak menempel cincin, plus **preview interaktif** (4 slice,
  2 slice, kosong).
- `StatistikScreen`: legend alokasi dirapikan (dot berukuran tetap, persentase
  sejajar nama), ikon "Ubah Alokasi" memakai tint cyan lembut, dan format persen
  memakai `LocalLocale` (ikut locale platform, bukan `Locale.getDefault()`).

### Ditambahkan

#### Fitur Anggaran Berulang (Recurring Budget)

- Model **series + instance**: satu baris `budgets` per periode, terhubung lewat
  `recurring_group_id`; root seri memakai **self-reference** (`recurring_group_id = id`)
  supaya unique index `(recurring_group_id, start_date)` benar-benar melindungi dari duplikat.
- `EnsureUpToDateBudgetsUseCase` — **lazy generation** periode berikutnya saat aplikasi dibuka
  (tanpa WorkManager), safety cap 24 periode/run, amount disalin dari baris terakhir.
- `SaveBudgetUseCase` — alur simpan create / update instance / ganti tipe periode, termasuk
  validasi (amount > 0, CUSTOM `end > start`) dan penutupan seri lama
  (hapus anak-duluan, potong baris membentang, matikan `is_recurring` root).
- `BudgetDao`: `getSeriesRoots()`, `getLastBudgetInSeries()`, `insertBudgetIfAbsent()`
  (`OnConflictStrategy.IGNORE`), query periode aktif distandardisasi
  (`start <= ref AND end >= ref`, urutan `start_date`).
- Domain `Budget.recurringGroupId` + helper `isSeriesRoot`.
- Repository: `getSeriesRoots()`, `getLastBudgetInSeries()`, `insertBudgetIfAbsent()`;
  seluruh metode `TODO()` pada `BudgetRepositoryImpl` diimplementasikan.
- **Hapus anggaran (tutup seri)** — `DeleteBudgetUseCase`: instance aktif + periode
  mendatang dihapus (anak-duluan demi FK RESTRICT), riwayat lampau tetap tersimpan
  dengan `is_recurring` root dimatikan, seri lain tidak tersentuh. Titik masuk:
  ikon hapus + dialog konfirmasi di `AddEditBudgetScreen` (TopAppBar) dan
  `EditPresentageBudgetScreen` (per kartu kategori).

#### Halaman Semua Transaksi (Lihat Semua)

- Satu layar + satu MVI untuk semua titik "Lihat Semua transaksi": rute
  `Route.TransactionRoute.All(filter)` dengan `TransactionFilter` sealed
  (`None`, `ByCategory`, `ByAccount`) — keputusan di
  [ADR-002](docs/adr/002-single-mvi-all-transactions.md).
- `GetTransactionsByFilterUseCase` — logika per-filter terpusat: judul TopAppBar
  diambil dari repository (ikut berubah saat entitas diedit), `ByCategory`
  menghitung subtree induk → subkategori (BFS) sehingga transaksi subkategori
  ikut terhitung di daftar induknya.
- Layar `feature/transaction/presentation/alltransactions` — grouping per tanggal
    + sticky header mengikuti tab Transaksi, lipat grup, loading, empty state,
      error + retry.
- Titik masuk: "Lihat Semua" di detail kategori → `ByCategory` (event
  `OnLoadMoreTransactionsClick` sebelumnya kosong) dan di detail akun →
  `ByAccount` (`onActionClick` sebelumnya mati).
- Query baru `getTransactionsByAccount` dan `getTransactionsWithDetailsByCategoryIds`
  (keduanya `deleted_at IS NULL`); paket lama
  `feature/category/presentation/transactionlist` (belum terpasang di NavHost dan
  membaca route yang salah) dihapus.

#### Dokumentasi

- `docs/adr/001-recurring-budget-series-instance.md` — Architecture Decision Records fitur
  recurring.
- `docs/adr/002-single-mvi-all-transactions.md` — keputusan satu MVI + filter di route
  untuk halaman Semua Transaksi.
- `docs/BUDGET_RECURRING.md` — spesifikasi aturan bisnis + diagram sequence (Mermaid).
- `CHANGELOG.md` ini.

#### Pengujian

- **Cakupan unit test lengkap fitur pengaturan (`feature/settings`)**: 44 test mencakup:
    - Domain models: `AppSettingsTest` (default values & `.copy()`), `AppThemeModeTest` (parsing raw
      string & fallback `SYSTEM`).
    - UI models & states: `LanguageItemUiModelTest` (resolusi `nameResId` per bahasa),
      `LanguageSettingsStateTest` (komputasi `hasChange`), dan `SettingsStateTest` (default values &
      `.copy()`).
    - ViewModels & effects: `LanguageSettingsViewModelTest` (11 test — inisialisasi, event item
      click, back, save sukses dengan `AppLocale` & efek `Saved`, error handling dengan snackbar,
      search debounce & clear), `SettingsViewModelTest` (10 test — inisialisasi warna hex ke Compose
      `Color`, fallback `PrimaryCyan`, menu routing, bottom sheet tema/warna, update tema & warna
      dengan penanganan error), dan `CurrencySettingsViewModelTest` (9 test).
    - Test double: `FakeSettingsRepository` diperluas dengan parameter konfigurasi inisial lengkap,
      tracking perubahan, serta simulasi exception.
    - Total suite meningkat menjadi **375 unit test** (seluruhnya lolos tanpa kegagalan).
- **Cakupan unit test lengkap fitur kategori (`feature/category`)**: 104 test mencakup:
    - Domain use case: `DeleteCategoryUseCaseTest` (resolusi DeleteAll, MoveTo, Uncategorize),
      `GetCategoryByIdUseCaseTest` (query ID & fallback null),
      `GetSubCategoriesWithBudgetUseCaseTest`
      (logika hybrid rollup anggaran induk/sub, window periode terpisah untuk sub ber-budget),
      serta `CategoryDeleteResolutionTest`.
    - ViewModels: `AddCategoryViewModelTest` (13 test — mode tambah baru/edit/subkategori, recent
      icons
      & colors, validasi form, penyimpanan via `PreferencesRepository`),
      `DeleteCategoryViewModelTest`
      (11 test — load transaksi terkait, daftar kategori tujuan tanpa diri sendiri, opsi &
      konfirmasi
      hapus dengan guard `isConfirmEnabled`), dan `SubCategoryListViewModelTest` (4 test —
      subkategori
      ber-budget, navigasi, error retry).
    - Mappers & UI states: `AddCategoryStateMapperTest`, `CategoryStateMapperTest`,
      `DeleteCategoryStateMapperTest`, `DetailCategoryStateMapperTest`, `AddCategoryStateTest` (
      `isValid`),
      `DeleteCategoryStateTest` (`isConfirmEnabled`), dan `BudgetPeriodTest` (label enum).
    - Fake & stubs: `FakeCategoryRepository` (tracking delete/insert/update dan simulasi exception)
      serta `FakePreferencesRepository` (in-memory DataStore preferences).
    - Total suite meningkat menjadi **291 unit test**.
- 23 unit test (JUnit Jupiter): mapper self-ref, generation (rollover, idempoten, cap,
  interval custom, weekly +1, one-shot), save logic (validasi, create, update, ganti tipe,
  urutan hapus FK), dan delete logic (tutup seri, riwayat aman, isolasi antar seri).
- **17 unit test fitur kategori** (`feature/category/presentation/main`):
  `CategoryViewModelTest` (load expense/income + budget aktif & terpakai pada window,
  event → state, event → effect, search dengan debounce 300ms via virtual time),
  `CategoryStateTest` (total/sisa anggaran per tab), `CategoryItemTest` (persentase),
  plus `FakeCategoryRepository` & `FakeTransactionRepository` in-memory.
- **7 unit test halaman Semua Transaksi** (`feature/transaction/domain/usecase`):
  `GetTransactionsByFilterUseCaseTest` — filter `None`/`ByAccount`, subtree subkategori
  3 level, reaktivitas subkategori baru, dan judul per filter, plus
  `FakeTransactionRepository`/`FakeAccountRepository` in-memory.
- **23 unit test detail kategori** (`feature/category/presentation/detail`):
  `DetailCategoryViewModelTest` (15) — load kategori + subkategori + transaksi terakhir +
  tren mingguan, budget aktif/tanpa pada window CUSTOM, regresi re-emit tidak
  mengosongkan tren, jalur Error, dan 10 event → effect termasuk jembatan "Lihat Semua" →
  halaman Semua Transaksi; `DetailCategoryModelTest` (8) — default state/model, mapper
  `Category.toUiModel`, properti `usedPercentage`/`remainingBudget`. Fake di-upgrade:
  `FakeCategoryRepository` (+ `seedWeeklyTrend`, `throwOnLoad`) dan `FakeTransactionRepository`
  (+ `seedWithDetails`, `getRecentTransactionsByCategory`, `getUsedAmountByCategory`).
- **4 unit test pemetaan filter route** (`feature/transaction/domain/model`):
  `TransactionFilterTest` — `TransactionFilter.fromRoute` memetakan argumen route
  `All(categoryId, accountId)` ke `ByCategory`/`ByAccount`/`None`, termasuk guard
  saat keduanya terisi. Total suite: **159 test**. Gradle: dependency
  `kotlinx-coroutines-test:1.11.0` dan
  `testOptions unitTests.returnDefaultValues` agar `android.util.Log` aman di JVM.

### Diubah

- **Refaktor konstruktor ViewModel kategori untuk pengujian unit** — `AddCategoryViewModel`,
  `DeleteCategoryViewModel`, dan `SubCategoryListViewModel` kini menyediakan konstruktor
  `internal` penerima objek `Route` langsung (mengikuti pola `DetailCategoryViewModel`,
  `DetailAccountViewModel`, dan `AddEditBudgetViewModel`), sehingga pengujian unit di JVM
  dapat berjalan tanpa terhalang `SavedStateHandle.toRoute()` yang membaca Bundle Android kosong.
- **Bottom nav hanya tampil di 5 tab utama** — visibilitas `BottomNavBar` di
  `NexcashApp` diturunkan dari hierarchy destination terhadap `TOP_LEVEL_DESTINATION`
  (Home, Transaksi, Aset, Statistik, Settings); layar detail/tambah/hapus kini
  fullscreen. Bar muncul/hilang dengan slide (`AnimatedVisibility`) dan
  `innerPadding` mengikuti animasi sehingga konten tidak melompat.
- **Unifikasi enum `TransactionType` → `TypeCategory`** —
  `TransactionItemUiModel.typeTransaction` dan `DetailTransactionUiModel.type` kini
  memakai `TypeCategory` mengikuti domain `Transaction`; enum ganda dihapus dan
  mapper/ViewModel/screen/use case + 15 file test disesuaikan (35 file). Label dialog
  hapus transaksi resolve `cat_type_*` alih-alih `tx_type_*` — nilai string identik di
  semua locale sehingga UI tidak berubah, dan `tx_type_*` dihapus dari 9 file
  `strings_transaction.xml`. Form tambah/ubah transaksi menyaring kategori induk
  sesuai tipe terpilih sehingga seleksi lama tidak lolos saat ganti tipe.
  Total suite kini **159 test**.
- **Tampilan dashboard & aset** — `BalanceCard` memakai gradient
  `PrimaryCyan → SecondaryDeepPurple` (menggantikan `bg_balance_card.jpg`; drawable
  ikut dihapus karena tak terpakai), progres anggaran `BudgetCard` memakai token warna
  tema, persen perubahan saldo total diformat 2 desimal, dan baris akun memakai ikon +
  warna brand provider. Dependency baru `androidx.compose.ui:ui-geometry` untuk offset
  gradient.
- **UI `AddEditBudgetScreen`**: teks durasi dihitung dinamis (bukan hardcode "12 Hari"),
  switch "Anggaran Berulang" hanya aktif untuk tipe `CUSTOM`, preview teks berulang
  disesuaikan per tipe periode, Snackbar effect terhubung (sebelumnya diabaikan),
  penanganan `ShowDiscardConfirmation` yang menyebabkan crash `TODO()` dihapus.
- `AddEditBudgetViewModel`: `handleSave()` memakai `SaveBudgetUseCase`, `ErrorShown -> TODO()`
  dihapus, form memuat instance aktif + sinkronisasi generasi saat dibuka.

### Diperbaiki

- **Migrasi Room v1 → v2 gagal validasi** (`Migration didn't properly handle: budgets`):
  skema v1 punya `recurring_group_id` bertipe `INTEGER` dengan FK `CASCADE`, sedangkan
  entity v2 mengharapkan `TEXT` dengan FK `RESTRICT` — keduanya tidak bisa di-ALTER
  in-place, sehingga `UPDATE` backfill saja tidak cukup. `MIGRATION_1_2` kini membangun
  ulang tabel `budgets`: deteksi kolom nyata via `PRAGMA table_info` (adaptif terhadap
  varian skema v1 lama), salin data ke staging table tanpa FK, drop + buat ulang tabel
  sesuai entity v2, backfill self-reference (`COALESCE(CAST(...), id)`), lalu buat ulang
  indeks dengan konvensi penamaan Room. Data budget pengguna tetap dipertahankan.

- **Grafik tren mingguan ("7 Hari Terakhir") di detail kategori**:

    1. **Marker salah nilai** — label saat titik disentuh menampilkan indeks sumbu-X
       (0–6) alih-alih nominal; kini menampilkan **nama hari + nilai Y** yang diambil
       dari `LineCartesianLayerMarkerTarget.points`.
    2. **Risiko crash sumbu bawah** — formatter bisa mengembalikan string kosong dan
       memicu `IllegalStateException` dari Vico (`check(it.isNotBlank)`); fallback
       kini selalu terisi dan formatter di-`remember` agar sumbu tidak dibuat ulang
       setiap recomposition.
    3. **Jendela tanggal meleset** — query SQL mencakup 8 hari (H-7..hari ini)
       sedangkan label hanya 7 slot (H-7..H-1), sehingga `GROUP BY dayOfWeek`
       menggabungkan transaksi hari ini dengan H-7 (weekday sama) — data hari ini
       bocor ke slot tertua dan hari ini tidak pernah tampil. Jendela kini tepat
       **H-6..hari ini (inklusif)**.
    4. **Data grafik ter-reset permanen** — `loadDetailCategory` membuat ulang
       `DetailCategoryUiModel` tanpa mempertahankan `weeklyData`/`weeklyLabels`;
       setiap re-emit Room kategori/subkategori mengosongkan grafik hingga transaksi
       berikutnya. Kini dipertahankan seperti `recentTransactions`.
    5. **Empty state tak pernah muncul** — seminggu tanpa transaksi (7 slot nol)
       menampilkan garis datar di dasar; kini tampil "Belum ada data transaksi
       minggu ini".
    6. **Keterbacaan label** — label sumbu/marker tanpa `fontSize` eksplisit (risiko
       teks terlalu kecil); kini 12sp, label marker diberi pill latar cyan dengan
       posisi `AroundPoint` + indikator titik, dan judul bagian mengikuti tipe
       kategori ("Tren Pemasukan" untuk pemasukan).

- **"Transaksi Terakhir" di detail kategori bisa kosong permanen** — aliran
  `getRecentTransactionsByCategory` dialirkan terpisah dengan guard
  `existingData ?: return`; emit pertama bisa kalah cepat dengan pembentukan
  `Success` dari `combine` sehingga daftar kosong sampai invalidasi tabel
  transaksi berikutnya. Aliran recent kini menjadi slot ke-3 `combine` utama
  sehingga datanya ikut membangun `Success`. Seiring itu konstruktor
  `DetailCategoryViewModel` dipecah: konstruktor `@Inject` produksi tetap
  membaca typed route lewat `toRoute()` (jalur device identik) dan konstruktor
  `internal` menerima `Route.CategoryRoute.Detail` langsung untuk unit test —
  `toRoute()` tidak berjalan di JVM karena Bundle Android di-mock
  (`getString` selalu null, nilai argumen diam-diam menjadi null).

- **`Route.TransactionRoute.All` crash saat aplikasi start** — argumen
  `filter: TransactionFilter` (sealed) memicu
  `IllegalArgumentException: ... could not find any NavType for argument filter ...
    - typeMap received was {}`: inferensi NavType Navigation hanya menutup tipe
  primitif (+ `typeMap` NavType kustom yang tidak kita daftarkan), dan `@Serializable`
  saja tidak cukup — graph NavHost gagal dibangun. Route kini memakai argumen
  primitif `All(categoryId, accountId)` (keduanya `null` = tanpa filter) yang
  dipetakan ke `TransactionFilter` lewat fungsi murni `TransactionFilter.fromRoute(...)`
  (prioritas kategori sebagai guard); titik panggil "Lihat Semua" di detail kategori
  dan detail akun disesuaikan, ADR-002 diamend. Pemetaan ditutup 4 unit test
  `TransactionFilterTest` → total suite **159 test**.

### Peringatan

- **Migrasi database Room v1 → v2** (otomatis, rebuild tabel `budgets`):

    1. `recurring_group_id`: `INTEGER (Long?)` → `TEXT (String?)`
    2. FK self-referencing: `ON DELETE CASCADE` → `ON DELETE RESTRICT`
    3. Backfill semua root lama (`NULL`) menjadi self-reference (`= id`)

  Versi skema dinaikkan di `NexCashDatabase` dan migrasi didaftarkan di
  `DatabaseModule` (`MIGRATION_1_2`). Karena tipe kolom dan aksi FK tak bisa diubah
  via `ALTER TABLE`, tabel `budgets` dibangun ulang lewat staging table (tanpa FK)
  — semua baris lama disalin, indeks dibuat ulang; tabel lain tidak tersentuh.
