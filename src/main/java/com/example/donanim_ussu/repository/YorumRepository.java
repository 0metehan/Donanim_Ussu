package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Yorum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface YorumRepository extends JpaRepository<Yorum, Long> {

    // "join fetch": yorumu yazan, yorumun konusu, konuyu yazan ve konunun kategorisi aynı sorguda gelir
    String ILISKILER = """
            join fetch y.kullanici
            join fetch y.konu k
            join fetch k.kullanici
            join fetch k.kategori
            """;

    @Query("select y from Yorum y " + ILISKILER)
    List<Yorum> tumYorumlar();

    @Query("select y from Yorum y " + ILISKILER + " where y.id = :id")
    Optional<Yorum> getir(@Param("id") Long id);

    @Query("select y from Yorum y " + ILISKILER + " where k.id = :konuId order by y.olusturmaTarihi asc")
    List<Yorum> konununYorumlari(@Param("konuId") Long konuId);

    @Query("select y from Yorum y " + ILISKILER + " where y.kullanici.id = :kullaniciId order by y.olusturmaTarihi desc")
    List<Yorum> kullanicininYorumlari(@Param("kullaniciId") Long kullaniciId);
}
