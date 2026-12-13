# DostiFR

Dépôt d'extensions **CloudStream 4.x** en français, optimisé Android TV / Google TV.

Providers inclus :
- **Movix** (prioritaire) — films, séries, animés ; résolution automatique de domaine
- **Wiflix**
- **Flemmix**
- **French-Stream**
- **Purstream** (statut : non vérifié)
- **StreamCloud** (statut : non vérifié)

Licence : **GPL-3.0**

---

## Installation Android TV (recommandé)

### Code court : `dostiLOL`

1. Ouvrir **CloudStream**
2. **Paramètres → Extensions → Ajouter un dépôt**
3. Dans le champ URL, saisir uniquement :

```
dostiLOL
```

4. Valider, puis installer les extensions voulues (Movix en premier).

> **Important :** le shortcode `dostiLOL` doit être configuré (Cuttly ou service compatible CloudStream) pour pointer vers :
> `https://raw.githubusercontent.com/Elgatito2799/DostiFR/builds/repo.json`
>
> Tant que le redirect n'est pas actif, utiliser l'URL complète ci-dessous.

### URL complète (secours)

```
https://raw.githubusercontent.com/Elgatito2799/DostiFR/builds/repo.json
```

ou via le schéma CloudStream :

```
cloudstreamrepo://raw.githubusercontent.com/Elgatito2799/DostiFR/builds/repo.json
```

---

## Surveillance automatique des domaines Movix

Movix change souvent d'adresse. DostiFR gère ça sans réinstallation :

1. **domains.json** (racine du dépôt) liste le domaine primaire + fallbacks.
2. Workflow GitHub **movix-monitor** tourne toutes les **6 heures** :
   - teste chaque domaine (HEAD)
   - lit éventuellement le portail `movix.online` pour de nouvelles adresses
   - ne remplace **jamais** un domaine qui répond par un domaine non testé
   - commit le `domains.json` mis à jour
3. Le provider **Movix** télécharge `domains.json` depuis GitHub, le met en cache ~10 min, et essaie les domaines dans l'ordre jusqu'à en trouver un joignable.

Vous n'avez pas à changer de lien ni à réinstaller l'extension quand Movix migre.

---

## Expérience Android TV

- Navigation télécommande (pas de saisie obligatoire pour le parcours)
- Affiches lisibles, titres en français
- Catégories simples (Films, Séries, récents, genres)
- Recherche disponible mais optionnelle
- Lecture m3u8 / extracteurs standards
- Épisodes listés clairement

---

## Structure du projet

```
DostiFR/
├── build.gradle.kts
├── settings.gradle.kts
├── domains.json
├── repo.json
├── shared/          # DomainResolver
├── Movix/
├── Wiflix/
├── Flemmix/
├── FrenchStream/
├── Purstream/
├── StreamCloud/
└── .github/workflows/
    ├── build.yml
    └── movix-monitor.yml
```

Kotlin / JVM 17 · minSdk 21 · CloudStream library SNAPSHOT.

---

## Build local

Prérequis : JDK 17, Android SDK.

```bash
git clone https://github.com/Elgatito2799/DostiFR.git
cd DostiFR
# Générer le wrapper si besoin : gradle wrapper --gradle-version 8.7
./gradlew :Movix:make
./gradlew make   # tous les modules
```

Les `.cs3` apparaissent dans chaque module `build/` et sont collectés dans `builds/` par le workflow CI.

---

## CI / Publication

- **build.yml** : push, PR, manuel, cron 6 h → compile, génère `plugins.json` + `repo.json`, publie la branche `builds`.
- **movix-monitor.yml** : cron 6 h + manuel → met à jour `domains.json` si un domaine vivant change.
- Les builds cassés ne sont pas publiés (échec de job = pas de push `builds`).

Aucun secret n'est exposé : uniquement `GITHUB_TOKEN` fourni par Actions.

---

## Shortcode dostiLOL — activation manuelle

1. Créer un compte [Cutt.ly](https://cutt.ly) (ou service court compatible).
2. Créer un lien personnalisé `dostiLOL` → destination :
   `https://raw.githubusercontent.com/Elgatito2799/DostiFR/builds/repo.json`
3. Vérifier que CloudStream résout bien le code (Paramètres → Extensions → Ajouter).
4. Documenter dans ce README une fois le redirect **testé**.

Tant que ce n'est pas fait, le shortcode n'est **pas** actif. Utiliser l'URL complète.

---

## Signaler un problème

- Domaine Movix mort : ouvrir une issue avec la date et le FAI.
- Provider qui ne charge plus : préciser le nom + capture si possible.
- Build CI rouge : coller le log Actions.

---

## Notes de statut

| Provider       | Statut        | Notes                                      |
|----------------|---------------|--------------------------------------------|
| Movix          | OK            | Domaine auto, prioritaire                  |
| Wiflix         | OK            | Fallbacks dans domains.json                |
| Flemmix        | OK            | Fallbacks dans domains.json                |
| French-Stream  | OK            | Miroirs fsXX.lol + portail                 |
| Purstream      | Non vérifié   | Skeleton, à valider sur domaine live       |
| StreamCloud    | Non vérifié   | Skeleton, à valider sur domaine live       |

Les providers « non vérifiés » sont livrés pour la structure du dépôt ; ne les activez en production qu'après confirmation d'un domaine et des sélecteurs.

---

## Licence

GPL-3.0 — voir `LICENSE`.
