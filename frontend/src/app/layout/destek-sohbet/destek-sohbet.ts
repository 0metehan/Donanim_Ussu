import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Button } from 'primeng/button';
import { InputText } from 'primeng/inputtext';
import { DestekMesaji, DestekTalebi } from '../../models/modeller';
import { Forum } from '../../services/forum';
import { Kimlik } from '../../services/kimlik';

// Destek talebinin WhatsApp benzeri sohbet ekranı: benim mesajlarım sağda, karşı tarafınkiler solda
@Component({
  imports: [DatePipe, FormsModule, Button, InputText],
  selector: 'app-destek-sohbet',
  templateUrl: './destek-sohbet.html',
  styles: `
    .sohbet { display: flex; flex-direction: column-reverse; gap: 0.5rem; height: 24rem; overflow-y: auto;
      padding: 0.75rem; border-radius: 0.5rem; background: var(--p-content-hover-background); }
    .balon { align-self: flex-start; max-width: 75%; padding: 0.5rem 0.75rem; border-radius: 0.75rem;
      background: var(--p-content-background); white-space: pre-line; overflow-wrap: anywhere; }
    .balon.benim { align-self: flex-end; background: var(--p-highlight-background); }
    .yazma { display: flex; gap: 0.5rem; margin-top: 0.75rem; }
  `,
})
export class DestekSohbet {
  private readonly forum = inject(Forum);
  private readonly kimlik = inject(Kimlik);

  readonly talep = input.required<DestekTalebi>();
  readonly kapatildi = output();

  protected readonly mesajlar = signal<DestekMesaji[]>([]);
  protected metin = '';

  protected readonly benId = computed(() => this.kimlik.kullanici()?.id);

  // Talebin ilk mesajı da sohbetin ilk balonu olarak gösterilir.
  // Liste ters çevrilir çünkü "column-reverse" en yeni mesajı en alta koyar ve sohbet alttan başlar.
  protected readonly balonlar = computed(() => {
    const t = this.talep();
    const ilk = { id: 0, gonderen: t.kullanici, metin: t.mesaj, tarih: t.olusturmaTarihi };
    return [ilk, ...this.mesajlar()].reverse();
  });

  // Talep kapanmadıysa talebi açan kişi ve üstlenen moderatör yazabilir
  protected readonly yazabilir = computed(() => {
    const t = this.talep();
    return t.durum !== 'KAPALI' && (t.kullanici.id === this.benId() || t.ilgilenen?.id === this.benId());
  });

  // Sohbeti sadece üstlenen moderatör kapatabilir
  protected readonly kapatabilir = computed(
    () => this.talep().durum === 'ILGILENILIYOR' && this.talep().ilgilenen?.id === this.benId(),
  );

  constructor() {
    effect(() => this.getir(this.talep().id));
  }

  protected getir(id: number): void {
    this.forum.destekMesajlari(id).subscribe((l) => this.mesajlar.set(l));
  }

  protected gonder(): void {
    if (!this.metin.trim()) return;
    this.forum.destekMesajGonder(this.talep().id, this.metin).subscribe(() => {
      this.metin = '';
      this.getir(this.talep().id);
    });
  }

  protected kapat(): void {
    this.forum.destekKapat(this.talep().id).subscribe(() => this.kapatildi.emit());
  }
}
