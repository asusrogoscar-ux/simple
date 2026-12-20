package com.qrmirror.app

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.VideoTrack

/**
 * Android -> browser/iPhone WebRTC sender. Firebase is used only for temporary SDP/ICE signaling;
 * the screen video itself travels over the WebRTC peer connection.
 */
class FirebaseWebRtcSender(
    private val context: Context,
    private val roomCode: String,
    private val factory: PeerConnectionFactory,
    private val screenTrack: VideoTrack,
    private val onStatus: (String) -> Unit
) {
    private var peer: PeerConnection? = null
    private var roomRef: DatabaseReference? = null
    private var answerListener: ValueEventListener? = null
    private var candidateListener: ChildEventListener? = null
    private val pendingCandidates = mutableListOf<IceCandidate>()
    @Volatile private var closed = false

    fun start() {
        onStatus("Connexion sécurisée à Firebase…")
        val app = firebaseApp()
        FirebaseAuth.getInstance(app).signInAnonymously()
            .addOnSuccessListener {
                if (closed) return@addOnSuccessListener
                roomRef = FirebaseDatabase.getInstance(app).reference
                    .child("rooms").child(roomCode).child("rtc")
                roomRef!!.setValue(null)
                    .addOnSuccessListener {
                        if (!closed) beginPeerConnection()
                    }
                    .addOnFailureListener { error ->
                        onStatus("Impossible de préparer la salle : " + (error.message ?: "erreur inconnue"))
                    }
            }
            .addOnFailureListener { error ->
                onStatus("Authentification Firebase impossible : " + (error.message ?: "erreur inconnue"))
            }
    }

    private fun firebaseApp(): FirebaseApp {
        FirebaseApp.getApps(context).firstOrNull { it.name == "QRMirror" }?.let { return it }
        val options = FirebaseOptions.Builder()
            .setApiKey("AIzaSyAsn2ikoLxH6B1rN0aRdT7RwcKRe0ty5ew")
            .setApplicationId("1:679824687922:web:70e8700fd8fc0ae3d5cd2b")
            .setProjectId("miroir-qr")
            .setDatabaseUrl("https://miroir-qr-default-rtdb.europe-west1.firebasedatabase.app")
            .setGcmSenderId("679824687922")
            .build()
        return FirebaseApp.initializeApp(context, options, "QRMirror")
    }

    private fun beginPeerConnection() {
        val root = roomRef ?: return
        val servers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
        )
        val config = PeerConnection.RTCConfiguration(servers)
        config.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        peer = factory.createPeerConnection(config, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                onStatus("WebRTC : " + (state?.name ?: "état inconnu"))
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate ?: return
                val item = mapOf(
                    "candidate" to candidate.sdp,
                    "sdpMid" to candidate.sdpMid,
                    "sdpMLineIndex" to candidate.sdpMLineIndex
                )
                root.child("offerCandidates").push().setValue(item)
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: org.webrtc.MediaStream?) {}
            override fun onRemoveStream(stream: org.webrtc.MediaStream?) {}
            override fun onDataChannel(channel: org.webrtc.DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: org.webrtc.RtpReceiver?, streams: Array<out org.webrtc.MediaStream>?) {}
        })

        val connection = peer ?: run {
            onStatus("Impossible de créer la connexion WebRTC.")
            return
        }
        connection.addTrack(screenTrack, listOf("QR_MIRROR_SCREEN"))
        listenForAnswer(root)
        listenForAnswerCandidates(root)
        connection.createOffer(object : SdpObserver {
            override fun onCreateSuccess(description: SessionDescription?) {
                if (description == null || closed) return
                connection.setLocalDescription(object : SdpObserver {
                    override fun onCreateSuccess(value: SessionDescription?) {}
                    override fun onSetSuccess() {
                        root.child("offer").setValue(
                            mapOf("type" to description.type.canonicalForm(), "sdp" to description.description, "createdAt" to System.currentTimeMillis())
                        ).addOnSuccessListener { onStatus("Offre envoyée. En attente de l'autre téléphone…") }
                            .addOnFailureListener { error -> onStatus("Envoi de l'offre impossible : " + error.message) }
                    }
                    override fun onCreateFailure(error: String?) { onStatus("Erreur SDP : " + error.orEmpty()) }
                    override fun onSetFailure(error: String?) { onStatus("Erreur SDP : " + error.orEmpty()) }
                }, description)
            }
            override fun onSetSuccess() {}
            override fun onCreateFailure(error: String?) { onStatus("Création de l'offre impossible : " + error.orEmpty()) }
            override fun onSetFailure(error: String?) {}
        }, MediaConstraints())
    }

    private fun listenForAnswer(root: DatabaseReference) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connection = peer ?: return
                if (connection.remoteDescription != null) return
                val type = snapshot.child("type").getValue(String::class.java) ?: return
                val sdp = snapshot.child("sdp").getValue(String::class.java) ?: return
                val answerType = SessionDescription.Type.fromCanonicalForm(type)
                connection.setRemoteDescription(object : SdpObserver {
                    override fun onCreateSuccess(value: SessionDescription?) {}
                    override fun onSetSuccess() {
                        onStatus("Réponse reçue. Finalisation de la connexion…")
                        flushCandidates()
                    }
                    override fun onCreateFailure(error: String?) {}
                    override fun onSetFailure(error: String?) { onStatus("Réponse SDP refusée : " + error.orEmpty()) }
                }, SessionDescription(answerType, sdp))
            }
            override fun onCancelled(error: DatabaseError) { onStatus("Signalisation : " + error.message) }
        }
        answerListener = listener
        root.child("answer").addValueEventListener(listener)
    }

    private fun listenForAnswerCandidates(root: DatabaseReference) {
        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val candidateText = snapshot.child("candidate").getValue(String::class.java) ?: return
                val mid = snapshot.child("sdpMid").getValue(String::class.java)
                val line = snapshot.child("sdpMLineIndex").getValue(Long::class.java)?.toInt() ?: 0
                val candidate = IceCandidate(mid, line, candidateText)
                val connection = peer ?: return
                if (connection.remoteDescription == null) pendingCandidates.add(candidate)
                else connection.addIceCandidate(candidate)
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) { onStatus("ICE : " + error.message) }
        }
        candidateListener = listener
        root.child("answerCandidates").addChildEventListener(listener)
    }

    private fun flushCandidates() {
        val connection = peer ?: return
        pendingCandidates.forEach { connection.addIceCandidate(it) }
        pendingCandidates.clear()
    }

    fun stop() {
        closed = true
        roomRef?.let { root ->
            answerListener?.let { root.child("answer").removeEventListener(it) }
            candidateListener?.let { root.child("answerCandidates").removeEventListener(it) }
        }
        answerListener = null
        candidateListener = null
        pendingCandidates.clear()
        peer?.close()
        peer?.dispose()
        peer = null
    }
}
