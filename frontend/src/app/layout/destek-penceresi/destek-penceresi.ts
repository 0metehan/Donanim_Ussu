import { Component, effect, inject, model, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { Button } from 'primeng/button';
import { Dialog } from 'primeng/dialog';
import { Divider } from 'primeng/divider';
import { InputText } from 'primeng/inputtext';
import { Tag } from 'primeng/tag';
import { Textarea } from 'primeng/textarea';
import { DESTEK_DURUMLARI, DestekTalebi } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { DestekSohbet } from '../destek-sohbet/destek-sohbet';

@Component({
  imports: [DatePipe, FormsModule, Button, DestekSohbet, Dialog, Divider, InputText, Tag, Textarea],
  selector: 'app-destek-penceresi',
  templateUrl: './destek-penceresi.html',
})
export class DestekPenceresi {
  private readonly forum = inject(Forum);
  private readonly bildirim = inject(MessageService);

  readonly acik = model(false);

  protected readonly durumlar = DESTEK_DURUMLARI;
  protected readonly taleplerim = signal<DestekTalebi[]>([]);
  // Sohbet penceresinde açık olan talep
  protected readonly secilen = signal<DestekTalebi | null>(null);
  protected baslik = '';
  protected mesaj = '';

  constructor() {
    // Pencere açılınca talepleri getir
    effect(() => {
      if (this.acik()) this.forum.destekTaleplerim().subscribe((l) => this.taleplerim.set(l));
    });
  }

  protected gonder(): void {
    this.forum.destekAc(this.baslik, this.mesaj).subscribe({
      next: (talep) => {
        this.baslik = '';
        this.mesaj = '';
        this.taleplerim.update((l) => [talep, ...l]);
      },
      error: () =>
        this.bildirim.add({
          severity: 'error',
          summary: 'Talep gönderilemedi.',
          detail: 'Konu ve mesajı doldurduğundan, uygunsuz kelime olmadığından emin ol.',
        }),
    });
  }
}
