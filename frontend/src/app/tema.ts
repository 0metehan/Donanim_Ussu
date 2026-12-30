import { definePreset, palette } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';

// Sitenin ana rengi. Rengi değiştirmek için burası yeterli; açık ve koyu tonları bundan üretilir
const ANA_RENK = '#5676a8';

// PrimeNG'nin Aura teması + ana renk. light-dark(açık tema, koyu tema)
export const Tema = definePreset(Aura, {
  semantic: {
    primary: {
      ...(palette(ANA_RENK) as object),
      color: 'light-dark({primary.500}, {primary.300})',
      hoverColor: 'light-dark({primary.600}, {primary.200})',
      activeColor: 'light-dark({primary.700}, {primary.100})',
    },
  },
  components: {
    button: {
      root: {
        // Dolu butonlar iki temada da aynı: mavi zemin, beyaz yazı
        primary: {
          background: '{primary.500}',
          hoverBackground: '{primary.600}',
          activeBackground: '{primary.700}',
          borderColor: '{primary.500}',
          hoverBorderColor: '{primary.600}',
          activeBorderColor: '{primary.700}',
          color: '#ffffff',
          hoverColor: '#ffffff',
          activeColor: '#ffffff',
        },
      },
    },
    datatable: {
      row: { stripedBackground: 'light-dark(#f8f9fb, #1b1d20)' },
    },
  },
});
