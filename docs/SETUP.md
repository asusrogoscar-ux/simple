# Configuration pas à pas

## 1. Firebase
1. Crée un projet sur https://console.firebase.google.com/.
2. Active Authentication → Sign-in method → Anonymous.
3. Crée une Realtime Database.
4. Ajoute une application Web et copie sa configuration dans `web/firebase-config.js`.
5. Ajoute une application Android avec le package `com.qrmirror.app`, télécharge `google-services.json` et place-le dans `android/app/`.

### Règles temporaires de test
Ne laisse pas une base accessible à tous. Pour les premiers tests, les règles doivent au minimum exiger un utilisateur authentifié. Cela ne suffit pas à isoler les salles entre utilisateurs : la version partageable devra utiliser des invitations/salles avec contrôle d'accès côté serveur ou des règles vérifiées par des tests.

Exemple uniquement pour un prototype privé, à remplacer avant tout partage :
```json
{
  "rules": {
    "rooms": {
      "$roomId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    }
  }
}
```

## 2. iPhone
1. Héberge le dossier `web/` sur un hébergement HTTPS.
2. Ouvre l'adresse dans Safari.
3. Saisis exactement le même identifiant de salle sur les deux appareils.
4. Appuie sur Connecter.
5. Safari → Partager → Ajouter à l'écran d'accueil.

Le navigateur iPhone n'a pas besoin d'accéder à la caméra : il reçoit le texte décodé puis génère le QR localement.

## 3. Android
1. Installe Android Studio : https://developer.android.com/studio
2. Ouvre le dossier `android/`.
3. Place `google-services.json` dans `android/app/`.
4. Synchronise Gradle puis lance sur ton téléphone.
5. Saisis un identifiant de salle aléatoire long.
6. Appuie sur Démarrer et accepte la boîte de dialogue Android de partage d'écran.

Android doit afficher son indicateur de capture. Arrête le partage depuis l'application ou les contrôles système.

## 4. Test fonctionnel
- Démarre d'abord le récepteur iPhone.
- Démarre ensuite la capture Android.
- Affiche un QR de test non sensible sur l'écran Android.
- Vérifie que le contenu reçu est identique et que le QR est lisible avec un autre lecteur.
- Vérifie aussi l'arrêt, la reconnexion réseau et l'expiration de la salle.

## Dépannage
- « Firebase not configured » : vérifier `web/firebase-config.js`.
- « Permission denied » : vérifier Auth anonyme et règles Realtime Database.
- Pas de QR reçu : vérifier que l'application source est visible à l'écran et que le QR est net.
- Capture arrêtée : Android peut arrêter MediaProjection si l'utilisateur révoque l'autorisation ou si le système interrompt le service.
