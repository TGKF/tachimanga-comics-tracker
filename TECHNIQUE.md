# Architecture et références

## Analyse avant développement

La [présentation du projet Comics Tracker](https://comics-tracker.net/about) décrit un outil de suivi des éditions VF et de lecture en ligne. Le [guide du suivi](https://comics-tracker.net/guide) distingue progression, journal et notes. Ces fonctions sont indépendantes de la lecture dans Tachimanga. Le site publie aussi une [page de droits et de contact](https://comics-tracker.net/dmca). L’extension ne redistribue aucune planche.

Le site renvoie des documents Next.js avec des données structurées dans le script __NEXT_DATA__. Les pages observées utilisent notamment props.pageProps. Le lecteur /read est chargé séparément. Les appels décrits ici sont des interfaces du client web observées pendant les essais, sans garantie de stabilité. Aucune API partenaire ni clé secrète n’est supposée.

| Ressource observée | Utilisation |
|---|---|
| [Séries](https://comics-tracker.net/series), [lettre B](https://comics-tracker.net/series/b) | vitrine puis series, en filtrant albums_vf. Les rubriques alphabétiques incluent 0-9. |
| [Recherche](https://comics-tracker.net/search) | GET /api/search avec q, scope=all, langue=vf, page à partir de zéro, limit=60. Les séries apparaissent sur la première page et les albums proviennent de items. |
| [Ajouts récents](https://comics-tracker.net/recent) | editions filtrées par langue. |
| [Série VO](https://comics-tracker.net/serie/bone_1991), [numéro](https://comics-tracker.net/issue/bone_1991_1) | serieInfo, serieIssues, frenchEditions. Les identifiants issue_ids relient les numéros à leurs éditions françaises. |
| [Run](https://comics-tracker.net/run/bone) et [collection VF](https://comics-tracker.net/vf/bone_1995) | Autres regroupements étudiés. Le parcours de série a été retenu pour éviter les doublons et conserver l’ordre des numéros. |
| [Fiche album](https://comics-tracker.net/comics/bone_1995_t1), [lien de lecture](https://comics-tracker.net/c/bone_1995_t1) | edition.link, table_content, issue_ids, labels, ISBN, date, pages et sommaire. Le lien du lecteur confirme le mode serveur et le dossier de l’édition. |
| /api/image-proxy/issues et /api/image-proxy/french-editions | Couvertures des séries et des albums au format demandé par le site, largeur 400. |
| /api/editions/{id}/reviews?langue=vf | Note publique, moyenne divisée par deux comme dans le composant du site, avec compteur. L’échec de ce service n’empêche pas l’ouverture de la fiche. |

### Lecture

Le code public de la page album construit /api/r2-proxy/list?prefix64= à partir du chemin UTF-8 de l’édition en base64url sans remplissage. Le serveur fixe les autorisations. Le programme conserve l’ordre de la liste de fichiers JPG, JPEG, PNG et WebP. Il encode les segments de chemin et transmet au domaine images.comics-tracker.net la chaîne temporaire reçue dans x-pages-query. La source ne fabrique aucune signature et ne journalise pas ces paramètres. Les données de page peuvent rester dans le cache géré par l’application.

Quand le champ d’expiration observé approche de sa fin, la source redemande la liste publique pour ce même dossier. L’URL de la page conserve une référence au dossier original afin de gérer les sous-dossiers. Les pages sont indexées à partir de zéro. Les départs du sommaire sont numérotés à partir de un. Chaque intervalle se termine avant le départ suivant.

Le client du site prend en charge des sessions Firebase pour les fonctions personnelles et peut ajouter un jeton de compte. Les lectures vérifiées sont accessibles sans ce jeton. L’extension emploie le client réseau fourni par l’hôte, sans demander d’identifiants. Le premier essai via urllib a reçu des refus HTTP 403. Les appels ordinaires effectués avec curl et avec le client OkHttp ont ensuite abouti publiquement. Aucun contournement de défi ni extraction de session.

## Modèle de source et distribution

Le [guide de développement de Tachimanga](https://tachimanga.app/help/guides/extensions_guide.html) décrit les sources HttpSource et le [guide des extensions](https://tachimanga.app/help/guides/extensions.html) décrit l’import depuis Parcourir. Les captures fournies confirment les deux suffixes acceptés par le sélecteur. L’application hôte conserve la main sur le lecteur et sur l’état de lecture.

- Source unique fr. Identifiant 7468849851372889790, selon la convention de [HttpSource](https://github.com/mihonapp/mihon/blob/main/source-api/src/main/kotlin/eu/kanade/tachiyomi/source/online/HttpSource.kt). Les fiches ont des chemins relatifs stables /serie/... et /comics/.... L’identifiant du numéro figure dans le fragment local du chapitre.
- Interface [TachiyomiX 1.6.0](https://github.com/mihonapp/tachiyomix/tree/1.6.0). La compilation est effectuée en Java 8 avec javac 17. Le code JVM appelle les mêmes méthodes et objets compagnons Kotlin. Les résultats utilisent MangasPage, SManga, SChapter et Page. Les méthodes de requête et de traitement de HttpSource sont conservées dans [l’interface de catalogue](https://github.com/mihonapp/mihon/blob/main/source-api/src/main/kotlin/eu/kanade/tachiyomi/source/CatalogueSource.kt).
- Paquet eu.kanade.tachiyomi.extension.fr.comicstracker, code 106001, version 1.6.1, contenu mixte. Les [métadonnées de chargement](https://github.com/mihonapp/mihon/blob/main/app/src/main/java/eu/kanade/tachiyomi/extension/util/ExtensionLoader.kt) et la structure d’AnimeSama 1.6.4 ont servi de références. Pas d’activité Android ni de WebView.
- APK avec manifeste binaire, ressources et classes.dex. JAR avec AndroidManifest.xml textuel, ressources et classes JVM. Les deux sont signés localement. minimal-json est fourni sous sa [licence MIT](assets/LICENSE-minimal-json.txt). Les API de l’hôte, OkHttp, Kotlin, JSoup et les outils de test ne sont pas incorporés.
- Le [guide des boutiques](https://tachimanga.app/help/guides/repositories.html) présente les champs logiques du dépôt. Le format binaire observé dans l’[index Keiyoushi](https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.pb) est un protobuf compressé par gzip. Le script suit [NetworkExtensionStore](https://github.com/mihonapp/mihon/blob/main/data/src/main/java/mihon/data/extension/model/NetworkExtensionStore.kt) avec la liste au champ 101, les ressources APK et icône aux champs 1 et 2, et l’URL JAR au champ 501 observé dans le dépôt. La clé de confiance est le SHA-256 du certificat public. Des index JSON historiques sont aussi fournis.

Les structures et outils publics Mihon servent à vérifier le contrat d’extension. Ils ne permettent pas d’établir à eux seuls que le moteur iOS de Tachimanga accepte chaque méthode ou chaque version de dépendance.
