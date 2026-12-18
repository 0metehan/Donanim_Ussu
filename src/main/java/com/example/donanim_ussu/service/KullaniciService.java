package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.Kullanici;
import com.example.donanim_ussu.guvenlik.JwtUtil;
import com.example.donanim_ussu.entity.Rol;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.KullaniciRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class KullaniciService {

    private final KullaniciRepository repository;
    private final JwtUtil jwtUtil;
    private final YetkiKontrol yetkiKontrol;
    private final DilFiltresi dilFiltresi;

    public KullaniciService(KullaniciRepository repository, JwtUtil jwtUtil, YetkiKontrol yetkiKontrol,
                            DilFiltresi dilFiltresi) {
        this.repository = repository;
        this.jwtUtil = jwtUtil;
        this.yetkiKontrol = yetkiKontrol;
        this.dilFiltresi = dilFiltresi;
    }

    // Kullanıcı adı -> hatalı giriş sayısı; 5 olunca giriş kapanır, sayaçlar her 5 dakikada sıfırlanır
    private final Map<String, Integer> hataliDeneme = new ConcurrentHashMap<>();

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void denemeleriSifirla() {
        hataliDeneme.clear();
    }

    public String giris(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kullanici adi ve sifre gerekli");
        }
        if (hataliDeneme.getOrDefault(kullaniciAdi, 0) >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Cok fazla hatali deneme, biraz sonra tekrar dene");
        }
        Kullanici kullanici = repository.kullaniciAdinaGore(kullaniciAdi).orElse(null);
        if (kullanici == null || !kullanici.getSifreHash().equals(hashle(sifre))) {
            hataliDeneme.merge(kullaniciAdi, 1, Integer::sum);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali");
        }
        hataliDeneme.remove(kullaniciAdi);
        if (kullanici.isBanli()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hesabiniz banlandi");
        }
        return jwtUtil.tokenUret(kullanici.getKullaniciAdi());
    }

    public List<Kullanici> tumunuGetir() {
        return repository.findAll();
    }

    public Kullanici biyografiGuncelle(String biyografi) {
        if (biyografi != null && biyografi.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Biyografi en fazla 1000 karakter olabilir");
        }
        Kullanici ben = yetkiKontrol.girisYapan();
        // Adminlerin yazdıkları dil filtresinden geçmez
        if (ben.getRol() != Rol.ADMIN && dilFiltresi.yasakliKelime(biyografi) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Biyografide uygunsuz kelime var");
        }
        ben.setBiyografi(biyografi);
        return repository.save(ben);
    }

    // Sadece "islemci.png" gibi düz bir dosya adı kabul edilir: klasör (/) ya da başka site adresi kaydedilemez.
    // Boş gelirse avatar kaldırılır.
    public Kullanici avatarGuncelle(String avatar) {
        if (avatar != null && !avatar.isBlank() && !avatar.matches("[a-zA-Z0-9_-]+\\.(png|jpg|jpeg|webp|svg|gif)")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz avatar");
        }
        Kullanici ben = yetkiKontrol.girisYapan();
        ben.setAvatar(avatar == null || avatar.isBlank() ? null : avatar);
        return repository.save(ben);
    }

    // Mevcut şifre doğruysa sadece dolu gelen alan (ad, e-posta ya da şifre) güncellenir
    public String bilgileriGuncelle(String kullaniciAdi, String eposta, String mevcutSifre, String yeniSifre) {
        Kullanici ben = yetkiKontrol.girisYapan();
        if (mevcutSifre == null || !ben.getSifreHash().equals(hashle(mevcutSifre))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mevcut sifre hatali");
        }
        if (kullaniciAdi != null && !kullaniciAdi.isBlank()) {
            kullaniciAdiDenetle(kullaniciAdi);
            if (repository.kullaniciAdiBaskasindaVarMi(kullaniciAdi, ben.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanici adi alinmis");
            }
            ben.setKullaniciAdi(kullaniciAdi);
        }

        if (eposta != null && !eposta.isBlank()) {
            if (eposta.length() > 100 || !eposta.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz e-posta");
            }
            if (repository.epostaBaskasindaVarMi(eposta, ben.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta baska bir hesapta kayitli");
            }
            ben.setEposta(eposta);
        }

        if (yeniSifre != null && !yeniSifre.isEmpty()) {
            if (yeniSifre.length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yeni sifre en az 6 karakter olmali");
            }
            ben.setSifreHash(hashle(yeniSifre));
        }

        repository.save(ben);
        return jwtUtil.tokenUret(ben.getKullaniciAdi());
    }

    public Kullanici ben() {
        return yetkiKontrol.girisYapan();
    }

    public Optional<Kullanici> getir(Long id) {
        return repository.findById(id);
    }

    public Kullanici ekle(Kullanici kullanici) {
        kullanici.setId(null);
        kullaniciAdiDenetle(kullanici.getKullaniciAdi());
        kullanici.setSifreHash(hashle(kullanici.getSifreHash()));
        return repository.save(kullanici);
    }

    public void sil(Long id) {
        Kullanici kullanici = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanici bulunamadi"));
        yetkiKontrol.sahibiVeyaYetkili(kullanici);
        kullanici.setKullaniciAdi("Silinen kullanıcı #" + id);
        kullanici.setEposta("silinen" + id + "@silindi");
        kullanici.setSifreHash(UUID.randomUUID().toString());
        kullanici.setBiyografi(null);
        kullanici.setAvatar(null);
        kullanici.setBanli(true);
        repository.save(kullanici);
    }
    // 3-30 karakter; sadece harf, rakam, _ . - (boşluk ve # olmadığı için "Silinen kullanıcı #3" gibi adlar alınamaz)
    private void kullaniciAdiDenetle(String ad) {
        if (ad == null || !ad.matches("[\\p{L}0-9_.-]{3,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Kullanici adi 3-30 karakter olmali, sadece harf, rakam, _ . - icerebilir");
        }
        if (dilFiltresi.yasakliKelime(ad) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kullanici adinda uygunsuz kelime var");
        }
    }

    private String hashle(String sifre) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] baytlar = md.digest(sifre.getBytes(StandardCharsets.UTF_8));
            StringBuilder sonuc = new StringBuilder();
            for (byte b : baytlar) {
                sonuc.append(String.format("%02x", b));
            }
            return sonuc.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
