package com.example.karaokebuddy.ui

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.karaokebuddy.domain.model.LyricLine
import com.example.karaokebuddy.domain.model.Song
import java.io.File

@Composable
internal fun KaraokeScreen(song: Song, audio: File, onBack: () -> Unit) {
    val lines = remember(song) { song.lyricLines().filter { it.startMs != null } }
    val player = remember(audio) { MediaPlayer().apply { setDataSource(audio.path); prepare() } }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { player.pause() }
    var position by rememberSaveable { mutableLongStateOf(0L) }
    var playing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(player) {
        player.seekTo(position.toInt())
        if (playing) player.start()
        while (true) {
            withFrameMillis { }
            position = player.currentPosition.toLong()
            playing = player.isPlaying
        }
    }
    val current = maxOf(lines.indexOfLast { (it.startMs ?: 0) <= position }, 0)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Назад") }
            Text(song.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            KaraokeLine(lines.getOrNull(current - 1), position, MaterialTheme.typography.titleLarge)
            KaraokeLine(lines.getOrNull(current), position, MaterialTheme.typography.headlineMedium)
            KaraokeLine(lines.getOrNull(current + 1), position, MaterialTheme.typography.titleLarge)
        }
        Button(
            onClick = { if (player.isPlaying) player.pause() else player.start() },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(if (playing) "Пауза" else "Петь")
        }
    }
}

@Composable
private fun KaraokeLine(line: LyricLine?, position: Long, style: TextStyle) {
    val text = line?.text.orEmpty()
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val sung = MaterialTheme.colorScheme.primary
    Box {
        Text(
            text,
            Modifier.fillMaxWidth(),
            color = Color.Gray,
            style = style,
            textAlign = TextAlign.Center,
            onTextLayout = { layout = it },
        )
        Text(
            text,
            Modifier.fillMaxWidth().drawWithContent {
                val result = layout ?: return@drawWithContent
                val timing = line?.timings?.lastOrNull { it.startMs <= position } ?: return@drawWithContent
                val duration = maxOf(timing.duration.inWholeMilliseconds, 1)
                val part = ((position - timing.startMs).toFloat() / duration).coerceIn(0f, 1f)
                val start = result.getBoundingBox(timing.startIndex)
                val end = result.getBoundingBox(timing.endIndex - 1)
                val row = result.getLineForOffset(timing.startIndex)
                val top = result.getLineTop(row)
                clipRect(bottom = top) { this@drawWithContent.drawContent() }
                clipRect(right = start.left + (end.right - start.left) * part, top = top, bottom = result.getLineBottom(row)) {
                    this@drawWithContent.drawContent()
                }
            },
            color = sung,
            style = style,
            textAlign = TextAlign.Center,
        )
    }
}
