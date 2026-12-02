# Note du CFO — RestoVision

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

# Unit economics: RestoVision (abonnement par restaurant, boîtier inclus)

Every number below comes from the input file. Nothing is looked up or guessed.

## One restaurant abonné par mois

| line | per restaurant abonné par mois |
| --- | ---: |
| Price | $39.00 |
| Boîtier Jetson Orin Nano Super + boîtier, alim, SSD (~340 € HT) amorti sur 24 mois | -$14.17 |
| Installation sur site (~150 € de déplacement et temps, estimation) amortie sur 24 mois | -$6.25 |
| Remplacement de boîtiers en panne (estimation 5 %/an) | -$1.42 |
| Part du serveur cloud (estimation) | -$0.50 |
| Prélèvement SEPA Stripe | -$0.35 |
| **Contribution** (what each restaurant abonné par mois leaves to pay the fixed costs) | **$16.31** (42%) |

## The margin that matters

Fixed costs: $125 a month (Serveur cloud backend + base (estimation) $20, Domaine, e-mail, outils (estimation) $15, Assurance RC pro (estimation) $40, Banque pro + comptabilité (estimation) $50, Rémunération du fondateur (hypothèse : 0 en année 1) $0).

- **Break-even: 8 restaurant abonné par moiss a day.** Below that you lose money every month.
- **Profit margin at your plan** (40 a day): **34%** of every sale, after every cost.
- Capacity: 150 a day.

## Year 1, month by month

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

## What if

| scenario | margin at plan | break-even a day | year 1 profit |
| --- | ---: | ---: | ---: |
| Base plan | 34% | 8 | $588 |
| Price -10% | 26% | 11 | $88 |
| Volume -20% | 32% | 8 | $170 |
| Unit costs +15% | 25% | 10 | $152 |

## Red flags

- The startup spend is not earned back within year 1.
