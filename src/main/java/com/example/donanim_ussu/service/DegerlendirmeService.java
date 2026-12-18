package com.example.donanim_ussu.service;

import com.example.donanim_ussu.entity.Degerlendirme;
import com.example.donanim_ussu.entity.Konu;
import com.example.donanim_ussu.entity.Kullanici;
import com.example.donanim_ussu.entity.Yorum;
import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import com.example.donanim_ussu.repository.DegerlendirmeRepository;
import com.example.donanim_ussu.repository.KonuRepository;
import com.example.donanim_ussu.repository.YorumRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DegerlendirmeService {

    private final DegerlendirmeRepository repository;
    private final KonuRepository konuRepository;
    private final YorumRepository yorumRepository;
    private final YetkiKontrol yetkiKontrol;

    public DegerlendirmeService(DegerlendirmeRepository repository, KonuRepository konuRepository,
                                YorumRepository yorumRepository, YetkiKontrol yetkiKontrol) {
        this.repository = repository;
        this.konuRepository = konuRepository;
        this.yorumRepository = yorumRepository;
        this.yetkiKontrol = yetkiKontrol;
    }

    public List<Degerlendirme> tumu() {
        return repository.tumPuanlar();
    }

    public List<Degerlendirme> kullaniciIcin(Long kullaniciId) {
        return repository.kullanicininAldigiPuanlar(kullaniciId);
    }

    public List<Degerlendirme> konuIcin(Long konuId) {
        return repository.konununTumPuanlari(konuId);
    }

    public void puanla(Degerlendirme gelen) {
        Kullanici ben = yetkiKontrol.girisYapan();
        if (gelen.getPuan() < 1 || gelen.getPuan() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Puan 1 ile 5 arasinda olmali");
        }
        if ((gelen.getKonu() == null) == (gelen.getYorum() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bir konu ya da yorum puanlanmali");
        }
        // Puanlanan içeriğin sahibini bul; kişi kendi içeriğini puanlayamaz
        Kullanici sahip = gelen.getKonu() != null
                ? konuRepository.getir(gelen.getKonu().getId()).map(Konu::getKullanici).orElse(null)
                : yorumRepository.getir(gelen.getYorum().getId()).map(Yorum::getKullanici).orElse(null);
        if (sahip == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Puanlanacak icerik bulunamadi");
        }
        if (sahip.getId().equals(ben.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Kendi icerigini puanlayamazsin");
        }
        // Silinen kullanıcıların içerikleri puanlanamaz (silinince adı "Silinen kullanıcı #id" olur)
        if (sahip.getKullaniciAdi().startsWith("Silinen kullanıcı")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Silinen kullanicinin icerigi puanlanamaz");
        }
        // Gelen id'ye güvenilmez: kişinin önceki puanı varsa o güncellenir, yoksa yeni kayıt açılır
        gelen.setId(null);
        Degerlendirme d = gelen.getKonu() != null
                ? repository.kullanicininKonuPuani(ben.getId(), gelen.getKonu().getId()).orElse(gelen)
                : repository.kullanicininYorumPuani(ben.getId(), gelen.getYorum().getId()).orElse(gelen);
        d.setKullanici(ben);
        d.setPuan(gelen.getPuan());
        repository.save(d);
    }
}
