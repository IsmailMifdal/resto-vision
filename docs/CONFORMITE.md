# Conformité : quelles données, combien de temps, pour qui

Ce document décrit ce que fait **le code** de RestoVision. Il sert de base à l'analyse d'impact (AIPD), au contrat de sous-traitance (article 28 du RGPD) et à l'information du CSE et des salariés. Ce n'est **pas un avis juridique** : un avocat RGPD et droit du travail doit le relire avant le premier pilote (voir `founder/ops.md`, section 6).

Deux tests automatiques gardent ce document aligné sur le code :
- `edge/tests/test_conformite.py` échoue dès qu'un champ non listé en section 2 sort du boîtier ;
- `backend/src/test/java/com/restovision/ops/RetentionTest.java` vérifie les durées de la section 3.

## 1. En bref
- **Aucune image ne sort du boîtier.** La vidéo des caméras est analysée sur place, image par image, puis oubliée.
- **Aucune personne n'est identifiée.** Le boîtier compte des silhouettes dans des zones (tables, file). Il ne reconnaît aucun visage, ne lit aucune tenue ou badge, et ne distingue pas un client d'un serveur.
- **Les alertes et les statistiques sont par table ou par zone, jamais par salarié.** Aucune alerte n'est attribuée à une personne.
- **Un seul lien avec un compte utilisateur** : le compte qui a signalé une fausse alerte (section 5). Il est visible du gérant seulement, n'apparaît dans aucun rapport et il est effacé au bout de 90 jours.

## 2. Ce qui sort du boîtier, champ par champ
Le boîtier envoie des messages JSON par MQTT au serveur. La connexion est chiffrée en TLS en production (`infra/mosquitto.prod.conf`), avec un compte par boîtier. **Il n'y a pas d'autre sortie.** Tous les messages contiennent :

| Champ | Contenu |
| --- | --- |
| `type` | Le type de message, voir ci-dessous |
| `restaurantId` | Le code du restaurant (par exemple `demo`) |
| `zoneId` | Le code de la zone (`T4`, `Q1`), vide pour les messages du boîtier |
| `timestamp` | Date et heure de l'événement |

Les champs propres à chaque type :

| Type | Champs | Ce que c'est |
| --- | --- | --- |
| `TABLE_STATE` | `state`, `previousState`, `persons`, `dishes` | La table change d'état (libre, clients en attente, servie, à débarrasser). On envoie le **nombre** de silhouettes et de pièces de vaisselle dans la zone. |
| `QUEUE` | `persons`, `estimatedWaitSeconds` | Le **nombre** de personnes dans la file et l'attente estimée |
| `EXIT` | `blocked`, `obstacles` | La sortie de secours est encombrée ou non, et le nombre d'objets dessus. **Seulement si `features.exit` est activé** (coupé par défaut). |
| `PLATE_RETURN` | `servedFood`, `leftFood` | Au départ des clients, le nombre de plats servis et laissés sur la table. **Seulement si `features.plateWaste` est activé** (coupé par défaut). |
| `LAYOUT` | `zones` (code, type, contour) | Le contour des zones dessinées sur l'image de la caméra : des coordonnées, pas l'image |
| `HEARTBEAT` | `boxId`, `source`, `fps`, `version`, `uptimeSeconds`, `buffered`, `updateError` | Le signal de vie du boîtier, toutes les 30 s. `source` vaut « caméra », « vidéo » ou « simulateur », **jamais l'adresse de la caméra** (une URL RTSP contient souvent un mot de passe). |

**Ne sortent jamais du boîtier** :
- les images et la vidéo ;
- les boîtes de détection ;
- les identifiants de suivi. Le suivi ByteTrack sert seulement, sur le boîtier, à lisser les comptages d'une image à l'autre ; il est oublié quelques secondes après la disparition de la silhouette ;
- l'adresse et les identifiants des caméras.

### Images sur le boîtier lui-même
- **Aperçu de réglage** (`--preview-port`) : l'image annotée n'est servie que sur `127.0.0.1`, c'est-à-dire sur le boîtier lui-même. Elle sert à l'installation et au réglage des zones (`docs/INSTALLATION.md`).
- **Enregistrement d'aperçu** (`--preview FICHIER.mp4`) : il écrit une vidéo annotée **sur le disque du boîtier**. Il est réservé au réglage, avec l'accord du client, et le fichier doit être effacé ensuite. **À encadrer dans le contrat.**
- **Audit des caméras** (`python -m restovision_edge.audit`) : il lit une capture par caméra, ou une image du flux, et produit un rapport texte. Les images ne sont ni enregistrées ni envoyées.
- **Images d'entraînement** (`edge/restovision_training`) : elles ne sont prises qu'avec l'accord du client, pendant un pilote. Les têtes sont floutées avant l'enregistrement. Les images restent sur le poste de travail et sont effacées après le pilote. **À encadrer dans le contrat.**

## 3. Ce que le serveur garde, et combien de temps
| Donnée | Contenu | Conservation |
| --- | --- | --- |
| Historique des tables et de la file (`rv_zone_event`) | État, nombre de silhouettes et de vaisselle, heure | **400 jours** (`RETENTION_DAYS`), puis effacé chaque nuit |
| Alertes (`rv_alert`) | Zone, type, message (« Table T4 : clients non servis depuis 6 min »), heures de création, de prise en charge et de fin, fausse alerte et son motif | **400 jours** |
| Compte ayant signalé une fausse alerte (`rv_alert.false_alarm_by_id`) | Lien vers un compte utilisateur | **90 jours** (`RETENTION_REPORTER_DAYS`), puis détaché. L'alerte et son motif restent. |
| Retours en cuisine (`rv_plate_return`) | Table, heure, plats servis et laissés | **400 jours** |
| Rapports du jour (`rv_daily_report`) | Texte du rapport | **400 jours** |
| Boîtiers (`rv_edge_box`) | Dernier signal de vie, version, cadence, dernière erreur de mise à jour | Tant que le boîtier existe |
| Zones et contours (`rv_zone`) | Code, type, contour, état actuel | Tant que le restaurant est client |
| Ventes importées (stock) | Date, plat, quantité, **sans client ni serveur** | Tant que le restaurant est client (à fixer dans le contrat) |
| Comptes utilisateurs (`rv_user`) | E-mail, mot de passe chiffré (bcrypt), rôle, restaurant | Tant que le compte existe ; à supprimer à la fin du contrat |
| Réglages du restaurant | Nom, seuils d'alerte, heures de service, mode du pilote, position (facultative, pour la météo) | Tant que le restaurant est client |

400 jours, soit 13 mois : de quoi comparer une saison à la même saison l'année précédente. La durée se règle par variable d'environnement, avec un minimum de 30 jours. **La durée à retenir dans le contrat est à valider avec l'avocat.**

## 4. Qui y a accès
| Qui | Ce qu'il voit |
| --- | --- |
| **Équipe** (rôle `STAFF`) | Plan de salle en direct, alertes, journal des alertes (sans la colonne « signalée par »), historique des services. Elle peut prendre une alerte en charge ou la signaler comme fausse. |
| **Gérant** (rôle `MANAGER`) | Tout ce que voit l'équipe, plus : la colonne « signalée par » du journal, les réglages, le bilan du pilote et son PDF, l'envoi des rapports |
| **Responsable de groupe** (rôle `ADMIN`) | Tout ce que voit le gérant, plus : la comparaison des sites de son groupe (chiffres par site) |
| **RestoVision (l'éditeur)**, sous-traitant | La base de données hébergée, pour l'exploitation et le support. Les alertes « boîtier hors ligne » ne contiennent que le nom du site et l'identifiant du boîtier. |

Un écran ne reçoit jamais les données d'un autre restaurant : le restaurant vient du jeton de connexion, jamais de l'adresse de la page. La même règle s'applique au WebSocket.

## 5. Alertes par table, jamais par salarié
Vérifié sur toute la chaîne :
- **Boîtier, MQTT** : des comptages par zone, aucun identifiant de personne (section 2).
- **Serveur** : une alerte porte sur une zone. Le bouton « Je m'en occupe » enregistre **l'heure** de prise en charge, **pas la personne**. Aucune alerte ne peut être assignée à quelqu'un : si une organisation est nécessaire, elle se fait par zone ou par rang de tables, en découpant les zones.
- **Écrans** : aucun nom de serveur. Les annonces vocales et les notifications citent la table (« Table 4 : clients pas encore servis. »).
- **Rapports** :
  - le rapport du jour, l'e-mail du matin et le bilan du pilote (écran et PDF) ne contiennent que des chiffres par table, par heure et par service ;
  - le compte qui a signalé une fausse alerte n'y figure jamais ;
  - le bilan en PDF le dit en toutes lettres.
- **Rapport rédigé par IA** (`ClaudeReportWriter`, seulement si une clé `ANTHROPIC_API_KEY` est fournie). Le modèle reçoit le JSON `ReportFacts` : le nom du restaurant, la date, des durées et des taux par heure, et le code de la table qui a le plus attendu. **Aucune personne.** Ses instructions lui interdisent de parler de l'équipe.

**La seule exception** est le signalement d'une fausse alerte (tâche T2). Le compte qui l'a signalée est gardé pour que l'éditeur puisse rappeler l'équipe et corriger la zone (routine C de `ops.md`). Cette information :
- n'est visible que du gérant ;
- n'apparaît dans aucun rapport ni aucun export ;
- est détachée au bout de 90 jours.

**Recommandation : donner à la tablette de salle un compte partagé (par exemple `salle@restaurant`) plutôt que des comptes nominatifs.** Le signalement désigne alors l'appareil, pas une personne.

## 6. Services extérieurs
| Service | Ce qui lui est envoyé | Quand |
| --- | --- | --- |
| Hébergeur du serveur (Hetzner prévu, Railway pour la démo) | Toute la base de la section 3 | Toujours. À nommer dans le contrat, avec le lieu d'hébergement. |
| Anthropic (rapport rédigé par IA) | Le JSON `ReportFacts` (section 5) | Seulement avec `ANTHROPIC_API_KEY` ; sinon, le rapport est rédigé sans IA |
| Open-Meteo (météo de la prévision) | La latitude et la longitude du restaurant | Seulement si le gérant a saisi la position |
| Serveur d'e-mails (`SPRING_MAIL_HOST`) | Les rapports aux gérants et les alertes « boîtier hors ligne » à l'éditeur | Seulement s'il est configuré |
| Webhook de l'éditeur (`OPS_WEBHOOK_URL`) | Le texte « boîtier hors ligne » ou « de nouveau en ligne » : site et boîtier | Seulement s'il est configuré |

## 7. Points à faire valider par l'avocat
1. **Changement de finalité des caméras.** Ajouter une analyse automatique à des caméras de sécurité en change la nature (position de la CNIL citée dans `ops.md`). L'AIPD est probablement obligatoire.
2. **Les salariés sont comptés.** Le comptage des silhouettes près d'une table ou dans la file inclut les serveurs présents dans la zone. Personne n'est identifié, mais l'information du CSE et des salariés reste nécessaire (article L. 2312-38 du Code du travail).
3. **Signalement des fausses alertes** (section 5) : faut-il le garder, et pendant combien de temps (90 jours aujourd'hui) ?
4. **Aperçu enregistré et images d'entraînement** (section 2) : les conditions d'usage à écrire dans le contrat.
5. **Sortie de secours et hygiène.** La détection de sortie encombrée existe dans le code ; l'analyse « hygiène » est vide. Toutes deux sont **coupées par défaut**, sur le boîtier (`features` dans `edge.json`) comme sur le serveur (`FEATURE_EXIT`, `FEATURE_HYGIENE`). Elles ne doivent pas être activées chez un client avant validation (condition du board).
6. **Durées de conservation** (section 3) et suppression des comptes à la fin du contrat.
