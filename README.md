# Comics Tracker FR pour Tachimanga

Lisez les éditions françaises de [Comics Tracker](https://comics-tracker.net) dans le lecteur intégré de Tachimanga sur iPhone. La source propose le catalogue A–Z, la recherche par titre, les nouveautés, les couvertures et les notes publiques des albums.

**[Télécharger le JAR 1.6.1](https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/livraison/ComicsTracker-fr-1.6.1.jar)** · [APK alternatif](https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/livraison/ComicsTracker-fr-1.6.1.apk) · [Guide iPhone](INSTALLATION-IPHONE.md)

## Installation sur iPhone

1. Téléchargez le **JAR** dans l’application Fichiers.
2. Dans Tachimanga, ouvrez **Parcourir → Extensions → + → Installer l’extension**.
3. Sélectionnez le JAR puis cherchez **Comics Tracker** dans les sources françaises.

Un seul fichier suffit. Le fonctionnement du JAR a été confirmé sur iPhone par un utilisateur. L’APK et l’ajout de la boutique restent à tester sur appareil.

## Ajouter la boutique

Pour retrouver l’extension dans Tachimanga, ouvrez **Parcourir → Extensions → + → Boutiques d’extensions → +** puis collez cette adresse.

```text
https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/index.pb
```

## Choisir une série ou un album

Essayez une recherche sur **Bone**. La fiche de la série présente les numéros dans l’ordre de lecture. Celle d’un tome donne accès à l’album complet avec sa couverture et ses pages supplémentaires. En l’absence de sommaire fiable, la source peut proposer l’album entier.

Projet indépendant, sans affiliation avec Comics Tracker ou Tachimanga. Aucune planche n’est hébergée dans ce dépôt. Utilisez la source uniquement pour les contenus auxquels vous avez le droit d’accéder. Les fonctions de compte et de synchronisation du site ne sont pas incluses.

**[Empreintes SHA-256](livraison/SHA256SUMS.txt)** · [Résultats et limites](VALIDATION.md) · [Architecture](TECHNIQUE.md) · [Signaler un problème](https://github.com/TGKF/tachimanga-comics-tracker/issues)

Pour signaler une erreur, indiquez la version de Tachimanga, la version d’iOS et le titre concerné. Masquez les paramètres des liens temporaires et les données de compte.

## Éléments du projet

| Chemin | Usage |
|---|---|
| [INSTALLATION-IPHONE.md](INSTALLATION-IPHONE.md) | Import et contrôle de lecture |
| [VALIDATION.md](VALIDATION.md) | Essais, résultats et limites |
| [TECHNIQUE.md](TECHNIQUE.md) | Architecture, distribution et sources consultées |
| [livraison](livraison/) | JAR, APK, empreintes et dépôt |
| [src](src/) | Source Java, catalogue et lecteur |
| AndroidManifest.xml, res, assets | Métadonnées, icône et licence de minimal-json |
| build.py, dependencies.json | Compilation et dépendances verrouillées |
| tests | Contrôles de fonctionnement et de distribution |
| CREER-DEPOT.cmd, depot.py | Création facultative de la boutique HTTPS |

## Recompiler sous Windows 64 bits

Python 3.11 ou supérieur, curl.exe et tar.exe doivent être disponibles. Depuis ce dossier, PowerShell accepte les commandes suivantes.

```powershell
python -X utf8 build.py --test --no-apk
python -X utf8 build.py --live --from-jar --no-apk
python -X utf8 build.py --live --from-jar --modern --no-apk
python -X utf8 build.py --sweep --from-jar --no-apk
python -B -X utf8 tests/check_delivery.py
```

La première commande télécharge au besoin les outils dans le dossier voisin `../.work`, contrôle leurs empreintes SHA-256 puis compile avec le véritable AAR TachiyomiX. Les tests réseau sont facultatifs. Le dernier contrôle utilise un domaine réservé en dossier temporaire, sans publication.

Pour reconstruire et signer les deux formats, utiliser `python -X utf8 build.py --test`. Le script utilise le dossier voisin **privé** `../.signature-comicstracker`. Conservez ce dossier hors ligne et séparé des livrables. Il contient la clé et sa phrase secrète. Il est indispensable pour signer les mises à jour avec la même identité. Ne publiez ni ce dossier ni le cache de travail.

Le dépôt ne contient aucune clé privée. Sur un autre PC, restaurez la clé d'origine pour une mise à jour. Pour une compilation indépendante, travaillez dans une copie avec un dossier livraison vide et sans clé existante. Le script créera alors une nouvelle identité. Ne distribuez pas deux versions différentes sous le même code de version. Avant une nouvelle publication, incrémentez la version et le code dans le manifeste, les deux scripts, les contrôles et les noms de fichiers.

Les paquets officiels de compilation exposent encore les méthodes historiques de HttpSource. Le compilateur signale leur dépréciation. Les tests emploient ces mêmes méthodes et vérifient leur résultat. Voir les [limites de la validation](VALIDATION.md).
