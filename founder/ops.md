# Opérations — RestoVision

Ce document n'est pas un conseil juridique : les règles changent selon le lieu et dans le temps. Chaque point légal doit être confirmé par un avocat RGPD ou droit du travail, ou directement avec la CNIL.

## 1. Ce que l'entreprise fait chaque jour et chaque semaine
Un **(C)** indique que le client le voit.
1. **Chaque matin** : vérifier sur le tableau de bord que tous les boîtiers sont connectés (signal MQTT reçu dans les 5 dernières minutes).
2. **Pendant les services (11 h 30 – 14 h 30 et 19 h – 22 h 30)** : être joignable par téléphone ou WhatsApp pour les sites en pilote ou en offre Réseau **(C)**.
3. **Le soir** : lire les fausses alertes signalées et corriger les zones ou les seuils **(C)** dans le bilan.
4. **Chaque semaine** : prospection (voir `marketing.md`), plus 1 à 2 déplacements pour installer ou faire un audit **(C)**.
5. **Chaque mois** : facturation par prélèvement SEPA **(C)**, rapport mensuel par site **(C)**, mise à jour des boîtiers.

## 2. Fournisseurs
| Élément | Fournisseur | Prix public | Remarque |
| --- | --- | --- | --- |
| Jetson Orin Nano Super Developer Kit | RS Components | [280,96 € HT](https://befr.rs-online.com/web/p/processor-development-tools/2647384) | Délai : voir la fiche, stock variable |
| (même) | Génération Robots (France) | [386,59 € TTC](https://www.generationrobots.com/en/404303-nvidia-jetson-orin-nano-super-developer-kit.html) | Livraison en 24/48 h affichée |
| (même) | RobotShop EU / Seeed | [342,37 € TTC](https://eu.robotshop.com/products/seeedstudio-nvidia-jetson-orin-nano-super-developer-kit) | Sur commande |
| Boîte, alimentation, SSD | Amazon, LDLC, Kubii… | ~60 € (estimation) | **À chiffrer sur un vrai panier** |
| Serveur cloud | Hetzner | [à partir de 5,49 €/mois HT](https://www.hetzner.com/cloud/) | Le CFO a compté 20 €, ce qui laisse de la marge |
| Encaissement | Stripe | [0,35 € par prélèvement SEPA](https://stripe.com/fr/pricing) | Pas de frais mensuels |

Les prix vérifiés correspondent à `numbers.json` (~281 € HT pour le kit). **Rien à recalculer pour le CFO.** Reste à demander : un devis de volume pour 10 kits ou plus chez RS ou un distributeur NVIDIA, et le prix réel des accessoires.

## 3. Les personnes
**Année 1 : le fondateur seul**, en parallèle de l'alternance, et sans salaire (hypothèse du CFO).
| Semaine type | Heures |
| --- | --- |
| Astreinte pendant les services (téléphone) | Diffuse, environ 3 h de vraie intervention |
| Prospection | 5 h |
| Installation ou audit | 4 h (une demi-journée par site, d'après le guide d'installation) |
| Code, corrections, rapports | 6 h |
| **Total** | **environ 18 h par semaine** |

**La limite** : l'astreinte pendant les services se cumule mal avec un contrat d'alternance. **À partir de 10 à 15 sites**, il faudra soit un installateur partenaire payé à l'intervention, soit un associé. Les charges sociales et le statut sont à voir avec un expert-comptable.

## 4. Les routines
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

## 5. Les outils
| Besoin | Outil | Prix |
| --- | --- | --- |
| Encaissement | Stripe Billing, prélèvement SEPA | [0,35 € par prélèvement](https://stripe.com/fr/pricing) |
| Hébergement | Hetzner Cloud | [dès 5,49 €/mois HT](https://www.hetzner.com/cloud/) |
| Suivi des prospects | Un tableau, suffisant au départ | 0 € |
| Comptabilité et banque | Une banque pro avec module de comptabilité | À comparer, compté 50 €/mois chez le CFO |
| Signature des contrats | Un outil de signature électronique | À choisir |

## 6. Statut, autorisations, assurance (France)
- **Créer la société** : micro-entreprise, SASU ou EURL, via le guichet unique de l'INPI (formalites.entreprises.gouv.fr). Le choix est à faire avec un expert-comptable, notamment pour la TVA.
- **RC professionnelle** : avec un volet « cyber » si possible. Un boîtier branché sur le réseau du client engage ta responsabilité.
- **Contrat de sous-traitance RGPD** (article 28 du RGPD) : le restaurant est responsable du traitement, RestoVision est sous-traitant. Il faut un modèle de contrat.
- **Ce que le client doit faire**, et que le dossier conformité doit lui fournir :
  - La CNIL rappelle que les caméras au travail [ne doivent pas placer les salariés sous surveillance permanente](https://cnil.fr/fr/la-videosurveillance-au-travail). Elle propose un [modèle d'information des salariés](https://cnil.fr/fr/RGPD-exemple-information-salaries-videosurveillance-au-travail).
  - Le CSE doit être [informé et consulté avant tout outil permettant de contrôler l'activité des salariés](https://cnil.fr/fr/node/168328) (article L. 2312-38 du Code du travail).
  - La CNIL considère que l'analyse automatique d'images ajoutée à une caméra existante [en change la nature même](https://cnil.fr/fr/node/9564). Sa position sur les caméras dites « augmentées » dans les lieux ouverts au public [conclut qu'elles limitent souvent les droits des personnes filmées](https://www.cnil.fr/cameras-dites-augmentees-dans-les-espaces-publics-la-position-de-la-cnil). **C'est le point juridique le plus sensible du projet. Une analyse d'impact (AIPD) est probablement nécessaire, et un avocat doit valider le dossier avant le premier pilote.**
- **Sortie de secours** : ne pas la vendre tant qu'un juriste ne l'a pas validée (condition du board).

## 7. Les risques principaux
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
