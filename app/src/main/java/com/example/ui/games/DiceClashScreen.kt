package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Casino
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameType
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.VelvetSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun DiceClashScreen(
    playerName: String,
    onBack: () -> Unit,
    onComplete: (outcome: String, score: Long, coins: Long, xp: Long) -> Unit
) {
    BackHandler { onBack() }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val goal = 20

    var roundKey by remember { mutableIntStateOf(0) }
    var myScore by remember(roundKey) { mutableIntStateOf(0) }
    var rivalScore by remember(roundKey) { mutableIntStateOf(0) }
    var die1 by remember(roundKey) { mutableIntStateOf(6) }
    var die2 by remember(roundKey) { mutableIntStateOf(5) }
    var rolling by remember(roundKey) { mutableStateOf(false) }
    var statusText by remember(roundKey) { mutableStateOf("Tap Roll Dice to race to $goal!") }
    var spinTarget by remember(roundKey) { mutableStateOf(0f) }
    var rewardSaved by remember(roundKey) { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = spinTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "diceSpin"
    )

    val gameOver = myScore >= goal || rivalScore >= goal
    val won = myScore >= goal && myScore >= rivalScore

    LaunchedEffect(gameOver) {
        if (gameOver && !rewardSaved) {
            rewardSaved = true
            val coins = if (won) GameType.DICE_CLASH.rewardCoins.toLong() else 20L
            val xp = if (won) GameType.DICE_CLASH.rewardXp.toLong() else 18L
            onComplete(if (won) "WIN" else "LOSS", (myScore * 8).toLong(), coins, xp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2B133D), ObsidianNight)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dice_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Text("Dice Clash", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
                Surface(color = RadiantGold.copy(0.2f), shape = CircleShape, modifier = Modifier.padding(end = 12.dp)) {
                    Text("FIRST TO $goal", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            // Race tracks
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RaceTrackCard(playerName.ifBlank { "You" }, myScore, goal, NeonAqua, 0)
                RaceTrackCard("Rival Kabir", rivalScore, goal, ElectricCoral, 3)
            }
        }

        // Dice Arena
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleLarge,
                color = RadiantGold,
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyDie(value = die1, accent = NeonAqua, modifier = Modifier.rotate(rotation))
                GlossyDie(value = die2, accent = ElectricCoral, modifier = Modifier.rotate(-rotation))
            }

            if (gameOver) {
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, if (won) LiveEmerald else ElectricCoral, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = RadiantGold, modifier = Modifier.size(46.dp))
                        Text(
                            text = if (won) "Champion Roll! You Won!" else "Rival Won This Round",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (won) LiveEmerald else ElectricCoral
                        )
                        Text(
                            text = if (won) "+${GameType.DICE_CLASH.rewardCoins} 🪙  +${GameType.DICE_CLASH.rewardXp} XP" else "+20 🪙  +18 XP",
                            style = MaterialTheme.typography.titleMedium,
                            color = RadiantGold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                                Text("Lobby")
                            }
                            Button(
                                onClick = { roundKey++ },
                                colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = ObsidianNight),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp).testTag("dice_play_again_button")
                            ) {
                                Text("Rematch")
                            }
                        }
                    }
                }
            } else {
                Button(
                    onClick = {
                        if (rolling) return@Button
                        rolling = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            repeat(6) {
                                die1 = Random.nextInt(1, 7)
                                die2 = Random.nextInt(1, 7)
                                spinTarget += 90f
                                delay(75L)
                            }
                            val sum = die1 + die2
                            val bonus = when {
                                die1 == die2 -> 3
                                sum == 7 -> 2
                                else -> 0
                            }
                            myScore = (myScore + (sum / 2) + bonus).coerceAtMost(goal + 6)
                            val tag = when {
                                die1 == die2 -> "DOUBLES! +3 Bonus!"
                                sum == 7 -> "LUCKY 7! +2 Bonus!"
                                else -> "Moved +${sum / 2} steps"
                            }
                            statusText = "You rolled $die1 & $die2 • $tag"
                            delay(550L)
                            if (myScore < goal) {
                                val rMove = Random.nextInt(2, 6)
                                rivalScore = (rivalScore + rMove).coerceAtMost(goal + 4)
                                statusText = "$tag | Rival +$rMove"
                            }
                            rolling = false
                        }
                    },
                    enabled = !rolling,
                    colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = ObsidianNight),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("roll_dice_button")
                ) {
                    Icon(Icons.Rounded.Casino, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (rolling) "Rolling..." else "Roll Dice", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun RaceTrackCard(name: String, score: Int, goal: Int, accent: Color, avatarStyle: Int) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(0.45f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatar(avatarStyle = avatarStyle, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("$score / $goal", style = MaterialTheme.typography.titleMedium, color = accent)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (score.toFloat() / goal.toFloat()).coerceIn(0f, 1f) },
                color = accent,
                trackColor = RaisedCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun GlossyDie(value: Int, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = RaisedCard,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .size(104.dp)
            .border(2.5.dp, accent, RoundedCornerShape(24.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            val w = size.width
            val h = size.height
            val r = 9.dp.toPx()
            val c = Color.White
            val left = w * 0.18f
            val mid = w * 0.5f
            val right = w * 0.82f
            val top = h * 0.18f
            val center = h * 0.5f
            val bot = h * 0.82f

            val pips = when (value) {
                1 -> listOf(Offset(mid, center))
                2 -> listOf(Offset(left, top), Offset(right, bot))
                3 -> listOf(Offset(left, top), Offset(mid, center), Offset(right, bot))
                4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bot), Offset(right, bot))
                5 -> listOf(Offset(left, top), Offset(right, top), Offset(mid, center), Offset(left, bot), Offset(right, bot))
                else -> listOf(Offset(left, top), Offset(right, top), Offset(left, center), Offset(right, center), Offset(left, bot), Offset(right, bot))
            }
            pips.forEach { drawCircle(color = c, radius = r, center = it) }
        }
    }
}
