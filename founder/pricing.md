# Prix — RestoVision

## Sources utilisées
- **Les acheteurs simulés** : 19 réponses (le détail est dans `pricing-curve.md`). J'ai exclu P012, qui a évalué le boîtier et non l'abonnement. Toutes ces réponses portent sur **l'abonnement mensuel par restaurant**. L'outil affiche « $ », mais les montants sont en euros.
- **Les concurrents** (`competitors.md`) : un seul prix public a été trouvé. Solink démarre **à partir de 175 $/mois par site, matériel inclus**. Les autres concurrents donnent leur prix sur devis.
- **Les besoins de l'entreprise** : **pas encore disponible**. Il n'existe pas encore de `numbers.json` : le coût réel du boîtier, de l'installation et du support n'a pas été chiffré. La marge ci-dessous reste donc à calculer avec `/founder-cfo` avant de valider quoi que ce soit.

## Ce qu'ont répondu les acheteurs simulés
| Point | Prix (€/mois/site) |
| --- | ---: |
| Trop bas pour être sérieux (PMC) | 15 |
| Moins de résistance (OPP) | 15 |
| Autant de « bonne affaire » que de « cher » (IPP) | 39 |
| Trop cher pour la plupart (PME) | 79 |

**Fourchette acceptable : 15 à 79 €/mois par site.** Réponses médianes : bonne affaire à 25 €, cher à 69 €, trop cher à 120 €.

## 1. Le prix recommandé
**Garder 39 €/mois par site pour l'offre de base.**
- 39 € correspond exactement au point d'équilibre IPP (autant de « bonne affaire » que de « cher »), en plein dans la fourchette.
- C'est environ 4 fois moins que le seul prix public du marché (Solink, 175 $ matériel inclus). Une marge de hausse existe donc, mais le panel ne la justifie pas tant qu'il n'y a ni preuve ni support.
- Le panel ne bloque pas sur le prix : 18 refus sur 18 sont motivés par la confiance. **Baisser le prix ne ferait pas vendre une unité de plus.**
- Il n'y a pas de « prix barré » ni d'ancre fictive.

**Le boîtier à 300 € :** plusieurs acheteurs ont peur de « boîtiers morts » si l'entreprise disparaît. Une option à tester est l'abonnement avec **boîtier inclus** et un engagement de 12 mois, au lieu de 300 € payés d'avance. Le CFO doit d'abord vérifier que le coût du boîtier est couvert dans les 12 mois.

## 2. La gamme (bon / mieux / meilleur)
| Offre | Prix | Pour qui | Ce qui fait monter d'un cran |
| --- | --- | --- | --- |
| **Essentiel** | 39 €/mois/site + boîtier | Franchisé, 1 à 3 sites | Tables, file d'attente, alertes, plan de salle |
| **Réseau** | 59 €/mois/site | Réseaux de 3 à 60 sites | + tableau de bord siège, comparaison multi-sites, historique, **support joignable pendant le service** et installation à distance assistée |
| **Grand compte** | Sur devis | Chaînes de plus de 60 sites | + installation sur site, engagement de délai d'intervention, dossier sécurité et RGPD complet, intégration à la caisse |

59 € reste sous le seuil « cher » médian (69 €). La différence entre les offres repose sur ce que le panel réclame : du support et du multi-sites, pas des fonctions IA en plus.

## 3. L'offre de lancement
**Pilote gratuit de 60 jours sur 1 à 2 sites, réservé aux 5 premiers réseaux, jusqu'au 31 mars 2027.**
- Le pilote est installé par RestoVision et accompagné d'un bilan chiffré avant/après : attente, rotation des tables, taux de fausses alertes.
- À la fin du pilote, le client passe au tarif normal ou rend le boîtier, sans frais.
- C'est la demande la plus répétée par les 18 acheteurs qui ont refusé. La date de fin et le nombre de places limité évitent d'habituer le marché au « gratuit ».
- Coût pour RestoVision : boîtiers prêtés et temps d'installation. Le CFO doit dire combien de pilotes l'entreprise peut financer.

## 4. Ce qu'il faut tester avec de vrais acheteurs
- **39 € contre 59 € par site**, pour l'offre Réseau : deux versions de la proposition commerciale envoyées à des franchisés différents, puis comparer le taux de pilote signé et de passage au tarif payant.
- **Boîtier à 300 € contre boîtier inclus avec engagement de 12 mois** : même méthode. Il faut mesurer lequel lève le mieux l'objection « boîtiers morts ».
- Viser 10 à 15 échanges réels par version. Les réponses simulées servent à choisir quoi tester, elles ne prouvent rien.

## 5. Les objections sur le prix et le risque, telles qu'elles ont été dites
1. « *Le prix n'est pas le problème, le risque l'est.* » (P001)
2. « *Si le fondateur disparaît, j'ai des boîtiers morts sur tous mes sites.* » (P006)
3. « *Au premier rush du samedi, les équipes coupent les notifications et le boîtier devient un gadget à 39 € par mois.* » (P015)
