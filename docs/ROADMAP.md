# Feuille de route QR Mirror

## V0.1 — prototype web QR
- [x] Structure documentaire et interface web
- [x] Configuration Firebase fournie par le propriétaire
- [ ] Vérifier le site hébergé et corriger les éventuelles erreurs
- [ ] Tester l'appairage et le QR entre les deux téléphones

## V0.2 — partage Android → iPhone
- [ ] Créer le projet Android natif Kotlin
- [ ] Capture autorisée via MediaProjection
- [x] Dépendance WebRTC Android ajoutée\n- [x] Capture MediaProjection reliée à une piste vidéo WebRTC locale\n- [ ] Signalisation Firebase native et émission WebRTC vers le correspondant
- [ ] Application iOS native pour recevoir le flux
- [ ] Mesurer la fluidité et la latence sur un même Wi-Fi

## V0.3 — partage dans l'autre sens
- [ ] Ajouter l'extension iOS ReplayKit Broadcast Upload
- [ ] Envoyer l'écran iPhone via WebRTC
- [ ] Ajouter la réception du flux sur Android
- [ ] Tester sur deux réseaux différents

## V0.4 — fiabilité et sécurité
- [ ] Appairage par invitation aléatoire à usage unique
- [ ] Règles Firebase limitées aux membres de chaque session
- [ ] Expiration et nettoyage des données de signalisation
- [ ] Reconnexion et adaptation automatique de la qualité
- [ ] Tests de confidentialité et d'arrêt du partage

## V1.0 — version utilisable
- [ ] Interface unifiée Android/iPhone
- [ ] Builds Android et iOS et procédure d'installation
- [ ] Mesures de latence sur plusieurs réseaux
- [ ] Documentation utilisateur et politique de confidentialité

## Contraintes
- La vidéo passe par WebRTC, pas par Firebase ni Netlify.
- STUN ne garantit pas la connexion sur tous les réseaux ; TURN peut être nécessaire et entraîner des coûts ou nécessiter un serveur.
- Le partage iOS exige ReplayKit natif ; une simple PWA ne peut pas remplacer cette fonction.
- La personne qui partage doit toujours autoriser et pouvoir arrêter la diffusion.
