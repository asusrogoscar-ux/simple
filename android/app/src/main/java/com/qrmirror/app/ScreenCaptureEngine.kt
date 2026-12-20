package com.qrmirror.app

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.PeerConnectionFactory
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack

/** Captures the screen after Android consent and exposes a local WebRTC video track. */
class ScreenCaptureEngine(
    private val context: Context,
    private val projectionPermissionData: Intent,
    private val roomCode: String,
    private val onStopped: () -> Unit,
    private val onStatus: (String) -> Unit
) {
    private val eglBase: EglBase = EglBase.create()
    private var factory: PeerConnectionFactory? = null
    private var textureHelper: SurfaceTextureHelper? = null
    private var videoSource: VideoSource? = null
    private var capturer: ScreenCapturerAndroid? = null\n    private var signaler: FirebaseWebRtcSender? = null
    var screenTrack: VideoTrack? = null
        private set
    private var started = false

    fun start() {
        check(!started) { "La capture est déjà démarrée." }
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context).createInitializationOptions()
        )
        factory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglBase.eglBaseContext))
            .createPeerConnectionFactory()
        videoSource = factory!!.createVideoSource(false)
        textureHelper = SurfaceTextureHelper.create("QRMirrorScreenCapture", eglBase.eglBaseContext)
        capturer = ScreenCapturerAndroid(projectionPermissionData, object : MediaProjection.Callback() {
            override fun onStop() { onStopped() }
        })
        capturer!!.initialize(textureHelper!!, context, videoSource!!.capturerObserver)
        capturer!!.startCapture(1280, 720, 30)
        screenTrack = factory!!.createVideoTrack("QR_MIRROR_SCREEN", videoSource)
        started = true
        signaler = FirebaseWebRtcSender(context, roomCode, factory!!, screenTrack!!, onStatus)\n        signaler!!.start()
    }

    fun stop() {
        if (!started && capturer == null && factory == null) {
            eglBase.release()
            return
        }
        signaler?.stop()\n        signaler = null\n        try { capturer?.stopCapture() } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (_: Exception) { /* Projection may already have stopped. */ }
        capturer?.dispose()
        capturer = null
        screenTrack?.dispose()
        screenTrack = null
        videoSource?.dispose()
        videoSource = null
        textureHelper?.dispose()
        textureHelper = null
        factory?.dispose()
        factory = null
        eglBase.release()
        started = false
    }
}
