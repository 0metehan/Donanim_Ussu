import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Button } from 'primeng/button';
import { Card } from 'primeng/card';
import { Dialog } from 'primeng/dialog';
import { TableModule } from 'primeng/table';
import { Tag } from 'primeng/tag';
import { DESTEK_DURUMLARI, DestekTalebi } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { Kimlik } from '../../services/kimlik';
import { DestekSohbet } from '../../layout/destek-sohbet/destek-sohbet';

@Component({
  imports: [DatePipe, Button, Card, DestekSohbet, Dialog, TableModule, Tag],
  selector: 'app-destek-talepleri',
  templateUrl: './destek-talepleri.html',
})
export class DestekTalepleri {
  private readonly forum = inject(Forum);
  protected readonly kimlik = inject(Kimlik);

  protected readonly durumlar = DESTEK_DURUMLARI;
  protected readonly talepler = signal<DestekTalebi[]>([]);

  // Sohbet penceresinde açık olan talep
  protected readonly secilen = signal<DestekTalebi | null>(null);

  constructor() {
    this.getir();
  }

  private getir(): void {
    this.forum.destekTalepleri().subscribe((l) => this.talepler.set(l));
  }

  protected ustlen(t: DestekTalebi): void {
    this.forum.destekUstlen(t.id).subscribe(() => this.getir());
  }

  // Sohbet kapatılınca pencere kapanır ve liste yenilenir
  protected kapatildi(): void {
    this.secilen.set(null);
    this.getir();
  }
}
