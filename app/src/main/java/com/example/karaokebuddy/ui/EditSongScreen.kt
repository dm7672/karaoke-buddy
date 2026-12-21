package com.example.karaokebuddy.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongDifficulty
import com.example.karaokebuddy.domain.model.SongStatus
import com.example.karaokebuddy.ui.theme.KaraokeBuddyTheme
import kotlinx.coroutines.delay
import java.net.URI
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val presets = listOf(
    "Белый" to Color.White,
    "Лиловый" to Color(0xFFC9B3FF),
    "Мятный" to Color(0xFFA5DAC7),
    "Персиковый" to Color(0xFFFFCB97),
)

@Composable
internal fun EditSongScreen(
    song: Song,
    isNew: Boolean,
    progress: Int?,
    onBack: () -> Unit,
    onSave: (Song) -> Unit,
    onPrepare: (Song) -> Unit,
) {
    val zone = ZoneId.systemDefault()
    var name by rememberSaveable { mutableStateOf(song.name) }
    var link by rememberSaveable { mutableStateOf(song.sourceUrl?.toString().orEmpty()) }
    var expiresAt by rememberSaveable { mutableStateOf(song.expiresAt) }
    val date = expiresAt?.atZone(zone)?.minusNanos(1)?.toLocalDate()
    var archived by remember(expiresAt) {
        mutableStateOf(expiresAt?.let { it <= Instant.now() } == true)
    }
    LaunchedEffect(expiresAt) {
        val deadline = expiresAt ?: return@LaunchedEffect
        if (!archived) {
            delay((deadline.toEpochMilli() - Instant.now().toEpochMilli()).coerceAtLeast(0) + 1)
            archived = true
        }
    }
    var color by rememberSaveable { mutableStateOf(song.color.toArgb()) }
    var difficulty by rememberSaveable { mutableStateOf(song.difficulty.name) }
    val sourceUrl = runCatching { URI(link.trim()) }.getOrNull()?.takeIf {
        it.host != null && (it.scheme.equals("https", ignoreCase = true) || it.scheme.equals("http", ignoreCase = true))
    }
    val invalidLink = link.isNotBlank() && sourceUrl == null
    val canSave = name.isNotBlank() && !invalidLink

    fun editedSong(): Song {
        return song.copy(
            name = name.trim(),
            sourceUrl = sourceUrl,
            color = Color(color),
            expiresAt = expiresAt,
            difficulty = SongDifficulty.valueOf(difficulty),
        )
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().imePadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("Назад") }
                Text(if (isNew) "Новая песня" else "Редактирование", style = MaterialTheme.typography.headlineSmall)
            }
            Column(
                Modifier.fillMaxWidth()
                    .background(if (archived) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Ссылка на песню") },
                    placeholder = { Text("https://…") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    isError = invalidLink,
                    supportingText = if (invalidLink) ({ Text("Введи ссылку с http:// или https://") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                ArchiveFields(date, archived, onDate = { day ->
                    expiresAt = day?.plusDays(1)?.atStartOfDay(zone)?.toInstant()
                }, onArchive = { checked ->
                    expiresAt = if (checked) Instant.now() else null
                })
                ColorFields(color) { color = it }
                DifficultyFields(difficulty) { difficulty = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onSave(editedSong()) }, enabled = canSave) { Text("Сохранить") }
                    OutlinedButton(
                        onClick = { onPrepare(editedSong()) },
                        enabled = canSave && song.status != SongStatus.PROCESSING,
                    ) { Text("Сохранить и подготовить") }
                }
                KaraokeFields(song, sourceUrl != null, progress)
                if (!song.lyricsText.isNullOrEmpty()) Lyrics(song)
            }
        }
    }
}

@Composable
private fun ArchiveFields(day: LocalDate?, archived: Boolean, onDate: (LocalDate?) -> Unit, onArchive: (Boolean) -> Unit) {
    val context = LocalContext.current
    Text("Дата автоархивации", style = MaterialTheme.typography.titleSmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = {
            val initial = day ?: LocalDate.now()
            DatePickerDialog(context, { _, year, month, selectedDay ->
                onDate(LocalDate.of(year, month + 1, selectedDay))
            }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
        }) { Text(day?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) ?: "Выбрать дату") }
        if (day != null) TextButton(onClick = { onDate(null) }) { Text("Сбросить") }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = archived, onCheckedChange = onArchive)
        Text("В архиве")
    }
}

@Composable
private fun ColorFields(color: Int, onSelect: (Int) -> Unit) {
    Text("Цвет карточки", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((label, preset) in presets) {
            val selectedColor = color == preset.toArgb()
            Surface(
                onClick = { onSelect(preset.toArgb()) },
                modifier = Modifier.size(42.dp).semantics { contentDescription = label; selected = selectedColor },
                color = preset,
                contentColor = Color.Black,
                shape = RectangleShape,
                border = BorderStroke(1.dp, Color.Black),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selectedColor) Text("✓")
                }
            }
        }
    }
}

@Composable
private fun DifficultyFields(current: String, onSelected: (String) -> Unit) {
    Text("Сложность исполнения", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (difficulty in SongDifficulty.entries) {
            val label = when (difficulty) {
                SongDifficulty.EASY -> "Легко"
                SongDifficulty.NORMAL -> "Обычно"
                SongDifficulty.HARD -> "Сложно"
            }
            FilterChip(selected = current == difficulty.name, onClick = { onSelected(difficulty.name) }, label = { Text(label) })
        }
    }
}

@Composable
private fun KaraokeFields(song: Song, hasLink: Boolean, progress: Int?) {
    Text("Караоке", style = MaterialTheme.typography.titleSmall)
    if (song.status == SongStatus.PROCESSING) {
        Text("Сервер готовит песню: ${progress ?: 0}%")
        return
    }
    Text(if (hasLink) "Источник: ссылка" else "Источник: поиск по названию")
    if (song.status == SongStatus.ERROR) Text("Не получилось, попробуйте ещё раз", color = MaterialTheme.colorScheme.error)
}

@Composable
private fun Lyrics(song: Song) {
    HorizontalDivider()
    Text("Текст песни", style = MaterialTheme.typography.titleMedium)
    for (line in song.lyricLines()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            line.startMs?.let { ms ->
                val time = String.format(Locale.ROOT, "%02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10)
                Text(time, color = MaterialTheme.colorScheme.primary)
            }
            Text(line.text, Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditSongPreview() {
    KaraokeBuddyTheme {
        EditSongScreen(Song(name = "Ночной поезд", status = SongStatus.QUEUED), false, null, {}, {}, {})
    }
}
