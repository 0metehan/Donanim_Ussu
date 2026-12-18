package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Konu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KonuRepository extends JpaRepository<Konu, Long> {

    @Override
    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "kategori"})
    List<Konu> findAll();

    @Override
    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "kategori"})
    Optional<Konu> findById(Long id);

    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "kategori"})
    List<Konu> findByKategoriIdOrderByOlusturmaTarihiDesc(Long kategoriId);

    // Aranan kelime başlıkta, içerikte ya da gizlenmemiş bir yorumunda geçen konular
    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "kategori"})
    @Query("""
            select k from Konu k
            where k.baslik like concat('%', :aranan, '%')
               or k.icerik like concat('%', :aranan, '%')
               or exists (select y from Yorum y where y.konu = k and y.gizli = false
                          and y.icerik like concat('%', :aranan, '%'))
            order by k.olusturmaTarihi desc
            """)
    List<Konu> ara(@Param("aranan") String aranan);
}
