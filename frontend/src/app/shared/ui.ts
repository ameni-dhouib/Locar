import { Component, computed, input, signal } from '@angular/core';
import { NgClass } from '@angular/common';
import { STATUT_LIBELLES, StatutReservation } from '../core/models';

@Component({
  selector: 'app-statut',
  standalone: true,
  imports: [NgClass],
  template: `<span class="badge" [ngClass]="'st-' + statut()">{{ libelle() }}</span>`,
})
export class StatutBadgeComponent {
  statut = input.required<StatutReservation | string>();
  libelle() { return STATUT_LIBELLES[this.statut() as StatutReservation] ?? this.statut(); }
}

/** Indicateur de chargement : un marquage routier qui défile. */
@Component({
  selector: 'app-spinner',
  standalone: true,
  template: `<div class="spinner-wrap" role="status"><span class="spinner"></span>{{ texte() }}</div>`,
})
export class SpinnerComponent {
  texte = input('Chargement…');
}

/** Carrosseries dessinées à la main (vue de profil), une par catégorie. */
const CARROSSERIES: Record<string, { corps: string; vitres: string; roues: [number, number]; r: number }> = {
  CITADINE: {
    corps: 'M24 60 L22 47 Q23 40 33 38 L56 35 Q68 20 90 18 L120 18 Q137 19 149 34 L166 38 Q178 41 178 51 L177 60 Z',
    vitres: 'M66 35 Q75 24 89 23 L101 23 L101 35 Z M106 23 L119 23 Q131 24 140 35 L106 35 Z',
    roues: [56, 146], r: 13,
  },
  BERLINE: {
    corps: 'M12 60 L11 49 Q12 42 24 40 L58 36 Q74 21 98 20 L124 20 Q141 21 156 36 L182 40 Q192 42 192 52 L191 60 Z',
    vitres: 'M68 36 Q80 25 97 25 L109 25 L109 36 Z M114 25 L124 25 Q137 26 147 36 L114 36 Z',
    roues: [50, 156], r: 13,
  },
  SUV: {
    corps: 'M14 60 L13 41 Q15 33 27 32 L46 31 L63 15 Q67 11 75 11 L150 11 Q161 11 167 19 L177 31 Q189 33 189 45 L188 60 Z',
    vitres: 'M56 31 L69 18 Q71 16 76 16 L106 16 L106 31 Z M111 16 L147 16 Q155 16 160 22 L167 31 L111 31 Z',
    roues: [52, 152], r: 15,
  },
  UTILITAIRE: {
    corps: 'M12 60 L12 15 Q12 7 21 7 L142 7 Q152 7 158 14 L178 35 Q189 38 189 49 L188 60 Z',
    vitres: 'M146 14 L170 37 L146 37 Z',
    roues: [48, 156], r: 14,
  },
};

@Component({
  selector: 'app-voiture',
  standalone: true,
  template: `
    <svg viewBox="0 0 200 80" role="img" [attr.aria-label]="'Silhouette ' + categorie()" style="display:block;width:100%;height:auto">
      <ellipse cx="100" cy="74" rx="88" ry="4" fill="currentColor" opacity=".15"/>
      <path [attr.d]="forme().corps" fill="currentColor"/>
      <path [attr.d]="forme().vitres" fill="#fffcf6" opacity=".55"/>
      <path [attr.d]="'M' + (forme().roues[0] - 22) + ' 50 h' + (forme().roues[1] - forme().roues[0] + 44)" stroke="#fffcf6" stroke-width="1.2" opacity=".35"/>
      @for (x of forme().roues; track $index) {
        <circle [attr.cx]="x" cy="60" [attr.r]="forme().r + 3" fill="var(--paper, #f4eee3)" opacity=".9"/>
        <circle [attr.cx]="x" cy="60" [attr.r]="forme().r" fill="#1e1b17"/>
        <circle [attr.cx]="x" cy="60" [attr.r]="forme().r * .45" fill="#d8cfbf"/>
        <circle [attr.cx]="x" cy="60" r="1.8" fill="#1e1b17"/>
      }
      <rect [attr.x]="forme().roues[1] + forme().r + 8" y="42" width="7" height="3.5" rx="1.5" fill="#fffcf6" opacity=".8"/>
    </svg>`,
})
export class VoitureComponent {
  categorie = input<string>('CITADINE');
  forme = computed(() => CARROSSERIES[this.categorie()?.toUpperCase()] ?? CARROSSERIES['CITADINE']);
}

/** Photo réelle du modèle ; la silhouette dessinée prend le relais si la photo est absente ou ne charge pas. */
@Component({
  selector: 'app-photo-vehicule',
  standalone: true,
  imports: [VoitureComponent],
  template: `
    @if (url() && !echec()) {
      <figure class="photo-veh" [class.chargee]="chargee()">
        <img [src]="url()" [alt]="alt()" loading="lazy" decoding="async" referrerpolicy="no-referrer"
             (load)="chargee.set(true)" (error)="echec.set(true)">
        @if (credit()) { <figcaption>{{ credit() }}</figcaption> }
      </figure>
    } @else {
      <app-voiture [categorie]="categorie()" />
    }`,
})
export class PhotoVehiculeComponent {
  url = input<string | null | undefined>(null);
  credit = input<string | null | undefined>(null);
  alt = input('');
  categorie = input('CITADINE');
  echec = signal(false);
  chargee = signal(false);
}
