package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.Kullanici;
import com.example.donanim_ussu.guvenlik.JwtUtil;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.KullaniciRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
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

    // Kullanıcı adı başına üst üste 5 hatalı denemeden sonra 5 dakika giriş kapalı
    private final Map<String, Integer> hataliDeneme = new ConcurrentHashMap<>();
    private final Map<String, Instant> kilitliKadar = new ConcurrentHashMap<>();

    public String giris(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kullanici adi ve sifre gerekli");
        }
        Instant kilit = kilitliKadar.get(kullaniciAdi);
        if (kilit != null && Instant.now().isBefore(kilit)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Cok fazla hatali deneme, 5 dakika sonra tekrar dene");
        }
        Kullanici kullanici = repository.findByKullaniciAdi(kullaniciAdi).orElse(null);
        if (kullanici == null || !kullanici.getSifreHash().equals(hashle(sifre))) {
            if (hataliDeneme.merge(kullaniciAdi, 1, Integer::sum) >= 5) {
                hataliDeneme.remove(kullaniciAdi);
                kilitliKadar.put(kullaniciAdi, Instant.now().plusSeconds(300));
            }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali");
        }
        hataliDeneme.remove(kullaniciAdi);
        kilitliKadar.remove(kullaniciAdi);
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
        if (dilFiltresi.yasakliKelime(biyografi) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Biyografide uygunsuz kelime var");
        }
        Kullanici ben = yetkiKontrol.girisYapan();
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

    public Kullanici guncelle(Long id, Kullanici yeni) {
        Kullanici kullanici = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanici bulunamadi"));
        yetkiKontrol.sahibiVeyaYetkili(kullanici);
        kullaniciAdiDenetle(yeni.getKullaniciAdi());
        kullanici.setKullaniciAdi(yeni.getKullaniciAdi());
        kullanici.setEposta(yeni.getEposta());
        kullanici.setSifreHash(hashle(yeni.getSifreHash()));
        kullanici.setRol(yeni.getRol());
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
