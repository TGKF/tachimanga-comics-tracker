# Installer Comics Tracker sur iPhone

[English](INSTALLATION-IPHONE.en.md) · [Accueil](README.md#français)

## Import local recommandé

1. Sur l’iPhone, [téléchargez ComicsTracker-fr-1.6.1.jar](https://github.com/TGKF/tachimanga-comics-tracker/releases/download/v1.6.1/ComicsTracker-fr-1.6.1.jar). Enregistrez-le dans **Fichiers**. Si vous l’avez téléchargé dans Safari, cherchez-le dans **Téléchargements**. Depuis un PC, vous pouvez aussi le transférer par iCloud Drive.
2. Dans **Tachimanga**, ouvrez **Parcourir → Extensions → +**.
3. Choisissez **Installer l’extension** et sélectionnez le fichier **.jar**.
4. Si l’application demande de faire confiance à l’extension, vérifiez l’origine du fichier. Si une empreinte de certificat est affichée, comparez-la à celle indiquée plus bas.
5. Ouvrez **Parcourir → Sources**, affichez le français et cherchez **Comics Tracker**. Si vous avez filtré le contenu mixte, vérifiez ce filtre.

Si l’import du JAR échoue, utilisez le même menu avec [ComicsTracker-fr-1.6.1.apk](https://github.com/TGKF/tachimanga-comics-tracker/releases/download/v1.6.1/ComicsTracker-fr-1.6.1.apk). iOS ne lance pas l’APK en tant qu’application autonome. C’est Tachimanga qui l’importe. Les deux fichiers ont le même identifiant et la même clé de signature. Installez un seul des deux.

Cette procédure suit le [guide d’import de Tachimanga](https://tachimanga.app/help/guides/extensions.html). Aucun compte de boutique, serveur local ou ordinateur allumé en permanence n’est nécessaire.

## Installer depuis la boutique du projet

Si le JAR est déjà installé, vous pouvez passer directement à la lecture. Cette autre méthode reste à tester sur iPhone.

1. Ouvrez **Parcourir → Extensions → + → Boutiques d’extensions → +**.
2. Collez l’adresse ci-dessous et validez l’ajout de la boutique.
3. Revenez dans **Extensions**, recherchez **Comics Tracker** et touchez **Installer**. Ouvrez ensuite la source dans **Parcourir → Sources**.

```text
https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/index.pb
```

## Premier essai de lecture

Utilisez une édition à laquelle vous avez le droit d’accéder. Les repères ci-dessous ont été vérifiés côté réseau le 23 décembre 2026.

1. Vérifiez que la vitrine et les couvertures apparaissent. Recherchez **Bone**.
2. Ouvrez **Bone (1991)**. La fiche de la série comportait 55 numéros lors des essais. Choisissez le **n° 1**, au bas de la liste si elle est triée du plus récent au plus ancien.
3. Choisissez le mode de lecture **de gauche à droite** dans Tachimanga si nécessaire. Vérifiez que le lecteur habituel affiche les images et que vous pouvez zoomer, avancer et revenir en arrière.
4. Le n° 1 comptait 26 pages. Passez de sa dernière page au n° 2, qui en comptait 24. Vérifiez l’absence de répétition ou de saut. Revenez en arrière, fermez la lecture et rouvrez-la pour contrôler la reprise locale.
5. Dans les résultats de **Bone**, ouvrez maintenant **Bone Tome 1: La Forêt sans retour**. La fiche de cet album donne le sommaire et la note publique si elle existe. Le chapitre **Album complet** commence à la couverture et comportait 147 images.
6. Recherchez **Batman** et faites défiler pour déclencher la deuxième page de résultats. Essayez ensuite une nouveauté.

## En cas de difficulté

- **Fichier grisé** — Vérifiez qu’il est téléchargé sur l’iPhone et se termine bien par .jar ou .apk. Ne sélectionnez ni l’archive du projet ni un index JSON.
- **Source invisible** — Vérifiez la présence de l’extension dans la liste installée, sa confiance et les filtres de langue ou de contenu. Relancez Tachimanga.
- **Erreur 401 ou 403** — L’accès a été refusé. Vérifiez dans Safari que la fiche est encore publique. Une session Safari ne se transfère pas automatiquement à l’extension. N’envoyez aucun mot de passe, cookie ou lien d’image temporaire.
- **Erreur 429** — Attendez avant de réessayer.
- **Images expirées ou sommaire modifié** — Actualisez la fiche et rouvrez le numéro. Essayez la fiche de l’album complet pour contrôler l’ordre d’origine.

Si les deux formats échouent, relevez la version de Tachimanga, la version d’iOS, le format essayé, l’étape, le titre et le message exact. Masquez les paramètres des URL sur toute capture.

## Empreintes

Le certificat local commun aux deux fichiers a pour empreinte SHA-256

```text
c3cf957ca3ec562f1428fcf419383ae9d2503893228b1230b12965b4b3a65212
```

Les empreintes des fichiers eux-mêmes figurent dans [SHA256SUMS.txt](livraison/SHA256SUMS.txt). Sur Windows, vous pouvez les comparer avec `Get-FileHash .\livraison\ComicsTracker-fr-1.6.1.* -Algorithm SHA256`.

## Héberger sa propre boutique

Avec un hébergement HTTPS public de votre choix, lancez **CREER-DEPOT.cmd** sur le PC. Saisissez l’adresse complète du futur dossier, sans ajouter le nom de fichier index.pb. Le script fabrique **livraison/depot/index.pb** et **livraison/depot-https.zip** avec les URL réelles des deux paquets et de l’icône.

Publiez uniquement le contenu du dossier **livraison/depot** à cette adresse en conservant les sous-dossiers. Vérifiez que les fichiers se téléchargent sans connexion et sans page HTML intermédiaire. Copiez l’URL complète affichée par le script, terminée par **/index.pb**. Dans Tachimanga, choisissez **Parcourir → Extensions → + → Boutiques d’extensions → +** et collez cette URL. L’index existant de Keiyoushi peut rester en place.

Pour utiliser la boutique de ce projet, suivez les [étapes ci-dessus](#installer-depuis-la-boutique-du-projet).
