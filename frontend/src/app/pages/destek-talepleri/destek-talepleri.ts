import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Button } from 'primeng/button';
import { Card } from 'primeng/card';
import { Dialog } from 'primeng/dialog';
import { TableModule } from 'primeng/table';
import { Tag } from 'primeng/tag';
import { Textarea } from 'primeng/textarea';
import { DESTEK_DURUMLARI, DestekTalebi } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { Kimlik } from '../../services/kimlik';

@Component({
  imports: [DatePipe, FormsModule, Button, Card, Dialog, TableModule, Tag, Textarea],
  selector: 'app-destek-talepleri',
  templateUrl: './destek-talepleri.html',
})
export class DestekTalepleri {
  private readonly forum = inject(Forum);
  protected readonly kimlik = inject(Kimlik);

  protected readonly durumlar = DESTEK_DURUMLARI;
  protected readonly talepler = signal<DestekTalebi[]>([]);

  // Cevap penceresinde açık olan talep
  protected readonly secilen = signal<DestekTalebi | null>(null);
  protected cevap = '';

  constructor() {
    this.getir();
  }

  private getir(): void {
    this.forum.destekTalepleri().subscribe((l) => this.talepler.set(l));
  }

  protected ustlen(t: DestekTalebi): void {
    this.forum.destekUstlen(t.id).subscribe(() => this.getir());
  }

  protected cevapla(t: DestekTalebi): void {
    this.cevap = '';
    this.secilen.set(t);
  }

  protected kapat(): void {
    this.forum.destekKapat(this.secilen()!.id, this.cevap).subscribe(() => {
      this.secilen.set(null);
      this.getir();
    });
  }
}
