package com.example.donanim_ussu.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "konular")
@Getter
@Setter
@NoArgsConstructor
public class Konu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "baslik", nullable = false, length = 200)
    private String baslik;

    @Column(name = "icerik", nullable = false, columnDefinition = "TEXT")
    private String icerik;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kullanici_id", nullable = false)
    private Kullanici kullanici;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kategori_id", nullable = false)
    private Kategori kategori;

    @Column(name = "gizli", nullable = false, columnDefinition = "bit default 0")
    private boolean gizli;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "konu_ekleri", joinColumns = @JoinColumn(name = "konu_id"))
    @Column(name = "adres", length = 1000)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<String> ekler = new ArrayList<>();

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    @Column(name = "guncelleme_tarihi")
    private LocalDateTime guncellemeTarihi;

    @PrePersist
    void olusturmadanOnce() {
        olusturmaTarihi = LocalDateTime.now();
    }

    @PreUpdate
    void guncellemedenOnce() {
        guncellemeTarihi = LocalDateTime.now();
    }
}
