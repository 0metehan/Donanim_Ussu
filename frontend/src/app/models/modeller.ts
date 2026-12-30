export type Rol = 'KULLANICI' | 'MODERATOR' | 'ADMIN';

export interface Kategori {
  id: number;
  ad: string;
  aciklama?: string;
}

export interface Kullanici {
  id: number;
  kullaniciAdi: string;
  eposta?: string;
  rol?: Rol;
  uyariSayisi?: number;
  banli?: boolean;
  biyografi?: string;
  avatar?: string;
  olusturmaTarihi?: string;
}

// Seçilebilen hazır profil fotoğrafları.
// Fotoğrafı frontend/public/avatarlar/ klasörüne koy, dosya adını buraya ekle. Örn: 'islemci.png'
// (Sadece harf, rakam, - ve _ içeren adlar; uzantı png, jpg, jpeg, webp, svg ya da gif olmalı.)
export const AVATARLAR: string[] = [
  'pro1.svg',
  'islemci.svg',
  'ekran-karti.svg',
  'ram.svg',
  'klavye.svg',
  'fare.svg',
  'kulaklik.svg',
];

// Avatar dosya adını tarayıcıdaki adrese çevirir; avatar yoksa undefined döner (ikon gösterilir)
export function avatarAdresi(avatar?: string | null): string | undefined {
  return avatar ? `/avatarlar/${avatar}` : undefined;
}

export interface Yorum {
  id: number;
  icerik: string;
  kullanici: Kullanici;
  olusturmaTarihi: string;
  konu?: Konu;
  gizli?: boolean;
  ekler?: string[];
}

export interface Degerlendirme {
  id: number;
  puan: number;
  kullanici: Kullanici;
  konu: Konu | null;
  yorum: Yorum | null;
}

export interface Rapor {
  id: number;
  sebep: string;
  olusturmaTarihi: string;
  kullanici: Kullanici;
  konu: Konu | null;
  yorum: (Yorum & { konu: Konu }) | null;
}

export interface Konu {
  id: number;
  baslik: string;
  icerik: string;
  kullanici: Kullanici;
  kategori: Kategori;
  olusturmaTarihi: string;
  guncellemeTarihi?: string;
  gizli?: boolean;
  ekler?: string[];
}

// Ek adresinin uzantısına bakıp fotoğraf mı, video mu, yoksa düz link mi olduğunu söyler
export function ekTuru(adres: string): 'resim' | 'video' | 'link' {
  const uzanti = adres.split(/[?#]/)[0].split('.').pop()?.toLowerCase() ?? '';
  if (['jpg', 'jpeg', 'png', 'gif', 'webp'].includes(uzanti)) return 'resim';
  if (['mp4', 'webm', 'mov'].includes(uzanti)) return 'video';
  return 'link';
}

export type DestekDurumu = 'ACIK' | 'ILGILENILIYOR' | 'KAPALI';

export interface DestekTalebi {
  id: number;
  baslik: string;
  mesaj: string;
  kullanici: Kullanici;
  ilgilenen: Kullanici | null;
  durum: DestekDurumu;
  olusturmaTarihi: string;
}

export interface DestekMesaji {
  id: number;
  gonderen: Kullanici;
  metin: string;
  tarih: string;
}

export const DESTEK_DURUMLARI: Record<string, string> = {
  ACIK: 'Açık',
  ILGILENILIYOR: 'İlgileniliyor',
  KAPALI: 'Kapandı',
};

export const RANKLAR = [
  { ad: 'Çaylak', simge: 'pi-user', min: 0 },
  { ad: 'Üye', simge: 'pi-check-circle', min: 10 },
  { ad: 'Deneyimli', simge: 'pi-star-fill', min: 30 },
  { ad: 'Uzman', simge: 'pi-bolt', min: 60 },
  { ad: 'Usta', simge: 'pi-crown', min: 100 },
];

export function rankAdi(puan: number): string {
  return [...RANKLAR].reverse().find((r) => puan >= r.min)!.ad;
}
