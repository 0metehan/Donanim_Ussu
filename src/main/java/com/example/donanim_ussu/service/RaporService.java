package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.Kullanici;
import com.example.donanim_ussu.entity.Rapor;
import com.example.donanim_ussu.entity.Rol;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.KonuRepository;
import com.example.donanim_ussu.repository.KullaniciRepository;
import com.example.donanim_ussu.repository.RaporRepository;
import com.example.donanim_ussu.repository.YorumRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RaporService {

    private final RaporRepository repository;
    private final KullaniciRepository kullaniciRepository;
    private final KonuRepository konuRepository;
    private final YorumRepository yorumRepository;
    private final YetkiKontrol yetkiKontrol;

    public RaporService(RaporRepository repository, KullaniciRepository kullaniciRepository,
                        KonuRepository konuRepository, YorumRepository yorumRepository, YetkiKontrol yetkiKontrol) {
        this.repository = repository;
        this.kullaniciRepository = kullaniciRepository;
        this.konuRepository = konuRepository;
        this.yorumRepository = yorumRepository;
        this.yetkiKontrol = yetkiKontrol;
    }

    public List<Rapor> tumunuGetir() {
        yetkiKontrol.yetkiliMi();
        return repository.tumRaporlar();
    }

    public void ekle(Rapor rapor) {
        // Rapor ya bir konuya ya da bir yoruma ait olmalı (ikisi birden ya da hiçbiri olmaz)
        if ((rapor.getKonu() == null) == (rapor.getYorum() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rapor bir konu ya da yorum icin olmali");
        }
        if (rapor.getSebep() == null || rapor.getSebep().isBlank() || rapor.getSebep().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sebep 1-500 karakter olmali");
        }
        // Adminlerin konu ve yorumları raporlanamaz
        Kullanici sahip = rapor.getKonu() != null
                ? konuRepository.getir(rapor.getKonu().getId()).orElseThrow().getKullanici()
                : yorumRepository.getir(rapor.getYorum().getId()).orElseThrow().getKullanici();
        if (sahip.getRol() == Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Adminin icerigi raporlanamaz");
        }
        rapor.setId(null);
        rapor.setKullanici(yetkiKontrol.girisYapan());
        repository.save(rapor);
    }

    @Transactional
    public void sil(Long id) {
        yetkiKontrol.yetkiliMi();
        Rapor rapor = repository.findById(id).orElseThrow();
        if (rapor.getYorum() != null) rapor.getYorum().setGizli(false);
        if (rapor.getKonu() != null) rapor.getKonu().setGizli(false);
        repository.delete(rapor);
    }

    @Transactional
    public Kullanici uyar(Long id) {
        yetkiKontrol.yetkiliMi();
        Rapor rapor = repository.findById(id).orElseThrow();
        Kullanici sahip = rapor.getYorum() != null ? rapor.getYorum().getKullanici() : rapor.getKonu().getKullanici();
        sahip.setUyariSayisi(sahip.getUyariSayisi() + 1);
        if (sahip.getUyariSayisi() >= 3) {
            sahip.setBanli(true);
        }
        kullaniciRepository.save(sahip);
        repository.delete(rapor);
        return sahip;
    }
}
