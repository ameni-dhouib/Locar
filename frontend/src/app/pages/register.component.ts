import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { NotificationService, messageErreur } from '../core/notification.service';
import { ageMinimum, aujourdhui } from '../shared/validators';

function motsDePasseIdentiques(g: AbstractControl): ValidationErrors | null {
  return g.get('password')?.value === g.get('confirmation')?.value ? null : { confirmation: true };
}

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="card medium">
      <span class="eyebrow">Inscription</span>
      <h1>Votre <em>premier</em> trajet<br>commence ici.</h1>
      <p class="muted" style="margin-top:-.6rem">Il faut avoir 21 ans et un permis valide. Ça prend une minute.</p>
      <form [formGroup]="form" (ngSubmit)="valider()" novalidate>
        <div class="grid2">
          <label>Prénom <input formControlName="prenom"></label>
          <label>Nom <input formControlName="nom"></label>
          <label>Nom d'utilisateur <input formControlName="username" autocomplete="username">
            @if (touche('username')) { <small class="err">4 caractères minimum (lettres, chiffres, . _ -)</small> }
          </label>
          <label>E-mail <input type="email" formControlName="email">
            @if (touche('email')) { <small class="err">E-mail invalide</small> }
          </label>
          <label>Mot de passe <input type="password" formControlName="password" autocomplete="new-password">
            @if (touche('password')) { <small class="err">8 caractères minimum</small> }
          </label>
          <label>Confirmation <input type="password" formControlName="confirmation" autocomplete="new-password">
            @if (form.errors?.['confirmation'] && form.controls.confirmation.touched) { <small class="err">Les mots de passe diffèrent</small> }
          </label>
          <label>Téléphone <input formControlName="telephone" placeholder="+216 20 000 000">
            @if (touche('telephone')) { <small class="err">Numéro invalide</small> }
          </label>
          <label>Date de naissance <input type="date" formControlName="dateNaissance" [max]="today">
            @if (form.controls.dateNaissance.errors?.['age']) { <small class="err">Vous devez avoir au moins 21 ans pour louer</small> }
          </label>
          <label>N° de permis <input formControlName="numeroPermis"></label>
          <label>Date d'obtention du permis <input type="date" formControlName="datePermis" [max]="today"></label>
        </div>
        @if (erreur()) { <p class="alert alert-error">{{ erreur() }}</p> }
        <button class="btn btn-accent btn-block" [disabled]="loading()">{{ loading() ? 'Création…' : 'Créer mon compte' }}</button>
      </form>
      <p class="muted center">Déjà inscrit ? <a routerLink="/login">Se connecter</a></p>
    </div>`,
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  private notif = inject(NotificationService);

  today = aujourdhui();
  loading = signal(false);
  erreur = signal<string | null>(null);
  form = this.fb.nonNullable.group({
    prenom: ['', Validators.required],
    nom: ['', Validators.required],
    username: ['', [Validators.required, Validators.minLength(4), Validators.pattern(/^[a-zA-Z0-9._-]+$/)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmation: ['', Validators.required],
    telephone: ['', Validators.pattern(/^\+?[0-9 ]{8,15}$/)],
    dateNaissance: ['', [Validators.required, ageMinimum(21)]],
    numeroPermis: ['', Validators.required],
    datePermis: ['', Validators.required],
  }, { validators: motsDePasseIdentiques });

  touche(c: keyof typeof this.form.controls) {
    const ctl = this.form.controls[c];
    return ctl.touched && ctl.invalid;
  }

  valider() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading.set(true);
    this.erreur.set(null);
    const { confirmation, ...req } = this.form.getRawValue();
    this.auth.register(req).subscribe({
      next: () => { this.notif.success('Compte créé, bienvenue !'); this.router.navigateByUrl('/recherche'); },
      error: e => { this.erreur.set(messageErreur(e)); this.loading.set(false); },
    });
  }
}
