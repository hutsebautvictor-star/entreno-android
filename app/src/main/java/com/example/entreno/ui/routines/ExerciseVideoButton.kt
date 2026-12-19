package com.example.entreno.ui.routines

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri

@Composable
internal fun ExerciseVideoButton(exercise: ExerciseCatalogItem) {
    var showVideo by remember(exercise) { mutableStateOf(false) }
    TextButton(onClick = { showVideo = true }) { Text("Ver vídeo") }
    if (!showVideo) return

    AlertDialog(
        onDismissRequest = { showVideo = false },
        title = { Text(exercise.name) },
        text = {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                factory = { context ->
                    val video = VideoView(context)
                    video.setMediaController(MediaController(context))
                    video.setOnPreparedListener { it.isLooping = true }
                    video.setVideoURI("android.resource://${context.packageName}/${exercise.videoResId}".toUri())
                    video.start()
                    video
                },
                onRelease = { it.stopPlayback() },
            )
        },
        confirmButton = {
            TextButton(onClick = { showVideo = false }) { Text("Cerrar") }
        },
    )
}
