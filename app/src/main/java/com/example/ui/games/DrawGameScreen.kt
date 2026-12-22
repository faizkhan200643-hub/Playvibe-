package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameContent
import com.example.data.GameType
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PartyLavender
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.VelvetSurface
import kotlinx.coroutines.delay

private data class DrawStroke(
    val color: Color,
    val width: Float,
    val points: List<androidx.compose.ui.geometry.Offset>
)

@Composable
fun DrawGameScreen(
    onBack: () -> Unit,
    onComplete: (outcome: String, score: Long, coins: Long, xp: Long) -> Unit
) {
    BackHandler { onBack() }

    val palette = listOf(Color.White, ElectricCoral, NeonAqua, RadiantGold, PartyLavender, LiveEmerald)
    var roundKey by remember { mutableIntStateOf(0) }
    val prompt = remember(roundKey) { GameContent.drawPrompts.random() }
    val strokes = remember(roundKey) { mutableStateListOf<DrawStroke>() }
    val currentPoints = remember(roundKey) { mutableStateListOf<androidx.compose.ui.geometry.Offset>() }

    var selectedColor by remember { mutableStateOf(ElectricCoral) }
    var brushWidth by remember { mutableFloatStateOf(12f) }
    var timeLeft by remember(roundKey) { mutableIntStateOf(45) }
    var finished by remember(roundKey) { mutableStateOf(false) }
    var guessFeed by remember(roundKey) { mutableStateOf("Squad is watching your canvas...") }
    var rewardSaved by remember(roundKey) { mutableStateOf(false) }

    // Timer & playful squad reactions based on actual stroke count
    LaunchedEffect(roundKey, finished) {
        while (timeLeft > 0 && !finished) {
            delay(1000L)
            timeLeft--
            guessFeed = when {
                strokes.isEmpty() -> "Pick a color and start sketching!"
                strokes.size == 1 -> "Zara: Hmm... is that ${prompt.category.lowercase()}?"
                strokes.size == 2 -> "Kabir: Ooh nice lines! Keep going!"
                strokes.size >= 4 -> "Maya: WAIT I think I see ${prompt.word.first()}...!"
                else -> "Rohan: Almost got it!!"
            }
        }
        if (timeLeft == 0 && !finished) {
            finished = true
        }
    }

    val guessedWin = strokes.size >= 3
    LaunchedEffect(finished) {
        if (finished && !rewardSaved) {
            rewardSaved = true
            val score = (strokes.size * 25 + timeLeft * 2).coerceAtMost(200).toLong()
            val coins = if (guessedWin) GameType.DRAW_GUESS.rewardCoins.toLong() else 25L
            val xp = if (guessedWin) GameType.DRAW_GUESS.rewardXp.toLong() else 20L
            onComplete(if (guessedWin) "WIN" else "DRAW", score, coins, xp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF28163D), ObsidianNight)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("draw_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Text("Draw & Guess", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
            Surface(color = RadiantGold.copy(0.2f), shape = CircleShape, modifier = Modifier.padding(end = 12.dp)) {
                Text(
                    "${timeLeft}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = RadiantGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { timeLeft / 45f },
            color = ElectricCoral,
            trackColor = RaisedCard,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(6.dp)
                .clip(CircleShape)
        )

        Spacer(Modifier.height(10.dp))

        // Prompt banner
        Surface(
            color = VelvetSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, ElectricCoral.copy(0.5f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DRAW THIS WORD", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                    Text(prompt.word, style = MaterialTheme.typography.headlineMedium, color = RadiantGold)
                    Text("Hint: ${prompt.hint}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "${strokes.size} strokes",
                    style = MaterialTheme.typography.labelMedium,
                    color = LiveEmerald
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Live guess ticker
        Text(
            text = guessFeed,
            style = MaterialTheme.typography.bodyMedium,
            color = PartyLavender,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        if (finished) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, if (guessedWin) LiveEmerald else RadiantGold, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (guessedWin) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = if (guessedWin) "Masterpiece Guessed!" else "Time's Up!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Your word was ${prompt.word} (${strokes.size} strokes)",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(color = RaisedCard, shape = CircleShape) {
                            Text(
                                text = if (guessedWin) "+${GameType.DRAW_GUESS.rewardCoins} 🪙  +${GameType.DRAW_GUESS.rewardXp} XP" else "+25 🪙  +20 XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Text("Lobby")
                            }
                            Button(
                                onClick = { roundKey++ },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("draw_play_again_button")
                            ) {
                                Text("New Word")
                            }
                        }
                    }
                }
            }
        } else {
            // Interactive Drawing Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF141028))
                    .border(1.5.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .pointerInput(roundKey, selectedColor, brushWidth) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(DrawStroke(selectedColor, brushWidth, currentPoints.toList()))
                                    currentPoints.clear()
                                }
                            }
                        )
                    }
                    .testTag("draw_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun drawSingle(points: List<androidx.compose.ui.geometry.Offset>, color: Color, width: Float) {
                        if (points.size < 2) {
                            points.firstOrNull()?.let { drawCircle(color, width / 2f, it) }
                            return
                        }
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    strokes.forEach { drawSingle(it.points, it.color, it.width) }
                    if (currentPoints.isNotEmpty()) {
                        drawSingle(currentPoints, selectedColor, brushWidth)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Color Palette & Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    palette.forEach { color ->
                        val active = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(if (active) 34.dp else 28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) Color.White else GlassBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        modifier = Modifier.testTag("draw_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, "Undo stroke", tint = Color.White)
                    }
                    IconButton(
                        onClick = { strokes.clear() },
                        modifier = Modifier.testTag("draw_clear_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, "Clear canvas", tint = ElectricCoral)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Brush sizes + Finish button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(8f to "S", 14f to "M", 22f to "L").forEach { (w, label) ->
                    val selected = brushWidth == w
                    Surface(
                        color = if (selected) NeonAqua else VelvetSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { brushWidth = w }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ObsidianNight else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Button(
                    onClick = { finished = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveEmerald, contentColor = ObsidianNight),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("draw_submit_button")
                ) {
                    Text("Done Drawing", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
