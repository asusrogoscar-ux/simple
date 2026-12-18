# QR Mirror — architecture gratuite

## Objectif

Une source Android et un récepteur iPhone, avec deux modes sélectionnables :
- **QR** : détecter les QR codes visibles dans l'écran Android et transmettre leur contenu pour le réafficher sur l'iPhone.
- **Miroir** : transmettre l'écran Android en direct vers l'iPhone.

Le projet doit rester gratuit à l'usage dans ses limites techniques. Aucun service gratuit ne garantit un relais vidéo pour toutes les combinaisons de réseaux.

## Architecture proposée

### Android (Kotlin)
- Capture par Android MediaProjection, après consentement explicite et notification persistante.
- Analyse des images avec Google ML Kit Barcode Scanning.
- Mode QR : n'envoyer que le contenu du QR détecté, avec horodatage et identifiant de session.
- Mode miroir : encoder la capture en vidéo et la publier dans une connexion WebRTC.
- Boutons visibles Démarrer / Arrêter et indicateur de partage actif.

### iPhone (Safari PWA)
- Interface web installable, servie en HTTPS (GitHub Pages peut héberger les fichiers statiques gratuitement).
- Mode QR : afficher le QR reçu localement dans le navigateur.
- Mode miroir : lire le flux vidéo WebRTC dans un élément vidéo.
- Aucun accès caméra/micro requis pour simplement recevoir le flux.

### Signalisation et transport
- WebRTC peer-to-peer pour le flux vidéo et le canal de données.
- Firebase Realtime Database (offre Spark) peut servir à échanger temporairement les offres/réponses SDP et candidats ICE.
- Authentification Firebase anonyme et règles strictes par session : seuls les deux participants autorisés peuvent lire/écrire les données de leur session.
- Serveur STUN public pour tenter d'établir la connexion directe. STUN ne relaie pas les données.
- Si les réseaux imposent un relais TURN, le mode distant peut échouer sans TURN. Pour rester à coût nul, prévoir un relais auto-hébergé sur un ordinateur/serveur appartenant à l'utilisateur, mais cela exige une machine allumée, une configuration réseau et potentiellement une ouverture de ports. Ce n'est pas une garantie universelle.

## Sécurité et confidentialité
- Ne pas rendre la base Firebase publique.
- Sessions avec code aléatoire robuste, expiration courte et suppression des données de signalisation après connexion.
- Limiter l'accès à une session à un émetteur et un récepteur.
- Ne pas conserver les images ou QR après la session, sauf demande explicite.
- Ne pas utiliser pour des QR de connexion, paiement, banque, identité, billets nominatifs ou récupération de compte.
- L'utilisateur Android doit voir et pouvoir arrêter le partage à tout moment.

## Étapes de réalisation

1. **Inspection et assainissement** : vérifier le prototype web, supprimer les règles de démonstration trop permissives et documenter les limites.
2. **PWA QR** : faire fonctionner une salle de test et l'affichage du QR sur iPhone.
3. **App Android QR** : intégrer MediaProjection + ML Kit, puis envoyer le texte du QR.
4. **WebRTC miroir** : commencer sur un même Wi-Fi, puis tester deux réseaux différents.
5. **Appairage et sécurité** : code de salle, authentification, expiration et règles Firebase.
6. **Tests réels** : Android cible, Safari iPhone, reprise après coupure et limites réseau.

## Première prochaine étape

Valider le prototype web QR sur une salle de test avant d'ajouter la vidéo. Lire et corriger d'abord les règles Firebase : une simple condition `auth != null` ne suffit pas à isoler les salles.
