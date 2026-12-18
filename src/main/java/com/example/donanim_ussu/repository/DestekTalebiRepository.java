package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.DestekTalebi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DestekTalebiRepository extends JpaRepository<DestekTalebi, Long> {

    // "join fetch": talebi açan ve ilgilenen kullanıcı aynı sorguda gelir (ilgilenen boş olabilir, o yüzden left)
    @Query("""
            select d from DestekTalebi d
            join fetch d.kullanici
            left join fetch d.ilgilenen
            order by d.olusturmaTarihi desc
            """)
    List<DestekTalebi> tumTalepler();

    @Query("""
            select d from DestekTalebi d
            join fetch d.kullanici
            left join fetch d.ilgilenen
            where d.kullanici.id = :kullaniciId
            order by d.olusturmaTarihi desc
            """)
    List<DestekTalebi> kullanicininTalepleri(@Param("kullaniciId") Long kullaniciId);
}
