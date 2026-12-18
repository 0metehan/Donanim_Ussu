import { Service, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Degerlendirme, DestekMesaji, DestekTalebi, Kategori, Konu, Kullanici, Rapor, Yorum } from '../models/modeller';

@Service()
export class Forum {
  private readonly http = inject(HttpClient);

  kategoriler(): Observable<Kategori[]> {
    return this.http.get<Kategori[]>('/api/Kategori');
  }

  konular(kategoriId?: number, ara?: string): Observable<Konu[]> {
    const params: Record<string, string | number> = {};
    if (kategoriId) params['kategoriId'] = kategoriId;
    if (ara) params['ara'] = ara;
    return this.http.get<Konu[]>('/api/Konu', { params });
  }

  konuEkle(baslik: string, icerik: string, kategoriId: number, ekler: string[]): Observable<Konu> {
    return this.http.post<Konu>('/api/Konu', { baslik, icerik, kategori: { id: kategoriId }, ekler });
  }

  konu(id: number): Observable<Konu> {
    return this.http.get<Konu>(`/api/Konu/${id}`);
  }

  konuGuncelle(konu: Konu, baslik: string, icerik: string, ekler: string[]): Observable<void> {
    return this.http.put<void>(`/api/Konu/${konu.id}`, {
      baslik,
      icerik,
      ekler,
      kategori: { id: konu.kategori.id },
    });
  }

  konuSil(id: number): Observable<void> {
    return this.http.delete<void>(`/api/Konu/${id}`);
  }

  yorumlar(konuId: number): Observable<Yorum[]> {
    return this.http.get<Yorum[]>('/api/Yorum', { params: { konuId } });
  }

  yorumEkle(konuId: number, icerik: string, ekler: string[]): Observable<Yorum> {
    return this.http.post<Yorum>('/api/Yorum', { icerik, ekler, konu: { id: konuId } });
  }

  yorumGuncelle(id: number, icerik: string, ekler: string[]): Observable<void> {
    return this.http.put<void>(`/api/Yorum/${id}`, { icerik, ekler });
  }

  dosyaYukle(dosya: File): Observable<{ adres: string }> {
    const form = new FormData();
    form.append('dosya', dosya);
    return this.http.post<{ adres: string }>('/api/Dosya', form);
  }

  yorumSil(id: number): Observable<void> {
    return this.http.delete<void>(`/api/Yorum/${id}`);
  }

  puanlar(konuId: number): Observable<Degerlendirme[]> {
    return this.http.get<Degerlendirme[]>('/api/Degerlendirme', { params: { konuId } });
  }

  puanla(puan: number, hedef: { konuId?: number; yorumId?: number }): Observable<void> {
    return this.http.post<void>('/api/Degerlendirme', {
      puan,
      konu: hedef.konuId ? { id: hedef.konuId } : null,
      yorum: hedef.yorumId ? { id: hedef.yorumId } : null,
    });
  }

  raporla(sebep: string, hedef: { konuId?: number; yorumId?: number }): Observable<void> {
    return this.http.post<void>('/api/Rapor', {
      sebep,
      konu: hedef.konuId ? { id: hedef.konuId } : null,
      yorum: hedef.yorumId ? { id: hedef.yorumId } : null,
    });
  }

  raporlar(): Observable<Rapor[]> {
    return this.http.get<Rapor[]>('/api/Rapor');
  }

  uyar(raporId: number): Observable<Kullanici> {
    return this.http.post<Kullanici>(`/api/Rapor/${raporId}/uyar`, {});
  }

  kullanici(id: number): Observable<Kullanici> {
    return this.http.get<Kullanici>(`/api/Kullanici/${id}`);
  }

  kullaniciYorumlari(kullaniciId: number): Observable<Yorum[]> {
    return this.http.get<Yorum[]>('/api/Yorum', { params: { kullaniciId } });
  }

  kullaniciPuanlari(kullaniciId: number): Observable<Degerlendirme[]> {
    return this.http.get<Degerlendirme[]>('/api/Degerlendirme', { params: { kullaniciId } });
  }

  tumKullanicilar(): Observable<Kullanici[]> {
    return this.http.get<Kullanici[]>('/api/Kullanici');
  }

  tumYorumlar(): Observable<Yorum[]> {
    return this.http.get<Yorum[]>('/api/Yorum');
  }

  tumPuanlar(): Observable<Degerlendirme[]> {
    return this.http.get<Degerlendirme[]>('/api/Degerlendirme');
  }

  biyografiGuncelle(biyografi: string): Observable<Kullanici> {
    return this.http.put<Kullanici>('/api/Kullanici/biyografi', { biyografi });
  }

  kullaniciSil(id: number): Observable<void> {
    return this.http.delete<void>(`/api/Kullanici/${id}`);
  }

  bilgileriGuncelle(bilgiler: {
    kullaniciAdi: string;
    eposta: string;
    mevcutSifre: string;
    yeniSifre: string;
  }): Observable<{ token: string }> {
    return this.http.put<{ token: string }>('/api/Kullanici/bilgiler', bilgiler);
  }

  avatarGuncelle(avatar: string): Observable<Kullanici> {
    return this.http.put<Kullanici>('/api/Kullanici/avatar', { avatar });
  }

  raporKapat(id: number): Observable<void> {
    return this.http.delete<void>(`/api/Rapor/${id}`);
  }

  destekAc(baslik: string, mesaj: string): Observable<DestekTalebi> {
    return this.http.post<DestekTalebi>('/api/Destek', { baslik, mesaj });
  }

  destekTaleplerim(): Observable<DestekTalebi[]> {
    return this.http.get<DestekTalebi[]>('/api/Destek/benim');
  }

  destekTalepleri(): Observable<DestekTalebi[]> {
    return this.http.get<DestekTalebi[]>('/api/Destek');
  }

  destekUstlen(id: number): Observable<void> {
    return this.http.post<void>(`/api/Destek/${id}/ustlen`, {});
  }

  destekMesajlari(id: number): Observable<DestekMesaji[]> {
    return this.http.get<DestekMesaji[]>(`/api/Destek/${id}/mesajlar`);
  }

  destekMesajGonder(id: number, metin: string): Observable<void> {
    return this.http.post<void>(`/api/Destek/${id}/mesaj`, { metin });
  }

  destekKapat(id: number): Observable<void> {
    return this.http.post<void>(`/api/Destek/${id}/kapat`, {});
  }
}
