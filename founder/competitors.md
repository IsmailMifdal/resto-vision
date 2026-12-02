# Concurrents — RestoVision

Recherche du 2 décembre 2026, faite uniquement à partir de sources publiques. Les données détaillées sont dans `competitors.csv`. Sauf indication contraire, les prix sont en dollars US, tels que publiés.

## 1. Qui est déjà là (du plus direct au moins direct)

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

## 2. Fourchette de prix (abonnement par site, pour un produit comparable)
Un seul prix public a pu être vérifié : **Solink, à partir de 175 $/mois/site, matériel inclus**. Wobot, Hellometer, XXII et Envysion ne publient pas de prix. Solink lui-même [ne publie aucun tarif complet](https://www.spot.ai/compare/review/solink-review). On ne peut donc pas calculer de médiane : avec un seul point de données, la fourchette n'est pas fiable.
- Le plus bas trouvé : les boutons d'appel, ~7 € par table **en achat unique**, sans abonnement.
- Le seul abonnement public : 175 $/mois/site (Solink).
- RestoVision, à **39 €/mois + 300 €**, coûterait environ **4 à 5 fois moins** que le seul prix public connu. C'est à vérifier avec `/founder-pricing` : le board a déjà demandé si on peut doubler le prix.

## 3. Carte de positionnement (en texte)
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

## 4. Les plaintes des clients (classées)
Les avis publics sur ces outils sont **rares**. La plupart des thèmes ci-dessous sont donc **minces** (moins de 3 avis).

1. **Le prix et la licence annuelle** (Verkada, 15 avis sur 141 sur G2 : thème solide). G2 classe « Expensive » comme le premier défaut cité ([résumé](https://checkthat.ai/brands/verkada/reviews)). Un client de l'hôtellerie : « [THE PRICE.](https://g2.com/products/verkada/reviews_and_filters?page=10) ». Un autre n'aime pas « [the yearly license cost on top of the device cost](https://g2.com/products/verkada/reviews/verkada-review-6705823) ».
2. **Dépendance à un matériel propriétaire et à l'abonnement** (Verkada) : c'est le défaut le plus cité après le prix ([résumé](https://checkthat.ai/brands/verkada/reviews)).
3. **Support difficile à joindre après la vente** (Verkada, mince) : « [impossible to reach for support](https://ca.trustpilot.com/review/verkada.com) ».
4. **Rapports peu lisibles, prise en main longue** (Solink, mince) : « [Reports need to be more user friendly](https://www.capterra.com/p/148731/Solink-Loss-Prevention-System/) ».
5. **Prix opaque, impossible de budgéter avant un cycle de vente** (Solink, Wobot, Hellometer). Ce n'est pas une plainte d'avis client, mais un constat sur leurs pages de prix ([Solink](https://www.spot.ai/compare/review/solink-review)).

Wobot n'a [aucun avis public](https://www.g2.com/products/wobot-intelligence/discuss) : on ne sait pas ce que ses clients en pensent.

## 5. Le trou dans le marché
Il existe, mais il est **étroit**, et tous les points ci-dessous restent à valider sur le terrain :
- **Aucun acteur trouvé ne vend en France un produit centré sur l'état des tables en salle.** Les gros acteurs (Solink, Envysion, HME) visent le drive-thru, la sécurité et la fraude en caisse aux États-Unis. Le seul acteur français de la vision IA, XXII, vise le retail et les sites publics.
- **Une vidéo qui ne quitte pas le restaurant.** En face, Solink est cloud, et pour les autres l'information n'est pas publiée. En France (RGPD, vidéosurveillance des salariés), c'est un argument que les américains ne mettent pas en avant.
- **Un prix public et bas.** Personne n'en affiche. Une chaîne française pourrait budgéter un pilote sans passer par un cycle de vente.

Le trou **n'est pas** la technologie : un intégrateur a déjà construit un suivi des tables [pour une chaîne d'environ 1 200 sites](https://dev.to/sciforce/optimizing-multi-zone-restaurant-service-with-computer-vision-for-hospitality-1ha8), et Wobot a une offre « Dine-In ». C'est la confirmation du risque soulevé par le board sous l'angle Monopoly : le produit se copie.

## 6. La menace : qui peut copier le plus vite
1. **Wobot** : il a déjà une page « Dine-In », fonctionne sur les caméras existantes et a un partenaire d'installation clé en main ([Interface Systems](https://www.restaurantdive.com/press-release/20240626-interface-systems-unveils-ai-powered-video-analytics-solution-in-partnershi-1/)). Il lui suffirait d'arriver en France.
2. **Les éditeurs de caisse** (ex. Lightspeed, déjà [intégré à Solink](https://lightspeedhq.com/integrations/Solink)) : ils ont déjà le plan de salle et la relation avec la chaîne. Ajouter un signal caméra est pour eux une extension naturelle.
3. **XXII** : français, financé, déjà vendeur auprès des sièges. Il peut passer du retail à la restauration.

## Pour la suite du pack
- `/founder-consumer` : utiliser comme objections le prix et la licence, la dépendance, le support, les rapports illisibles et « encore une caméra qui filme le personnel ».
- `/founder-pricing` : un seul point de prix public (175 $/mois/site). Il faudra aller chercher les prix de Wobot et Hellometer en demandant un devis.
