package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.Konu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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

    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "kategori"})
    List<Konu> findByBaslikContainingOrderByOlusturmaTarihiDesc(String baslik);
}
