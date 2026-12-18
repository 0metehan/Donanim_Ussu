import { Component, inject, model, signal } from '@angular/core';
import { MessageService } from 'primeng/api';
import { Button } from 'primeng/button';
import { Chip } from 'primeng/chip';
import { ekTuru } from '../../models/modeller';
import { Forum } from '../../services/forum';

// Konuya ya da yoruma fotoğraf ve video eklemek için (linkler metne yazılınca kendiliğinden algılanır)
@Component({
  imports: [Button, Chip],
  selector: 'app-ek-secici',
  templateUrl: './ek-secici.html',
  // Üstündeki ve altındaki alanlarla arası açık dursun, etiketler yan yana dizilsin
  styles: `
    :host { display: block; margin: 0.5rem 0; }
    .ekler { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 0.5rem; }
  `,
})
export class EkSecici {
  private readonly forum = inject(Forum);
  private readonly bildirim = inject(MessageService);

  readonly ekler = model<string[]>([]);

  protected readonly yukleniyor = signal(false);

  protected readonly ikonlar = { resim: 'pi pi-image', video: 'pi pi-video', link: 'pi pi-link' };
  protected readonly ekTuru = ekTuru;

  protected dosyaYukle(secici: HTMLInputElement): void {
    const dosya = secici.files?.[0];
    secici.value = '';
    if (!dosya) return;
    if (dosya.size > 50_000_000) {
      this.bildirim.add({ severity: 'warn', summary: 'Dosya en fazla 50 MB olabilir.' });
      return;
    }
    this.yukleniyor.set(true);
    this.forum.dosyaYukle(dosya).subscribe({
      next: (sonuc) => {
        this.yukleniyor.set(false);
        this.ekler.update((l) => [...l, sonuc.adres]);
      },
      error: () => {
        this.yukleniyor.set(false);
        this.bildirim.add({ severity: 'error', summary: 'Dosya yüklenemedi (en fazla 50 MB, fotoğraf ya da video).' });
      },
    });
  }

  protected kaldir(i: number): void {
    this.ekler.update((l) => l.filter((_, j) => j !== i));
  }

  protected kisaAd(adres: string): string {
    return adres.startsWith('/api/Dosya/') ? 'Yüklenen ' + ekTuru(adres) : adres;
  }
}
