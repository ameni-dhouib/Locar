/**
 * Préfixe des appels à l'API Spring Boot. Vide : les appels partent en relatif (/api/...) et le serveur de
 * développement Angular les relaie vers le backend (proxy.conf.js, cible BACKEND_URL, défaut http://localhost:8080).
 * Pour appeler le backend directement (CORS), mettre son URL ici, par ex. 'http://localhost:8080'.
 */
export const API_URL = '';

/** Paramètres métier dupliqués côté client uniquement pour l'estimation affichée (le serveur fait foi). */
export const METIER = {
  tauxAcompte: 0.3,
  kmInclusParJour: 200,
  prixKmSupplementaire: 0.2,
  coefPenaliteRetard: 1.5,
  fraisTransfert: 50,
};
