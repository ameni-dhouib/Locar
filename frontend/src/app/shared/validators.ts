import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Validation croisée : la date de fin doit suivre la date de début (et la durée ne pas dépasser maxJours). */
export function periodeValide(debutKey = 'debut', finKey = 'fin', maxJours?: number): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const d = group.get(debutKey)?.value;
    const f = group.get(finKey)?.value;
    if (!d || !f) return null;
    const dd = new Date(d).getTime();
    const ff = new Date(f).getTime();
    if (ff <= dd) return { periode: 'La date de fin doit être postérieure à la date de début' };
    if (maxJours && ff - dd > maxJours * 86400000) return { periode: `La durée maximale est de ${maxJours} jours` };
    return null;
  };
}

/** La date ne doit pas être dans le passé (comparaison au jour près pour les dates simples). */
export function pasDansLePasse(): ValidatorFn {
  return (c: AbstractControl): ValidationErrors | null => {
    if (!c.value) return null;
    const v = String(c.value);
    if (v.length === 10) return v < aujourdhui() ? { passe: true } : null;
    return new Date(v).getTime() < Date.now() ? { passe: true } : null;
  };
}

/** Âge minimal à partir d'une date de naissance. */
export function ageMinimum(ans: number): ValidatorFn {
  return (c: AbstractControl): ValidationErrors | null => {
    if (!c.value) return null;
    const n = new Date(c.value);
    const limite = new Date();
    limite.setFullYear(limite.getFullYear() - ans);
    return n > limite ? { age: ans } : null;
  };
}

export function aujourdhui(): string {
  return dateIso(new Date());
}

export function dateIso(d: Date): string {
  const p = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

export function dateTimeIso(d: Date): string {
  const p = (n: number) => String(n).padStart(2, '0');
  return `${dateIso(d)}T${p(d.getHours())}:${p(d.getMinutes())}`;
}

export function plusJours(iso: string, n: number): string {
  const d = new Date(iso + (iso.length === 10 ? 'T00:00:00' : ''));
  d.setDate(d.getDate() + n);
  return dateIso(d);
}

/** Ajoute les secondes attendues par LocalDateTime côté serveur. */
export function versApi(dt: string): string {
  if (dt.length === 10) return `${dt}T10:00:00`;
  return dt.length === 16 ? `${dt}:00` : dt;
}
