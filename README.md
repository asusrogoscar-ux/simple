# QR Mirror

Prototype de relais **Android → iPhone** pour des QR codes que tu es autorisé à partager.

## Ce que contient cette première base
- `web/` : interface web installable côté iPhone (PWA), connexion Firebase Realtime Database et affichage du dernier QR reçu.
- `android/` : dossier réservé à l'application Android source (capture d'écran autorisée par le système Android + détection ML Kit).
- `docs/` : configuration, sécurité et feuille de route.

## Important : état réel
Ce dépôt est une base de développement, pas une application prête à installer. Aucun APK n'est fourni et Firebase n'est pas configuré. Il faudra ajouter ta configuration Firebase, compiler et tester sur ton appareil Android puis tester Safari sur iPhone.

## Démarrage
1. Lis [docs/SETUP.md](docs/SETUP.md).
2. Configure Firebase Authentication (connexion anonyme) et Realtime Database.
3. Héberge le contenu de `web/` en HTTPS.
4. Ouvre le site dans Safari sur l'iPhone et ajoute-le à l'écran d'accueil.
5. Ouvre le projet Android dans Android Studio, ajoute `google-services.json`, puis compile.

## Limites / confidentialité
- Android exige une autorisation explicite de partage d'écran. Une notification/indication système reste visible.
- Le prototype ne doit être utilisé qu'avec des QR codes dont tu contrôles le contenu ou pour lesquels tu as une autorisation.
- N'utilise pas QR Mirror pour transférer des QR de connexion, paiement, banque, identité, billets nominatifs, récupération de compte ou autres codes donnant accès à un compte/service.
- Le QR décodé est une donnée sensible potentielle. Ne rends jamais la base de données publique. Les règles de démonstration doivent être renforcées avec une vraie gestion des salles et des membres avant tout usage réel.
- Les QR temporaires peuvent expirer et les changements très rapides peuvent être manqués.
