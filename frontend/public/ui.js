// Petites fonctions pour construire la page

// Crée un élément HTML : el('a', { href: '#/' }, 'Accueil')
// Le texte est ajouté comme du texte, jamais comme du HTML (protège contre le XSS)
export function el(balise, attributs = {}, ...enfants) {
    const element = document.createElement(balise);
    for (const [nom, valeur] of Object.entries(attributs)) {
        if (nom === 'onclick' || nom === 'oninput') {
            element.addEventListener(nom.slice(2), valeur);
        } else if (valeur !== undefined && valeur !== null && valeur !== false) {
            element.setAttribute(nom, valeur === true ? '' : valeur);
        }
    }
    element.append(...enfants.filter(e => e !== null && e !== undefined));
    return element;
}

// ---------------------------------------------------------------- Icônes

const DESSINS = {
    accueil: 'M3 11l9-8 9 8M5 9.5V21h14V9.5M10 21v-6h4v6',
    stages: 'M3 8h18v12H3zM9 8V4h6v4M3 13h18',
    personnes: 'M9 11a4 4 0 100-8 4 4 0 000 8M2 21c0-4 3-6 7-6s7 2 7 6M16 3.5a4 4 0 010 7M18 15.5c2.5 .8 4 2.6 4 5.5',
    encadrants: 'M2 9l10-5 10 5-10 5zM6 11.5V17c3 2.5 9 2.5 12 0v-5.5M22 9v6',
    entreprises: 'M4 21V4h10v17M14 9h6v12M2 21h20M8 8h2M8 12h2M8 16h2M17 13h0M17 17h0',
    termine: 'M12 21a9 9 0 100-18 9 9 0 000 18M8 12l3 3 5-6',
    avancement: 'M4 20V10M10 20V4M16 20v-8M21 20H3',
    ajouter: 'M12 5v14M5 12h14',
    modifier: 'M4 20l1-5L16 4l4 4L9 19zM14 6l4 4',
    cle: 'M8 19a4 4 0 100-8 4 4 0 000 8M11 12L20 3M16 7l3 3',
    supprimer: 'M4 7h16M9 7V4h6v3M6 7l1 14h10l1-14M10 11v6M14 11v6'
};

export function icone(nom) {
    const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('viewBox', '0 0 24 24');
    svg.setAttribute('aria-hidden', 'true');
    const trait = document.createElementNS('http://www.w3.org/2000/svg', 'path');
    trait.setAttribute('d', DESSINS[nom]);
    svg.append(trait);
    return svg;
}

// ---------------------------------------------------------------- Messages et fenêtres

let minuterie;

// Message en bas de l'écran ; un succès disparaît après 4 secondes
export function message(texte, echec = false) {
    const zone = document.getElementById('message');
    clearTimeout(minuterie);
    zone.textContent = texte;
    zone.className = echec ? 'echec' : '';
    zone.hidden = !texte;
    if (texte && !echec) {
        minuterie = setTimeout(() => { zone.hidden = true; }, 4000);
    }
}

export function ouvrirFenetre(titre, ...elements) {
    const fenetre = document.getElementById('fenetre');
    fenetre.replaceChildren(el('h2', { id: 'fenetre-titre' }, titre), ...elements);
    message('');
    fenetre.showModal();
}

export function fermerFenetre() {
    document.getElementById('fenetre').close();
}

// Demande une confirmation avant une suppression
export function confirmer(question, action) {
    ouvrirFenetre('Confirmer la suppression',
        el('p', {}, question),
        el('div', { class: 'boutons' },
            bouton('Annuler', fermerFenetre, 'leger'),
            bouton('Supprimer', async () => {
                fermerFenetre();
                await action();
            }, 'danger')));
}

// ---------------------------------------------------------------- Boutons

// Un bouton qui lance une action et affiche l'erreur éventuelle
export function bouton(contenu, action, classe, titre) {
    return el('button', {
        type: 'button',
        class: classe,
        title: titre,
        'aria-label': titre,
        onclick: async () => {
            try {
                await action();
            } catch (erreur) {
                message(erreur.message, true);
            }
        }
    }, ...[contenu].flat());
}

export const boutonAjouter = (texte, action, classe) => bouton([icone('ajouter'), texte], action, classe);
export const boutonIcone = (nom, titre, action, classe = '') => bouton(icone(nom), action, 'icone ' + classe, titre);

// ---------------------------------------------------------------- Blocs de la page

export function entete(titre, sousTitre, ...actions) {
    return el('div', { class: 'entete' },
        el('div', {}, el('h1', {}, titre), sousTitre ? el('p', {}, sousTitre) : null),
        ...actions);
}

export function carte(titre, action, ...elements) {
    return el('section', { class: 'carte' },
        el('div', { class: 'carte-titre' }, el('h2', {}, titre), action),
        ...elements);
}

export const vide = texte => el('p', { class: 'vide' }, texte);

export function chiffre(nomIcone, valeur, texte) {
    return el('div', { class: 'chiffre' }, icone(nomIcone),
        el('div', {}, el('strong', {}, valeur), el('span', {}, texte)));
}

export function avatar(personne) {
    return el('span', { class: 'avatar', 'aria-hidden': 'true' }, (personne.prenom[0] + personne.nom[0]).toUpperCase());
}

export function progression(pourcentage) {
    return el('div', { class: 'progression' + (pourcentage === 100 ? ' finie' : '') },
        el('div', {}, el('span', { style: `width: ${pourcentage}%` })), pourcentage + ' %');
}

// colonnes : [['Nom', ligne => ligne.nom], ...] ; titre vide = colonne des boutons
export function tableau(colonnes, lignes, texteVide) {
    if (lignes.length === 0) {
        return vide(texteVide);
    }
    const titres = el('tr', {}, ...colonnes.map(([titre]) => el('th', {}, titre)));
    const corps = lignes.map(ligne =>
        el('tr', {}, ...colonnes.map(([titre, valeur]) =>
            el('td', { class: titre ? null : 'actions' }, ...[valeur(ligne) ?? '-'].flat()))));
    return el('div', { class: 'tableau' }, el('table', {}, el('thead', {}, titres), el('tbody', {}, ...corps)));
}

// Liste d'éléments : afficher(element) renvoie [contenu, partie de droite]
export function liste(elements, texteVide, afficher) {
    if (elements.length === 0) {
        return vide(texteVide);
    }
    return el('ul', { class: 'liste' }, ...elements.map(element => {
        const [contenu, cote] = afficher(element);
        return el('li', {}, el('div', {}, ...contenu), el('div', { class: 'cote' }, ...[cote ?? []].flat()));
    }));
}

// ---------------------------------------------------------------- Formulaires

// champs : [{ nom, titre, type, requis, options, max }, ...]
// envoyer reçoit un objet { nomDuChamp: valeur } prêt à devenir du JSON
export function formulaire(champs, valeurs, texteBouton, envoyer) {
    const form = el('form', { novalidate: true });
    const erreurGenerale = el('p', { class: 'erreur generale', role: 'alert' });
    form.append(erreurGenerale);

    for (const champ of champs) {
        const id = 'champ-' + champ.nom;
        const attributs = { id, name: champ.nom, required: champ.requis, maxlength: champ.max };
        const titre = el('label', { for: id }, champ.titre + (champ.requis ? ' *' : ''));
        let saisie;
        if (champ.options) {
            saisie = el('select', attributs, el('option', { value: '' }, 'Choisir...'),
                ...champ.options.map(o => el('option', { value: o.id }, o.texte)));
        } else if (champ.type === 'textarea') {
            saisie = el('textarea', { ...attributs, rows: 3 });
        } else {
            saisie = el('input', { ...attributs, type: champ.type ?? 'text' });
        }
        saisie.value = valeurs[champ.nom] ?? '';
        saisie.disabled = Boolean(champ.verrouille);
        if (champ.type === 'range') {
            // Le titre suit la position du curseur : « Avancement : 60 % »
            const suivre = () => { titre.textContent = `${champ.titre} : ${saisie.value} %`; };
            saisie.addEventListener('input', suivre);
            suivre();
        }
        form.append(el('div', { class: 'champ', 'data-champ': champ.nom },
            titre, saisie, el('span', { class: 'erreur' })));
    }
    const envoi = el('button', { type: 'submit' }, texteBouton);
    form.append(el('div', { class: 'boutons' }, envoi));

    form.addEventListener('submit', async evenement => {
        evenement.preventDefault(); // pas de rechargement : c'est JavaScript qui envoie
        form.querySelectorAll('.erreur').forEach(zone => { zone.textContent = ''; });
        form.querySelectorAll('.invalide').forEach(zone => zone.classList.remove('invalide'));
        const objet = {};
        for (const champ of champs) {
            // Champ vide -> null, pour que le serveur le voie comme absent
            const valeur = form.elements[champ.nom].value;
            // Un mot de passe est envoyé tel quel, même avec des espaces
            objet[champ.nom] = (champ.type === 'password' ? valeur : valeur.trim()) || null;
        }
        envoi.disabled = true;
        try {
            await envoyer(objet);
        } catch (erreur) {
            erreurGenerale.textContent = erreur.message;
            // Le serveur donne un message par champ : on l'affiche au bon endroit
            for (const [nom, texte] of Object.entries(erreur.champs ?? {})) {
                const zone = form.querySelector(`[data-champ="${nom}"]`);
                if (zone) {
                    zone.classList.add('invalide');
                    zone.querySelector('.erreur').textContent = texte;
                }
            }
        } finally {
            envoi.disabled = false;
        }
    });
    return form;
}

// Ouvre un formulaire dans une fenêtre ; elle reste ouverte si le serveur refuse
export function fenetreFormulaire(titre, champs, valeurs, envoyer) {
    ouvrirFenetre(titre, formulaire(champs, valeurs, 'Enregistrer', envoyer));
    document.querySelector('#fenetre form .boutons').prepend(bouton('Annuler', fermerFenetre, 'leger'));
}

// ---------------------------------------------------------------- Dates

export function date(texte) {
    return texte ? new Date(texte + 'T00:00').toLocaleDateString('fr-FR') : '';
}

export function dateHeure(texte) {
    return texte ? new Date(texte).toLocaleString('fr-FR', { dateStyle: 'long', timeStyle: 'short' }) : '';
}
