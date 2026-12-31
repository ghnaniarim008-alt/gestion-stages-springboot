// Serveur Node de l'interface CSR : il envoie seulement les fichiers au navigateur.
// Il n'appelle jamais Spring Boot, donc il fonctionne même si l'API est arrêtée.
import express from 'express';

const PORT = process.env.PORT ?? 3000;
const API_URL = process.env.API_URL ?? 'http://localhost:8080';

const app = express();

// L'adresse de l'API vient de l'environnement : on la change sans modifier le code
app.get('/config.js', (requete, reponse) => {
    reponse.type('js').set('Cache-Control', 'no-store')
        .send(`export const API_URL = ${JSON.stringify(API_URL)};`);
});

app.use(express.static('public'));

const serveur = app.listen(PORT, () => {
    console.log(`Interface CSR sur http://localhost:${PORT}, API attendue sur ${API_URL}`);
});

// docker stop envoie SIGTERM : on ferme proprement
process.on('SIGTERM', () => {
    serveur.close();
    serveur.closeAllConnections();
});
