# RestoVision · Business plan

**Verdict: Profitable**

- ✓ Each restaurant abonné par mois earns $16.31 before fixed costs (42% contribution).
- ✓ Year 1 operating profit: $588.
- ✓ Break-even is 8 restaurant abonné par moiss a day against a capacity of 150.
- ✓ 7 of 20 simulated buyers buy (35%, the bar is 25%).

| key number | |
| --- | ---: |
| Price | $39.00 a restaurant abonné par mois |
| Profit margin at plan | 34% per restaurant abonné par mois |
| Break-even | 8 restaurant abonné par moiss a day |
| Year 1 operating profit | $588 |
| Startup spend | $4,700 |
| Cash needed before it pays for itself | $5,173 |
| Startup money earned back | not in year 1 |
| Buyer panel | 7 buy · 13 pass |

## The idea

- What it is: un boîtier d'IA (détection YOLO sur place) branché sur les caméras IP déjà installées dans un restaurant, qui suit l'état des tables (libre / clients non servis / à débarrasser), la file d'attente et les sorties de secours encombrées, et alerte l'équipe quand une attente dure trop. La vidéo reste dans le restaurant ; seuls des événements texte partent vers le cloud.
- Who it is for: chaînes et franchises de restauration multi-sites en France (responsable de groupe / franchiseur, puis gérants de site).
- What it sells, at what price: boîtier edge vendu ~300 € par site, puis abonnement ~39 €/mois par site (à affiner). Inclut le tableau de bord web : plan de salle en direct, frise du service, historique, comparaison multi-sites (classement des sites par attente, occupation, repas avec restes).
- Where and how: France entière, vente à distance aux sièges de chaînes/franchises ; installation sur les caméras existantes (guide d'installation écrit), réglage des zones dans l'interface web.
- Budget and constraints: fondateur solo (Ismail, développeur full-stack, étudiant en Mastère). V1 déjà codée et testée (edge Python, backend Spring Boot, web Angular, Docker), démo en ligne : resto-vision.vercel.app. Budget de lancement non précisé. Modules prévus mais non codés : stock (caisse), anti-gaspillage, prédiction, rapport IA, alertes vocales, hygiène. La fonction « sortie de secours » doit être validée par un juriste avant d'être vendue. Le sol mouillé n'est pas détecté.

## Summary

**RestoVision** est un boîtier d'IA branché sur les caméras qu'un restaurant possède déjà. Il prévient l'équipe quand une table attend trop longtemps sans être servie, et la vidéo reste dans le restaurant. Il s'adresse aux réseaux de restauration de 10 à 60 sites et aux franchisés multi-unités, en France.

**Verdict calculé : Profitable**, avec trois chiffres : une contribution de **16,31 € par restaurant et par mois (42 %)**, un point mort à **8 restaurants** et un résultat d'exploitation de **588 € en année 1**. Ce verdict repose sur deux hypothèses qu'il faut lire avec lui :
- **le fondateur ne se paie pas**. Avec 2 500 €/mois de salaire, le point mort passe à 161 restaurants à 39 €, ou 73 à 59 € ;
- les **35 % d'acheteurs** du panel acceptent un **pilote gratuit**, pas encore un abonnement payant.

L'investissement de départ (4 700 €) n'est pas récupéré en année 1. Le panel est fait d'acheteurs simulés et les chiffres sont des projections : de vrais clients et de vrais devis doivent les confirmer. Ce n'est pas un conseil financier, juridique ou fiscal.

**Là où le board et le panel sont d'accord** : le blocage, c'est la **confiance**, pas le prix. Fondateur seul, aucune référence, CNIL et CSE, fausses alertes. L'offre « pilote gratuit + installation + dossier conformité + bilan chiffré » fait passer le panel de 10 % à 35 % d'acceptation.
**Là où ils divergent** : le board voyait le multi-sites comme l'atout principal. Le panel montre que les grands comptes ne bougent pas sans référence : il faut commencer par les réseaux moyens et les franchisés.

**Le plus gros risque** : le cadre juridique. L'analyse automatique d'images sur des caméras existantes, au travail, oblige à consulter le CSE, et la CNIL est réservée sur les caméras dites « augmentées ». **Réponse prévue** : un dossier conformité relu par un avocat avant le premier pilote, des alertes par table et jamais par serveur, aucune image qui sort du restaurant. Deuxième risque : le nom, puisque « RestoVision AI » existe déjà.

**Pour démarrer** : environ **5 200 €** de trésorerie (5 boîtiers de pilote, l'avocat, les déplacements, la création de la société). Premier test : **3 pilotes signés avant le 28 février 2027**, dont 2 qui passent au payant.

**À faire cette semaine** : choisir le nom (recherche INPI et EUIPO) et demander un devis à un avocat RGPD et droit du travail pour le dossier conformité. Tout le reste en dépend.

## What the board said

### Vote
**3 FUND IF, 0 pass.** Score moyen : **4,7 / 10** (Offers 5, Monopoly 4, Product 5).
Personne ne dit non, mais personne ne financerait en l'état : tout dépend d'une preuve terrain.

### Les risques soulevés par plusieurs membres
1. **Aucune preuve terrain** (les 3) : il n'y a ni client ni pilote, et le taux de fausses alertes en vraie salle n'a pas été mesuré. Sans ces données, le siège n'a rien à croire, et les alertes risquent d'être coupées au premier rush.
2. **Installation et fiabilité hors de contrôle** (les 3) : le produit dépend de caméras déjà en place (éclairage, contre-jour, piliers), et le client doit l'installer seul avec un guide écrit. Si chaque site demande un réglage manuel, le modèle ne passe pas à l'échelle.
3. **Trop de fonctions** (Monopoly, Product) : tables, file d'attente, sortie de secours, multi-sites et six modules annoncés. Il faut une seule promesse.
4. **Sortie de secours et cadre CNIL / droit du travail non traités** (les 3) : c'est un frein juridique, à la fois pour l'acheteur et pour la vente.
5. **Économie inconnue** (Offers, Monopoly) : on ne connaît ni le coût réel du boîtier installé, ni le coût d'acquisition d'un siège, ni la durée du cycle de vente.

### Où ils ne sont pas d'accord
- **Le prix** : Offers voit le prix bas comme un avantage (le pilote est facile à décider), mais craint une offre banalisée et demande si on peut doubler le prix. Monopoly y voit le symptôme d'un produit copiable, dont la marge va glisser vers zéro.
- **Le multi-sites** : Offers et Monopoly en font le vrai différenciateur (pour l'acheteur, et comme futur actif de données). Product prévient que le siège achète un dashboard alors que c'est le serveur qui doit agir. Sans un bon moment côté salle, le dashboard n'a pas de données fiables.
- **Le défaut principal** : pour Offers, c'est la valeur (le résultat n'est pas chiffré en euros). Pour Monopoly, c'est l'absence de fossé (YOLO et les caméras sont accessibles à tous). Pour Product, c'est le focus et l'expérience.

### Conditions à cocher (pour la suite du pack)
- [ ] 1 à 3 **pilotes réels** (même à prix réduit) avec des mesures avant/après : attente, rotation des tables, taux de fausses alertes, réaction de l'équipe → `/founder-consumer` pour préparer, puis le terrain
- [ ] **Une seule promesse**, ex. « aucune table n'attend plus de X min sans être servie », et gel des nouveaux modules
- [ ] **Le résultat chiffré en euros** par site et par mois pour le franchiseur → `/founder-offer`, `/founder-cfo`
- [ ] **Le coût réel** du boîtier livré, installé et maintenu, et la marge à 300 € + 39 €/mois → `/founder-cfo`
- [ ] **Le prix** retravaillé à partir du gain (tester un prix plus haut) → `/founder-pricing`
- [ ] **La carte de la concurrence** (vision IA retail/resto, éditeurs de caisse, intégrateurs vidéo) et l'écart 10x revendiqué → `/founder-competitors`
- [ ] **Une niche nommée et chiffrée** (type d'enseigne, nombre de sites, décideurs) au lieu de « toutes les chaînes en France » → `/founder-competitors`, `/founder-marketing`
- [ ] **Le canal de distribution** et le coût d'acquisition d'un siège (franchiseurs, intégrateurs, éditeurs de caisse) → `/founder-marketing`
- [ ] **L'installation prise en charge** (faite ou assistée, ou vérification automatique de la caméra) plutôt qu'un guide écrit seul → `/founder-ops`
- [ ] **Un kit conformité** CNIL / droit du travail (affichage, information du personnel, AIPD) → `/founder-ops`
- [ ] **Sortie de secours retirée** de l'offre tant qu'un juriste ne l'a pas validée
- [ ] **Le côté serveur conçu** : comment l'alerte arrive, qui la voit, qui l'acquitte
- [ ] Un **plan d'avantage durable** : données multi-sites, intégrations caisse ou réservation, partenariat exclusif

### La version la plus forte que le board voit
Pas « une plateforme d'IA pour restaurants », mais un outil à une seule promesse : **aucune table oubliée en plein service**. Il serait installé et réglé par RestoVision lui-même, d'abord dans 2 ou 3 restaurants d'une même enseigne. Le résultat mesuré (minutes d'attente en moins, tables tournées en plus, chiffrés en euros) devient l'étude de cas qu'on va présenter au siège. La comparaison multi-sites et les données agrégées ne viennent qu'ensuite, comme le fossé qui grandit avec chaque site signé. C'est plus étroit que le pitch actuel, et c'est voulu.

## The competition

Recherche du 2 décembre 2026, faite uniquement à partir de sources publiques. Les données détaillées sont dans `competitors.csv`. Sauf indication contraire, les prix sont en dollars US, tels que publiés.

### 1. Qui est déjà là (du plus direct au moins direct)

| Acteur | Type | Ce qu'il vend | Prix comparable | Note |
| --- | --- | --- | --- | --- |
| [Wobot.ai](https://wobot.ai/industry/dine-in) | Direct | IA sur les caméras CCTV existantes, avec une offre « Dine-In » (salle) : SOP, service, files, alertes | Sur devis | Aucun avis sur G2 |
| [Hellometer](https://www.g2.com/products/hellometer/pricing) | Direct | Caméras qui mesurent les temps d'attente en drive-thru et en salle | Sur devis | Non trouvée |
| [Solink](https://www.softwareadvice.com/ca/physical-security/solink-profile/) | Direct (partiel) | Vidéo cloud + caisse + IA (temps passé, comptage, drive-thru) pour les QSR multi-sites | **À partir de 175 $/mois/site**, matériel et licence inclus | 4,8 sur [Capterra](https://www.capterra.com/p/148731/Solink-Loss-Prevention-System/) (8 avis) |
| [Verkada](https://www.verkada.com/fr-ca/solutions/restaurants) | Indirect | Caméras IA propriétaires + cloud, sécurité, temps d'attente aux comptoirs | À partir de 199 $ (unité non précisée) + licence annuelle | 4,7 sur G2 (141 avis) |
| [XXII](https://xxiiai.com/en/retail) | Indirect (français) | Vision IA pour les sièges du retail : parcours client, performance des magasins | Non public | — |
| [Envysion](https://platform.softwareone.com/product/drive-thru-insights/PCP-9440-8592) | Indirect | IA sur les caméras existantes, limitée au drive-thru | Non public | — |
| [Intégrateurs sur mesure](https://dev.to/sciforce/optimizing-multi-zone-restaurant-service-with-computer-vision-for-hospitality-1ha8) | Indirect | Suivi des tables par caméra, développé sur mesure pour une chaîne | Projet | — |
| [Boutons d'appel serveur](https://www.ebay.fr/str/cyssjf) | Substitut | Le client appuie sur un bouton, le serveur est alerté sur une montre | **141,37 €** les 20 boutons + 1 montre | — |
| [Bipeurs clients](https://www.companeo.com/caisse-enregistreuse/guide/les-bipeurs-clients-restaurants) | Substitut | Gestion de l'attente au comptoir | Non relevé | — |
| [Caisse avec commande à table](https://www.lightspeedhq.com/fr/caisse/restaurant/digitaliser-restaurant/) (ex. Lightspeed) | Substitut | Plan de salle et suivi des tables dans la caisse | Non relevé | — |
| Manager qui fait le tour de la salle | Substitut | Surveillance à l'œil | 0 € (du temps de personnel) | — |

Hors du marché visé : les acteurs vocaux et drive-thru (Hi Auto, Presto, Audivi, HME Nitro Vision) ciblent le QSR américain. Ils ne surveillent pas les tables en salle.

### 2. Fourchette de prix (abonnement par site, pour un produit comparable)
Un seul prix public a pu être vérifié : **Solink, à partir de 175 $/mois/site, matériel inclus**. Wobot, Hellometer, XXII et Envysion ne publient pas de prix. Solink lui-même [ne publie aucun tarif complet](https://www.spot.ai/compare/review/solink-review). On ne peut donc pas calculer de médiane : avec un seul point de données, la fourchette n'est pas fiable.
- Le plus bas trouvé : les boutons d'appel, ~7 € par table **en achat unique**, sans abonnement.
- Le seul abonnement public : 175 $/mois/site (Solink).
- RestoVision, à **39 €/mois + 300 €**, coûterait environ **4 à 5 fois moins** que le seul prix public connu. C'est à vérifier avec `/founder-pricing` : le board a déjà demandé si on peut doubler le prix.

### 3. Carte de positionnement (en texte)
Axe horizontal : **ce que l'outil suit**, de « sécurité / drive-thru / fraude » à « service en salle, table par table ». Axe vertical : **où va la vidéo**, du cloud vers le traitement sur place.

```
                     Vidéo traitée sur place
                              ▲
                              │                 ● RestoVision (visé)
     Boutons d'appel ●        │
                              │
 Sécurité / drive-thru ───────┼──────────── Service en salle (tables)
                              │
    Envysion ●   Verkada ●    │      ● Wobot (Dine-In)
    Solink ●                  │      ● Hellometer
           XXII (retail) ●    │
                              ▼
                       Vidéo vers le cloud
```
Les positions des concurrents sont déduites de leurs pages. Pour Solink, le cloud est documenté : son architecture [envoie la vidéo hors site](https://www.spot.ai/blog/solink-review-2026). Pour Verkada, Wobot et Hellometer, la part de traitement local n'est pas publiée : leur position verticale est à vérifier.

### 4. Les plaintes des clients (classées)
Les avis publics sur ces outils sont **rares**. La plupart des thèmes ci-dessous sont donc **minces** (moins de 3 avis).

1. **Le prix et la licence annuelle** (Verkada, 15 avis sur 141 sur G2 : thème solide). G2 classe « Expensive » comme le premier défaut cité ([résumé](https://checkthat.ai/brands/verkada/reviews)). Un client de l'hôtellerie : « [THE PRICE.](https://g2.com/products/verkada/reviews_and_filters?page=10) ». Un autre n'aime pas « [the yearly license cost on top of the device cost](https://g2.com/products/verkada/reviews/verkada-review-6705823) ».
2. **Dépendance à un matériel propriétaire et à l'abonnement** (Verkada) : c'est le défaut le plus cité après le prix ([résumé](https://checkthat.ai/brands/verkada/reviews)).
3. **Support difficile à joindre après la vente** (Verkada, mince) : « [impossible to reach for support](https://ca.trustpilot.com/review/verkada.com) ».
4. **Rapports peu lisibles, prise en main longue** (Solink, mince) : « [Reports need to be more user friendly](https://www.capterra.com/p/148731/Solink-Loss-Prevention-System/) ».
5. **Prix opaque, impossible de budgéter avant un cycle de vente** (Solink, Wobot, Hellometer). Ce n'est pas une plainte d'avis client, mais un constat sur leurs pages de prix ([Solink](https://www.spot.ai/compare/review/solink-review)).

Wobot n'a [aucun avis public](https://www.g2.com/products/wobot-intelligence/discuss) : on ne sait pas ce que ses clients en pensent.

### 5. Le trou dans le marché
Il existe, mais il est **étroit**, et tous les points ci-dessous restent à valider sur le terrain :
- **Aucun acteur trouvé ne vend en France un produit centré sur l'état des tables en salle.** Les gros acteurs (Solink, Envysion, HME) visent le drive-thru, la sécurité et la fraude en caisse aux États-Unis. Le seul acteur français de la vision IA, XXII, vise le retail et les sites publics.
- **Une vidéo qui ne quitte pas le restaurant.** En face, Solink est cloud, et pour les autres l'information n'est pas publiée. En France (RGPD, vidéosurveillance des salariés), c'est un argument que les américains ne mettent pas en avant.
- **Un prix public et bas.** Personne n'en affiche. Une chaîne française pourrait budgéter un pilote sans passer par un cycle de vente.

Le trou **n'est pas** la technologie : un intégrateur a déjà construit un suivi des tables [pour une chaîne d'environ 1 200 sites](https://dev.to/sciforce/optimizing-multi-zone-restaurant-service-with-computer-vision-for-hospitality-1ha8), et Wobot a une offre « Dine-In ». C'est la confirmation du risque soulevé par le board sous l'angle Monopoly : le produit se copie.

### 6. La menace : qui peut copier le plus vite
1. **Wobot** : il a déjà une page « Dine-In », fonctionne sur les caméras existantes et a un partenaire d'installation clé en main ([Interface Systems](https://www.restaurantdive.com/press-release/20240626-interface-systems-unveils-ai-powered-video-analytics-solution-in-partnershi-1/)). Il lui suffirait d'arriver en France.
2. **Les éditeurs de caisse** (ex. Lightspeed, déjà [intégré à Solink](https://lightspeedhq.com/integrations/Solink)) : ils ont déjà le plan de salle et la relation avec la chaîne. Ajouter un signal caméra est pour eux une extension naturelle.
3. **XXII** : français, financé, déjà vendeur auprès des sièges. Il peut passer du retail à la restauration.

### Pour la suite du pack
- `/founder-consumer` : utiliser comme objections le prix et la licence, la dépendance, le support, les rapports illisibles et « encore une caméra qui filme le personnel ».
- `/founder-pricing` : un seul point de prix public (175 $/mois/site). Il faudra aller chercher les prix de Wobot et Hellometer en demandant un devis.

## The buyer panel

**7 buy · 13 pass** (35% buy) out of 20 simulated buyers. Seed 922335, so the same cards can be dealt again.

These are simulated buyers, not customers. Use this to find objections and weak spots, then confirm the big ones with real people before you spend.

### By segment

| group | buyers | buy rate |
| --- | ---: | ---: |
| Directeur des opérations d'un réseau moyen (10 à 60 sites) | 7 | 43%  (thin) |
| Franchisé multi-unités (3 à 10 restaurants) | 9 | 33% |
| Direction opérations ou DSI d'une grande chaîne (60+ sites) | 4 | 25%  (thin) |

### By buying behaviour

| group | buyers | buy rate |
| --- | ---: | ---: |
| Testeur de nouveautés | 3 | 100%  (thin) |
| Obsédé par le ROI | 5 | 80%  (thin) |
| Prudent sur le juridique et le social | 3 | 0%  (thin) |
| Fidèle à ses fournisseurs actuels | 3 | 0%  (thin) |
| Terrain, proche des équipes | 2 | 0%  (thin) |
| Achats centralisés et lents | 2 | 0%  (thin) |
| Méfiant envers les petites startups | 2 | 0%  (thin) |

### By income

| group | buyers | buy rate |
| --- | ---: | ---: |
| $63,000 to $91,000 | 7 | 43%  (thin) |
| under $63,000 | 6 | 33%  (thin) |
| $91,000 and up | 7 | 29%  (thin) |

### Why they pass

| reason | buyers | in their words |
| --- | ---: | --- |
| trust | 10 | "Un fondateur seul, zéro client, et un outil qui analyse ce que filment nos caméras : même gratuit, ça m'oblige à passer devant le CSE et à exposer la marque pour un pilote. Je ne prends pas ce risque social et juridique avec une boîte qui n'a encore rien prouvé chez personne." (P001) · "Le pilote gratuit et le dossier RGPD sont bien pensés, mais pour un réseau de 60+ sites je ne peux pas engager mes caméras, mon CSE et notre image sur un fondateur seul sans aucun client de référence. Rien que la consultation du CSE et la validation juridique me prendraient plus de 60 jours." (P002) |
| habit | 2 | "Le « service lent » dans mes avis Google, je le vois bien, mais je ne vais pas brancher le boîtier d'un fondateur seul sans aucun client sur mes caméras. J'attends que mon installateur vidéo ou ma caisse me propose ça, avec quelqu'un que je connais derrière." (P003) · "Je travaille avec mon fournisseur de caisse et mon installateur vidéo depuis des années ; si la fonction a de la valeur, ils me la proposeront. Un fondateur seul sans aucun client, brancher un boîtier sur mes caméras et monter un dossier CSE pour ça, même gratuit, ça me coûte du temps et de l'énergie pour un gain que personne ne chiffre." (P006) |
| timing | 1 | "Même gratuit, un pilote avec boîtier sur mes caméras, analyse RGPD et info CSE, ça passe par le franchiseur et mon comité, et ça prend des mois. Mon budget de l'année est déjà engagé, donc ce mois-ci c'est non." (P010) |

### Why they buy

| reason | buyers | in their words |
| --- | ---: | --- |
| need | 4 | "Le « service lent » revient dans mes avis Google chaque semaine et un pilote gratuit qui me sort un bilan chiffré avant/après, c'est exactement le chiffre que je n'ai pas. Je le teste sur un seul restaurant, pas deux, et je ne signe rien pour le réseau avant d'avoir vu le gain en euros par site." (P004) · "« Service lent » revient dans mes avis Google chaque semaine, et un pilote gratuit sur 1-2 sites avec bilan chiffré avant/après, c'est exactement le genre de test qui me coûte zéro et me donne mon gain en euros par site. Je prends le pilote sur un seul site, mais je ne déploie rien sur le réseau sans les chiffres." (P015) |
| price | 3 | "Un pilote gratuit sur un seul site, sans toucher mon budget investissement déjà engagé, avec audit caméras et dossier RGPD/CSE fourni : c'est exactement le genre de test que j'aime lancer. Mais je le prends comme un test, pas comme un achat, et je ne déploierai sur 60 sites que si le bilan est béton." (P012) · "Gratuit, caméras déjà en place, pas d'engagement et un bilan chiffré à la fin : je le teste sur un seul site, pas plus. À 39 € par mois, une table tournée en plus par service suffit à le rembourser, mais je veux le voir en euros sur mes chiffres avant d'étendre." (P013) |

### What would flip a no

- Un premier réseau français comparable qui l'a déployé, avec un avis CNIL ou d'un avocat en droit social validant le dossier, et un CSE qui l'a accepté sans conflit, que je puisse appeler.
- Une première référence d'enseigne comparable déjà en production, avec un avis de CSE favorable ou un retour CNIL, et une structure de support capable de tenir un déploiement multi-sites.
- Que mon installateur vidéo actuel ou mon éditeur de caisse le propose et l'installe lui-même, ou qu'un autre franchisé de mon réseau me montre des chiffres réels.
- Un premier réseau de taille comparable qui l'utilise déjà, avec des managers et serveurs que je peux appeler et qui me disent que les alertes sont justes et pas flicage, plus une validation sécurité réseau du boîtier par ma DSI.
- Que mon installateur vidéo ou mon éditeur de caisse le propose et le supporte, ou un franchisé que je connais qui me montre un gain chiffré en euros par site après le pilote.
- Un vrai résultat chiffré chez un autre franchisé ou une autre chaîne comparable (gain en euros par restaurant et par mois), avec un contact que je peux appeler, et le feu vert de ma tête de réseau.
- Un autre franchisé ou réseau que je connais qui l'a fait tourner plusieurs mois sans problème avec son CSE, et le dossier conformité validé par un juriste ou un DPO externe.
- Deux ou trois références vérifiables d'autres réseaux de restauration en production, que je peux appeler, plus un vrai support joignable pendant le service assuré par plus d'une personne.
- Que l'audit de mes caméras se fasse à distance sans rien installer et dise clairement que ça marche chez moi, plus un retour d'un autre franchisé de mon enseigne qui l'utilise déjà.
- Que mon installateur vidéo actuel ou mon éditeur de caisse le distribue ou le valide, avec un premier réseau comparable qui montre un gain chiffré par restaurant.
- Le bilan d'un vrai restaurant comparable au mien, avec le gain en euros par mois et l'avis des serveurs et du manager, que je puisse appeler.
- Des références chez un autre réseau connu en France plus une validation écrite par notre DPO ou un avocat RGPD, et idéalement que ça passe par notre intégrateur vidéo actuel.

Buyers say they would buy **1.0 times** in the first month on average.

20 buyers gave all four price answers. Run founder-pricing's van_westendorp.py on the answers folder.

## Pricing

### Sources utilisées
- **Les acheteurs simulés** : 19 réponses (le détail est dans `pricing-curve.md`). J'ai exclu P012, qui a évalué le boîtier et non l'abonnement. Toutes ces réponses portent sur **l'abonnement mensuel par restaurant**. L'outil affiche « $ », mais les montants sont en euros.
- **Les concurrents** (`competitors.md`) : un seul prix public a été trouvé. Solink démarre **à partir de 175 $/mois par site, matériel inclus**. Les autres concurrents donnent leur prix sur devis.
- **Les besoins de l'entreprise** : **pas encore disponible**. Il n'existe pas encore de `numbers.json` : le coût réel du boîtier, de l'installation et du support n'a pas été chiffré. La marge ci-dessous reste donc à calculer avec `/founder-cfo` avant de valider quoi que ce soit.

### Ce qu'ont répondu les acheteurs simulés
| Point | Prix (€/mois/site) |
| --- | ---: |
| Trop bas pour être sérieux (PMC) | 15 |
| Moins de résistance (OPP) | 15 |
| Autant de « bonne affaire » que de « cher » (IPP) | 39 |
| Trop cher pour la plupart (PME) | 79 |

**Fourchette acceptable : 15 à 79 €/mois par site.** Réponses médianes : bonne affaire à 25 €, cher à 69 €, trop cher à 120 €.

### 1. Le prix recommandé
**Garder 39 €/mois par site pour l'offre de base.**
- 39 € correspond exactement au point d'équilibre IPP (autant de « bonne affaire » que de « cher »), en plein dans la fourchette.
- C'est environ 4 fois moins que le seul prix public du marché (Solink, 175 $ matériel inclus). Une marge de hausse existe donc, mais le panel ne la justifie pas tant qu'il n'y a ni preuve ni support.
- Le panel ne bloque pas sur le prix : 18 refus sur 18 sont motivés par la confiance. **Baisser le prix ne ferait pas vendre une unité de plus.**
- Il n'y a pas de « prix barré » ni d'ancre fictive.

**Le boîtier à 300 € :** plusieurs acheteurs ont peur de « boîtiers morts » si l'entreprise disparaît. Une option à tester est l'abonnement avec **boîtier inclus** et un engagement de 12 mois, au lieu de 300 € payés d'avance. Le CFO doit d'abord vérifier que le coût du boîtier est couvert dans les 12 mois.

### 2. La gamme (bon / mieux / meilleur)
| Offre | Prix | Pour qui | Ce qui fait monter d'un cran |
| --- | --- | --- | --- |
| **Essentiel** | 39 €/mois/site + boîtier | Franchisé, 1 à 3 sites | Tables, file d'attente, alertes, plan de salle |
| **Réseau** | 59 €/mois/site | Réseaux de 3 à 60 sites | + tableau de bord siège, comparaison multi-sites, historique, **support joignable pendant le service** et installation à distance assistée |
| **Grand compte** | Sur devis | Chaînes de plus de 60 sites | + installation sur site, engagement de délai d'intervention, dossier sécurité et RGPD complet, intégration à la caisse |

59 € reste sous le seuil « cher » médian (69 €). La différence entre les offres repose sur ce que le panel réclame : du support et du multi-sites, pas des fonctions IA en plus.

### 3. L'offre de lancement
**Pilote gratuit de 60 jours sur 1 à 2 sites, réservé aux 5 premiers réseaux, jusqu'au 31 mars 2027.**
- Le pilote est installé par RestoVision et accompagné d'un bilan chiffré avant/après : attente, rotation des tables, taux de fausses alertes.
- À la fin du pilote, le client passe au tarif normal ou rend le boîtier, sans frais.
- C'est la demande la plus répétée par les 18 acheteurs qui ont refusé. La date de fin et le nombre de places limité évitent d'habituer le marché au « gratuit ».
- Coût pour RestoVision : boîtiers prêtés et temps d'installation. Le CFO doit dire combien de pilotes l'entreprise peut financer.

### 4. Ce qu'il faut tester avec de vrais acheteurs
- **39 € contre 59 € par site**, pour l'offre Réseau : deux versions de la proposition commerciale envoyées à des franchisés différents, puis comparer le taux de pilote signé et de passage au tarif payant.
- **Boîtier à 300 € contre boîtier inclus avec engagement de 12 mois** : même méthode. Il faut mesurer lequel lève le mieux l'objection « boîtiers morts ».
- Viser 10 à 15 échanges réels par version. Les réponses simulées servent à choisir quoi tester, elles ne prouvent rien.

### 5. Les objections sur le prix et le risque, telles qu'elles ont été dites
1. « *Le prix n'est pas le problème, le risque l'est.* » (P001)
2. « *Si le fondateur disparaît, j'ai des boîtiers morts sur tous mes sites.* » (P006)
3. « *Au premier rush du samedi, les équipes coupent les notifications et le boîtier devient un gadget à 39 € par mois.* » (P015)

## The offer

La méthode suivie est celle de l'angle Offres du board (résumé d'un cadre publié). Les objections viennent de `panel-v1/results.md` (20 acheteurs simulés) et de `competitors.md`.

### 1. Les obstacles, dans les mots des acheteurs
**Avant d'acheter**
1. Fondateur seul, aucun client, aucune référence à appeler
2. Aucun gain chiffré en euros par restaurant
3. CNIL, analyse d'impact RGPD, information du CSE : « *changement de finalité* » des caméras de sécurité
4. Risque d'image : « surveillance des serveurs »
5. Mes caméras sont mal placées ou trop vieilles
6. Si la boîte ferme, il me reste des « boîtiers morts »
7. 300 € à payer d'avance par site
8. Le budget investissement de l'année est déjà engagé
9. Ma caisse ou mon installateur fera la même chose
10. Achats lents : comité, franchiseur, DSI
11. Un boîtier inconnu sur mon réseau vidéo, problème de sécurité informatique

**Pendant**
12. Installation avec un simple guide : qui le fait ?
13. Réglage des zones
14. Les fausses alertes au premier rush, et les équipes coupent tout
15. Encore un écran pour des managers débordés
16. Où arrive l'alerte en salle, et qui l'acquitte ?

**Après**
17. Qui répond quand ça plante un samedi soir ?
18. Est-ce que le gain dure dans le temps ?
19. Pourrai-je résilier ?
20. Les rapports sont-ils lisibles ? (plainte entendue chez les concurrents)

### 2. Les solutions retenues
| Solution | Obstacles levés | Valeur (1-5) | Coût (1-5)* |
| --- | --- | ---: | ---: |
| Pilote gratuit de 60 jours, 1 à 2 sites | 7, 8, 2 | 5 | 3 |
| Installation et réglage par le fondateur | 12, 13 | 5 | 3 |
| Audit des caméras avant de commencer | 5 | 4 | 1 |
| Dossier conformité prêt (analyse d'impact RGPD, note CSE et salariés, affichage) | 3, 4 | 5 | 2 (à faire une fois, puis à relire par un juriste) |
| Bilan chiffré avant/après, avec le taux de fausses alertes | 2, 14, 18 | 5 | 1 |
| Boîtier inclus, sans frais d'entrée, résiliable chaque mois | 6, 7, 19 | 4 | 3 (le boîtier est porté par RestoVision) |
| Code du boîtier publié en open source si l'entreprise s'arrête | 6 | 3 | 1 |
| Offre à 59 € avec support joignable pendant le service | 17 | 4 | 4 (un fondateur seul) |

*Coûts estimés. Il n'existe pas encore de `numbers.json` : il faudra tout vérifier avec `/founder-cfo`.

Écarté pour l'instant : l'intégration à la caisse et la distribution par les installateurs (obstacle 9). C'est le meilleur levier pour les acheteurs « fidèles à leurs fournisseurs », mais c'est un chantier de partenariat, pas un élément de l'offre.

### 3. L'offre complète
- **Le cœur** : « Aucune table n'attend plus de X minutes sans être servie. »
- **Bonus 1** : audit des caméras et installation faite par nous. Lève « mes caméras » et « qui installe ».
- **Bonus 2** : dossier conformité prêt à l'emploi. Lève CNIL et CSE.
- **Bonus 3** : bilan chiffré avant/après, avec le taux de fausses alertes publié. Lève « quel gain ».
- **Garantie** : si l'attente moyenne mesurée ne baisse pas pendant le pilote, le client ne paie rien et rend le boîtier.
- **Urgence réelle** : 5 places de pilote, jusqu'au 31 mars 2027. C'est vrai, puisqu'un fondateur seul ne peut pas accompagner plus de 5 pilotes à la fois.
- **Nom** : « Zéro table oubliée ».

**⚠️ Ces promesses sont à valider par toi avant de les présenter à qui que ce soit** : la garantie, l'open source en cas d'arrêt, le boîtier inclus et le dossier conformité (relecture par un juriste obligatoire). Je les ai ajoutées pour tester l'offre, pas comme des engagements déjà pris.

### 4. L'équation de valeur (notes de 1 à 10)
| | Avant | Après | Ce qui l'a fait bouger |
| --- | ---: | ---: | --- |
| Résultat rêvé | 5 | 7 | Une promesse unique et chiffrée (« zéro table oubliée ») au lieu d'une liste de fonctions |
| Probabilité perçue de l'obtenir | 2 | 5 | Audit, bilan mesuré, garantie. Elle reste plafonnée par l'absence de référence client |
| Délai avant le résultat | 4 | 6 | Installation faite par nous, bilan à 60 jours |
| Effort et sacrifice | 3 | 7 | Gratuit, installé pour le client, dossier conformité fourni, sans frais d'entrée |

### 5. Le nouveau test (mêmes 20 acheteurs, même tirage)
| | Avant | Après |
| --- | ---: | ---: |
| Acceptent | 2 / 20 (10 %) | **7 / 20 (35 %)** |
| Réseaux moyens (10 à 60 sites) | 0 % | 43 % |
| Profil « obsédé par le ROI » | 0 % | 80 % |
| Refus pour raison de confiance | 18 | 10 |

**Attention à ce que ce « oui » veut dire** : les 7 acceptent le **pilote gratuit**, aucun ne s'engage encore à payer. Plusieurs le disent clairement : ils ne passent au payant que si les fausses alertes restent sous environ 10 % et si le bilan montre un gain en euros.

**Ce qui n'a pas bougé** : les profils « juridique », « fidèles à leurs fournisseurs », « terrain » et « achats lents » restent à 0 %. Leur blocage ne vient pas de l'offre. Ils veulent **une première référence** qu'ils peuvent appeler, la validation de leur DPO ou d'un avocat, ou une distribution par leur installateur ou leur caisse. Une offre ne peut pas régler ça : seuls les premiers pilotes réussis le peuvent.

**Conclusion** : le problème principal était bien l'offre, et elle fonctionne maintenant pour les testeurs et les profils ROI. Pour le reste du marché, il faudra d'abord **1 à 2 références réelles**. La cible des premiers pilotes est donc : réseaux moyens et franchisés, profils testeurs ou ROI.

## The numbers

> Les montants sont en euros (l'outil affiche « $ »). Ils sont hors TVA : il faut ajouter 20 % de TVA si la société y est assujettie. Une « unité » correspond à **un restaurant abonné pendant un mois**. Les lignes « a day » du tableau se lisent donc « restaurants abonnés ». Ce document n'est pas un conseil financier ou fiscal : un expert-comptable doit valider le statut, la TVA et la rémunération avant tout engagement.

**La marge.** Chaque restaurant à 39 €/mois laisse **16,31 € de contribution (42 %)**, une fois le boîtier inclus amorti. À 40 restaurants, la marge nette atteint **34 %**. Le point mort se situe à **8 restaurants**, mais seulement parce que **le fondateur ne se paie pas** (hypothèse retenue).

**La ligne à surveiller : ta rémunération.** Avec 2 500 €/mois de salaire chargé (une hypothèse), le point mort passe à **161 restaurants à 39 €**, ou **73 restaurants à 59 €**. L'année 1 perd alors environ 29 000 €. Ce modèle tient donc comme activité à côté d'un emploi ou d'une alternance. Il ne paie pas encore un salaire.

**La trésorerie.** Il faut **environ 5 200 €** avant que l'activité rembourse ses frais, sans salaire : 5 boîtiers de pilote, la relecture juridique, les déplacements et la création de la société. L'investissement de départ (4 700 €) **n'est pas remboursé en année 1** : il manque encore 4 112 € à fin décembre.

**Trois leviers pour améliorer la marge** (chiffres calculés avec l'outil) :
1. **Vendre l'offre Réseau à 59 € au lieu de 39 €** : contribution de 36,31 €, marge nette de 56 %, point mort à 4 restaurants, résultat d'exploitation en année 1 de 3 148 € (contre 588 €).
2. **Faire payer le boîtier au lieu de l'inclure** (ou exiger un engagement de 24 mois) : contribution de 30,48 € (78 %), point mort à 5 restaurants, année 1 à 2 401 €. Ce calcul n'inclut même pas les 300 € encaissés à l'achat. Le panel préférait le boîtier inclus, c'est à tester.
3. **Limiter le coût du boîtier** : c'est la plus grosse ligne de coût (14,17 € par mois). Avec +15 % sur les coûts unitaires, l'année 1 tombe à 152 €. Négocier les modules en volume ou passer sur un mini-PC moins cher pèse directement sur la marge.

**Les conditions du board.**
- *Coût réel du boîtier* : maintenant estimé (environ 340 € HT, voir `cfo-sources.md`), mais le coût d'installation reste une estimation.
- *Marge à 300 € + 39 €* : positive sans salaire, insuffisante avec un salaire.
- *Coût d'acquisition d'un siège* : **inconnu**, il n'est pas dans le modèle. À traiter avec `/founder-marketing`.

---

## Unit economics: RestoVision (abonnement par restaurant, boîtier inclus)

Every number below comes from the input file. Nothing is looked up or guessed.

### One restaurant abonné par mois

| line | per restaurant abonné par mois |
| --- | ---: |
| Price | $39.00 |
| Boîtier Jetson Orin Nano Super + boîtier, alim, SSD (~340 € HT) amorti sur 24 mois | -$14.17 |
| Installation sur site (~150 € de déplacement et temps, estimation) amortie sur 24 mois | -$6.25 |
| Remplacement de boîtiers en panne (estimation 5 %/an) | -$1.42 |
| Part du serveur cloud (estimation) | -$0.50 |
| Prélèvement SEPA Stripe | -$0.35 |
| **Contribution** (what each restaurant abonné par mois leaves to pay the fixed costs) | **$16.31** (42%) |

### The margin that matters

Fixed costs: $125 a month (Serveur cloud backend + base (estimation) $20, Domaine, e-mail, outils (estimation) $15, Assurance RC pro (estimation) $40, Banque pro + comptabilité (estimation) $50, Rémunération du fondateur (hypothèse : 0 en année 1) $0).

- **Break-even: 8 restaurant abonné par moiss a day.** Below that you lose money every month.
- **Profit margin at your plan** (40 a day): **34%** of every sale, after every cost.
- Capacity: 150 a day.

### Year 1, month by month

| month | restaurant abonné par moiss a day | revenue | profit | cumulative (after $4,700 startup) |
| ---: | ---: | ---: | ---: | ---: |
| 1 | 0 | $0 | -$125 | -$4,825 |
| 2 | 0 | $0 | -$125 | -$4,950 |
| 3 | 2 | $78 | -$92 | -$5,042 |
| 4 | 3 | $117 | -$76 | -$5,118 |
| 5 | 5 | $195 | -$43 | -$5,162 |
| 6 | 7 | $273 | -$11 | -$5,173 |
| 7 | 10 | $390 | $38 | -$5,135 |
| 8 | 13 | $507 | $87 | -$5,048 |
| 9 | 16 | $624 | $136 | -$4,912 |
| 10 | 20 | $780 | $201 | -$4,710 |
| 11 | 24 | $936 | $266 | -$4,444 |
| 12 | 28 | $1,092 | $332 | -$4,112 |

- **Year 1 operating profit: $588** on $4,992 of revenue.
- After the $4,700 startup spend: -$4,112.
- Startup money earned back: not within year 1.
- Cash you need before it pays for itself: **$5,173**.

### What if

| scenario | margin at plan | break-even a day | year 1 profit |
| --- | ---: | ---: | ---: |
| Base plan | 34% | 8 | $588 |
| Price -10% | 26% | 11 | $88 |
| Volume -20% | 32% | 8 | $170 |
| Unit costs +15% | 25% | 10 | $152 |

### Red flags

- The startup spend is not earned back within year 1.

## Marketing

Ce plan s'appuie sur `panel/results.md` (2e test, 7 acheteurs sur 20 acceptent le pilote), `competitors.md`, `offer.md`, `pricing.md` et `numbers.json`.

### 1. Le premier public
Le panel désigne trois profils, du plus réceptif au moins réceptif :
- les **directeurs des opérations de réseaux moyens** (10 à 60 sites) : 43 % acceptent le pilote ;
- les **franchisés multi-unités** : 33 % ;
- par comportement, les **testeurs de nouveautés** (3 sur 3) et les **obsédés du ROI** (4 sur 5).

Ceux qu'on ne vise pas au départ : les grands comptes, les profils « juridique », « fidèle à ses fournisseurs » et « achats lents » (0 %). Il leur faut d'abord une référence.

### 2. Positionnement
1. **(Recommandé)** Pour les réseaux de restauration qui voient revenir « service lent » dans leurs avis Google, RestoVision est l'outil qui garantit qu'aucune table n'est oubliée en plein rush, à partir des caméras déjà en place et sans que la vidéo quitte le restaurant, contrairement aux plateformes de vidéosurveillance cloud pensées pour la sécurité et le drive-thru.
   *Ce qui le justifie :* deux acheteurs du panel ont dit oui à cause de « service lent » dans leurs avis. Le traitement sur place est un argument qu'aucun concurrent ne met en avant (`competitors.md`).
2. Pour les franchisés qui veulent des chiffres, RestoVision est le pilote gratuit qui mesure en 60 jours combien de minutes d'attente vous perdez par service, contrairement aux outils vendus sur devis sans preuve.
   *Ce qui le justifie :* les profils ROI acceptent à 80 % avec le bilan chiffré.
3. Pour les directeurs des opérations, RestoVision est le seul tableau de bord qui classe vos restaurants par temps d'attente réel, contrairement aux reportings du lundi qui ne montrent que le chiffre d'affaires.
   *Limite :* le multi-sites n'intéresse qu'après une première preuve.

### 3. Canaux
| Canal | Pourquoi il convient à cet acheteur | Coût | Comment savoir si ça marche |
| --- | --- | --- | --- |
| **Prospection directe sur LinkedIn** (directeurs des opérations, franchisés multi-unités) | Peu de décideurs, faciles à identifier, achat B2B | 0 € à environ 80 €/mois (Sales Navigator, optionnel) | Plus de 20 % de réponses, 3 rendez-vous par semaine |
| **Visites terrain de restaurants de chaîne** sur la Côte d'Azur (Nice, Antibes, Cannes), avec démo sur tablette | Le franchisé est souvent sur place, et la démo se comprend en 10 secondes | Essence | 1 rendez-vous pour 5 visites |
| **Partenariat avec 1 ou 2 installateurs de vidéosurveillance locaux** | Répond au profil « fidèle à ses fournisseurs » : l'installateur recommande et pose | Une commission à définir, par exemple 1 mois d'abonnement par site | 1 pilote apporté par trimestre |

**Ce qu'on ne fait pas tout de suite :**
- **Publicité payante** (Google, Meta) : trop peu d'acheteurs ciblés, et la confiance ne s'achète pas avec une pub.
- **TikTok et Instagram** : ce ne sont pas les canaux de ces décideurs.
- **Salons** (Franchise Expo, Sirha) : plus tard, avec une référence à montrer. Les dates sont à vérifier sur les sites officiels.

### 4. Les dix accroches (chacune répond à une objection du panel)
1. « Combien de tables oubliées ce samedi soir ? Mesurez-le gratuitement pendant 60 jours. » → *aucun gain chiffré*
2. « Vos avis disent "service lent". Voici à quel moment exact ça arrive. » → *quel ROI*
3. « Vos caméras sont déjà là. On vérifie gratuitement qu'elles suffisent, avant tout engagement. » → *mes caméras sont mauvaises*
4. « Les images ne quittent jamais le restaurant. Seule l'alerte en sort. » → *CNIL, cloud*
5. « Dossier RGPD et note pour le CSE fournis, prêts à signer. » → *CNIL, CSE*
6. « Installé et réglé par nous, pas par votre manager. » → *qui installe*
7. « Taux de fausses alertes mesuré et publié dans votre bilan. » → *fausses alertes*
8. « Pas d'attente qui baisse ? Vous ne payez rien. » → *risque* (à n'utiliser que si la garantie est validée)
9. « Résiliable chaque mois. Boîtier inclus. » → *boîtiers morts, engagement*
10. « 5 pilotes seulement, jusqu'au 31 mars 2027 : on ne peut pas en accompagner plus. » → *urgence réelle*

Règle : ne jamais citer le panel comme un témoignage client. Pas d'avis inventés ni de logos de clients tant qu'il n'y a pas de clients.

### 5. La campagne de 30 jours (lancement le 12 janvier 2027)
| Date | Canal | Action et message |
| --- | --- | --- |
| 29 déc. – 2 janv. | — | Lister 60 cibles : réseaux de 10 à 60 sites et franchisés multi-unités, d'abord dans les Alpes-Maritimes et le Var. Finir le dossier conformité. |
| 3 janv. | LinkedIn | Mettre à jour son profil (« Fondateur RestoVision, zéro table oubliée »). Post n°1 : pourquoi j'ai construit ça (coulisses). |
| 5 janv. | — | Prendre contact avec 2 installateurs vidéo locaux. Proposer la démo et une commission. |
| 6 janv. | LinkedIn | Post n°2 : vidéo de 20 secondes du plan de salle en direct (simulateur). Accroche 1. |
| 7 – 9 janv. | LinkedIn | 20 invitations par jour avec une note courte. Accroche 2 ou 3. |
| 10 janv. | Terrain | Tester l'argumentaire sur 3 restaurants autour de Sophia-Antipolis. |
| **12 janv.** | LinkedIn + e-mail | **Lancement** : « 5 pilotes gratuits jusqu'au 31 mars ». Accroches 1 et 10. |
| 13 – 16 janv. | Terrain | 5 visites par jour (Nice, Antibes, Cannes), démo sur tablette. Accroches 3 et 6. |
| 14 janv. | LinkedIn | Post : « Les images ne quittent jamais le restaurant », avec schéma. Accroche 4. |
| 16 janv. | E-mail | Relance des contacts LinkedIn sans réponse. Accroche 7. |
| 19 – 23 janv. | Rendez-vous | Démos et audits de caméras à distance. Objectif : 2 pilotes signés. |
| 20 janv. | LinkedIn | Post : ce que contient le dossier CNIL et CSE. Accroche 5. |
| 22 janv. | LinkedIn | Coulisses : comment on mesure une fausse alerte. |
| 26 – 28 janv. | Pilotes | Installation des premiers pilotes. Post « premier boîtier installé », sans nom de client sans son accord. |

**Quand il n'y a rien de neuf à dire :** les coulisses du code, la façon dont le modèle reconnaît une table « à débarrasser », les erreurs corrigées, le temps passé en salle à observer un service.

### 6. Budget et chiffres
- **Budget du premier mois : environ 300 €**, réparti ainsi :
  - essence pour les visites : environ 150 € ;
  - Sales Navigator, optionnel : environ 80 € ;
  - impression de fiches A5 « audit caméras gratuit » : environ 30 € ;
  - imprévus : environ 40 €.
- **Le maximum à dépenser pour gagner un restaurant client** (d'après le CFO) :
  - contribution de 16,31 €/mois × 24 mois de durée de vie supposée (une hypothèse) = **391 €** de marge par site ;
  - plafond conseillé, soit un tiers : **environ 130 € par site**, ou un retour en 8 mois ;
  - un réseau de 10 sites vaut donc jusqu'à environ 1 300 € d'effort commercial.
  - Le coût réel d'un pilote, avec un boîtier prêté à environ 340 € et le déplacement, **dépasse ce plafond si le pilote ne se convertit pas**. Il faut donc viser des pilotes chez des réseaux de plusieurs sites, jamais chez un restaurant isolé.
- **Les trois chiffres à suivre chaque semaine :**

| Chiffre | Seuil d'alerte |
| --- | --- |
| Taux de réponse LinkedIn | Moins de 10 % : changer l'accroche |
| Rendez-vous de démo par semaine | Moins de 2 : ajouter des visites terrain |
| Pilotes passés au payant | Moins de 1 sur 2 : revoir le produit (fausses alertes) avant de chercher plus de pilotes |

## Brand

### ⚠️ Le nom actuel pose un problème
- **Un produit du même domaine porte déjà quasiment ce nom** : « RestoVision AI » est présenté sur [Product Hunt](https://www.producthunt.com/posts/1236318) comme une plateforme de supervision des restaurants qui s'appuie sur la vision par ordinateur.
- Deux autres noms sont proches : « [Presto Vision](https://presto.com/presto-launches-computer-vision-product-for-real-time-restaurant-operations-insights-2/) », un produit américain de vision IA pour restaurants, et « [Restovisio](https://www.frenchweb.fr/restovisio-producteur-diffuseur-videos-restaurants-50272/32267) », un producteur de vidéos pour restaurants en France.
- C'est un risque de confusion et de marque. **Il vaut mieux changer de nom avant de démarcher**, ou au minimum faire vérifier ce nom par un conseil en propriété industrielle.

### 1. Dix noms possibles
| Nom | Style | Ce qu'il dit | À l'oral, sur une icône | Risque |
| --- | --- | --- | --- | --- |
| RestoVision | Descriptif | Vision IA pour restaurants | Clair | **Fort** (voir ci-dessus) |
| **Coup d'Œil** | Évocateur | Voir la salle en un regard | Très français, mémorable. Icône « œil » | Expression courante, donc marque faible : il faudra un logo distinctif |
| **Veilla** | Inventé | Veiller sur la salle | 3 syllabes, se prononce facilement | À vérifier à l'INPI et l'EUIPO |
| **Salle Claire** | Descriptif et évocateur | Une salle sous contrôle | Clair, deux mots | Peu distinctif |
| Zéro Oubli | Promesse | Le résultat | Fort comme slogan, faible comme marque | Mieux en tagline |
| Maître d' | Métier | Le chef de salle | Élégant | Terme générique, difficile à protéger |
| Tablo | Inventé | Table + tableau | Court | Trop proche de « [Tableo](https://www.capterra.fr/software/1032685/tableo) », logiciel de réservation |
| Servo | Inventé | Service | Court | Trop proche de « Servo AI », concurrent de Wobot |
| Sentinelle | Évocateur | Garde, surveillance | — | **Évoque la surveillance**, alors que c'est l'objection CNIL et CSE |
| Mifdal Systems | Nom du fondateur | Sérieux B2B | Neutre | Ne dit rien du produit |

**Les trois retenus : Coup d'Œil, Veilla, Salle Claire.** Sentinelle et tout ce qui évoque « surveiller » ou « caméra » sont à éviter : le panel montre que la peur du « flicage » des salariés est le principal frein.

#### Vérifications à faire toi-même
- **Marque** :
  - INPI pour la France : https://data.inpi.fr
  - EUIPO pour l'Union européenne : https://euipo.europa.eu/eSearch
  - Classes à vérifier : **9** (logiciels, appareils), **42** (SaaS, logiciel en ligne) et **35** (gestion des affaires, tableaux de bord).
- **Domaine** : le .fr et le .com de chaque nom, à vérifier sur afnic.fr ou chez un registraire. Je n'ai pas pu le faire d'ici. Alternatives possibles si c'est pris : `getveilla.com`, `coupdoeil.app`.
- **Comptes** : LinkedIn (le canal principal), puis Instagram, X et YouTube pour les démos.
- **Confusion** : aucun des trois noms retenus ne ressemble à un concurrent de `competitors.md`. J'ai seulement fait des recherches publiques : seul un conseil en propriété industrielle peut confirmer, et rien n'est protégé tant que tu n'as pas déposé la marque.

### 2. Promesse, slogan, ton
**La promesse** : aucune table n'est oubliée en plein service, et les images ne quittent jamais le restaurant.

**Slogans possibles** :
1. « Zéro table oubliée. » *(recommandé)*
2. « Votre salle, d'un coup d'œil. »
3. « Le service se voit. Pas vos équipes. »

**Le ton, en trois adjectifs** :
| Adjectif | À faire | À éviter |
| --- | --- | --- |
| Concret | Des minutes, des tables, des euros | « Révolutionner », « IA de pointe » |
| Rassurant | Dire où vont les données et ce qui est mesuré | Promettre 100 % de fiabilité |
| Proche du terrain | Le vocabulaire de la salle : rush, coup de feu, débarrasser | Le jargon tech : YOLO, MQTT, edge |

**Exemple de réécriture d'une phrase du pitch** :
- *Avant* : « Un boîtier branché sur vos caméras existantes repère les clients pas encore servis, les tables à débarrasser et la file. »
- *Après* : « En plein coup de feu, le serveur est prévenu dès qu'une table attend trop. Avec vos caméras actuelles, sans que les images sortent du restaurant. »

### 3. L'identité visuelle (brief)
**Couleurs** (contrastes calculés selon la norme WCAG) :
| Rôle | Hex | Texte posé dessus | Contraste |
| --- | --- | --- | --- |
| Bleu nuit, couleur principale (sérieux B2B) | `#14213D` | Blanc | 15,97:1 ✅ AA et AAA |
| Crème, fond (chaleur de la salle) | `#F5F1E8` | Bleu nuit | 14,17:1 ✅ |
| Ambre, couleur d'alerte et d'action (le « client qui attend » du plan de salle) | `#F2A541` | Bleu nuit (jamais de blanc) | 7,78:1 ✅ |
| Orange brûlé, pour les boutons | `#C2410C` | Blanc | 5,18:1 ✅ AA |

**Polices** : *Space Grotesk* pour les titres et *Inter* pour le texte. Les deux sont gratuites (licence SIL OFL) et disponibles sur Google Fonts.

**Brief pour le logo** :
- Ce qu'il doit dire : une table vue du dessus et un point d'attention (l'alerte), avec l'idée d'un regard bienveillant.
- Où il doit fonctionner : l'en-tête du tableau de bord, une icône de 32 px, l'autocollant du boîtier, la signature d'e-mail.
- À éviter : une caméra ou un objectif (le « flicage »), un œil inquisiteur, une couverture de cloche de restaurant (trop vu).
- Je peux générer des pistes avec un outil d'images si tu le souhaites. Ce seraient des pistes, pas un logo fini.

**Les cinq premiers points de contact** :
1. **La page d'accueil** : « Zéro table oubliée », une vidéo de 20 s du plan de salle, puis le bouton « Demander un audit caméras gratuit ».
2. **Le boîtier** : un autocollant avec le logo et « Les images restent ici ».
3. **L'e-mail de confirmation du pilote** : la date d'installation, ce que tu apportes, le dossier conformité en pièce jointe.
4. **Le premier post LinkedIn** : les coulisses, pourquoi tu as construit ça.
5. **La réponse à la première fausse alerte signalée** : merci, la cause, la correction, et la mise à jour du taux dans le bilan. Pas d'excuses vagues.

## Operations

Ce document n'est pas un conseil juridique : les règles changent selon le lieu et dans le temps. Chaque point légal doit être confirmé par un avocat RGPD ou droit du travail, ou directement avec la CNIL.

### 1. Ce que l'entreprise fait chaque jour et chaque semaine
Un **(C)** indique que le client le voit.
1. **Chaque matin** : vérifier sur le tableau de bord que tous les boîtiers sont connectés (signal MQTT reçu dans les 5 dernières minutes).
2. **Pendant les services (11 h 30 – 14 h 30 et 19 h – 22 h 30)** : être joignable par téléphone ou WhatsApp pour les sites en pilote ou en offre Réseau **(C)**.
3. **Le soir** : lire les fausses alertes signalées et corriger les zones ou les seuils **(C)** dans le bilan.
4. **Chaque semaine** : prospection (voir `marketing.md`), plus 1 à 2 déplacements pour installer ou faire un audit **(C)**.
5. **Chaque mois** : facturation par prélèvement SEPA **(C)**, rapport mensuel par site **(C)**, mise à jour des boîtiers.

### 2. Fournisseurs
| Élément | Fournisseur | Prix public | Remarque |
| --- | --- | --- | --- |
| Jetson Orin Nano Super Developer Kit | RS Components | [280,96 € HT](https://befr.rs-online.com/web/p/processor-development-tools/2647384) | Délai : voir la fiche, stock variable |
| (même) | Génération Robots (France) | [386,59 € TTC](https://www.generationrobots.com/en/404303-nvidia-jetson-orin-nano-super-developer-kit.html) | Livraison en 24/48 h affichée |
| (même) | RobotShop EU / Seeed | [342,37 € TTC](https://eu.robotshop.com/products/seeedstudio-nvidia-jetson-orin-nano-super-developer-kit) | Sur commande |
| Boîte, alimentation, SSD | Amazon, LDLC, Kubii… | ~60 € (estimation) | **À chiffrer sur un vrai panier** |
| Serveur cloud | Hetzner | [à partir de 5,49 €/mois HT](https://www.hetzner.com/cloud/) | Le CFO a compté 20 €, ce qui laisse de la marge |
| Encaissement | Stripe | [0,35 € par prélèvement SEPA](https://stripe.com/fr/pricing) | Pas de frais mensuels |

Les prix vérifiés correspondent à `numbers.json` (~281 € HT pour le kit). **Rien à recalculer pour le CFO.** Reste à demander : un devis de volume pour 10 kits ou plus chez RS ou un distributeur NVIDIA, et le prix réel des accessoires.

### 3. Les personnes
**Année 1 : le fondateur seul**, en parallèle de l'alternance, et sans salaire (hypothèse du CFO).
| Semaine type | Heures |
| --- | --- |
| Astreinte pendant les services (téléphone) | Diffuse, environ 3 h de vraie intervention |
| Prospection | 5 h |
| Installation ou audit | 4 h (une demi-journée par site, d'après le guide d'installation) |
| Code, corrections, rapports | 6 h |
| **Total** | **environ 18 h par semaine** |

**La limite** : l'astreinte pendant les services se cumule mal avec un contrat d'alternance. **À partir de 10 à 15 sites**, il faudra soit un installateur partenaire payé à l'intervention, soit un associé. Les charges sociales et le statut sont à voir avec un expert-comptable.

### 4. Les routines
**A. Audit caméras à distance (30 min)**
1. Le client envoie une capture de chaque caméra de la salle.
2. Vérifier : vue plongeante, tables visibles en entier, pas de contre-jour, pas de pilier qui masque.
3. Répondre « OK », « OK avec réserves (liste) » ou « Non adapté ». Pas de pilote si c'est « Non adapté ».

**B. Installation d'un pilote (une demi-journée)**
1. Avant de venir : vérifier que l'information du CSE et des salariés et l'affichage sont faits par le client (voir 6).
2. Brancher le boîtier sur le réseau des caméras et lancer le service avec redémarrage automatique.
3. Dessiner les zones de tables, de file et de sortie (voir `docs/INSTALLATION.md`).
4. Seuils de départ : 5 minutes pour un client non servi.
5. Tester pendant un vrai service avant de partir.
6. Couper l'alimentation, rebrancher et vérifier que le boîtier redémarre seul.
7. Mesurer l'attente « avant » pendant 7 jours, sans envoyer d'alertes.

**C. Fausse alerte signalée**
1. Répondre dans les 2 heures pendant le service, sinon le lendemain à 10 h.
2. Regarder l'image annotée sur le boîtier, sur place ou à distance avec l'accord du client.
3. Corriger la zone ou le seuil, puis noter la cause dans le journal du site.
4. Faire apparaître l'incident dans le taux de fausses alertes du bilan.

**D. Boîtier hors ligne pendant un service**
1. Alerte automatique au fondateur au bout de 5 minutes.
2. Appeler le site : prise, réseau, redémarrage.
3. Si ça ne repart pas, remplacer le boîtier sous 48 h avec un boîtier de rechange (en garder toujours un en stock).

**E. Bilan de fin de pilote (jour 60)**
1. Comparer l'attente moyenne avant et après, les tables tournées et le taux de fausses alertes.
2. Rendez-vous de 30 minutes avec le décideur, puis passage au tarif normal ou reprise du boîtier.

### 5. Les outils
| Besoin | Outil | Prix |
| --- | --- | --- |
| Encaissement | Stripe Billing, prélèvement SEPA | [0,35 € par prélèvement](https://stripe.com/fr/pricing) |
| Hébergement | Hetzner Cloud | [dès 5,49 €/mois HT](https://www.hetzner.com/cloud/) |
| Suivi des prospects | Un tableau, suffisant au départ | 0 € |
| Comptabilité et banque | Une banque pro avec module de comptabilité | À comparer, compté 50 €/mois chez le CFO |
| Signature des contrats | Un outil de signature électronique | À choisir |

### 6. Statut, autorisations, assurance (France)
- **Créer la société** : micro-entreprise, SASU ou EURL, via le guichet unique de l'INPI (formalites.entreprises.gouv.fr). Le choix est à faire avec un expert-comptable, notamment pour la TVA.
- **RC professionnelle** : avec un volet « cyber » si possible. Un boîtier branché sur le réseau du client engage ta responsabilité.
- **Contrat de sous-traitance RGPD** (article 28 du RGPD) : le restaurant est responsable du traitement, RestoVision est sous-traitant. Il faut un modèle de contrat.
- **Ce que le client doit faire**, et que le dossier conformité doit lui fournir :
  - La CNIL rappelle que les caméras au travail [ne doivent pas placer les salariés sous surveillance permanente](https://cnil.fr/fr/la-videosurveillance-au-travail). Elle propose un [modèle d'information des salariés](https://cnil.fr/fr/RGPD-exemple-information-salaries-videosurveillance-au-travail).
  - Le CSE doit être [informé et consulté avant tout outil permettant de contrôler l'activité des salariés](https://cnil.fr/fr/node/168328) (article L. 2312-38 du Code du travail).
  - La CNIL considère que l'analyse automatique d'images ajoutée à une caméra existante [en change la nature même](https://cnil.fr/fr/node/9564). Sa position sur les caméras dites « augmentées » dans les lieux ouverts au public [conclut qu'elles limitent souvent les droits des personnes filmées](https://www.cnil.fr/cameras-dites-augmentees-dans-les-espaces-publics-la-position-de-la-cnil). **C'est le point juridique le plus sensible du projet. Une analyse d'impact (AIPD) est probablement nécessaire, et un avocat doit valider le dossier avant le premier pilote.**
- **Sortie de secours** : ne pas la vendre tant qu'un juriste ne l'a pas validée (condition du board).

### 7. Les risques principaux
| Risque | Probabilité | Gravité | Ce qu'on fait |
| --- | --- | --- | --- |
| Le CSE ou un salarié conteste (« flicage ») | Moyenne | Forte | Dossier conformité validé par un avocat ; aucune donnée nominative sur les serveurs ; alertes par table, jamais par serveur |
| Plainte ou contrôle de la CNIL | Faible | Très forte | AIPD, contrat de sous-traitance, traitement sur place, conservation minimale des données |
| Trop de fausses alertes, l'équipe coupe les notifications | Forte | Forte | Audit préalable, 7 jours de mesure sans alerte, taux publié, réglage hebdomadaire |
| Boîtier en panne pendant le service | Moyenne | Moyenne | Redémarrage automatique, alerte hors ligne, un boîtier de rechange en stock |
| Fondateur indisponible (cours, examens, maladie) | Forte | Forte | Créneaux d'astreinte annoncés, installateur partenaire dès 10 sites |
| Rupture de stock ou hausse du prix des Jetson | Moyenne | Moyenne | 2 fournisseurs ; tester une alternative mini-PC |
| Faille de sécurité sur le réseau du client | Faible | Forte | Pas de port entrant, MQTT chiffré, mot de passe par boîtier, mises à jour (la mise à jour à distance **n'existe pas encore**) |
| Un concurrent (Wobot, éditeur de caisse) arrive en France | Moyenne | Forte | Aller vite sur la niche, créer des références, signer des partenariats installateurs |
| Les pilotes ne passent pas au payant | Moyenne | Forte | 5 pilotes maximum ; boîtier repris ; revoir le produit avant de démarcher davantage |
| Conflit de nom avec « RestoVision AI » | Moyenne | Moyenne | Changer de nom avant de démarcher (voir `brand.md`) |

## Launch plan

Date de lancement retenue : **mardi 12 janvier 2027**. C'est la date de `marketing.md`, qui laisse environ 6 semaines pour le juridique et le matériel.

### 1. Le test, avant toute dépense importante
**Le test** : 3 pilotes signés par écrit, chacun avec un engagement de passer à 39 ou 59 €/mois par site si le bilan atteint des seuils fixés à l'avance :
- l'attente moyenne baisse ;
- les fausses alertes restent sous 10 %.

Un « oui » au pilote gratuit ne suffit pas : c'est la seule différence avec le panel.

**Ce qui compte comme une réussite, défini avant de commencer** :
- au moins **3 pilotes signés avant le 28 février 2027**, sur au moins 30 décideurs contactés ;
- au moins **2 passages au payant sur 3** à la fin des pilotes (fin avril 2027).

**À comparer avec le panel** : 35 % des acheteurs simulés acceptaient le pilote. C'est un **plafond**. Si moins de 10 % des vrais décideurs acceptent, il faut croire les vrais acheteurs et revenir à `/founder-offer` (le plus probable : manque de références, ou dossier conformité jugé insuffisant).

**Ce qu'on ne fait pas avant le résultat** : acheter plus de 5 boîtiers, embaucher, payer des salons.

### 2. Le compte à rebours
**Le chemin critique** (ce qui repousse tout le lancement en cas de retard) est signalé par 🔴.
| Semaine | Tâche | Responsable | Échéance |
| --- | --- | --- | --- |
| 2 – 6 déc. 2026 | 🔴 **Choisir le nom** (RestoVision ou un autre, voir `brand.md`) et faire les recherches INPI et EUIPO | Ismail | 6 déc. |
| 2 – 6 déc. | Valider ou retirer les promesses de l'offre : garantie, open source si arrêt, boîtier inclus | Ismail | 6 déc. |
| 7 – 13 déc. | 🔴 Rendez-vous expert-comptable : statut et TVA, puis immatriculation sur le guichet unique | Ismail | 13 déc. |
| 7 – 13 déc. | 🔴 Commander 3 kits Jetson et les accessoires (stock variable selon le fournisseur, voir `ops.md`) | Ismail | 10 déc. |
| 7 – 20 déc. | 🔴 **Dossier conformité** : AIPD type, modèle d'information du CSE et des salariés, affichage, contrat de sous-traitance RGPD | Ismail | 18 déc. |
| 14 – 20 déc. | 🔴 Faire **relire le dossier par un avocat** RGPD et droit du travail (devis) | Avocat | 8 janv. |
| 14 – 20 déc. | Banque pro, Stripe (SEPA), RC pro avec volet cyber | Ismail | 20 déc. |
| 14 – 20 déc. | Produit : alerte « boîtier hors ligne », journal des fausses alertes, export du bilan avant/après | Ismail | 20 déc. |
| 21 déc. – 3 janv. | Monter et tester les 3 boîtiers (redémarrage, coupure de courant), plus 1 de rechange | Ismail | 3 janv. |
| 21 déc. – 3 janv. | Site d'une page : promesse, vidéo de 20 s, « Demander un audit caméras gratuit » | Ismail | 3 janv. |
| 29 déc. – 11 janv. | Pré-lancement (calendrier de `marketing.md`) : 60 cibles, posts LinkedIn, installateurs | Ismail | 11 janv. |
| 8 – 10 janv. | **Répétition** : installation complète dans le restaurant d'un proche ou d'un restaurant qui accepte, sans engagement | Ismail | 10 janv. |
| **12 janv.** | **Lancement** | Ismail | — |

### 3. Le jour du lancement (mardi 12 janvier 2027)
| Heure | Action |
| --- | --- |
| 8 h 00 | Vérifier le site, le formulaire d'audit, la démo du simulateur et la vidéo |
| 8 h 30 | Post LinkedIn de lancement : « 5 pilotes gratuits jusqu'au 31 mars, voici pourquoi » (accroches 1 et 10) |
| 9 h 00 – 11 h 00 | E-mails et messages personnalisés à 30 décideurs de la liste |
| 11 h 30 – 14 h 30 | **Pas de démarchage pendant le service** : répondre aux messages, réserver des rendez-vous |
| 15 h 00 – 17 h 30 | 3 à 5 visites de restaurants (Antibes, Cannes), démo sur tablette, fiche A5 |
| 18 h 00 | Relancer les contacts du matin qui ont ouvert l'e-mail |
| 21 h 00 | Noter les chiffres du jour : réponses, rendez-vous, audits demandés |

**Si quelque chose casse** :
- La démo en ligne ne marche pas : passer à la vidéo enregistrée et au simulateur en local sur la tablette.
- Aucune réponse à midi : c'est normal en B2B. On juge sur la semaine, pas sur la journée.

### 4. Les 30 premiers jours (12 janvier – 11 février 2027)
**Les chiffres à suivre chaque semaine** :
| Chiffre | Objectif | Seuil qui oblige à changer quelque chose |
| --- | --- | --- |
| Taux de réponse aux messages | 20 % | Sous 10 % : changer l'accroche ou la cible |
| Rendez-vous de démo | 3 par semaine | Moins de 2 : plus de terrain, activer les installateurs |
| Audits caméras demandés | 2 par semaine | 0 au bout de 2 semaines : l'offre ne passe pas, revenir à `/founder-offer` |
| Pilotes signés | 3 au 28 février | Moins de 1 au 11 février : alerte |
| Fausses alertes (sur les pilotes installés) | Moins de 10 % | Plus de 15 % : arrêter le démarchage et corriger le produit |

Point mort du CFO : **8 restaurants payants** sans salaire. On ne le mesure pas pendant les 30 premiers jours, puisque les pilotes sont gratuits.

**Les revues** :
- **Jour 7 (19 janv.)** : quelle accroche fait répondre ? Quel profil répond (franchisé, directeur des opérations) ? Quelles objections reviennent, et sont-elles celles du panel ?
- **Jour 14 (26 janv.)** : combien d'audits et de pilotes ? Le dossier conformité rassure-t-il vraiment, ou bloque-t-il encore au CSE ?
- **Jour 30 (11 févr.)** : sommes-nous sur la trajectoire de 3 pilotes au 28 février ? Le taux réel d'acceptation est-il proche des 35 % du panel ou bien en dessous ? Décision : continuer, changer de cible (franchisés seulement) ou retravailler l'offre.

_The panel is simulated buyers and the numbers are projections from your inputs. Confirm demand with real customers and costs with real quotes before you spend. Not financial, legal or tax advice._
