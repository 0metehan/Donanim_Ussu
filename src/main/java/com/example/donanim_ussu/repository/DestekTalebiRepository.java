package com.example.donanim_ussu.repository;

import com.example.donanim_ussu.entity.DestekTalebi;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DestekTalebiRepository extends JpaRepository<DestekTalebi, Long> {

    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "ilgilenen"})
    List<DestekTalebi> findAllByOrderByOlusturmaTarihiDesc();

    @EntityGraph(type = EntityGraph.EntityGraphType.LOAD, attributePaths = {"kullanici", "ilgilenen"})
    List<DestekTalebi> findByKullaniciIdOrderByOlusturmaTarihiDesc(Long kullaniciId);
}
