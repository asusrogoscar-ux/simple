import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, signInAnonymously } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getDatabase, ref, onValue, set } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-database.js";
import { firebaseConfig } from "./firebase-config.js";

const $ = s => document.querySelector(s);
const statusEl=$("#status"), roomEl=$("#room"), sender=$("#sender"), receiver=$("#receiver");
let db=null, stopListening=null, connectedRoom="";
function mode(which){
 sender.hidden=which!=="send"; receiver.hidden=which!=="receive";
 $("#sendTab").classList.toggle("secondary",which!=="send");
 $("#receiveTab").classList.toggle("secondary",which!=="receive");
 statusEl.textContent=which==="send"?"Prêt à envoyer.":"Entre le même code privé que sur Android.";
}
$("#sendTab").addEventListener("click",()=>mode("send"));
$("#receiveTab").addEventListener("click",()=>mode("receive"));
async function database(){
 if(db)return db;
 if(!firebaseConfig.apiKey || firebaseConfig.apiKey.startsWith("YOUR_")) throw new Error("Firebase n’est pas encore configuré.");
 const app=initializeApp(firebaseConfig);
 const auth=getAuth(app);
 await signInAnonymously(auth);
 db=getDatabase(app);
 return db;
}
$("#send").addEventListener("click",async()=>{
 const room=roomEl.value.trim(), value=$("#payload").value.trim();
 if(room.length<24){statusEl.textContent="Le code privé doit contenir au moins 24 caractères.";return;}
 if(!value){statusEl.textContent="Colle d’abord le contenu du QR.";return;}
 if(value.length>2048){statusEl.textContent="Le contenu est trop long.";return;}
 const button=$("#send");button.disabled=true;statusEl.textContent="Envoi…";
 try{const databaseRef=await database();await set(ref(databaseRef,`rooms/${room}/latest`),{text:value,updatedAt:Date.now()});statusEl.textContent="QR envoyé. L’iPhone devrait l’afficher."; }
 catch(e){statusEl.textContent="Erreur : "+e.message;}
 finally{button.disabled=false;}
});
$("#connect").addEventListener("click",async()=>{
 const room=roomEl.value.trim();
 if(room.length<24){statusEl.textContent="Le code privé doit contenir au moins 24 caractères.";return;}
 const button=$("#connect");button.disabled=true;statusEl.textContent="Connexion…";
 try{
  const databaseRef=await database();if(stopListening)stopListening();connectedRoom=room;
  stopListening=onValue(ref(databaseRef,`rooms/${room}/latest`),snapshot=>{
   const data=snapshot.val();if(!data||typeof data.text!=="string")return;
   if(data.text.length>2048){statusEl.textContent="QR refusé : contenu trop long.";return;}
   $("#qr").replaceChildren();
   if(typeof QRCode==="undefined"){statusEl.textContent="Générateur QR indisponible. Recharge la page.";return;}
   new QRCode($("#qr"),{text:data.text,width:230,height:230,correctLevel:QRCode.CorrectLevel.M});
   statusEl.textContent="Connecté · dernier QR reçu à "+new Date(data.updatedAt||Date.now()).toLocaleTimeString();
  },e=>statusEl.textContent="Erreur de réception : "+e.message);
 }catch(e){statusEl.textContent="Connexion impossible : "+e.message;}
 finally{button.disabled=false;}
});
if("serviceWorker"in navigator&&location.protocol==="https:")navigator.serviceWorker.register("./sw.js").catch(()=>{});
