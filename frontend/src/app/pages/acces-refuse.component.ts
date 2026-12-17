import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="card narrow center">
      <h1>Accès refusé</h1>
      <p class="muted">Votre rôle ne permet pas d'accéder à cette page.</p>
      <a class="btn" [routerLink]="auth.homeUrl()">Retour à l'accueil</a>
    </div>`,
})
export class AccesRefuseComponent {
  auth = inject(AuthService);
}
