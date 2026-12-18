import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, signInAnonymously } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getDatabase, ref, onValue } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-database.js";
import { firebaseConfig } from "./firebase-config.js";

const statusEl = document.querySelector("#status");
const qrEl = document.querySelector("#qr");
const connectButton = document.querySelector("#connect");
let stopListening = null;

connectButton.addEventListener("click", async () => {
  const roomId = document.querySelector("#room").value.trim();
  if (roomId.length < 24) {
    statusEl.textContent = "Utilise un identifiant aléatoire d'au moins 24 caractères.";
    return;
  }
  if (firebaseConfig.apiKey.startsWith("YOUR_")) {
    statusEl.textContent = "Configure d'abord web/firebase-config.js.";
    return;
  }
  connectButton.disabled = true;
  statusEl.textContent = "Connexion sécurisée…";
  try {
    const app = initializeApp(firebaseConfig);
    const auth = getAuth(app);
    await signInAnonymously(auth);
    const db = getDatabase(app);
    if (stopListening) stopListening();
    stopListening = onValue(ref(db, `rooms/${roomId}/latest`), snapshot => {
      const payload = snapshot.val();
      if (!payload || typeof payload.text !== "string" || !payload.text.length) return;
      if (payload.text.length > 2048) {
        statusEl.textContent = "QR refusé : contenu trop long.";
        return;
      }
      qrEl.replaceChildren();
      if (typeof QRCode === "undefined") {
        statusEl.textContent = "Bibliothèque QR indisponible. Recharge la page.";
        return;
      }
      new QRCode(qrEl, {text: payload.text, width: 224, height: 224, correctLevel: QRCode.CorrectLevel.M});
      const when = payload.updatedAt ? new Date(payload.updatedAt).toLocaleTimeString() : "maintenant";
      statusEl.textContent = `Connecté · QR reçu à ${when}`;
    }, error => {
      statusEl.textContent = `Erreur Firebase : ${error.message}`;
    });
  } catch (error) {
    statusEl.textContent = `Connexion impossible : ${error.message}`;
  } finally {
    connectButton.disabled = false;
  }
});

if ("serviceWorker" in navigator && location.protocol === "https:") {
  navigator.serviceWorker.register("./sw.js").catch(() => {});
}
