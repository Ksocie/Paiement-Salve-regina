import { Injectable, signal } from '@angular/core';
import { FR_TRANSLATIONS } from '../i18n/fr';
import { EN_TRANSLATIONS } from '../i18n/en';

export type LangCode = 'fr' | 'en';

@Injectable({
  providedIn: 'root'
})
export class TranslationService {
  private readonly STORAGE_KEY = 'salve_regina_lang';
  readonly lang = signal<LangCode>(this.chargerLangueInitiale());

  private readonly dictionaries: Record<LangCode, Record<string, Record<string, string>>> = {
    fr: FR_TRANSLATIONS as unknown as Record<string, Record<string, string>>,
    en: EN_TRANSLATIONS as unknown as Record<string, Record<string, string>>
  };

  constructor() {
    this.appliquerLangueDocument(this.lang());
  }

  private chargerLangueInitiale(): LangCode {
    try {
      const saved = localStorage.getItem(this.STORAGE_KEY);
      if (saved === 'fr' || saved === 'en') {
        return saved;
      }
      const navLang = (navigator.language || '').toLowerCase();
      if (navLang.startsWith('en')) {
        return 'en';
      }
    } catch {
      // ignore storage errors
    }
    return 'fr';
  }

  setLang(code: LangCode): void {
    this.lang.set(code);
    try {
      localStorage.setItem(this.STORAGE_KEY, code);
    } catch {
      // ignore storage errors
    }
    this.appliquerLangueDocument(code);
  }

  toggleLang(): void {
    this.setLang(this.lang() === 'fr' ? 'en' : 'fr');
  }

  private appliquerLangueDocument(code: LangCode): void {
    if (typeof document !== 'undefined') {
      document.documentElement.lang = code;
    }
  }

  t(key: string, params?: Record<string, string | number>): string {
    const [section, item] = key.split('.');
    const currentDict = this.dictionaries[this.lang()];
    const fallbackDict = this.dictionaries.fr;

    let value =
      (section && item && currentDict?.[section]?.[item]) ||
      (section && item && fallbackDict?.[section]?.[item]) ||
      key;

    if (params) {
      for (const [k, v] of Object.entries(params)) {
        value = value.replace(new RegExp(`{{\\s*${k}\\s*}}`, 'g'), String(v));
      }
    }
    return value;
  }

  tMotif(code: string | undefined | null, fallback?: string): string {
    if (!code) return fallback || '';
    const norm = code.trim().toUpperCase();
    if (norm === 'TOUS') return this.t('MOTIFS.ALL_CATEGORIES');
    const dict = this.dictionaries[this.lang()]?.['MOTIFS'];
    if (dict && dict[norm]) return dict[norm];
    return fallback || code;
  }

  tPupitre(codeOrLabel: string | undefined | null, fallback?: string): string {
    if (!codeOrLabel) return fallback || '';
    const raw = codeOrLabel.trim().toUpperCase();
    if (raw === 'TOUS') return this.t('PUPITRES.ALL_PUPITRES');
    const normalized = raw
      .replace('TÉNOR', 'TENOR')
      .replace('AMI / BIENFAITEUR', 'BIENFAITEUR');
    const dict = this.dictionaries[this.lang()]?.['PUPITRES'];
    if (dict && dict[normalized]) return dict[normalized];
    return fallback || codeOrLabel;
  }
}
