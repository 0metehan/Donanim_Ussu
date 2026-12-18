package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.DestekTalebi;
import com.example.donanim_ussu.entity.DestekTalebi.Durum;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.DestekTalebiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DestekService {

    private final DestekTalebiRepository repository;
    private final YetkiKontrol yetkiKontrol;
    private final DilFiltresi dilFiltresi;

    public DestekService(DestekTalebiRepository repository, YetkiKontrol yetkiKontrol, DilFiltresi dilFiltresi) {
        this.repository = repository;
        this.yetkiKontrol = yetkiKontrol;
        this.dilFiltresi = dilFiltresi;
    }

    public DestekTalebi ac(String baslik, String mesaj) {
        if (baslik == null || baslik.isBlank() || mesaj == null || mesaj.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Baslik ve mesaj gerekli");
        }
        if (dilFiltresi.yasakliKelime(baslik) != null || dilFiltresi.yasakliKelime(mesaj) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Talepte uygunsuz kelime var");
        }
        DestekTalebi talep = new DestekTalebi();
        talep.setBaslik(baslik);
        talep.setMesaj(mesaj);
        talep.setKullanici(yetkiKontrol.girisYapan());
        return repository.save(talep);
    }

    public List<DestekTalebi> benimkiler() {
        return repository.findByKullaniciIdOrderByOlusturmaTarihiDesc(yetkiKontrol.girisYapan().getId());
    }

    public List<DestekTalebi> tumu() {
        yetkiKontrol.yetkiliMi();
        return repository.findAllByOrderByOlusturmaTarihiDesc();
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

    // Üstlenen moderatör cevap yazıp kapatır
    public void kapat(Long id, String cevap) {
        DestekTalebi talep = repository.findById(id).orElseThrow();
        if (talep.getIlgilenen() == null || !talep.getIlgilenen().getId().equals(yetkiKontrol.girisYapan().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu talep sende degil");
        }
        talep.setCevap(cevap);
        talep.setDurum(Durum.KAPALI);
        repository.save(talep);
    }
}
