// Les appels HTTP vers l'API REST : le seul fichier qui utilise fetch
// L'API est sur un autre serveur (Spring Boot) ; config.js donne son adresse
import { API_URL } from './config.js';

// Jeton CSRF : le serveur l'écrit dans un cookie, on le renvoie dans l'en-tête.
// Un autre site ne peut pas lire ce cookie, donc il ne peut pas agir à notre place
function jetonCsrf() {
    const cookie = document.cookie.split('; ').find(c => c.startsWith('XSRF-TOKEN='));
    return cookie ? decodeURIComponent(cookie.split('=')[1]) : '';
}

async function appeler(methode, chemin, corps) {
    // include : envoie le cookie de session, même vers un autre serveur
    const options = { method: methode, headers: {}, credentials: 'include' };
    if (methode !== 'GET') {
        options.headers['X-XSRF-TOKEN'] = jetonCsrf();
    }
    if (corps instanceof URLSearchParams) {
        options.body = corps; // formulaire de connexion
    } else if (corps !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(corps); // objet JavaScript -> texte JSON
    }

    let reponse;
    try {
        reponse = await fetch(API_URL + '/api' + chemin, options);
    } catch {
        throw { indisponible: true, message: 'Le serveur ne répond pas', champs: {} };
    }

    if (reponse.status === 401 && chemin !== '/moi' && chemin !== '/connexion') {
        location.reload(); // session terminée : retour au formulaire de connexion
        return new Promise(() => {}); // la page va changer, rien d'autre à faire
    }
    if (reponse.status === 204) {
        return null; // suppression réussie : pas de contenu
    }
    const donnees = await reponse.json().catch(() => null);
    if (!reponse.ok) {
        // fetch n'échoue pas sur 400, 404 ou 409 : on lance l'erreur nous-mêmes
        throw {
            statut: reponse.status,
            indisponible: reponse.status >= 500,
            message: donnees?.message ?? 'Service momentanément indisponible',
            champs: donnees?.champs ?? {}
        };
    }
    return donnees;
}

export const api = {
    get: chemin => appeler('GET', chemin),
    post: (chemin, corps) => appeler('POST', chemin, corps),
    put: (chemin, corps) => appeler('PUT', chemin, corps),
    delete: chemin => appeler('DELETE', chemin)
};

export const seConnecter = (email, motDePasse) =>
    api.post('/connexion', new URLSearchParams({ email, motDePasse }));

export async function seDeconnecter() {
    await api.post('/deconnexion');
    location.hash = '';
    location.reload();
}
