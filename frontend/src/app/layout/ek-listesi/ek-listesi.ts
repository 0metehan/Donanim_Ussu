import { Component, input } from '@angular/core';
import { Image } from 'primeng/image';
import { ekTuru } from '../../models/modeller';

// Konu ya da yorumdaki fotoğraf ve videoları gösterir
@Component({
  imports: [Image],
  selector: 'app-ek-listesi',
  templateUrl: './ek-listesi.html',
})
export class EkListesi {
  readonly ekler = input<string[] | undefined>([]);

  protected readonly ekTuru = ekTuru;
}
