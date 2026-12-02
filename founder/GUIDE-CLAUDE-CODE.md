# Guide pour Claude Code : préparer RestoVision aux pilotes « Zéro table oubliée »

> **Comment l'utiliser** : ouvre Claude Code à la racine du repo `resto-vision`, sur la branche `founder-pack`, et colle :
> « Lis `founder/GUIDE-CLAUDE-CODE.md` et applique-le, tâche par tâche. Une branche et une PR par tâche. »

---

## Contexte (à lire d'abord)
- Le dossier `founder/` contient le business plan. Les documents qui comptent pour le code sont `founder/offer.md`, `founder/ops.md` (sections 4 et 7) et `founder/launch.md`.
- **L'offre vendue** : un pilote gratuit de 60 jours. On mesure l'attente pendant 7 jours sans alertes, puis les alertes sont activées. À la fin, un **bilan avant/après** chiffré : attente moyenne, tables tournées et **taux de fausses alertes**.
- **La contrainte légale** (CNIL, CSE) : aucune donnée qui vise un salarié. Les alertes et les statistiques sont **par table ou par zone, jamais par serveur**. Aucune image ne sort du boîtier.
- **Une seule promesse** : « aucune table oubliée ». Tout ce qui n'y contribue pas doit être masqué de la démo et des écrans vendus.

## Règles de travail
1. **Commencer par vérifier ce qui existe déjà.** Le repo contient déjà, entre autres :
   - la mise à jour à distance signée (`edge/restovision_edge/updater.py`, `launcher.py`) ;
   - la détection des boîtiers hors ligne (`backend/.../edge/BoxService.java`, réglage `offline-after-seconds`) ;
   - l'acquittement des alertes (`acknowledgedAt` dans `api/Dtos.java`).

   Pour chaque tâche, lire le code concerné, dire ce qui existe et ne coder que ce qui manque.
2. Suivre les conventions du repo : commentaires et textes en français, style des fichiers voisins, migrations dans `backend/src/main/resources/db/migration`.
3. Ajouter des tests pour chaque tâche : `pytest` dans `edge/tests`, les tests JUnit du backend et les tests Angular s'il y en a. Lancer **toute** la suite avant chaque PR.
4. Le simulateur (`--source simulate`) et le compte démo doivent continuer à fonctionner.
5. Ne rien supprimer définitivement : masquer avec un réglage (feature flag) quand c'est possible.
6. Dans chaque PR : ce qui existait déjà, ce qui a été ajouté, comment le tester à la main.

---

## Les tâches (dans cet ordre)

### T1 — Mode « mesure » (7 jours sans alertes)
- Un réglage par restaurant : `mode = MESURE | ACTIF`, avec une date de début du mode.
- En `MESURE`, les événements de tables et de file sont enregistrés normalement, mais **aucune alerte n'est envoyée à l'équipe**.
- Le basculement vers `ACTIF` se fait à la main dans les Réglages, ou automatiquement après N jours (7 par défaut).
- Afficher clairement le mode en cours sur le plan de salle (« Mesure en cours, alertes désactivées »).
- **Critère d'acceptation** : un test montre qu'aucune alerte n'est créée en mode mesure, et que les alertes sont créées après le basculement.

### T2 — Bouton « fausse alerte » et journal
- Sur une alerte, en plus d'« acquitter » : un bouton **« Fausse alerte »**, avec un motif facultatif (table vide, mauvaise zone, client déjà servi, autre).
- Garder pour chaque alerte : le site, la zone, l'heure, le motif et qui l'a signalée. Ce dernier champ est un compte utilisateur, jamais exporté dans un rapport.
- Une page ou un onglet « Journal » par site, avec la liste et un filtre par période.
- **Critère d'acceptation** : la fonction qui calcule le taux de fausses alertes (fausses / total) est testée.

### T3 — Bilan avant/après du pilote
- Période « avant » = le mode mesure (T1). Période « après » = le mode actif.
- Les indicateurs, par site :
  - attente moyenne et médiane « client non servi » ;
  - nombre d'attentes au-dessus du seuil ;
  - délai moyen pour débarrasser ;
  - nombre de tables tournées par service ;
  - **taux de fausses alertes** (T2).
- Réutiliser `stats/HistoryService` et `report/` s'ils fournissent déjà ces données.
- Un écran « Bilan du pilote » et un **export PDF** d'une page, à remettre au client au jour 60.
- Aucun nom de salarié, aucune image.
- **Critère d'acceptation** : un test avec des données de démo (le simulateur) produit un bilan cohérent.

### T4 — Alerte « boîtier hors ligne » envoyée au fondateur
- `BoxService` détecte déjà quand un boîtier est hors ligne et l'affiche à l'écran. Il manque **une notification pour l'éditeur** (e-mail via `ReportMailer` ou un webhook configurable) quand un boîtier reste hors ligne plus de 5 minutes **pendant les heures de service** du restaurant.
- Pas de spam : une notification à la coupure, une au retour.
- **Critère d'acceptation** : un test avec horloge simulée pour la coupure, le retour et une coupure hors des heures de service (pas de notification).

### T5 — Alertes par table, jamais par salarié
- Vérifier sur toute la chaîne (edge, MQTT, backend, web, rapports, `ClaudeReportWriter`) qu'aucune donnée ne relie un événement à un salarié identifiable : pas de suivi de personne entre images envoyé au cloud, pas de nom de serveur dans les alertes ni dans les statistiques.
- Si une alerte peut être assignée à quelqu'un, l'assignation se fait **à une zone ou un rang de tables**, pas à une personne.
- Écrire le résultat dans `docs/CONFORMITE.md` : quelles données sortent du boîtier (champ par champ), combien de temps elles sont gardées, qui y a accès. Ce document servira à l'avocat et à l'analyse d'impact (AIPD).
- **Critère d'acceptation** : `docs/CONFORMITE.md` existe et ne contredit pas le code.

### T6 — Une démo centrée sur une seule promesse
- Derrière un réglage `restovision.features.*`, désactivé par défaut en démo et pour les pilotes :
  - la **sortie de secours** (`analyzers/exit.py` et les écrans associés), qui ne sera pas vendue tant qu'un juriste ne l'aura pas validée ;
  - la page **« À venir »** (`pages/roadmap.ts`, `ComingSoonController`) ;
  - le **stock** (`pages/stock.ts`, `StockController`), les **restes** (`waste/`), l'**hygiène** (`analyzers/hygiene.py`) et la **prévision** (`forecast/`).
- On garde : le plan de salle, les tables, la file, les alertes, les réglages, les zones et le multi-sites (pour l'offre Réseau).
- Mettre à jour le `README.md` : la promesse « Zéro table oubliée » en premier, et les fonctions désactivées mentionnées comme « non incluses dans l'offre pilote ».
- **Critère d'acceptation** : le compte démo n'affiche plus les écrans masqués, et les tests existants passent.

### T7 — Aide à l'audit des caméras (optionnel, plus tard)
- Un petit outil edge (`python -m restovision_edge.audit`) qui prend une capture par caméra et signale :
  - contre-jour (luminosité) ;
  - flou ;
  - angle trop rasant (des tables sont-elles entièrement visibles ?) ;
  - nombre de tables détectées.
- En sortie : un rapport simple, « OK », « OK avec réserves » ou « Non adapté », avec les raisons. Voir `founder/ops.md`, routine A.

---

## À NE PAS faire
- Renommer le projet. Le nom n'est pas encore choisi (`founder/brand.md`). Attendre la décision.
- Ajouter de nouvelles fonctions d'IA.
- Envoyer des images ou des extraits vidéo vers le cloud, même pour déboguer.
- Fusionner une PR sans que l'humain l'ait relue.
