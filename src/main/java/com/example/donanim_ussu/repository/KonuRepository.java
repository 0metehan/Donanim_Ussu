package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Konu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KonuRepository extends JpaRepository<Konu, Long> {

    // "join fetch": konuyu yazan kullanıcı ve kategorisi aynı sorguda gelir
    @Query("""
            select k from Konu k
            join fetch k.kullanici
            join fetch k.kategori
            """)
    List<Konu> tumKonular();

    @Query("""
            select k from Konu k
            join fetch k.kullanici
            join fetch k.kategori
            where k.id = :id
            """)
    Optional<Konu> getir(@Param("id") Long id);

    @Query("""
            select k from Konu k
            join fetch k.kullanici
            join fetch k.kategori
            where k.kategori.id = :kategoriId
            order by k.olusturmaTarihi desc
            """)
    List<Konu> kategorininKonulari(@Param("kategoriId") Long kategoriId);

    // Aranan kelime başlıkta, içerikte ya da gizlenmemiş bir yorumunda geçen konular
    @Query("""
            select k from Konu k
            join fetch k.kullanici
            join fetch k.kategori
            where k.baslik like concat('%', :aranan, '%')
               or k.icerik like concat('%', :aranan, '%')
               or exists (select y from Yorum y where y.konu = k and y.gizli = false
                          and y.icerik like concat('%', :aranan, '%'))
            order by k.olusturmaTarihi desc
            """)
    List<Konu> ara(@Param("aranan") String aranan);
}
