package com.qrmirror.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var roomInput: EditText

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val service = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_CAPTURE_DATA, result.data)\n                putExtra(ScreenCaptureService.EXTRA_ROOM_CODE, roomInput.text.toString().trim())
            }
            ContextCompat.startForegroundService(this, service)
            showActiveState()
        } else {
            status.text = "Partage annulé. Aucun écran n'est capturé."
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        requestScreenCapture()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }
        roomInput = EditText(this).apply {\n            hint = "Code privé de la salle (24 caractères minimum)"\n            setSingleLine(true)\n        }\n        status = TextView(this).apply {
            text = "QR Mirror — partage d'écran\n\nAucun partage n'est actif."
            textSize = 18f
        }
        startButton = Button(this).apply {
            text = "Démarrer le partage"
            setOnClickListener { beginCaptureFlow() }
        }
        stopButton = Button(this).apply {
            text = "Arrêter le partage"
            isEnabled = false
            setOnClickListener {
                stopService(Intent(this@MainActivity, ScreenCaptureService::class.java).apply {
                    action = ScreenCaptureService.ACTION_STOP
                })
                showStoppedState()
            }
        }
        layout.addView(roomInput)\n        layout.addView(status)
        layout.addView(startButton)
        layout.addView(stopButton)
        setContentView(layout)
    }

    private fun beginCaptureFlow() {\n        if (roomInput.text.toString().trim().length < 24) {\n            status.text = "Entre un code privé d’au moins 24 caractères, identique sur les deux appareils."\n            return\n        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            requestScreenCapture()
        }
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        captureLauncher.launch(manager.createScreenCaptureIntent())
    }

    private fun showActiveState() {
        status.text = "Capture autorisée et piste vidéo locale créée.\n\nLa transmission vers l'autre téléphone et la signalisation restent à intégrer."
        startButton.isEnabled = false
        stopButton.isEnabled = true
    }

    private fun showStoppedState() {
        status.text = "Partage arrêté. Aucun écran n'est capturé."
        startButton.isEnabled = true
        stopButton.isEnabled = false
    }
}
