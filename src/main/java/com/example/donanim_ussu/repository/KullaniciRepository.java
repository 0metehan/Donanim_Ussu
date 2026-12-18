package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    @Query("select k from Kullanici k where k.kullaniciAdi = :kullaniciAdi")
    Optional<Kullanici> kullaniciAdinaGore(@Param("kullaniciAdi") String kullaniciAdi);

    // Bu kullanıcı adını id'si verilen kişi dışında biri kullanıyor mu?
    @Query("""
            select case when count(k) > 0 then true else false end from Kullanici k
            where k.kullaniciAdi = :kullaniciAdi and k.id <> :id
            """)
    boolean kullaniciAdiBaskasindaVarMi(@Param("kullaniciAdi") String kullaniciAdi, @Param("id") Long id);

    // Bu e-postayı id'si verilen kişi dışında biri kullanıyor mu?
    @Query("""
            select case when count(k) > 0 then true else false end from Kullanici k
            where k.eposta = :eposta and k.id <> :id
            """)
    boolean epostaBaskasindaVarMi(@Param("eposta") String eposta, @Param("id") Long id);
}
