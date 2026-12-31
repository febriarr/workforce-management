# Arsitektur Workforce Management

Satu aplikasi Spring Boot yang dibagi per modul (modular monolith) dengan Spring Modulith.

## Struktur

```
com.solvrae.workforcemanagement
  common            modul terbuka, tanpa logika bisnis
  audit             AuditTrail (API publik)
  organization
    OrganizationService        API publik modul
    internal
      clientcompany            domain, usecase, query, web
      worksite                 domain, usecase, query, web
      department               domain, usecase, query, web
      division                 domain, usecase, query, web
      service                  OrganizationServiceImpl
      OrganizationPermissions
  identity
    internal
      user                     domain, usecase, query, service, web
      role                     domain, usecase, query, service, web   (termasuk Permission)
      device                   domain, usecase, query, service, web
      auth                     domain, usecase, web
      security                 konfigurasi Security, filter, session
      bootstrap                sinkron permission dan SUPER_ADMIN pertama
      IdentityError, IdentityException, IdentityPermissions
  employee
    internal
      employee                 domain
```

Arah dependensi: `identity` memakai `organization`, `audit`, `common`. `organization` memakai `audit`, `common`. `audit` memakai `common`.

## Isi package per domain

Di dalam `internal`, satu domain satu package. Buat sub-package hanya bila ada isinya.

| Package | Isi |
|---|---|
| `domain` | entity, repository, aturan murni tanpa bean |
| `usecase` | satu class per aksi tulis |
| `query` | `XxxQueries` dan record view |
| `service` | komponen yang dipakai bersama beberapa use case, misalnya `UserGuard` |
| `web` | controller dan record request |

Implementasi API publik modul tetap di `internal/service`, karena satu interface bisa mencakup beberapa domain.

Spring Modulith hanya menjaga batas antar modul. Batas antar domain dalam satu modul tidak diperiksa otomatis.

## Pola use case

Alurnya `Controller → UseCase → Repository`.

* Satu aksi tulis satu class `XxxUseCase` dengan method `execute`. Transaksi ada di sana.
* Use case tidak memanggil use case lain. Logika bersama ditaruh di komponen domain, misalnya `UserGuard` dan `SessionTerminator`.
* Baca data lewat class `XxxQueries`, satu per domain.
* Tidak perlu interface untuk tiap use case. Interface hanya untuk API antar modul.
* Controller tidak pernah mengembalikan entity, selalu record view.
* Lebih dari 3 input, atau ada parameter bertipe sama yang berurutan (di luar actor dan id target): pakai record `Command` di dalam use case.
* `Request` (web, validasi bentuk input) terpisah dari `Command`. Pemanggil di luar controller harus memvalidasi sendiri.
* Record yang berisi password meng-override `toString()`.
* Controller modul sendiri memanggil use case dan query langsung.

## API antar modul

* Interface `XxxService` di package akar modul, implementasinya `XxxServiceImpl` di `internal/service`.
* Impl menginjeksi use case atau query yang dibutuhkan dan hanya meneruskan. Gabungan beberapa aksi dalam satu transaksi dibuat sebagai use case baru.
* Isi hanya method yang dipakai modul lain, kembalikan record, bukan entity.
* `@PreAuthorize` tidak berlaku lewat jalur ini, jadi modul pemanggil harus memeriksa hak akses.

## Lombok

* `@RequiredArgsConstructor` untuk class yang constructor-nya hanya mengisi field, `@Slf4j` untuk logger.
* Constructor manual hanya bila ada logika, `@Value` di parameter, atau pemanggilan `super`.
* Entity memakai `@Getter`, jangan `@Data`.

## Konvensi data

* Primary key UUIDv7. Entity mewarisi `BaseEntity`; insert lewat JDBC memakai `UuidV7.next()`.
* Waktu `timestamptz`, tanggal kerja `date`, uang `bigint` rupiah, durasi `int` menit.
* Master data dinonaktifkan, tidak dihapus.
* Nama tabel tunggal. `updated_at` diisi trigger.

## Alur request

1. Spring Session membaca ID session dari cookie `SESSION` (web) atau header `X-Auth-Token` (mobile).
2. `PrincipalRefreshFilter` memuat ulang user. Session ditolak bila akun nonaktif atau ID session bukan `app_user.active_session_id`.
3. `@PreAuthorize` memeriksa permission.
4. Use case memeriksa terhadap siapa aksi boleh dilakukan (`UserGuard`).

Modul lain mengambil user yang login lewat `@AuthenticationPrincipal CurrentUser`.

## Kontrak client

Web:

1. `GET /api/v1/auth/csrf`, simpan `token`.
2. `POST /api/v1/auth/login` dengan header sesuai `headerName` dan `credentials: include`.
3. Ambil token CSRF baru setelah login.

Mobile selalu mengirim `X-Client-Type: mobile` dan menyimpan `X-Auth-Token` di secure storage.

Body login: `loginId`, `password`, `deviceKey` (ID tetap per instalasi), `platform`, `model`.

## Satu session dan satu device

* `app_user.active_session_id` adalah sumber kebenaran. Baris user dikunci saat login.
* Mode `REJECT` (default) menolak login dari device lain sampai logout, session kedaluwarsa, atau admin memanggil `DELETE /api/v1/users/{id}/session`. Login ulang dari device yang sama menggantikan session lama.
* Session karyawan biasa 30 hari tanpa aktivitas; akun admin dan akun tanpa data karyawan 8 jam.
* Akun karyawan: device pertama langsung aktif, device berikutnya `PENDING` sampai disetujui admin. Menyetujui device baru mencabut yang lama.
* Login dari device `PENDING` tetap bisa. Modul absensi nanti wajib menolak clock in/out bila device tidak `ACTIVE`.

## Role dan hak akses

* `SUPER_ADMIN`: semua permission, tidak bisa diubah.
* `ADMIN`: kelola akun biasa. Tidak bisa menyentuh ADMIN lain, SUPER_ADMIN, atau dirinya sendiri, dan tidak bisa memberi permission yang tidak dimilikinya.
* Hanya SUPER_ADMIN yang mengubah role.
* `user_scope` membatasi data per department atau division. Scope sudah bisa diatur, tetapi penyaringannya baru diterapkan di fitur absensi dan persetujuan.

## Error

Respons selalu berbentuk `code`, `message`, `fields`, `traceId`, `timestamp`. Detail internal hanya masuk log.

Membuat error baru di sebuah modul:

```java
public enum LeaveError implements ErrorCode { /* code, status, publicMessage */ }

public class LeaveException extends BaseException {
    public LeaveException(LeaveError error, String internalDetail) {
        super(error, internalDetail);
    }
}
```

Handler global tidak perlu diubah. `publicMessage` harus konstanta, jangan berisi input user atau pesan exception lain.

## Aturan menambah modul

1. Buat package langsung di bawah `workforcemanagement`, misalnya `attendance`, berisi `package-info.java` dengan `@ApplicationModule`.
2. Taruh semua implementasi di `internal`. Yang boleh dipakai modul lain hanya interface, record, dan event di package akar modul.
3. Jangan mengakses repository, entity, atau tabel modul lain. Simpan ID saja (misalnya `userId`) dan tanyakan lewat interface publik.
4. Hindari dependensi melingkar. Untuk efek samping antar modul, pakai application event.
5. Daftarkan permission lewat satu bean `PermissionProvider`, format `resource:action`.
6. Setiap endpoint wajib punya `@PreAuthorize("hasAuthority('...')")`, bukan `hasRole`. `EndpointSecurityTests` memeriksanya otomatis.
7. Batasi data per scope atau per pemilik di use case dan query. Permission saja tidak cukup.
8. Setiap aksi tulis dicatat lewat `AuditTrail`. Validasi input pada record request. Jangan menerima entity sebagai request body.
9. Skema hanya berubah lewat migrasi Flyway baru `V{n}__{modul}_{perubahan}.sql`. Migrasi yang sudah dijalankan tidak boleh diedit.
10. Error modul mewarisi `BaseException`.
11. Tambahkan test unit untuk aturan bisnis dan test integrasi untuk akses yang diizinkan serta ditolak.

## Menjalankan

Migrasi V2 ditulis ulang karena belum pernah dipakai di production. Hapus database lokal lama dengan `docker compose down -v` sebelum menjalankan.

```
docker compose up -d
export APP_BOOTSTRAP_PASSWORD='ganti-dengan-password-kuat-1'
export APP_COOKIE_SECURE=false
./mvnw spring-boot:run
./mvnw test
```

`APP_COOKIE_SECURE=false` hanya untuk HTTP lokal. Di production set `APP_ALLOWED_ORIGINS=https://example.com`.

## Dependency

Tambahkan dependency hanya bila langsung dipakai.

* `spring-modulith-actuator` dan `runtime` menyediakan `GET /actuator/modulith` (permission `system:read`).
* Observability Modulith dilepas karena belum ada tracing backend. Pasang lagi bersama Micrometer Tracing.
* Test cukup memakai `webmvc-test` (sudah membawa `spring-boot-starter-test`), `modulith-starter-test`, dan Testcontainers PostgreSQL. Tambahkan starter test lain saat dipakai.

## Batasan yang diketahui

* Rate limit disimpan per instance. Untuk banyak instance pindahkan ke Redis atau gateway.
* Di balik reverse proxy, atur `server.forward-headers-strategy` dan pastikan proxy menimpa header IP dari client.
* Lockout bisa disalahgunakan untuk mengunci akun orang lain.
* `deviceKey` dikirim client sehingga bisa dipalsukan. Kolom `public_key` disiapkan untuk attestation.
* Audit log belum punya kebijakan retensi.
* Tabel karyawan, absensi, cuti, payroll, dan laporan sudah ada di migrasi, kodenya belum.
