# Donanım Üssü

Bilgisayar donanımı üzerine soru sorulan, cevap yazılan ve içeriklerin puanlandığı bir forum sitesi. İnternet Programlama dersi projesi olarak geliştirilmiştir.

## Özellikler

- **Konu ve yorum:** Ekleme, düzenleme, silme; fotoğraf ve video ekleme
- **Kategoriler ve arama:** Konuları kategoriye göre listeleme, kelimeyle arama, popüler ve cevapsız konular
- **Puanlama ve rank:** İçeriklere 1-5 yıldız verme; yorum sayısı ve alınan yıldızlara göre Çaylak, Üye, Deneyimli, Uzman ve Usta rankları
- **Profil:** Avatar, biyografi ve hesap bilgilerini değiştirme
- **Raporlama:** Uygunsuz içeriği bildirme; 3 uyarı alan kullanıcı banlanır
- **Dil filtresi:** Uygunsuz kelime içeren konu ve yorumlar gizlenip incelemeye alınır
- **Destek talepleri:** Kullanıcı ile yetkili arasında sohbet şeklinde destek
- **Arayüz:** Telefon ve bilgisayar uyumlu, açık ve koyu tema

## Kullanıcı rolleri

| Rol | Yapabildikleri |
|---|---|
| Ziyaretçi | Konuları, yorumları ve profilleri görür, arama yapar |
| Kullanıcı | Konu açar, yorum yazar, puan verir, rapor ve destek talebi gönderir, kendi içeriğini yönetir |
| Moderatör | Raporları ve destek taleplerini yönetir, kullanıcıların içeriklerini düzenler ve siler |
| Admin | Moderatörün yetkilerine ek olarak kategorileri yönetir (API üzerinden) |

## Kullanılan teknolojiler

| Katman | Teknoloji |
|---|---|
| Frontend | Angular 22, TypeScript, PrimeNG 22, SCSS |
| Backend | Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA (Hibernate) |
| Veritabanı | MySQL |
| Kimlik doğrulama | JWT (jjwt) |
| Derleme araçları | Maven, npm |

## Kurulum

### Gerekenler

- Java 21
- Node.js 22.22.3 veya üstü bir 22 sürümü (ya da 24.15 ve üstü bir 24 sürümü)
- Çalışan bir MySQL sunucusu
- Git

Maven'ı ayrıca kurmak gerekmez, projedeki `mvnw` dosyası onu indirir.

### 1. Projeyi indir

```bash
git clone https://github.com/0metehan/Donanim_Ussu.git
cd Donanim_Ussu
```

### 2. Veritabanı bilgilerini yaz

`src/main/resources` klasöründeki `application-local.properties.example` dosyasını aynı klasöre `application-local.properties` adıyla kopyala ve şunları doldur:

| Ayar | Açıklama |
|---|---|
| `spring.datasource.username` | MySQL kullanıcı adı |
| `spring.datasource.password` | MySQL şifresi |
| `jwt.anahtar` | En az 32 karakterlik rastgele bir metin |

Bu dosya `.gitignore` içindedir, GitHub'a gönderilmez. `donanim_ussu` veritabanı ve tablolar ilk çalıştırmada kendiliğinden oluşur.

### 3. Backend'i başlat

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
sh mvnw spring-boot:run
```

Backend `http://localhost:8080` adresinde çalışır.

### 4. Frontend'i başlat

Yeni bir terminalde:

```bash
cd frontend
npm install
npm start
```

Site `http://localhost` adresinde açılır. 80 portu doluysa ya da izin hatası alırsan başka bir portla başlat ve `http://localhost:4200` adresini aç:

```bash
npm start -- --port 4200
```

### 5. İlk kategorileri ve admini ekle

Yeni kurulumda kategori yoktur ve kategorisiz konu açılamaz. Siteden kayıt olduktan sonra MySQL'de şunu çalıştır, `kullanici_adin` yerine kendi kullanıcı adını yaz:

```sql
USE donanim_ussu;

INSERT INTO kategoriler (ad, aciklama) VALUES
  ('Ekran Kartları', 'Ekran kartı soruları'),
  ('İşlemciler', 'İşlemci soruları'),
  ('Diğer', 'Diğer konular');

UPDATE kullanicilar SET rol = 'ADMIN' WHERE kullanici_adi = 'kullanici_adin';
```

### İsteğe bağlı: donanimussu.test adresi

Siteyi kendi bilgisayarında `http://donanimussu.test` adresiyle açmak için `hosts` dosyasına (Windows'ta `C:\Windows\System32\drivers\etc\hosts`) yönetici olarak şu satırı ekle:

```
127.0.0.1 donanimussu.test
```

## Proje yapısı

```
Donanim_Ussu/
├── src/main/java/com/example/donanim_ussu/
│   ├── controller/    API adresleri
│   ├── service/       İş kuralları
│   ├── repository/    Veritabanı sorguları (JPQL)
│   ├── entity/        Veritabanı tabloları
│   └── guvenlik/      JWT ve yetki kontrolü
├── src/main/resources/    Ayarlar ve yasaklı kelime listesi
└── frontend/src/app/
    ├── pages/         Sayfalar
    ├── layout/        Üst menü, pencereler ve ortak bileşenler
    ├── services/      Backend ile iletişim
    └── models/        Veri tipleri
```

İstek akışı: **Angular → Controller → Service → Repository → MySQL**

## API

Backend adresleri aşağıdadır. Frontend bunları başına `/api` ekleyerek çağırır, geliştirme sunucusu `/api` kısmını silip isteği backend'e iletir. Veriler JSON olarak gönderilir, dosya yükleme `multipart/form-data` kullanır.

| Adres | Metotlar | İşlev |
|---|---|---|
| `/Kullanici` | GET, POST, PUT, DELETE | Kayıt, profil ve hesap işlemleri |
| `/Kullanici/giris` | POST | Giriş yapar, token döner |
| `/Kategori` | GET, POST, PUT, DELETE | Kategoriler |
| `/Konu` | GET, POST, PUT, DELETE | Konular |
| `/Yorum` | GET, POST, PUT, DELETE | Yorumlar |
| `/Degerlendirme` | GET, POST | Yıldız puanları |
| `/Rapor` | GET, POST, DELETE | İçerik raporları |
| `/Destek` | GET, POST | Destek talepleri ve mesajları |
| `/Dosya` | GET, POST | Fotoğraf ve video |

Kayıt ve giriş dışındaki ekleme, güncelleme ve silme işlemleri token ister:

```
Authorization: Bearer <token>
```

## Geliştirenler

- [0metehan](https://github.com/0metehan)
- [ahmet-tat](https://github.com/ahmet-tat)
