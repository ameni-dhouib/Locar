import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { NotificationService, messageErreur } from '../core/notification.service';
import { LogoComponent } from '../shared/logo';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LogoComponent],
  template: `
    <div class="auth">
      <section class="auth-visuel">
        <span class="auth-soleil" aria-hidden="true"></span>
        <div style="position:relative">
          <app-logo class="inverse auth-logo" [taille]="64" />
          <span class="eyebrow">Location multi-agences</span>
          <h1>La route <em>commence</em><br>au comptoir.</h1>
          <p>Réservez une voiture à Sfax, Tunis ou Sousse, rendez-la où vous voulez. Prix calculé au jour près, sans surprise.</p>
        </div>
        <svg class="auth-route" viewBox="0 0 400 120" aria-hidden="true">
          <path d="M0 100 C 90 92, 150 60, 230 64 S 350 40, 400 30" fill="none" stroke="#4b443a" stroke-width="26" stroke-linecap="round"/>
          <path d="M0 100 C 90 92, 150 60, 230 64 S 350 40, 400 30" fill="none" stroke="#f4eee3" stroke-width="2.5" stroke-dasharray="12 12">
            <animate attributeName="stroke-dashoffset" from="0" to="-48" dur="1.4s" repeatCount="indefinite"/>
          </path>
          <g fill="#7a8f55"><circle cx="40" cy="70" r="9"/><circle cx="54" cy="66" r="7"/><rect x="45" y="72" width="3" height="16"/>
            <circle cx="318" cy="18" r="8"/><rect x="316" y="22" width="3" height="14"/></g>
        </svg>
      </section>

      <section class="auth-form">
        <span class="eyebrow">Espace membre</span>
        <h2>Bon retour parmi nous</h2>
        <p class="sous-titre">Connectez-vous pour gérer vos locations.</p>
        @if (expire) { <p class="alert alert-info">Votre session a expiré, reconnectez-vous.</p> }
        <form [formGroup]="form" (ngSubmit)="valider()" novalidate>
          <label>Nom d'utilisateur
            <input formControlName="username" autocomplete="username" placeholder="ex. client">
            @if (form.controls.username.touched && form.controls.username.invalid) { <small class="err">Obligatoire</small> }
          </label>
          <label>Mot de passe
            <input type="password" formControlName="password" autocomplete="current-password" placeholder="••••••••">
            @if (form.controls.password.touched && form.controls.password.invalid) { <small class="err">Obligatoire</small> }
          </label>
          @if (erreur()) { <p class="alert alert-error">{{ erreur() }}</p> }
          <button class="btn btn-accent btn-block" [disabled]="loading()">
            {{ loading() ? 'Connexion…' : 'Se connecter' }} <span class="fleche">→</span>
          </button>
        </form>
        <p class="muted small" style="margin-top:1rem">Pas encore de compte ? <a routerLink="/inscription">Créer un compte client</a></p>

        <div class="separateur">démo</div>
        <div class="demo-chips">
          @for (d of demos; track d.u) {
            <button type="button" class="demo-chip" (click)="remplir(d.u, d.p)" [title]="'Remplir avec ' + d.u"><b>{{ d.u }}</b> · {{ d.r }}</button>
          }
        </div>
      </section>
    </div>`,
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private notif = inject(NotificationService);

  expire = this.route.snapshot.queryParamMap.has('expire');
  loading = signal(false);
  erreur = signal<string | null>(null);
  form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  demos = [
    { u: 'client', p: 'Client@123', r: 'client' },
    { u: 'agent.sfax', p: 'Agent@123', r: 'agent' },
    { u: 'gestionnaire', p: 'Gestion@123', r: 'flotte' },
    { u: 'admin', p: 'Admin@123', r: 'admin' },
  ];

  remplir(username: string, password: string) {
    this.form.setValue({ username, password });
    this.erreur.set(null);
  }

  valider() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.erreur.set(null);
    const { username, password } = this.form.getRawValue();
    this.auth.login(username, password).subscribe({
      next: r => {
        this.notif.success(`Bienvenue ${r.username}`);
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        this.router.navigateByUrl(returnUrl ?? this.auth.homeUrl());
      },
      error: e => { this.erreur.set(messageErreur(e)); this.loading.set(false); },
    });
  }
}
