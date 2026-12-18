import { Component, inject, model, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Button } from 'primeng/button';
import { Dialog } from 'primeng/dialog';
import { InputText } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { Select } from 'primeng/select';
import { Textarea } from 'primeng/textarea';
import { Kategori, Konu } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { EkSecici } from '../ek-secici/ek-secici';

@Component({
  imports: [FormsModule, Button, Dialog, EkSecici, InputText, Select, Textarea],
  selector: 'app-konu-penceresi',
  templateUrl: './konu-penceresi.html',
})
export class KonuPenceresi {
  private readonly forum = inject(Forum);
  private readonly bildirim = inject(MessageService);

  readonly acik = model(false);

  readonly eklendi = output<Konu>();

  protected readonly kategoriler = signal<Kategori[]>([]);

  protected baslik = '';
  protected kategoriId: number | null = null;
  protected icerik = '';
  protected ekler: string[] = [];

  constructor() {
    this.forum.kategoriler().subscribe((veri) => this.kategoriler.set(veri));
  }

  protected konuyuGonder(): void {
    if (!this.baslik.trim() || !this.kategoriId || !this.icerik.trim()) {
      this.bildirim.add({ severity: 'warn', summary: 'Başlık, kategori ve içerik gerekli.' });
      return;
    }
    this.forum.konuEkle(this.baslik, this.icerik, this.kategoriId, this.ekler).subscribe({
      next: (konu) => {
        this.acik.set(false);
        this.baslik = '';
        this.kategoriId = null;
        this.icerik = '';
        this.ekler = [];
        this.eklendi.emit(konu);
        if (konu.gizli) this.bildirim.add({ severity: 'warn', summary: 'Konun incelemeye alındı.' });
      },
      error: () => this.bildirim.add({ severity: 'error', summary: 'Konu eklenemedi.' }),
    });
  }
}
