# DostiFR

Dépôt communautaire de providers CloudStream en français, avec une interface pensée pour Android TV / Google TV.

## Installation

URL du dépôt CloudStream :

```
https://raw.githubusercontent.com/Elgatito2799/DostiFR/builds/repo.json
```

**Important :** cette URL ne fonctionnera que lorsque la branche `builds` et son fichier `repo.json` auront été publiés par un workflow de publication. Le workflow actuel compile le projet, mais ne publie pas encore les fichiers sur cette branche.

Le raccourci `dostiLOL` n'est pas activé. Il faudra créer et tester une redirection externe vers l'URL ci-dessus avant de pouvoir l'utiliser dans CloudStream.

## Providers présents

- Movix
- Wiflix
- Flemmix
- French-Stream
- Purstream
- StreamCloud

La présence d'un provider dans le dépôt ne garantit pas que le site source soit disponible, que ses pages soient compatibles ou que la lecture fonctionne. Les domaines de `domains.json` sont des valeurs configurées manuellement : ils ne sont ni découverts automatiquement ni garantis sûrs ou actifs.

## Domaines

Le fichier `domains.json` contient les adresses configurées pour chaque provider. Le code du résolveur essaie les adresses déjà inscrites dans ce fichier et conserve une liste de secours intégrée au code. Il ne consulte pas automatiquement de nouvelles adresses et ne vérifie pas qu'un domaine appartient réellement au service annoncé.

N'ajoutez que des domaines que vous avez vérifiés et que vous êtes autorisé à utiliser. Évitez les sites clones, les pages de redirection inattendues et les domaines signalés comme frauduleux.

## Android TV / Google TV

- Navigation par télécommande.
- Recherche et catégories selon les capacités de chaque provider.
- Compatibilité de lecture dépendante du site source et de ses hébergeurs.

## Build

Prérequis : JDK 17 et Gradle 8.10.2.

```bash
git clone https://github.com/Elgatito2799/DostiFR.git
cd DostiFR
gradle build
```

Le workflow GitHub Actions `DostiFR Build` lance actuellement `gradle build` sur Ubuntu avec Java 17. Un résultat vert confirme que cette commande de compilation a réussi ; il ne confirme pas à lui seul que chaque provider fonctionne sur un site réel ni que le dépôt est publié dans CloudStream.

## Statut de validation

| Élément | Statut |
|---|---|
| Compilation GitHub Actions | Dernière exécution observée : réussie |
| Publication de `builds/repo.json` | Pas encore configurée dans le workflow actuel |
| Raccourci `dostiLOL` | Non activé |
| Fonctionnement réel des providers | À tester individuellement dans CloudStream |
| Domaines | Configurés manuellement, disponibilité non garantie |

## Licence

GPL-3.0 — voir [LICENSE](LICENSE).
