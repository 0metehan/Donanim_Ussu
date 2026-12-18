import { Component, computed, input } from '@angular/core';

type Parca = { metin: string; link?: boolean };

// Metni olduğu gibi gösterir, içindeki http(s) linklerini tıklanabilir yapar.
// innerHTML kullanılmaz: metin her zaman düz yazı olarak basılır, sadece bulunan linkler <a> olur.
@Component({
  selector: 'app-link-metin',
  template: `
    @for (p of parcalar(); track $index) {
      @if (p.link) {
        <a [href]="p.metin" target="_blank" rel="noopener noreferrer"><i class="pi pi-link"></i> {{ p.metin }}</a>
      } @else {
        <span>{{ p.metin }}</span>
      }
    }
  `,
})
export class LinkMetin {
  readonly metin = input('');

  protected readonly parcalar = computed(() => {
    const metin = this.metin() ?? '';
    const parcalar: Parca[] = [];
    let son = 0;
    for (const bulunan of metin.matchAll(/https?:\/\/\S+/g)) {
      // Linkin sonuna yapışan noktalama işaretleri linke dahil değil ("bak: https://site.com." gibi)
      const link = bulunan[0].replace(/[.,!?;:)\]'"]+$/, '');
      const baslangic = bulunan.index!;
      parcalar.push({ metin: metin.slice(son, baslangic) });
      parcalar.push({ metin: link, link: true });
      son = baslangic + link.length;
    }
    parcalar.push({ metin: metin.slice(son) });
    return parcalar;
  });
}
