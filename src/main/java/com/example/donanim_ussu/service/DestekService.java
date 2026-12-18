package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.DestekMesaji;
import com.example.donanim_ussu.entity.DestekTalebi;
import com.example.donanim_ussu.entity.DestekTalebi.Durum;
import com.example.donanim_ussu.entity.Kullanici;
import com.example.donanim_ussu.entity.Rol;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.DestekMesajiRepository;
import com.example.donanim_ussu.repository.DestekTalebiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DestekService {

    private final DestekTalebiRepository repository;
    private final DestekMesajiRepository mesajRepository;
    private final YetkiKontrol yetkiKontrol;
    private final DilFiltresi dilFiltresi;

    public DestekService(DestekTalebiRepository repository, DestekMesajiRepository mesajRepository,
                         YetkiKontrol yetkiKontrol, DilFiltresi dilFiltresi) {
        this.repository = repository;
        this.mesajRepository = mesajRepository;
        this.yetkiKontrol = yetkiKontrol;
        this.dilFiltresi = dilFiltresi;
    }

    public DestekTalebi ac(String baslik, String mesaj) {
        if (baslik == null || baslik.isBlank() || mesaj == null || mesaj.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Baslik ve mesaj gerekli");
        }
        Kullanici ben = yetkiKontrol.girisYapan();
        // Adminlerin yazdıkları dil filtresinden geçmez
        if (ben.getRol() != Rol.ADMIN
                && (dilFiltresi.yasakliKelime(baslik) != null || dilFiltresi.yasakliKelime(mesaj) != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Talepte uygunsuz kelime var");
        }
        DestekTalebi talep = new DestekTalebi();
        talep.setBaslik(baslik);
        talep.setMesaj(mesaj);
        talep.setKullanici(ben);
        return repository.save(talep);
    }

    public List<DestekTalebi> benimkiler() {
        return repository.kullanicininTalepleri(yetkiKontrol.girisYapan().getId());
    }

    public List<DestekTalebi> tumu() {
        yetkiKontrol.yetkiliMi();
        return repository.tumTalepler();
    }

    // Açık talebi moderatör üstlenir
    public void ustlen(Long id) {
        yetkiKontrol.yetkiliMi();
        DestekTalebi talep = repository.findById(id).orElseThrow();
        if (talep.getDurum() != Durum.ACIK) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Talep zaten ustlenilmis");
        }
        talep.setIlgilenen(yetkiKontrol.girisYapan());
        talep.setDurum(Durum.ILGILENILIYOR);
        repository.save(talep);
    }

    // Sohbeti sadece talebi açan kişi ve moderatörler görebilir
    public List<DestekMesaji> mesajlar(Long id) {
        DestekTalebi talep = repository.findById(id).orElseThrow();
        if (!yetkiKontrol.gorebilir(talep.getKullanici())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu talebi goremezsin");
        }
        return mesajRepository.talebinMesajlari(id);
    }

    // Talep kapanmadıysa talebi açan kişi ya da üstlenen moderatör mesaj yazabilir
    public void mesajGonder(Long id, String metin) {
        if (metin == null || metin.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesaj bos olamaz");
        }
        DestekTalebi talep = repository.findById(id).orElseThrow();
        Kullanici ben = yetkiKontrol.girisYapan();
        boolean sahibi = talep.getKullanici().getId().equals(ben.getId());
        boolean ilgilenen = talep.getIlgilenen() != null && talep.getIlgilenen().getId().equals(ben.getId());
        if (talep.getDurum() == Durum.KAPALI || (!sahibi && !ilgilenen)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu talebe mesaj yazamazsin");
        }
        DestekMesaji mesaj = new DestekMesaji();
        mesaj.setTalep(talep);
        mesaj.setGonderen(ben);
        mesaj.setMetin(metin);
        mesajRepository.save(mesaj);
    }

    // Üstlenen moderatör sohbeti kapatır
    public void kapat(Long id) {
        DestekTalebi talep = repository.findById(id).orElseThrow();
        if (talep.getIlgilenen() == null || !talep.getIlgilenen().getId().equals(yetkiKontrol.girisYapan().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu talep sende degil");
        }
        talep.setDurum(Durum.KAPALI);
        repository.save(talep);
    }
}
