package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Degerlendirme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DegerlendirmeRepository extends JpaRepository<Degerlendirme, Long> {

    // Puan ya bir konuya ya da bir yoruma verilir; ikisi de boş olabildiği için "left join fetch".
    // Puanı veren, konu/yorum, yazanları, kategorisi ve yorumun konusu aynı sorguda gelir.
    String ILISKILER = """
            join fetch d.kullanici
            left join fetch d.konu k
            left join fetch k.kullanici
            left join fetch k.kategori
            left join fetch d.yorum y
            left join fetch y.kullanici
            left join fetch y.konu yk
            left join fetch yk.kullanici
            left join fetch yk.kategori
            """;

    @Query("select d from Degerlendirme d " + ILISKILER)
    List<Degerlendirme> tumPuanlar();

    // Kullanıcının bu konuya daha önce verdiği puan
    @Query("select d from Degerlendirme d where d.kullanici.id = :kullaniciId and d.konu.id = :konuId")
    Optional<Degerlendirme> kullanicininKonuPuani(@Param("kullaniciId") Long kullaniciId, @Param("konuId") Long konuId);

    // Kullanıcının bu yoruma daha önce verdiği puan
    @Query("select d from Degerlendirme d where d.kullanici.id = :kullaniciId and d.yorum.id = :yorumId")
    Optional<Degerlendirme> kullanicininYorumPuani(@Param("kullaniciId") Long kullaniciId, @Param("yorumId") Long yorumId);

    // Konuya ve konudaki yorumlara verilen tüm puanlar
    @Query("select d from Degerlendirme d " + ILISKILER + " where k.id = :konuId or yk.id = :konuId")
    List<Degerlendirme> konununTumPuanlari(@Param("konuId") Long konuId);

    // Kullanıcının konularına ve yorumlarına verilen tüm puanlar
    @Query("select d from Degerlendirme d " + ILISKILER
            + " where k.kullanici.id = :kullaniciId or y.kullanici.id = :kullaniciId")
    List<Degerlendirme> kullanicininAldigiPuanlar(@Param("kullaniciId") Long kullaniciId);
}
