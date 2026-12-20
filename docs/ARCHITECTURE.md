# QR Mirror — architecture de partage d'écran en direct

## Objectif retenu

QR Mirror évolue vers un partage d'écran **en direct, dans les deux sens, un seul émetteur à la fois**, entre un téléphone Android et un iPhone. Priorités : faible latence, image fluide, connexion simple et contrôle visible par la personne qui partage.

Le partage doit démarrer et s'arrêter uniquement après une action et une autorisation explicites sur le téléphone émetteur.

## Architecture cible

### Application Android (Kotlin)
- Capture d'écran via Android MediaProjection, avec consentement système explicite et notification/indicateur de partage.
- Encodage vidéo matériel lorsque disponible.
- Encodage matériel et piste vidéo WebRTC via la bibliothèque Android WebRTC.\n- Signalisation Android initiale via Firebase Auth anonyme + Realtime Database (SDP/ICE).\n- La connexion Android vers le récepteur web est en cours d'intégration ; elle n'est pas encore validée sur appareils réels.
- Interface pour créer/rejoindre une session, démarrer/arrêter et afficher l'état réseau.

### Application iPhone (Swift)
- Réception du flux WebRTC dans l'application.
- Pour partager l'écran de l'iPhone : extension ReplayKit Broadcast Upload, avec autorisation système explicite.
- Envoi du flux capturé vers la connexion WebRTC.
- Indicateur clair de partage et commande d'arrêt.

### Signalisation et transport
- WebRTC transporte la vidéo directement entre appareils lorsque le réseau le permet.
- Firebase Realtime Database sert uniquement à l'appairage et à la signalisation temporaire (offres/réponses SDP et candidats ICE), pas au transport vidéo.
- STUN aide à établir une connexion directe. Certains réseaux nécessitent TURN ; sans relais TURN disponible, une connexion entre réseaux différents peut échouer.
- Netlify héberge la page d'accueil, les instructions et éventuellement l'interface web de réception. Il ne transporte pas la vidéo.
- Les coûts gratuits ne peuvent pas être garantis pour toutes les situations, notamment si un relais vidéo TURN devient nécessaire.

## Latence et qualité
- Privilégier la connexion WebRTC directe et l'encodage matériel.
- Adapter automatiquement résolution, fréquence d'images et débit à la bande passante.
- Démarrer avec une résolution modérée puis augmenter si la connexion le permet.
- Afficher l'état de connexion et signaler lorsqu'un relais ou un réseau faible augmente la latence.
- La latence réelle dépend du Wi-Fi/Internet, des appareils et du chemin réseau ; aucune valeur minimale ne peut être garantie.

## Sécurité et confidentialité
- Le partage n'est jamais silencieux : autorisation système et commande d'arrêt visibles.
- Les sessions utilisent un identifiant aléatoire robuste, une invitation à usage unique et une expiration courte.
- Les règles Firebase doivent limiter chaque session à ses deux participants ; ne pas utiliser de règles publiques ou simplement basées sur `auth != null`.
- Ne pas enregistrer ni conserver les flux vidéo par défaut.
- Ne pas utiliser QR Mirror pour partager des informations ou écrans contenant des données sensibles sans nécessité et autorisation.

## Étapes de réalisation

1. Stabiliser le site actuel et vérifier le parcours de création/rejoindre une session.
2. Développer le prototype Android émetteur avec MediaProjection et WebRTC.
3. Développer l'application iOS réceptrice et valider le flux Android → iPhone.
4. Ajouter ReplayKit Broadcast Upload pour partager l'écran iPhone.
5. Ajouter la réception sur Android et valider iPhone → Android.
6. Renforcer l'appairage, les règles Firebase, l'expiration des sessions et les tests réseau.
7. Mesurer la latence sur le même Wi-Fi puis sur deux réseaux différents.

## Limites importantes

Une page web seule ne peut pas fournir une capture d'écran fiable et bidirectionnelle sur Android et iOS. Le partage d'écran iOS nécessite une intégration native ReplayKit ; Android nécessite MediaProjection. Le navigateur peut servir d'interface ou de récepteur expérimental, mais les applications natives sont nécessaires pour l'expérience complète.
