# Développement de Comics Tracker FR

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
