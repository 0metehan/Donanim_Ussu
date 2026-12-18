package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.DestekMesaji;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DestekMesajiRepository extends JpaRepository<DestekMesaji, Long> {

    // Talebin mesajları eskiden yeniye; gönderen kullanıcı aynı sorguda gelir
    @Query("""
            select m from DestekMesaji m
            join fetch m.gonderen
            where m.talep.id = :talepId
            order by m.tarih asc
            """)
    List<DestekMesaji> talebinMesajlari(@Param("talepId") Long talepId);
}
