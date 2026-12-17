// Relais du serveur de développement Angular vers l'API Spring Boot.
// Cible : variable d'environnement BACKEND_URL (défaut http://localhost:8080).
const cible = process.env.BACKEND_URL || 'http://localhost:8080';

module.exports = {
  '/api': { target: cible, secure: false, changeOrigin: true, logLevel: 'warn' },
};
