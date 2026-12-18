package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Rapor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RaporRepository extends JpaRepository<Rapor, Long> {

    // Rapor ya bir konuya ya da bir yoruma aittir; ikisi de boş olabildiği için "left join fetch".
    // Raporlayan, konu/yorum, yazanları, kategorisi ve yorumun konusu aynı sorguda gelir.
    @Query("""
            select r from Rapor r
            join fetch r.kullanici
            left join fetch r.konu k
            left join fetch k.kullanici
            left join fetch k.kategori
            left join fetch r.yorum y
            left join fetch y.kullanici
            left join fetch y.konu yk
            left join fetch yk.kullanici
            left join fetch yk.kategori
            order by r.olusturmaTarihi desc
            """)
    List<Rapor> tumRaporlar();
}
