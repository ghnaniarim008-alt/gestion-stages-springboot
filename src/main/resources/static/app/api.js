// Les appels HTTP vers l'API REST : le seul fichier qui utilise fetch

async function appeler(methode, chemin, corps) {
    const options = { method: methode, headers: {} };
    if (corps !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(corps); // objet JavaScript -> texte JSON
    }

    let reponse;
    try {
        reponse = await fetch('/api' + chemin, options);
    } catch {
        throw { message: 'Le serveur ne répond pas', champs: {} };
    }

    if (reponse.status === 204) {
        return null; // suppression réussie : pas de contenu
    }
    const donnees = await reponse.json().catch(() => null);
    if (!reponse.ok) {
        // fetch n'échoue pas sur 400, 404 ou 409 : on lance l'erreur nous-mêmes
        throw {
            message: donnees?.message ?? 'Erreur ' + reponse.status,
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
