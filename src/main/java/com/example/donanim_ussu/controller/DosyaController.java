package com.example.donanim_ussu.controller;

import com.example.donanim_ussu.guvenlik.YetkiKontrol;
import jakarta.persistence.EntityManager;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

// Konu ve yorumlara eklenen fotoğraf/videoları "yuklemeler" klasörüne kaydeder ve geri sunar
@RestController
@RequestMapping("/Dosya")
public class DosyaController {

    private static final Path KLASOR = Path.of("yuklemeler");
    private static final List<String> UZANTILAR = List.of("jpg", "jpeg", "png", "gif", "webp", "mp4", "webm", "mov");
    private static final int SAATLIK_SINIR = 20;
    private static final int EN_FAZLA_EK = 10;

    private final YetkiKontrol yetkiKontrol;
    private final EntityManager em;

    // Kullanıcı id -> son bir saatteki yükleme zamanları
    private final Map<Long, List<Instant>> yuklemeler = new ConcurrentHashMap<>();

    public DosyaController(YetkiKontrol yetkiKontrol, EntityManager em) {
        this.yetkiKontrol = yetkiKontrol;
        this.em = em;
    }

    @PostMapping
    public Map<String, String> yukle(@RequestParam MultipartFile dosya) throws IOException {
        Long kullaniciId = yetkiKontrol.girisYapan().getId();
        String ad = dosya.getOriginalFilename() == null ? "" : dosya.getOriginalFilename();
        String uzanti = ad.substring(ad.lastIndexOf('.') + 1).toLowerCase();
        if (!UZANTILAR.contains(uzanti) || !gercektenResimVeyaVideo(dosya)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sadece fotoğraf veya video yüklenebilir");
        }

        // Bir kullanıcı saatte en fazla 20 dosya yükleyebilir (diski doldurmayı engeller)
        List<Instant> zamanlar = yuklemeler.computeIfAbsent(kullaniciId, k -> new ArrayList<>());
        synchronized (zamanlar) {
            zamanlar.removeIf(z -> z.isBefore(Instant.now().minus(1, ChronoUnit.HOURS)));
            if (zamanlar.size() >= SAATLIK_SINIR) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Saatte en fazla 20 dosya yuklenebilir");
            }
            zamanlar.add(Instant.now());
        }

        String yeniAd = UUID.randomUUID() + "." + uzanti;
        Files.createDirectories(KLASOR);
        dosya.transferTo(KLASOR.resolve(yeniAd).toAbsolutePath());
        return Map.of("adres", "/api/Dosya/" + yeniAd);
    }

    @GetMapping("/{ad}")
    public ResponseEntity<FileSystemResource> getir(@PathVariable String ad) {
        if (!ad.matches("[\\w-]+\\.\\w+") || !Files.exists(KLASOR.resolve(ad))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(ad).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .body(new FileSystemResource(KLASOR.resolve(ad)));
    }

    // Her gece 04:00'te: bir günden eski olup hiçbir konu/yoruma eklenmemiş dosyaları siler
    @Scheduled(cron = "0 0 4 * * *")
    public void sahipsizleriSil() throws IOException {
        if (!Files.exists(KLASOR)) return;
        Set<Object> kullanilan = new HashSet<>(em.createNativeQuery(
                "select adres from konu_ekleri union select adres from yorum_ekleri").getResultList());
        Instant birGunOnce = Instant.now().minus(1, ChronoUnit.DAYS);
        try (Stream<Path> dosyalar = Files.list(KLASOR)) {
            for (Path yol : dosyalar.toList()) {
                boolean eski = Files.getLastModifiedTime(yol).toInstant().isBefore(birGunOnce);
                if (eski && !kullanilan.contains("/api/Dosya/" + yol.getFileName())) {
                    Files.delete(yol);
                }
            }
        }
    }

    // Uzantıya güvenmeden dosyanın ilk baytlarına bakar (jpg, png, gif, webp, mp4/mov, webm imzaları)
    private boolean gercektenResimVeyaVideo(MultipartFile dosya) throws IOException {
        byte[] b;
        try (InputStream giris = dosya.getInputStream()) {
            b = giris.readNBytes(12);
        }
        if (b.length < 12) return false;
        String metin = new String(b, StandardCharsets.ISO_8859_1);
        return (b[0] == (byte) 0xFF && b[1] == (byte) 0xD8 && b[2] == (byte) 0xFF)       // jpg
                || metin.startsWith("\u0089PNG")                                              // png
                || metin.startsWith("GIF8")                                                  // gif
                || (metin.startsWith("RIFF") && metin.startsWith("WEBP", 8))                 // webp
                || metin.startsWith("ftyp", 4)                                               // mp4, mov
                || (b[0] == 0x1A && b[1] == 0x45 && b[2] == (byte) 0xDF && b[3] == (byte) 0xA3); // webm
    }

    // Eklerde sadece buraya yüklenmiş dosyalar olabilir (en fazla 10 tane);
    // dış site adresleri kabul edilmez, linkler metne yazılır
    public static void ekleriDenetle(List<String> ekler) {
        if (ekler.size() > EN_FAZLA_EK) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "En fazla 10 ek eklenebilir");
        }
        for (String ek : ekler) {
            if (!ek.matches("/api/Dosya/[\\w-]+\\.\\w+")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz ek: " + ek);
            }
        }
    }
}
