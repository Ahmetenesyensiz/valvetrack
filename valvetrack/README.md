# ValveTrack — Vana Yaşam Döngüsü Takip Sistemi

> Kurvalf Vana A.Ş. için geliştirilmiş endüstriyel vana takip ve bakım yönetim sistemi.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-green) ![SQL Server](https://img.shields.io/badge/SQL%20Server-2019-blue) ![Tailwind CSS](https://img.shields.io/badge/Tailwind-CSS-38bdf8)

---

## 📌 Proje Hakkında

1970'ten beri faaliyet gösteren Kurvalf Vana A.Ş., API 6D ve API 6FA sertifikalı endüstriyel vana üreticisidir. Bu sistem; fabrika çıkışından müşteri sahasına kadar her vananın yaşam döngüsünü dijital ortamda yönetmek için geliştirilmiştir.

---

## 🚀 Özellikler

### 📦 Vana Envanter Yönetimi
- 8 farklı vana tipi (Ball, Gate, Globe, Check, Control, Plug, Diverter, Butterfly)
- DN/PN, malzeme, API standardı ve sertifika bilgisi takibi
- Üretim → Test → Sevkiyat → Garanti tarih yönetimi
- Otomatik seri no üretimi
- Durum yönetimi: Aktif / Bakımda / Uyarı / Kritik / Hizmet Dışı

### 📱 QR Kod Sistemi
- Her vana için otomatik QR kod üretimi (ZXing)
- QR → Vana profil sayfasına yönlendirme
- Saha personeli telefonla okutarak anında erişim

### 🔧 Bakım & Arıza Defteri
- Periyodik, Arıza, Revizyon, Garanti, Kurulum, Muayene kayıtları
- Fotoğraf yükleme ve görüntüleme
- Teknisyen bilgisi ve sonraki bakım tarihi
- Kayıt girişi vananın durumunu otomatik günceller

### 🏢 Müşteri & Tesis Yönetimi
- Müşteri profili ve sektör bazlı yönetim
- Tesis hiyerarşisi: Müşteri → Tesis → Vanalar
- Petrol & Gaz, Kimya, Enerji, Su & Atıksu sektörleri

### 📊 Dashboard & Uyarılar
- Gerçek zamanlı istatistikler
- 30 gün içinde bakımı gelen vanalar
- Kritik durum uyarıları
- Garantisi dolmak üzere olan vanalar

### 👥 Kullanıcı Rolleri
| Rol | Yetki |
|-----|-------|
| ADMIN | Tüm sistem yönetimi |
| URETIM | Vana kaydı ve QR üretimi |
| SAHA | QR okutma ve bakım kaydı |
| MUSTERI | Kendi vanalarını görüntüleme |

---

## 🛠️ Teknoloji Stack

| Katman | Teknoloji |
|--------|-----------|
| Backend | Spring Boot 4.0 (Java 17) |
| Veritabanı | Microsoft SQL Server |
| Frontend | Thymeleaf + Tailwind CSS |
| QR Kod | ZXing 3.5.3 |
| Güvenlik | Spring Security (Session) |
| ORM | Hibernate / Spring Data JPA |
| Build | Maven |

---

## ⚙️ Kurulum

### Gereksinimler
- Java 17+
- Microsoft SQL Server
- Maven 3.8+

### 1. Repo'yu Klonla
```bash
git clone https://github.com/Ahmetenesyensiz/valvetrack.git
cd valvetrack
```

### 2. Veritabanı Oluştur
SQL Server'da `valvetrack` adında bir veritabanı oluştur.

### 3. Konfigürasyon
`src/main/resources/application.properties` dosyasını oluştur:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=valvetrack;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=50MB
```

### 4. Çalıştır
```bash
./mvnw spring-boot:run
```

### 5. Giriş
`http://localhost:8080/login` adresini aç.

| Kullanıcı | Şifre | Rol |
|-----------|-------|-----|
| admin | admin123 | Yönetici |
| uretim | uretim123 | Üretim |
| saha | saha123 | Saha |

---

## 📁 Proje Yapısı

```
valvetrack/
├── src/main/java/com/kurvalf/valvetrack/
│   ├── config/          # Security, WebMVC, DataInitializer
│   ├── controller/      # Web controllers
│   ├── model/           # JPA entity sınıfları
│   ├── repository/      # Spring Data JPA repository'leri
│   └── service/         # İş mantığı servisleri
├── src/main/resources/
│   └── templates/       # Thymeleaf HTML şablonları
│       ├── layout.html
│       ├── dashboard.html
│       ├── login.html
│       ├── valves/
│       ├── customers/
│       └── admin/
└── pom.xml
```

---

## 🔄 Vana Yaşam Döngüsü

```
Üretim → QR Etiket → Sevkiyat → Kurulum → Periyodik Bakım → Arıza/Revizyon → Emeklilik
```

---

## 👨‍💻 Geliştirici

**Ahmet Enes Yensiz**
BTÜ Bilgisayar Mühendisliği Mezunu

### Diğer Projeler
- [MeetSync](https://github.com/Ahmetenesyensiz/meetsync-platform) — Kurumsal toplantı yönetimi (Spring Boot + Kafka + Redis)
- [FinPulse](https://github.com/Ahmetenesyensiz/finpulse-market-analytics) — Real-time kripto analiz platformu

---

## 📄 Lisans

Bu proje Kurvalf Vana A.Ş. iş başvurusu amacıyla geliştirilmiştir.
