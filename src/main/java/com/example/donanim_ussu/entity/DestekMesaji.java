package com.example.donanim_ussu.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

// Destek talebindeki sohbetin bir mesajı
@Entity
@Table(name = "destek_mesajlari")
@Getter
@Setter
@NoArgsConstructor
public class DestekMesaji {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talep_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private DestekTalebi talep;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gonderen_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici gonderen;

    @Column(name = "metin", nullable = false, columnDefinition = "TEXT")
    private String metin;

    @Column(name = "tarih", nullable = false, updatable = false)
    private LocalDateTime tarih;

    @PrePersist
    void olusturmadanOnce() {
        tarih = LocalDateTime.now();
    }
}
