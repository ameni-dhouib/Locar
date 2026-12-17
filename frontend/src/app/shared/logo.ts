import { ChangeDetectionStrategy, Component, input } from '@angular/core';

let compteur = 0;

/**
 * Logo LocaCar : un porte-clés de comptoir (la remise des clés) dans lequel une route file vers un soleil
 * couchant. Les identifiants du masque sont uniques par instance pour pouvoir afficher plusieurs logos.
 */
@Component({
  selector: 'app-logo',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg class="logo-mark" viewBox="0 0 48 48" [attr.width]="taille()" [attr.height]="taille()" aria-hidden="true">
      <defs>
        <mask [attr.id]="'trou-' + id">
          <rect width="48" height="48" fill="#fff"/>
          <circle cx="24" cy="11" r="3.2" fill="#000"/>
        </mask>
        <clipPath [attr.id]="'ciel-' + id"><rect width="48" height="27.5"/></clipPath>
      </defs>
      <path class="tag" [attr.mask]="'url(#trou-' + id + ')'"
            d="M6 15.5 L16.5 4.5 Q17.5 3.5 19 3.5 H29 Q30.5 3.5 31.5 4.5 L42 15.5 V40 Q42 44.5 37.5 44.5 H10.5 Q6 44.5 6 40 Z"/>
      <circle class="soleil" cx="31" cy="27.5" r="6.5" [attr.clip-path]="'url(#ciel-' + id + ')'"/>
      <path class="horizon" d="M9 27.5 H39" stroke-width="1.2" stroke-linecap="round" opacity=".55"/>
      <path class="route" d="M13 44.5 C25 39 18.5 32.5 23.5 27.5 H24.5 C22.5 32.5 37 38 27.5 44.5 Z"/>
      <path class="ligne" d="M20.5 43 C29 38.5 20.5 32.5 24 28.6" fill="none" stroke="#d79a1e" stroke-width="1.6"
            stroke-dasharray="3 2.4" stroke-linecap="round"/>
    </svg>
  `,
  styles: [`
    :host { display: inline-flex; line-height: 0; }
    .tag { fill: var(--ink, #1e1b17); }
    .route { fill: var(--paper, #f4eee3); }
    .horizon { stroke: var(--paper, #f4eee3); }
    :host(.inverse) .tag { fill: var(--paper, #f4eee3); }
    :host(.inverse) .route { fill: var(--ink, #1e1b17); }
    :host(.inverse) .horizon { stroke: var(--ink, #1e1b17); }
    .soleil { fill: var(--terra, #c4531f); transition: transform .5s cubic-bezier(.2,.8,.2,1); }
    :host-context(a:hover) .soleil { transform: translateY(-2px); }
    :host-context(a:hover) .ligne { animation: defile .6s linear infinite; }
    @keyframes defile { to { stroke-dashoffset: -5.4; } }
    @media (prefers-reduced-motion: reduce) {
      .soleil { transition: none; } :host-context(a:hover) .ligne { animation: none; }
    }
  `],
})
export class LogoComponent {
  readonly taille = input(36);
  protected readonly id = ++compteur;
}
