import { Component, computed, input } from '@angular/core';
import { RANKLAR } from '../../models/modeller';

// Rank adını kendi simgesi ve rengiyle gösterir. Örn: <app-rank-etiketi ad="Usta" />
@Component({
  selector: 'app-rank-etiketi',
  template: `<span class="rank seviye-{{ seviye() }}"><i class="pi {{ simge() }}"></i>{{ ad() }}</span>`,
  styleUrl: './rank-etiketi.scss',
})
export class RankEtiketi {
  readonly ad = input.required<string>();

  // RANKLAR içindeki sırası: Çaylak 1 ... Usta 5
  protected readonly seviye = computed(() => RANKLAR.findIndex((r) => r.ad === this.ad()) + 1);
  protected readonly simge = computed(() => RANKLAR[this.seviye() - 1]?.simge);
}
