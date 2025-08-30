package com.example.grabadora_compose

import android.Manifest
import android.annotation.SuppressLint
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.grabadora_compose.ui.theme.Grabadora_ComposeTheme
import java.io.File

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Grabadora_ComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    AudioRecorderScreen()
                }
            }
        }
    }
}

@Composable
fun AudioRecorderScreen() {
    var recorder: MediaRecorder? by remember { mutableStateOf(null) }
    var isRecording by remember { mutableStateOf(false) }
    var outputFile by remember { mutableStateOf("") }

    var permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = {
                if (!isRecording) {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

                    val file = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                        "grabacion_${System.currentTimeMillis()}.mp3"
                    )

                    outputFile = file.absolutePath

                    recorder = MediaRecorder().apply {
                        setAudioSource(MediaRecorder.AudioSource.MIC)
                        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                        setOutputFile(outputFile)
                        prepare()
                        start()
                    }

                    isRecording = true
                } else {
                    recorder?.apply {
                        stop()
                        release()
                    }

                    recorder = null
                    isRecording = false
                }
            }
        ) {
            Text(if (isRecording) "Detener grabacion" else "Iniciar grabacion")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (outputFile.isNotEmpty()) {
            Text("Archivo guardado en: \n$outputFile")
        }
    }
}
