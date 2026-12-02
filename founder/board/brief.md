# Brief du board — RestoVision


- What it is: un boîtier d'IA (détection YOLO sur place) branché sur les caméras IP déjà installées dans un restaurant, qui suit l'état des tables (libre / clients non servis / à débarrasser), la file d'attente et les sorties de secours encombrées, et alerte l'équipe quand une attente dure trop. La vidéo reste dans le restaurant ; seuls des événements texte partent vers le cloud.
- Who it is for: chaînes et franchises de restauration multi-sites en France (responsable de groupe / franchiseur, puis gérants de site).
- What it sells, at what price: boîtier edge vendu ~300 € par site, puis abonnement ~39 €/mois par site (à affiner). Inclut le tableau de bord web : plan de salle en direct, frise du service, historique, comparaison multi-sites (classement des sites par attente, occupation, repas avec restes).
- Where and how: France entière, vente à distance aux sièges de chaînes/franchises ; installation sur les caméras existantes (guide d'installation écrit), réglage des zones dans l'interface web.
- Budget and constraints: fondateur solo (Ismail, développeur full-stack, étudiant en Mastère). V1 déjà codée et testée (edge Python, backend Spring Boot, web Angular, Docker), démo en ligne : resto-vision.vercel.app. Budget de lancement non précisé. Modules prévus mais non codés : stock (caisse), anti-gaspillage, prédiction, rapport IA, alertes vocales, hygiène. La fonction « sortie de secours » doit être validée par un juriste avant d'être vendue. Le sol mouillé n'est pas détecté.

## Contexte supplémentaire

- Architecture : caméras IP -> boîtier edge (Python, YOLO) --MQTT--> backend (Spring Boot, PostgreSQL/TimescaleDB) --WebSocket--> web (Angular).
- Argument confidentialité : les images ne quittent jamais le restaurant ; une affiche informe clients et équipe, comme pour toute vidéosurveillance.
- Seuils d'alerte réglables par le restaurant (ex. 5 min clients non servis).
- Limites connues : mauvais éclairage, contre-jour, clients cachés par un pilier provoquent des erreurs ; il faut choisir les bonnes caméras.
- Inconnues à ce stade : taille du marché, coût d'acquisition d'un client, coût réel du boîtier, concurrents, volonté de payer des chaînes. Aucun client ni pilote signé à ce jour (non mentionné).
- Le memo doit être rédigé en français.
