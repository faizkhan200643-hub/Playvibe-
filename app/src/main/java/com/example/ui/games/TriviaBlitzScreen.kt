package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameContent
import com.example.data.GameType
import com.example.ui.theme.DangerRed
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

@Composable
fun TriviaBlitzScreen(
    onBack: () -> Unit,
    onComplete: (outcome: String, score: Long, coins: Long, xp: Long) -> Unit
) {
    BackHandler { onBack() }

    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey) { GameContent.triviaQuestions.shuffled().take(8) }
    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var timeLeft by remember(roundKey, currentIndex) { mutableIntStateOf(15) }
    var selectedOption by remember(roundKey, currentIndex) { mutableIntStateOf(-1) }
    var hiddenOptions by remember(roundKey, currentIndex) { mutableStateOf(emptySet<Int>()) }
    var lifelineUsed by remember(roundKey) { mutableStateOf(false) }
    var finished by remember(roundKey) { mutableStateOf(false) }
    var rewardSaved by remember(roundKey) { mutableStateOf(false) }

    val question = questions.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, selectedOption, finished, roundKey) {
        if (finished || selectedOption != -1) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        selectedOption = -2 // timeout
    }

    LaunchedEffect(selectedOption) {
        if (selectedOption != -1 && !finished) {
            delay(950L)
            if (currentIndex + 1 < questions.size) {
                currentIndex++
            } else {
                finished = true
            }
        }
    }

    LaunchedEffect(finished) {
        if (finished && !rewardSaved) {
            rewardSaved = true
            val won = correctCount >= 5
            val coins = (20 + correctCount * 10).coerceAtMost(120).toLong()
            val xp = (20 + correctCount * 8).coerceAtMost(100).toLong()
            onComplete(if (won) "WIN" else "LOSS", score.toLong(), coins, xp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF28124D), ObsidianNight)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("trivia_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Text("Trivia Blitz", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
            Surface(color = RadiantGold.copy(0.2f), shape = CircleShape, modifier = Modifier.padding(end = 12.dp)) {
                Text("$score pts", style = MaterialTheme.typography.labelLarge, color = RadiantGold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        if (finished) {
            val won = correctCount >= 5
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, if (won) LiveEmerald else PartyLavender, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = RadiantGold, modifier = Modifier.size(60.dp))
                        Text(
                            text = if (won) "Trivia Legend!" else "Great Warmup!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "$correctCount / ${questions.size} correct • $score pts",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonAqua
                        )
                        Surface(color = RaisedCard, shape = CircleShape) {
                            Text(
                                text = "+${(20 + correctCount * 10).coerceAtMost(120)} 🪙  +${(20 + correctCount * 8).coerceAtMost(100)} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                                Text("Lobby")
                            }
                            Button(
                                onClick = { roundKey++ },
                                colors = ButtonDefaults.buttonColors(containerColor = PartyLavender, contentColor = ObsidianNight),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("trivia_play_again_button")
                            ) {
                                Text("Play Again")
                            }
                        }
                    }
                }
            }
        } else if (question != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Question ${currentIndex + 1} / ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonAqua
                    )
                    if (streak >= 2) {
                        Surface(color = ElectricCoral.copy(0.24f), shape = CircleShape) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Bolt, null, tint = RadiantGold, modifier = Modifier.size(14.dp))
                                Text("x$streak STREAK", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("${timeLeft}s", style = MaterialTheme.typography.titleMedium, color = if (timeLeft <= 5) DangerRed else RadiantGold)
                }

                LinearProgressIndicator(
                    progress = { timeLeft / 15f },
                    color = if (timeLeft <= 5) DangerRed else PartyLavender,
                    trackColor = RaisedCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                )

                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, PartyLavender.copy(0.5f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(color = PartyLavender.copy(0.2f), shape = CircleShape) {
                            Text(question.category, style = MaterialTheme.typography.labelSmall, color = PartyLavender, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                question.options.forEachIndexed { idx, opt ->
                    if (hiddenOptions.contains(idx)) return@forEachIndexed
                    val isCorrect = idx == question.correctIndex
                    val isSelected = idx == selectedOption
                    val bg = when {
                        selectedOption == -1 -> VelvetSurface
                        isCorrect -> LiveEmerald.copy(alpha = 0.28f)
                        isSelected -> DangerRed.copy(alpha = 0.28f)
                        else -> VelvetSurface
                    }
                    val border = when {
                        selectedOption == -1 -> GlassBorder
                        isCorrect -> LiveEmerald
                        isSelected -> DangerRed
                        else -> GlassBorder
                    }
                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .border(1.5.dp, border, RoundedCornerShape(18.dp))
                            .clickable(enabled = selectedOption == -1) {
                                selectedOption = idx
                                if (isCorrect) {
                                    correctCount++
                                    streak++
                                    score += 100 + timeLeft * 5 + (streak - 1) * 25
                                } else {
                                    streak = 0
                                }
                            }
                            .testTag("trivia_option_$idx")
                    ) {
                        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 18.dp)) {
                            Text(opt, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                OutlinedButton(
                    onClick = {
                        lifelineUsed = true
                        val wrong = question.options.indices.filter { it != question.correctIndex }.shuffled().take(2).toSet()
                        hiddenOptions = wrong
                    },
                    enabled = !lifelineUsed && selectedOption == -1,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("trivia_lifeline_button")
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (lifelineUsed) "50/50 Used" else "Use 50/50 Lifeline", color = if (lifelineUsed) Color.Gray else RadiantGold)
                }
            }
        }
    }
}
