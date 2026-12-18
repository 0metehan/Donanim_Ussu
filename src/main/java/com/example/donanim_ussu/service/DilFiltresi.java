package com.example.donanim_ussu.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DilFiltresi {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private final Set<String> yasakli;

    public DilFiltresi() throws IOException {
        String dosya = new String(new ClassPathResource("yasakli-kelimeler.txt")
                .getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        yasakli = dosya.lines().map(s -> s.trim().toLowerCase(TR))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    // Metindeki kelimelerden biri yasaklı bir kelimeyle başlıyorsa o yasaklı kelimeyi döndürür; yoksa null.
    // Linklerde sadece site adı kontrol edilir (https://SITEADI.com/...), sonrasındaki yol ve kodlar kontrol dışıdır.
    public String yasakliKelime(String metin) {
        if (metin == null) return null;
        String linksiz = metin.replaceAll("(?i)(https?://|www\\.)([^/\\s]*)\\S*", " $2 ");
        for (String kelime : linksiz.toLowerCase(TR).split("[^\\p{L}]+")) {
            for (String y : yasakli) {
                if (kelime.startsWith(y)) return y;
            }
        }
        return null;
    }
}
