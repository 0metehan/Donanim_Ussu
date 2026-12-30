import { Component, computed, effect, inject, input, linkedSignal, signal } from '@angular/core';
import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { Button } from 'primeng/button';
import { Paginator } from 'primeng/paginator';
import { KonuPenceresi } from '../../layout/konu-penceresi/konu-penceresi';
import { Degerlendirme, Konu, Kullanici, Yorum, avatarAdresi } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { Kimlik } from '../../services/kimlik';

type Sekme = 'Yeni' | 'Popüler' | 'Cevapsız';

// Kategori adına göre simge ve etiket rengi; burada olmayan kategoriler klasör simgesi alır
const GORUNUMLER: Record<string, { simge: string; renk: string }> = {
  'Ekran Kartları': { simge: 'pi-desktop', renk: 'pembe' },
  İşlemciler: { simge: 'pi-microchip', renk: 'turuncu' },
  Anakartlar: { simge: 'pi-th-large', renk: 'mor' },
  'Bellekler (RAM)': { simge: 'pi-server', renk: 'yesil' },
  'Depolama (SSD / HDD)': { simge: 'pi-database', renk: 'mavi' },
  'Güç Kaynakları (PSU)': { simge: 'pi-bolt', renk: 'turuncu' },
  Kasalar: { simge: 'pi-box', renk: 'mavi' },
  Soğutma: { simge: 'pi-sun', renk: 'yesil' },
  Monitörler: { simge: 'pi-window-maximize', renk: 'mor' },
  'Çevre Birimleri': { simge: 'pi-headphones', renk: 'pembe' },
  'Laptoplar ve Hazır Sistemler': { simge: 'pi-tablet', renk: 'mavi' },
  'Sistem Toplama': { simge: 'pi-wrench', renk: 'mor' },
  'Yazılım ve Sürücüler': { simge: 'pi-code', renk: 'yesil' },
};

const HARF_RENKLERI = ['#5b7f99', '#7d6f9f', '#a8705a', '#5f8570', '#a0647c'];

@Component({
  imports: [DatePipe, NgTemplateOutlet, RouterLink, RouterLinkActive, Button, Paginator, KonuPenceresi],
  selector: 'app-ana-sayfa',
  styleUrl: './ana-sayfa.scss',
  templateUrl: './ana-sayfa.html',
})
export class AnaSayfa {
  private readonly forum = inject(Forum);
  private readonly kimlik = inject(Kimlik);

  readonly id = input<string>();
  readonly ara = input<string>();

  protected readonly avatarAdresi = avatarAdresi;
  protected readonly sayfaBoyu = 15;
  protected readonly sekmeler: Sekme[] = ['Yeni', 'Popüler', 'Cevapsız'];
  protected readonly konuPenceresiAcik = signal(false);

  protected readonly kategoriler = toSignal(this.forum.kategoriler(), { initialValue: [] });
  private readonly kullanicilar = toSignal(this.forum.tumKullanicilar(), { initialValue: [] as Kullanici[] });
  private readonly yorumlar = toSignal(this.forum.tumYorumlar(), { initialValue: [] as Yorum[] });
  private readonly puanlar = toSignal(this.forum.tumPuanlar(), { initialValue: [] as Degerlendirme[] });
  private readonly konular = signal<Konu[]>([]);

  protected readonly sekme = signal<Sekme>('Yeni');

  // Kategori, arama ya da sekme değişince ilk sayfaya döner
  protected readonly ilk = linkedSignal({
    source: () => [this.id(), this.ara(), this.sekme()],
    computation: () => 0,
  });

  // Konular + yorum sayısı ve ortalama puan, en yeniden eskiye
  private readonly kartlar = computed(() =>
    this.konular()
      .map((konu) => {
        const puanlar = this.puanlar().filter((p) => p.konu?.id === konu.id);
        return {
          konu,
          yorum: this.yorumlar().filter((y) => y.konu?.id === konu.id).length,
          ortalama: puanlar.length ? (puanlar.reduce((t, p) => t + p.puan, 0) / puanlar.length).toFixed(1) : null,
        };
      })
      .sort((a, b) => b.konu.olusturmaTarihi.localeCompare(a.konu.olusturmaTarihi)),
  );

  protected readonly liste = computed(() => {
    if (this.sekme() === 'Popüler') return [...this.kartlar()].sort((a, b) => b.yorum - a.yorum);
    if (this.sekme() === 'Cevapsız') return this.kartlar().filter((k) => k.yorum === 0);
    return this.kartlar();
  });

  protected readonly sayfa = computed(() => this.liste().slice(this.ilk(), this.ilk() + this.sayfaBoyu));

  // Puan Üyeler sayfasındaki gibi: yazdığı yorumlar + aldığı yıldızlar
  protected readonly enIyiler = computed(() =>
    this.kullanicilar()
      .filter((k) => !k.banli)
      .map((kullanici) => ({
        kullanici,
        puan:
          this.yorumlar().filter((y) => y.kullanici.id === kullanici.id).length +
          this.puanlar()
            .filter((p) => (p.yorum ?? p.konu)?.kullanici.id === kullanici.id)
            .reduce((t, p) => t + p.puan, 0),
      }))
      .sort((a, b) => b.puan - a.puan)
      .slice(0, 5),
  );

  constructor() {
    effect(() => this.konulariGetir());
  }

  protected gorunum(ad?: string) {
    return GORUNUMLER[ad ?? ''] ?? { simge: 'pi-folder', renk: 'pembe' };
  }

  protected harfRengi(kullanici: Kullanici): string {
    return HARF_RENKLERI[kullanici.id % HARF_RENKLERI.length];
  }

  protected yeniKonuAc(): void {
    if (this.kimlik.kullanici()) {
      this.konuPenceresiAcik.set(true);
    } else {
      this.kimlik.girisPenceresiniAc();
    }
  }

  protected konulariGetir(): void {
    this.forum.konular(Number(this.id()) || undefined, this.ara()).subscribe((veri) => this.konular.set(veri));
  }
}
