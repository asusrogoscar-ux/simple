# QR Mirror — Android

## État du prototype

L'application Android contient une première chaîne d'émission d'écran :
- autorisation explicite Android via MediaProjection ;
- notification persistante avec action **Arrêter** ;
- piste vidéo WebRTC ;
- signalisation temporaire via Firebase Realtime Database (offre SDP et candidats ICE).

**Ce prototype n'est pas encore validé sur un téléphone réel.** La réception iPhone, la connexion TURN et les tests de bout en bout restent à réaliser. Le code source ne constitue pas encore un APK prêt à installer.

## Ouvrir le projet

1. Installer Android Studio.
2. Ouvrir le dossier `android/` comme projet Gradle.
3. Laisser Android Studio télécharger les dépendances.
4. Connecter un téléphone Android (Android 8.0 ou supérieur) avec le débogage USB activé.
5. Lancer la configuration `app`.

La compilation en ligne est aussi configurée dans GitHub Actions. Lorsqu'une compilation réussit, le fichier APK de débogage est publié comme artefact du workflow.

## Utilisation prévue

1. Installer et ouvrir QR Mirror sur l'appareil Android émetteur.
2. Entrer le même code de salle privé sur l'appareil récepteur.
3. Appuyer sur **Démarrer le partage** et accepter la fenêtre système Android.
4. Arrêter le partage depuis l'application ou la notification.

Ne partage pas de code de salle publiquement. Le code sert à séparer les salles, mais ne remplace pas encore un système complet d'invitation et de contrôle d'accès.

## Limites connues

- L'émetteur Android est en cours de validation.
- Le navigateur récepteur doit être ouvert sur la page QR Mirror et utiliser la même salle.
- iOS ne peut pas démarrer une capture d'écran depuis une simple page web ; une extension native ReplayKit est nécessaire.
- La connexion directe WebRTC peut échouer sur certains réseaux sans serveur TURN. Un relais TURN public et gratuit ne peut pas être garanti.
- Aucun enregistrement vidéo n'est prévu : le but est le partage en direct.

Dernière vérification CI : le premier essai a révélé un décalage entre les cibles JVM Java et Kotlin. Les deux cibles ont été alignées sur Java 17 ; une nouvelle compilation doit confirmer la correction.
