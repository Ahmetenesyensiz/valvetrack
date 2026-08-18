# ValveTrack
 
Endüstriyel vanaların kurulumdan hurdaya kadar tüm yaşam döngüsünü takip eden web tabanlı
varlık yönetim sistemi. Saha teknisyeni vananın üzerindeki QR kodu okutur, o vananın tüm
geçmişini görür ve yeni bakım kaydını yerinde girer.
 
`Java 17` `Spring Boot` `Spring Security` `MSSQL` `JPA/Hibernate` `Thymeleaf` `Bootstrap`
 
---
 
## Ekran Görüntüleri
 
| Yönetim Paneli | QR ile Saha Erişimi |
|---|---|
| ![Dashboard](docs/screenshots/01-dashboard.png) | ![QR](docs/screenshots/02-qr-scan.png) |
 
| Vana Detay & Bakım Geçmişi | Müşteri / Tesis Yönetimi |
|---|---|
| ![Detay](docs/screenshots/03-valve-detail.png) | ![Müşteri](docs/screenshots/04-customer.png) |
 
---
 
## Problem
 
Endüstriyel tesislerde binlerce vana bulunur ve her birinin bakım geçmişi genelde kağıt
formlarda ya da dağınık Excel dosyalarında tutulur. Bir vana arızalandığında "en son ne
zaman bakım gördü, kim yaptı, hangi parça değişti" sorularının cevabı bulunamaz. Bu hem
plansız duruşlara hem de garanti/sorumluluk anlaşmazlıklarına yol açar.
 
## Çözüm
 
- Her vanaya benzersiz bir **QR kod** atanır; etiket fiziksel olarak vananın üzerindedir
- Teknisyen sahada telefonuyla kodu okutur, giriş yapar, o vananın tam geçmişini görür
- Bakım kaydı **yerinde** girilir; fotoğraf eklenebilir, ofise dönmeye gerek kalmaz
- Yönetici tesis bazında bakım yoğunluğunu ve gecikmiş bakımları tek ekrandan izler
- Müşteri kendi tesisindeki vanaları görebilir, ama başka müşterinin verisine erişemez
---
 
## Mimari
 
```
┌─────────────────────────────────────────┐
│  Thymeleaf + Bootstrap (Sunum)          │
├─────────────────────────────────────────┤
│  Controller  — HTTP, validation, routing│
├─────────────────────────────────────────┤
│  Service     — iş kuralları, transaction│
├─────────────────────────────────────────┤
│  Repository  — Spring Data JPA          │
├─────────────────────────────────────────┤
│  MSSQL                                  │
└─────────────────────────────────────────┘
        ▲
   Spring Security — rol tabanlı erişim, her katmanda uygulanır
```
 
**Neden bu mimari:** Proje tek bir tesis operasyonuna hizmet ediyor ve eşzamanlı kullanıcı
sayısı düşük — mikroservise bölmek gereksiz karmaşıklık getirirdi. Bunun yerine katmanlı
monolit tercih ettim; iş kurallarını Service katmanında topladım, böylece Controller'lar
ince kaldı ve iş mantığı sunum teknolojisinden bağımsız test edilebilir hale geldi.
 
## Veri Modeli
 
Code-first yaklaşımı: entity sınıfları kaynak, şema JPA/Hibernate tarafından bunlardan
üretiliyor. Şema değişiklikleri versiyon kontrolünde takip ediliyor.
 
```
Customer ──1:N──> Facility ──1:N──> Valve ──1:N──> MaintenanceRecord
                                      │                    │
                                      └──1:1──> QrCode      └──1:N──> Photo
User ──N:1──> Role
```
 
## Yetkilendirme
 
| Rol | Yetkiler |
|---|---|
| `ADMIN` | Tüm müşteri/tesis/vana yönetimi, kullanıcı oluşturma, raporlar |
| `TECHNICIAN` | Atandığı tesislerdeki vanaları görür, bakım kaydı ve fotoğraf ekler |
| `CUSTOMER` | Yalnızca kendi tesislerindeki vanaları ve bakım geçmişini görüntüler |
 
Yetki kontrolü sadece arayüzde değil, Service katmanında da uygulanıyor — URL'yi elle
yazarak başka müşterinin kaydına erişilemiyor.
 
---
 
## Kurulum
 
### Gereksinimler
- Java 17+
- Maven 3.8+
- Microsoft SQL Server 2019+
### Adımlar
 
```bash
git clone https://github.com/Ahmetenesyensiz/valvetrack.git
cd valvetrack
cp src/main/resources/application-example.properties src/main/resources/application.properties
# application.properties içindeki DB bilgilerini doldur
mvn clean install
mvn spring-boot:run
```
 
Uygulama `http://localhost:8080` adresinde çalışır.
Varsayılan yönetici hesabı ilk açılışta seed edilir (bkz. `DataSeeder`).
 
### Ortam Değişkenleri
 
| Değişken | Açıklama |
|---|---|
| `DB_URL` | MSSQL bağlantı adresi |
| `DB_USERNAME` | Veritabanı kullanıcısı |
| `DB_PASSWORD` | Veritabanı şifresi |
| `UPLOAD_PATH` | Bakım fotoğraflarının kaydedileceği dizin |
 
---
 
## Öne Çıkan Teknik Kararlar
 
- **Fotoğraflar veritabanında değil dosya sisteminde tutuluyor.** Binary veriyi DB'ye
  koymak yedek boyutunu ve sorgu maliyetini şişiriyor; DB'de yalnızca dosya yolu duruyor.
- **QR kod vana kaydı oluşturulurken üretiliyor**, istek anında değil. Saha erişiminde
  ek gecikme olmuyor.
- **Yetki kontrolü Service katmanında.** Yalnızca arayüzde gizlemek güvenlik değil;
  aynı kontrol iş mantığı seviyesinde tekrarlanıyor.
- **Soft delete.** Bakım kaydı ya da vana silindiğinde veri fiziksel olarak kaybolmuyor —
  denetim izi (audit trail) korunuyor, bu tip sistemlerde geriye dönük sorgulanabilirlik şart.
## Yol Haritası
 
- [ ] Bakım tarihi yaklaşan vanalar için e-posta hatırlatma
- [ ] Tesis bazlı bakım maliyeti raporu (PDF export)
- [ ] REST API katmanı (mobil uygulama için)
- [ ] Unit test kapsamının artırılması (Service katmanı öncelikli)
---
 
## Lisans
 
MIT
