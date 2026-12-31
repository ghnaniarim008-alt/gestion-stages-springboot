import { api, seConnecter, seDeconnecter } from './api.js';
import { API_URL } from './config.js';
import {
    avatar, bouton, boutonAjouter, boutonIcone, carte, chiffre, confirmer, date, dateHeure, el, entete,
    fenetreFormulaire, fermerFenetre, formulaire, icone, liste, message, progression, tableau
} from './ui.js';

const contenu = document.getElementById('contenu');

function afficher(...elements) {
    contenu.replaceChildren(...elements);
}

// Lit une liste et la trie, pour garder le même ordre après une modification
async function lire(chemin) {
    const lignes = await api.get(chemin);
    return lignes.sort((a, b) => a.id - b.id);
}

// Après un appel réussi : ferme la fenêtre, relit les données et affiche un message
async function terminer(recharger, texte) {
    fermerFenetre();
    await recharger();
    message(texte);
}

const nomComplet = personne => `${personne.prenom} ${personne.nom}`;
const badge = (texte, ok) => el('span', { class: ok ? 'badge ok' : 'badge' }, texte);
const badgeEncadrant = nom => nom ?? badge('Non affecté');

// ---------------------------------------------------------------- Accueil

async function accueil() {
    // Les appels partent en même temps
    const [stats, listeStages] = await Promise.all([api.get('/stages/statistiques'), lire('/stages')]);
    afficher(
        entete('Tableau de bord', 'Espace administrateur'),
        statistiques(stats),
        carte('Avancement des stages', null, tableau(colonnesStage, listeStages, 'Aucun stage')));
}

function statistiques(stats) {
    return el('div', { class: 'chiffres' },
        chiffre('stages', stats.total, 'Stages'),
        chiffre('termine', stats.termines, 'Terminés'),
        chiffre('avancement', Math.round(stats.avancementMoyen) + ' %', 'Avancement moyen'));
}

// ---------------------------------------------------------------- Administrateur

// Entreprises, encadrants et stagiaires ont la même page :
// une liste, un formulaire, et les 4 opérations GET, POST, PUT, DELETE
function pageGestion({ titre, sousTitre, ajout, chemin, champs, colonnes, avecCompte = false, actions = () => [] }) {
    return async function page() {
        const lignes = await lire(chemin);

        // L'administrateur choisit le mot de passe : le compte est créé, ou le mot de passe remplacé
        const ouvrirCompte = ligne => fenetreFormulaire(`Compte de ${nomComplet(ligne)}`,
            [{ nom: 'motDePasse', titre: 'Mot de passe (8 caractères au moins)', type: 'password', requis: true, max: 72 }], {},
            async objet => {
                await api.put(`${chemin}/${ligne.id}/mot-de-passe`, objet);
                await terminer(page, `Compte prêt : connexion avec ${ligne.email}`);
            });
        const ouvrir = ligne => fenetreFormulaire(ligne ? 'Modifier' : ajout, champs, ligne ?? {}, async objet => {
            const nouveau = ligne ? null : await api.post(chemin, objet);
            if (ligne) {
                await api.put(`${chemin}/${ligne.id}`, objet);
            }
            await terminer(page, 'Enregistrement effectué');
            if (nouveau && avecCompte) {
                ouvrirCompte(nouveau); // on choisit tout de suite son mot de passe
            }
        });
        const supprimer = ligne => confirmer(`Supprimer « ${ligne.nom} » ? Cette action est définitive.`, async () => {
            await api.delete(`${chemin}/${ligne.id}`);
            await terminer(page, 'Suppression effectuée');
        });

        const zone = el('div');
        // Le filtre travaille sur les données déjà reçues, sans nouvel appel au serveur
        const filtrer = texte => zone.replaceChildren(tableau(
            [...colonnes, ['', ligne => [
                ...actions(ligne),
                avecCompte ? boutonIcone('cle', 'Mot de passe', () => ouvrirCompte(ligne)) : null,
                boutonIcone('modifier', 'Modifier', () => ouvrir(ligne)),
                boutonIcone('supprimer', 'Supprimer', () => supprimer(ligne), 'danger')]]],
            lignes.filter(ligne => Object.values(ligne).join(' ').toLowerCase().includes(texte.toLowerCase())),
            texte ? 'Aucun résultat' : 'La liste est vide'));
        filtrer('');

        afficher(
            entete(titre, sousTitre, boutonAjouter(ajout, () => ouvrir())),
            carte(`${lignes.length} au total`,
                el('input', {
                    type: 'search', class: 'recherche', placeholder: 'Rechercher...', 'aria-label': 'Rechercher',
                    oninput: evenement => filtrer(evenement.target.value)
                }),
                zone));
    };
}

const colonnePersonne = ['Nom', x => el('span', { class: 'nom' }, avatar(x), nomComplet(x))];

const entreprises = pageGestion({
    titre: 'Entreprises',
    sousTitre: 'Les entreprises qui accueillent les stages',
    ajout: 'Ajouter une entreprise',
    chemin: '/entreprises',
    champs: [
        { nom: 'nom', titre: 'Nom', requis: true, max: 255 },
        { nom: 'adresse', titre: 'Adresse', max: 255 },
        { nom: 'email', titre: 'Email', type: 'email', max: 255 },
        { nom: 'telephone', titre: 'Téléphone', type: 'tel', max: 255 }],
    colonnes: [['Nom', x => el('strong', {}, x.nom)], ['Adresse', x => x.adresse],
        ['Email', x => x.email], ['Téléphone', x => x.telephone]]
});

const encadrants = pageGestion({
    titre: 'Encadrants',
    sousTitre: 'Les enseignants qui suivent les étudiants',
    ajout: 'Ajouter un encadrant',
    chemin: '/encadrants',
    avecCompte: true,
    champs: [
        { nom: 'nom', titre: 'Nom', requis: true, max: 255 },
        { nom: 'prenom', titre: 'Prénom', requis: true, max: 255 },
        { nom: 'email', titre: 'Email', type: 'email', requis: true, max: 255 },
        { nom: 'specialite', titre: 'Spécialité', max: 255 }],
    colonnes: [colonnePersonne, ['Email', x => x.email], ['Spécialité', x => x.specialite]]
});

const stagiaires = pageGestion({
    titre: 'Stagiaires',
    sousTitre: 'Les étudiants et leur encadrant',
    ajout: 'Ajouter un stagiaire',
    chemin: '/stagiaires',
    avecCompte: true,
    champs: [
        { nom: 'nom', titre: 'Nom', requis: true, max: 255 },
        { nom: 'prenom', titre: 'Prénom', requis: true, max: 255 },
        { nom: 'email', titre: 'Email', type: 'email', requis: true, max: 255 },
        { nom: 'classe', titre: 'Classe', max: 255 }],
    colonnes: [colonnePersonne, ['Email', x => x.email], ['Classe', x => x.classe],
        ['Encadrant', x => badgeEncadrant(x.encadrantNom)]],
    actions: x => [boutonIcone('encadrants', 'Affecter un encadrant', () => affecter(x))]
});

async function affecter(stagiaire) {
    const choix = await lire('/encadrants');
    fenetreFormulaire(`Encadrant de ${nomComplet(stagiaire)}`,
        [{ nom: 'encadrantId', titre: 'Encadrant', requis: true, options: choix.map(e => ({ id: e.id, texte: nomComplet(e) })) }],
        stagiaire,
        async objet => {
            await api.put(`/stagiaires/${stagiaire.id}/encadrant`, objet);
            await terminer(stagiaires, 'Encadrant affecté');
        });
}

async function stages() {
    const [lignes, stats, listeStagiaires, listeEntreprises] = await Promise.all([
        lire('/stages'), api.get('/stages/statistiques'), lire('/stagiaires'), lire('/entreprises')]);

    const ouvrir = stage => fenetreFormulaire(stage ? 'Modifier le stage' : 'Ajouter un stage', [
        { nom: 'sujet', titre: 'Sujet', requis: true, max: 255 },
        { nom: 'dateDebut', titre: 'Date de début', type: 'date', requis: true },
        { nom: 'dateFin', titre: 'Date de fin', type: 'date', requis: true },
        // À la modification, le stagiaire et l'entreprise ne changent pas (règle du service)
        { nom: 'stagiaireId', titre: 'Stagiaire', requis: true, verrouille: stage,
            options: listeStagiaires.map(s => ({ id: s.id, texte: nomComplet(s) })) },
        { nom: 'entrepriseId', titre: 'Entreprise', requis: true, verrouille: stage,
            options: listeEntreprises.map(e => ({ id: e.id, texte: e.nom })) }],
    stage ?? {},
    async objet => {
        if (stage) {
            await api.put(`/stages/${stage.id}`, objet);
        } else {
            await api.post('/stages', objet);
        }
        await terminer(stages, 'Enregistrement effectué');
    });

    afficher(
        entete('Stages', 'Tous les stages et leur avancement', boutonAjouter('Ajouter un stage', () => ouvrir())),
        statistiques(stats),
        carte('Liste des stages', null, tableau([
            ...colonnesStage,
            ['Encadrant', x => badgeEncadrant(x.encadrantNom)],
            ['', x => boutonIcone('modifier', 'Modifier', () => ouvrir(x))]], lignes, 'Aucun stage')));
}

const periode = stage => `${date(stage.dateDebut)} - ${date(stage.dateFin)}`;
const colonnesStage = [
    ['Sujet', x => el('strong', {}, x.sujet)],
    ['Stagiaire', x => x.stagiaireNom],
    ['Entreprise', x => x.entrepriseNom],
    ['Période', periode],
    ['Avancement', x => progression(x.avancement)]];

function ficheStage(stage) {
    const ligne = (titre, valeur) => el('div', {}, el('dt', {}, titre), el('dd', {}, valeur));
    return el('dl', { class: 'fiche' },
        ligne('Entreprise', stage.entrepriseNom),
        ligne('Encadrant', badgeEncadrant(stage.encadrantNom)),
        ligne('Période', periode(stage)),
        ligne('Avancement', progression(stage.avancement)));
}

// ---------------------------------------------------------------- Encadrant

async function espaceEncadrant(id) {
    const [encadrant, listeStagiaires, listeStages] = await Promise.all([
        api.get(`/encadrants/${id}`), lire(`/encadrants/${id}/stagiaires`), lire(`/encadrants/${id}/stages`)]);
    afficher(
        entete(nomComplet(encadrant), 'Espace encadrant'),
        carte('Stages suivis', null, tableau([...colonnesStage,
            ['', x => el('a', { href: `#/stages/${x.id}` }, 'Suivre')]],
        listeStages, 'Aucun stage à suivre')),
        carte('Étudiants affectés', null, tableau([colonnePersonne, ['Email', x => x.email], ['Classe', x => x.classe]],
            listeStagiaires, 'Aucun étudiant affecté')));
}

async function suiviStage(encadrantId, stageId) {
    const [stage, etapes, reunions, observations] = await Promise.all([
        api.get(`/stages/${stageId}`), lire(`/stages/${stageId}/etapes`),
        lire(`/stages/${stageId}/reunions`), lire(`/stages/${stageId}/observations`)]);
    const livrables = await lire(`/stagiaires/${stage.stagiaireId}/livrables`);

    const base = `/encadrants/${encadrantId}`;
    const recharger = () => suiviStage(encadrantId, stageId);

    const ajouterEtape = () => fenetreFormulaire('Ajouter une étape', [
        { nom: 'titre', titre: 'Titre', requis: true, max: 255 },
        { nom: 'dateLimite', titre: 'Date limite', type: 'date', requis: true }], {},
    async objet => {
        await api.post(`${base}/stages/${stageId}/etapes`, objet);
        await terminer(recharger, 'Étape ajoutée');
    });
    const ouvrirReunion = reunion => fenetreFormulaire(reunion ? 'Modifier la réunion' : 'Planifier une réunion', [
        { nom: 'dateHeure', titre: 'Date et heure', type: 'datetime-local', requis: true },
        { nom: 'lieu', titre: 'Lieu', max: 255 },
        { nom: 'compteRendu', titre: 'Compte rendu', type: 'textarea', max: 2000 }], reunion ?? {},
    async objet => {
        if (reunion) {
            await api.put(`${base}/reunions/${reunion.id}`, objet);
        } else {
            await api.post(`${base}/stages/${stageId}/reunions`, objet);
        }
        await terminer(recharger, 'Réunion enregistrée');
    });
    const ajouterObservation = () => fenetreFormulaire('Ajouter une observation', [
        { nom: 'texte', titre: 'Observation', type: 'textarea', requis: true, max: 2000 },
        { nom: 'recommandation', titre: 'Recommandation', type: 'textarea', max: 2000 }], {},
    async objet => {
        await api.post(`${base}/stages/${stageId}/observations`, objet);
        await terminer(recharger, 'Observation ajoutée');
    });

    afficher(
        el('a', { class: 'retour', href: '#/' }, '← Mes stages'),
        entete(stage.sujet, `Stage de ${stage.stagiaireNom}`),
        el('section', { class: 'carte' }, ficheStage(stage)),
        el('div', { class: 'colonnes' },
            carte('Avancement du stage', null,
                formulaire([{ nom: 'avancement', titre: 'Avancement', type: 'range', requis: true }],
                    stage, 'Enregistrer',
                    async objet => {
                        await api.put(`${base}/stages/${stageId}/avancement`, objet);
                        await terminer(recharger, 'Avancement enregistré');
                    })),
            carte('Étapes', boutonAjouter('Étape', ajouterEtape, 'leger'),
                listeEtapes(etapes, x => x.statut === 'VALIDEE' ? badge('Validée', true)
                    : bouton('Valider', async () => {
                        await api.put(`${base}/etapes/${x.id}/validation`);
                        await terminer(recharger, 'Étape validée');
                    }))),
            carte('Réunions', boutonAjouter('Réunion', () => ouvrirReunion(), 'leger'),
                listeReunions(reunions, x => [
                    boutonIcone('modifier', 'Modifier la réunion', () => ouvrirReunion(x)),
                    boutonIcone('supprimer', 'Supprimer la réunion', () => confirmer('Supprimer cette réunion ?', async () => {
                        await api.delete(`${base}/reunions/${x.id}`);
                        await terminer(recharger, 'Réunion supprimée');
                    }), 'danger')])),
            carte('Observations', boutonAjouter('Observation', ajouterObservation, 'leger'),
                listeObservations(observations)),
            carte('Livrables', null, listeLivrables(livrables))));
}

// Ces listes servent à l'encadrant et à l'étudiant ; seuls les boutons changent

const petit = texte => el('p', { class: 'discret' }, texte);

const listeEtapes = (etapes, cote) => liste(etapes, 'Aucune étape', x => [
    [el('strong', {}, x.titre), petit('À terminer le ' + date(x.dateLimite))], cote(x)]);

const listeReunions = (reunions, cote = () => []) => liste(reunions, 'Aucune réunion', x => [
    [el('strong', {}, dateHeure(x.dateHeure)), x.lieu ? petit(x.lieu) : null,
        x.compteRendu ? el('p', {}, x.compteRendu) : null], cote(x)]);

const listeObservations = observations => liste(observations, 'Aucune observation', x => [
    [el('strong', {}, x.texte), x.recommandation ? el('p', {}, 'Recommandation : ' + x.recommandation) : null,
        petit(date(x.date))]]);

const listeLivrables = livrables => liste(livrables, 'Aucun livrable', x => [
    [el('strong', {}, x.titre),
        el('p', {}, el('a', { href: x.lien, target: '_blank', rel: 'noopener' }, x.lien)),
        petit('Déposé le ' + date(x.dateDepot))]]);

// ---------------------------------------------------------------- Étudiant stagiaire

async function espaceStagiaire(id) {
    const [stagiaire, livrables, stage] = await Promise.all([
        api.get(`/stagiaires/${id}`), lire(`/stagiaires/${id}/livrables`), monStage(id)]);
    const recharger = () => espaceStagiaire(id);

    const deposer = () => fenetreFormulaire('Déposer un livrable', [
        { nom: 'titre', titre: 'Titre', requis: true, max: 255 },
        { nom: 'lien', titre: 'Lien (https://...)', type: 'url', requis: true, max: 255 }], {},
    async objet => {
        await api.post(`/stagiaires/${id}/livrables`, objet);
        await terminer(recharger, 'Livrable déposé');
    });
    const carteLivrables = carte('Mes livrables', boutonAjouter('Livrable', deposer, 'leger'), listeLivrables(livrables));

    afficher(
        entete(nomComplet(stagiaire), 'Espace étudiant'),
        ...(stage ? await partieStage(id, stage, recharger, carteLivrables)
            : [el('section', { class: 'carte' }, el('p', { class: 'vide' }, 'Vous n\'avez pas encore de stage')), carteLivrables]));
}

// Un étudiant peut être enregistré avant d'avoir un stage : le serveur répond alors 404
async function monStage(stagiaireId) {
    try {
        return await api.get(`/stagiaires/${stagiaireId}/stage`);
    } catch (erreur) {
        if (erreur.statut === 404) {
            return null;
        }
        throw erreur;
    }
}

async function partieStage(stagiaireId, stage, recharger, carteLivrables) {
    const [etapes, reunions, observations] = await Promise.all([
        lire(`/stages/${stage.id}/etapes`), lire(`/stages/${stage.id}/reunions`),
        lire(`/stages/${stage.id}/observations`)]);
    return [
        carte(stage.sujet, null, ficheStage(stage)),
        el('div', { class: 'colonnes' },
            carte('Déclarer mon avancement', null,
                formulaire([{ nom: 'avancement', titre: 'Avancement', type: 'range', requis: true }],
                    stage, 'Déclarer',
                    async objet => {
                        await api.put(`/stagiaires/${stagiaireId}/avancement`, objet);
                        await terminer(recharger, 'Avancement enregistré');
                    })),
            carte('Étapes', null, listeEtapes(etapes, x =>
                x.statut === 'VALIDEE' ? badge('Validée', true) : badge('En cours'))),
            carte('Observations de mon encadrant', null, listeObservations(observations)),
            carte('Réunions', null, listeReunions(reunions)),
            carteLivrables)];
}

// ---------------------------------------------------------------- Navigation

// Chaque rôle a son menu et ses pages. C'est seulement l'affichage :
// le serveur vérifie les droits à chaque appel (SecurityConfig)
const espaces = {
    ADMIN: () => ({
        menu: [
            ['#/', 'accueil', 'Accueil'],
            ['#/stages', 'stages', 'Stages'],
            ['#/stagiaires', 'personnes', 'Stagiaires'],
            ['#/encadrants', 'encadrants', 'Encadrants'],
            ['#/entreprises', 'entreprises', 'Entreprises']],
        // L'adresse après # choisit la page, sans demander de HTML au serveur
        routes: [
            [/^\/?$/, accueil],
            [/^\/entreprises$/, entreprises],
            [/^\/encadrants$/, encadrants],
            [/^\/stagiaires$/, stagiaires],
            [/^\/stages$/, stages]]
    }),
    ENCADRANT: compte => ({
        menu: [['#/', 'stages', 'Mes stages']],
        routes: [
            [/^\/?$/, () => espaceEncadrant(compte.encadrantId)],
            [/^\/stages\/(\d+)$/, stageId => suiviStage(compte.encadrantId, stageId)]]
    }),
    STAGIAIRE: compte => ({
        menu: [['#/', 'stages', 'Mon stage']],
        routes: [[/^\/?$/, () => espaceStagiaire(compte.stagiaireId)]]
    })
};

let routes = [];

async function naviguer() {
    clearTimeout(nouvelEssai);
    const chemin = location.hash.slice(1);
    message('');
    fermerFenetre();
    document.querySelectorAll('nav a').forEach(a =>
        a.classList.toggle('actif', a.getAttribute('href') === (location.hash || '#/')));
    for (const [motif, page] of routes) {
        const trouve = chemin.match(motif);
        if (trouve) {
            try {
                await page(...trouve.slice(1));
                window.scrollTo(0, 0);
            } catch (erreur) {
                enCasErreur(erreur, naviguer);
            }
            return;
        }
    }
    afficher(entete('Page introuvable'));
}

// L'API ou la base est arrêtée : l'interface reste ouverte et réessaie toutes les 5 secondes
let nouvelEssai;

function enCasErreur(erreur, reessayer) {
    if (!erreur.indisponible) {
        afficher(entete('Page indisponible'));
        message(erreur.message ?? 'Erreur inattendue', true);
        return;
    }
    afficher(
        entete('Service momentanément indisponible'),
        el('section', { class: 'carte' },
            el('p', {}, erreur.message + '. L\'interface fonctionne toujours : elle se reconnectera toute seule.'),
            bouton('Réessayer maintenant', reessayer)));
    clearTimeout(nouvelEssai);
    nouvelEssai = setTimeout(reessayer, 5000);
}

function pageConnexion() {
    document.body.classList.add('sans-menu');
    afficher(
        entete('Gestion des stages', 'Connectez-vous pour ouvrir votre espace'),
        el('section', { class: 'carte' }, formulaire([
            { nom: 'email', titre: 'Email', type: 'email', requis: true },
            { nom: 'motDePasse', titre: 'Mot de passe', type: 'password', requis: true }],
        {}, 'Se connecter',
        async ({ email, motDePasse }) => {
            await seConnecter(email ?? '', motDePasse ?? '');
            await demarrer();
        })));
}

async function demarrer() {
    clearTimeout(nouvelEssai);
    let compte;
    try {
        compte = await api.get('/moi');
    } catch (erreur) {
        if (erreur.statut === 401) {
            pageConnexion();
        } else {
            enCasErreur(erreur, demarrer);
        }
        return;
    }
    const espace = espaces[compte.role](compte);
    routes = espace.routes;
    document.body.classList.remove('sans-menu');
    document.getElementById('menu').replaceChildren(...espace.menu.map(([adresse, dessin, texte]) =>
        el('a', { href: adresse }, icone(dessin), texte)));
    document.getElementById('compte').replaceChildren(
        el('span', {}, compte.nom), bouton('Se déconnecter', seDeconnecter));
    document.getElementById('vers-ssr').href = API_URL + '/';
    await naviguer();
}

window.addEventListener('hashchange', () => routes.length > 0 && naviguer());
demarrer();
