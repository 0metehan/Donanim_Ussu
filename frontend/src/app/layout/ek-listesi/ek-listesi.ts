import { Component, input } from '@angular/core';
import { Image } from 'primeng/image';
import { ekTuru } from '../../models/modeller';

// Konu ya da yorumdaki ekleri gösterir: fotoğraflar büyütülebilir, videolar oynatılır, linkler yeni sekmede açılır
@Component({
  imports: [Image],
  selector: 'app-ek-listesi',
  templateUrl: './ek-listesi.html',
})
export class EkListesi {
  readonly ekler = input<string[] | undefined>([]);

  // Sadece bizim sunucuya yüklenen dosyalar önizlenir; dış sitedeki resimler önizlenirse
  // sayfayı açan herkesin IP adresi o siteye gider, bu yüzden onlar sadece link olarak gösterilir
  protected onizleme(ek: string) {
    return ek.startsWith('/api/Dosya/') ? ekTuru(ek) : 'link';
  }
}
