# Bilan de validation · version 1.6.1

Essais automatisés sous Windows avec le JDK 17. Les mesures de catalogue et de notes peuvent changer. Un utilisateur a confirmé le fonctionnement du JAR sur iPhone après ces essais.

## Résultats

| Contrôle | Résultat observé |
|---|---|
| Compilation | Sources compilées par javac sur le vrai AAR TachiyomiX 1.6.0. DEX produit par D8. |
| APK | Manifeste et classes contrôlés par aapt et dexdump. Alignement contrôlé par zipalign. Signatures APK v1, v2 et v3 valides. |
| JAR | Manifeste XML, classes JVM et ressources. Signature vérifiée par jarsigner en mode strict avec le certificat local. Chargement du JAR signé dans le banc de test Java. |
| 27 contrôles hors ligne | Réussis. Pagination, caractères accentués, ordre, URL, limites, dédoublonnage, repli sur album entier, erreurs, absence de note et renouvellement simulé. |
| 71 contrôles en ligne | Réussis depuis le JAR, avec OkHttp 4.12.0 et JSoup 1.17.2, puis avec OkHttp 5.4.0 et JSoup 1.22.2. Les 71 incluent 50 comparaisons de positions de pages. |
| 33 contrôles complémentaires | Réussis depuis le JAR. Les 27 rubriques ont répondu HTTP 200. Deux autres albums ont fourni des images décodables. |
| Index de boutique | Génération en dossier temporaire, décompression et relecture des champs protobuf. Comparaison des champs avec AnimeSama 1.6.4 dans l’index public Keiyoushi. Chemins et contenu du JAR, de l’APK et de l’icône contrôlés. |
| iOS | Retour utilisateur positif après installation du JAR. Les gestes, la reprise, l’APK et l’installation via la boutique n’ont pas fait l’objet d’une validation séparée sur appareil. |

## Données effectivement observées

- Vitrine de 30 séries. 403 séries dans A, 380 dans B. 4 285 séries VF distinctes sur l’ensemble des rubriques et 37 ajouts récents au moment du test. La vérification porte sur les entrées de l’index, sans ouvrir les 4 285 fiches.
- Recherche « bone » avec 23 résultats, comprenant série et album. Recherche vide contrôlée par une chaîne sans correspondance. Deux pages distinctes pour « batman ».
- Bone (1991) avec 55 numéros et Jeff Smith dans les crédits. Deux couvertures décodées à 400 × 613 et 400 × 630 pixels.
- Tome 1 de Bone avec ISBN 9782840550631, une note publique de 4,0/5 et 138 pages annoncées. Le lecteur a renvoyé 147 fichiers image. L’extension suit la liste effective.
- Le sommaire place les numéros 1, 2 et 3 aux pages 7, 33 et 57. Les 26 positions du premier numéro et les 24 du deuxième coïncident avec les positions 7 à 56 du tome. Les images 7, 32 et 33 ont été décodées en mémoire à 1 270 × 1 939, 1 244 × 1 853 et 1 273 × 1 921 pixels. Les autres positions ont été comparées par leur chemin, sans téléchargement intégral.
- Uncanny X-Men (1963) a produit 519 entrées de lecture. La première image du n° 1 a été décodée à 1 280 × 1 950. Le catalogue peut compter différemment les albums de repli et les numéros spéciaux.
- Green Lantern, tome 5, a fourni une liste de 133 images et une première page décodée à 1 988 × 3 057.

## Ce que ces tests établissent

Le code compilé traite de vraies réponses HTTP, produit des chapitres, transmet les URL au modèle Page et sait récupérer des images. Les interfaces de compilation de TachiyomiX sont des déclarations sans implémentation utilisable sur PC. Des doublures de HttpSource et des modèles, réservées au dossier tests/host, permettent de déclencher les méthodes de l’extension avec un vrai client OkHttp. Elles sont exclues des deux paquets. Le JAR a été exécuté dans ce cadre. L’APK a fait l’objet d’une vérification statique et cryptographique.

La sélection des fichiers et l’exécution du code dans le moteur propre à Tachimanga ne sont pas démontrées par ces essais. Le [parcours de validation iPhone](INSTALLATION-IPHONE.md) est nécessaire avant de déclarer cette version validée sur iOS.

## Limites fonctionnelles

- Seules les éditions françaises accessibles en ligne via le lecteur observé sont ciblées. Les éditions VO seules, fichiers privés, imports locaux et autres formats ne sont pas traités.
- Si plusieurs albums contiennent le même numéro, le premier sommaire complet correspondant dans l’ordre du site est retenu. Les pages liminaires restent accessibles depuis la fiche de l’album. Le dernier numéro comprend les éventuelles pages finales.
- Un sommaire absent, incohérent ou partiellement renseigné peut conduire à proposer l’album entier à la place du découpage. Une erreur de pagination tardive propose de rouvrir l’album. Un sommaire erroné mais plausible ne peut pas être détecté automatiquement.
- La description est construite avec les métadonnées et le sommaire disponibles. Les crédits sont limités aux huit premiers noms distincts par rôle. Les notes sont celles des albums. Aucune moyenne artificielle par série.
- Les contrôles 401, 403, 429, 500 et l’expiration ont été simulés dans les tests unitaires. Aucun essai d’accès à un contenu privé. Pas de connexion au compte, de synchronisation du journal, d’écriture d’avis ou d’appel à la fonction de téléchargement réservée du site.
- Le site peut modifier ses pages, ses règles d’accès ou ses liens temporaires. Le renouvellement automatique suppose que le moteur appelle imageRequest avec le champ Page.url d’origine. Le comportement du cache et des téléchargements de Tachimanga sur iOS reste inconnu.
