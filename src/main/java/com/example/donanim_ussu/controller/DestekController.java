package com.example.donanim_ussu.controller;

import com.example.donanim_ussu.entity.DestekMesaji;
import com.example.donanim_ussu.entity.DestekTalebi;
import com.example.donanim_ussu.service.DestekService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/Destek")
public class DestekController {

    private final DestekService service;

    public DestekController(DestekService service) {
        this.service = service;
    }

    @PostMapping
    public DestekTalebi ac(@RequestBody Map<String, String> istek) {
        return service.ac(istek.get("baslik"), istek.get("mesaj"));
    }

    @GetMapping("/benim")
    public List<DestekTalebi> benimkiler() {
        return service.benimkiler();
    }

    @GetMapping
    public List<DestekTalebi> tumu() {
        return service.tumu();
    }

    @PostMapping("/{id}/ustlen")
    public void ustlen(@PathVariable Long id) {
        service.ustlen(id);
    }

    @GetMapping("/{id}/mesajlar")
    public List<DestekMesaji> mesajlar(@PathVariable Long id) {
        return service.mesajlar(id);
    }

    @PostMapping("/{id}/mesaj")
    public void mesajGonder(@PathVariable Long id, @RequestBody Map<String, String> istek) {
        service.mesajGonder(id, istek.get("metin"));
    }

    @PostMapping("/{id}/kapat")
    public void kapat(@PathVariable Long id) {
        service.kapat(id);
    }
}
