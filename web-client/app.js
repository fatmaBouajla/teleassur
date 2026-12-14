// Tous les appels passent par la gateway (authentification JWT)
const GATEWAY = "http://localhost:8888";

// Session courante : {token, role, username}, null si déconnecté
let session = null;

// Échappe le HTML pour éviter les injections XSS
function esc(valeur) {
    if (valeur === null || valeur === undefined) return "-";
    return String(valeur).replace(/[&<>"']/g, c =>
        ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c]));
}

function badge(texte, classe) {
    return `<span class="badge ${classe}">${esc(texte)}</span>`;
}

function nombre(valeur, decimales, unite = "") {
    return valeur === null || valeur === undefined ? "-" : Number(valeur).toFixed(decimales) + unite;
}

function date(valeur) {
    return valeur ? esc(valeur.replace("T", " ")) : "-";
}

function afficherErreur(texte) {
    const zone = document.getElementById("message");
    zone.textContent = texte;
    zone.classList.toggle("cache", !texte);
}

function estGestionnaire() {
    return session !== null && session.role === "GESTIONNAIRE";
}

// Appel HTTP vers la gateway avec le jeton ; gère 401 (déconnexion) et 403
async function appeler(chemin, options = {}) {
    const entetes = {};
    if (options.body) entetes["Content-Type"] = "application/json";
    if (session) entetes["Authorization"] = "Bearer " + session.token;
    const reponse = await fetch(GATEWAY + chemin, {...options, headers: entetes});

    if (reponse.status === 401) {
        deconnecter("Session expirée : reconnectez-vous.");
        throw new Error("Session expirée");
    }
    if (reponse.status === 403) {
        throw new Error("Accès refusé pour votre rôle");
    }
    const corps = reponse.status === 204 ? null : await reponse.json();
    if (!reponse.ok) {
        throw new Error(corps && corps.erreur ? corps.erreur : "Erreur HTTP " + reponse.status);
    }
    return corps;
}

// Connexion : récupère le JWT auprès du service d'authentification
document.getElementById("form-connexion").addEventListener("submit", async evenement => {
    evenement.preventDefault();
    const zoneErreur = document.getElementById("erreur-connexion");
    try {
        const reponse = await fetch(GATEWAY + "/auth/login", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                username: document.getElementById("login-username").value.trim(),
                password: document.getElementById("login-password").value
            })
        });
        const corps = await reponse.json();
        if (!reponse.ok) throw new Error(corps.erreur || "Connexion impossible");

        session = {token: corps.token, role: corps.role, username: corps.username};
        zoneErreur.classList.add("cache");
        document.getElementById("login-password").value = "";
        ouvrirSession();
    } catch (e) {
        zoneErreur.textContent = e.message === "Failed to fetch" ? "Gateway injoignable" : e.message;
        zoneErreur.classList.remove("cache");
    }
});

// Adapte l'interface au rôle (l'assuré n'a pas accès au tableau de bord)
function ouvrirSession() {
    document.body.classList.remove("deconnecte");
    document.body.classList.toggle("assure", !estGestionnaire());
    document.getElementById("utilisateur").textContent = session.username + " - " + session.role;
    afficherErreur("");
    afficherOnglet(estGestionnaire() ? "tableau" : "sinistres");
}

// Oublie le jeton et vide toutes les données affichées
function deconnecter(message = "") {
    session = null;
    document.body.classList.add("deconnecte");
    document.body.classList.remove("assure");
    document.querySelectorAll(".panneau").forEach(p => p.classList.add("cache"));
    ["fiches", "journal", "liste-sinistres", "liste-depannages", "resultat-contrat"]
        .forEach(id => document.getElementById(id).innerHTML = "");
    afficherErreur("");
    const zoneErreur = document.getElementById("erreur-connexion");
    zoneErreur.textContent = message;
    zoneErreur.classList.toggle("cache", !message);
}

document.getElementById("deconnexion").addEventListener("click", () => deconnecter());

// Affiche un onglet et charge ses données
function afficherOnglet(cible) {
    document.querySelectorAll(".onglet").forEach(b => b.classList.toggle("actif", b.dataset.cible === cible));
    document.querySelectorAll(".panneau").forEach(p => p.classList.toggle("cache", p.id !== cible));
    if (cible === "tableau") rafraichirTableauDeBord();
    if (cible === "sinistres") chargerSinistresEtDepannages();
}

document.querySelectorAll(".onglet").forEach(bouton =>
    bouton.addEventListener("click", () => afficherOnglet(bouton.dataset.cible)));

// Requête GraphQL des fiches d'accident, filtres optionnels
const REQUETE_FICHES = `
    query($gravite: String, $couvert: Boolean) {
        fiches(gravite: $gravite, couvert: $couvert) {
            id dateAccident immatriculation nomAssure numeroContrat formule gravite
            vitesseAvantChoc deceleration couvert numeroDeclaration
            sinistreId depannageId statutDepannage latitude longitude
        }
    }`;

async function chargerFiches() {
    const gravite = document.getElementById("filtre-gravite").value;
    const couvert = document.getElementById("filtre-couvert").value;
    const variables = {
        gravite: gravite || null,
        couvert: couvert === "" ? null : couvert === "true"
    };
    const reponse = await appeler("/graphql", {
        method: "POST",
        body: JSON.stringify({query: REQUETE_FICHES, variables})
    });
    if (reponse.errors) throw new Error(reponse.errors[0].message);

    const lignes = reponse.data.fiches.map(f => `
        <tr>
            <td>${esc(f.id)}</td>
            <td>${date(f.dateAccident)}</td>
            <td><strong>${esc(f.immatriculation)}</strong></td>
            <td>${esc(f.nomAssure)}</td>
            <td>${esc(f.numeroContrat)}<br><small>${esc(f.formule)}</small></td>
            <td>${badge(f.gravite, f.gravite === "GRAVE" ? "ko" : "attention")}</td>
            <td>${nombre(f.vitesseAvantChoc, 1, " km/h")}</td>
            <td>${nombre(f.deceleration, 1, " g")}</td>
            <td>${f.couvert ? badge("Couvert", "ok") : badge("Non couvert", "ko")}</td>
            <td>${esc(f.numeroDeclaration)}</td>
            <td>${esc(f.sinistreId)}</td>
            <td>${f.depannageId ? "n°" + esc(f.depannageId) + " " + badge(f.statutDepannage, "neutre") : "-"}</td>
            <td>${nombre(f.latitude, 4)}, ${nombre(f.longitude, 4)}</td>
        </tr>`);
    document.getElementById("fiches").innerHTML = lignes.length
        ? lignes.join("")
        : `<tr><td class="vide" colspan="13">Aucune fiche. Lancez le simulateur : docker compose run --rm boitier-simulateur "123 TU 4567"</td></tr>`;
}

function classeResultat(resultat) {
    return {OK: "ok", IGNOREE: "neutre", ERREUR: "ko"}[resultat] || "neutre";
}

// Journal des workflows de l'orchestrateur, étape par étape
async function chargerJournal() {
    const executions = await appeler("/api/orchestrateur/executions");
    const blocs = executions.map(ex => `
        <div class="execution">
            <div class="titre">${esc(ex.immatriculation)} - alerte ${esc(ex.gravite)}<span>${date(ex.dateExecution)}</span></div>
            ${ex.etapes.map(e => `
                <div class="etape">
                    <span class="nom">${esc(e.nom)}</span>
                    ${badge(e.resultat, classeResultat(e.resultat))}
                    <span class="msg">${esc(e.message)}</span>
                </div>`).join("")}
        </div>`);
    document.getElementById("journal").innerHTML = blocs.length
        ? blocs.join("")
        : `<p class="aide">Aucune exécution pour le moment.</p>`;
}

async function rafraichirTableauDeBord() {
    try {
        await Promise.all([chargerFiches(), chargerJournal()]);
        afficherErreur("");
    } catch (e) {
        if (session) afficherErreur("Tableau de bord indisponible : " + e.message);
    }
}

document.getElementById("filtre-gravite").addEventListener("change", rafraichirTableauDeBord);
document.getElementById("filtre-couvert").addEventListener("change", rafraichirTableauDeBord);

// Rafraîchissement automatique du tableau de bord toutes les 3 s
setInterval(() => {
    if (estGestionnaire() && !document.getElementById("tableau").classList.contains("cache")) {
        rafraichirTableauDeBord();
    }
}, 3000);

// Boutons de changement de statut (bouton du statut actuel désactivé)
function boutonsStatut(type, id, statutActuel, statuts) {
    return statuts.map(s =>
        `<button class="petit" ${s === statutActuel ? "disabled" : ""}
                 onclick="changerStatut('${type}', ${id}, '${s}')">${s}</button>`).join("");
}

async function chargerSinistresEtDepannages() {
    try {
        const sinistres = await appeler("/api/sinistres");
        document.getElementById("liste-sinistres").innerHTML = sinistres.length ? sinistres.map(s => `
            <tr>
                <td>${esc(s.id)}</td>
                <td><strong>${esc(s.immatriculation)}</strong></td>
                <td>${esc(s.numeroContrat)}</td>
                <td>${date(s.dateAccident)}</td>
                <td>${esc(s.gravite)}</td>
                <td>${s.couvert ? badge("Oui", "ok") : badge("Non", "ko")}</td>
                <td>${esc(s.numeroDeclaration)}</td>
                <td>${badge(s.statut, s.statut === "CLOS" ? "neutre" : "attention")}</td>
                ${estGestionnaire() ? `<td>${boutonsStatut("sinistres", s.id, s.statut, ["OUVERT", "EN_COURS", "CLOS"])}</td>` : ""}
            </tr>`).join("") : `<tr><td class="vide" colspan="9">Aucun sinistre.</td></tr>`;

        if (estGestionnaire()) {
            const depannages = await appeler("/api/depannages");
            document.getElementById("liste-depannages").innerHTML = depannages.length ? depannages.map(d => `
                <tr>
                    <td>${esc(d.id)}</td>
                    <td>${esc(d.sinistreId)}</td>
                    <td>${date(d.dateDemande)}</td>
                    <td>${nombre(d.latitude, 4)}, ${nombre(d.longitude, 4)}</td>
                    <td>${badge(d.statut, d.statut === "TERMINE" ? "ok" : "attention")}</td>
                    <td>${boutonsStatut("depannages", d.id, d.statut, ["DEMANDE", "EN_ROUTE", "TERMINE"])}</td>
                </tr>`).join("") : `<tr><td class="vide" colspan="6">Aucun dépannage.</td></tr>`;
        }
        afficherErreur("");
    } catch (e) {
        if (session) afficherErreur("Service REST indisponible : " + e.message);
    }
}

// PATCH du statut puis rechargement des listes
async function changerStatut(type, id, statut) {
    try {
        await appeler(`/api/${type}/${id}/statut`, {method: "PATCH", body: JSON.stringify({statut})});
        await chargerSinistresEtDepannages();
    } catch (e) {
        if (session) afficherErreur(e.message);
    }
}

document.getElementById("actualiser").addEventListener("click", chargerSinistresEtDepannages);

// Vérification d'un contrat par immatriculation (SOAP via l'orchestrateur)
document.getElementById("form-contrat").addEventListener("submit", async evenement => {
    evenement.preventDefault();
    const immatriculation = document.getElementById("immatriculation").value.trim();
    const zone = document.getElementById("resultat-contrat");
    try {
        const c = await appeler("/api/orchestrateur/contrats/" + encodeURIComponent(immatriculation));
        zone.innerHTML = `
            <div class="fiche-contrat">
                <dl>
                    <dt>Numéro de contrat</dt><dd>${esc(c.numeroContrat)}</dd>
                    <dt>Assuré</dt><dd>${esc(c.nomAssure)}</dd>
                    <dt>CIN</dt><dd>${esc(c.cinAssure)}</dd>
                    <dt>Immatriculation</dt><dd>${esc(c.immatriculation)}</dd>
                    <dt>Formule</dt><dd>${esc(c.formule)}</dd>
                    <dt>Garantie assistance</dt><dd>${c.garantieAssistance ? badge("Oui", "ok") : badge("Non", "ko")}</dd>
                    <dt>Statut</dt><dd>${badge(c.statut, c.statut === "ACTIF" ? "ok" : "ko")}</dd>
                    <dt>Fin de validité</dt><dd>${esc(c.dateFin)}</dd>
                </dl>
            </div>`;
        afficherErreur("");
    } catch (e) {
        zone.innerHTML = session ? `<p class="message">${esc(e.message)}</p>` : "";
    }
});
