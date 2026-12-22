package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameContent
import com.example.data.GameType
import com.example.ui.components.PlayerAvatar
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
import kotlin.random.Random

private data class SpyPlayer(
    val id: Int,
    val name: String,
    val avatarStyle: Int,
    val isSpy: Boolean,
    val clue: String
)

@Composable
fun SpyGameScreen(
    playerName: String,
    onBack: () -> Unit,
    onComplete: (outcome: String, score: Long, coins: Long, xp: Long) -> Unit
) {
    BackHandler { onBack() }

    var roundKey by remember { mutableIntStateOf(0) }
    val pair = remember(roundKey) { GameContent.spyPairs.random() }
    val spyIndex = remember(roundKey) { Random.nextInt(1, 5) }
    val players = remember(roundKey, playerName) {
        val names = GameContent.companionNames.shuffled().take(4)
        val civClues = pair.civilianClues.shuffled()
        val spyClues = pair.spyClues.shuffled()
        var civIdx = 0
        listOf(
            SpyPlayer(0, playerName.ifBlank { "You" }, 0, false, "")
        ) + names.mapIndexed { idx, name ->
            val seat = idx + 1
            val isSpy = seat == spyIndex
            val clue = if (isSpy) spyClues[0] else civClues[civIdx++ % civClues.size]
            SpyPlayer(seat, name, (idx + 1) % 6, isSpy, clue)
        }
    }

    var phase by remember(roundKey) { mutableStateOf("REVEAL") } // REVEAL -> CLUES -> VOTE -> RESULT
    var showWord by remember(roundKey) { mutableStateOf(false) }
    var myClue by remember(roundKey) { mutableStateOf("") }
    var votedId by remember(roundKey) { mutableIntStateOf(-1) }
    var rewardSaved by remember(roundKey) { mutableStateOf(false) }

    val won = votedId == spyIndex
    LaunchedEffect(phase) {
        if (phase == "RESULT" && !rewardSaved) {
            rewardSaved = true
            val coins = if (won) GameType.WHO_IS_SPY.rewardCoins.toLong() else 25L
            val xp = if (won) GameType.WHO_IS_SPY.rewardXp.toLong() else 20L
            onComplete(if (won) "WIN" else "LOSS", if (won) 150L else 40L, coins, xp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF132238), ObsidianNight)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("spy_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Text("Who's the Spy", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
            Surface(color = NeonAqua.copy(0.18f), shape = CircleShape, modifier = Modifier.padding(end = 12.dp)) {
                Text(
                    phase,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonAqua,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_game_spy),
                contentDescription = "Who's the Spy stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, NeonAqua.copy(0.5f), RoundedCornerShape(22.dp))
            )

            AnimatedContent(targetState = phase, label = "spyPhase") { step ->
                when (step) {
                    "REVEAL" -> {
                        Surface(
                            color = VelvetSurface,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, PartyLavender.copy(0.5f), RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text("Your Secret Card", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                Text(
                                    "You are a Civilian! Read the clues carefully and catch the one player holding a different word.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    color = RaisedCard,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .clickable { showWord = !showWord }
                                        .border(1.dp, RadiantGold.copy(0.6f), RoundedCornerShape(20.dp))
                                        .testTag("spy_reveal_card")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(
                                                imageVector = if (showWord) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = null,
                                                tint = RadiantGold
                                            )
                                            Text(
                                                text = if (showWord) pair.civilianWord else "Tap to Reveal Word",
                                                style = MaterialTheme.typography.headlineLarge,
                                                color = RadiantGold
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { phase = "CLUES" },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonAqua, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("spy_start_clues_button")
                                ) {
                                    Text("See Party Clues", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }

                    "CLUES" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = RaisedCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Your word: ${pair.civilianWord}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RadiantGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            players.drop(1).forEach { p ->
                                Surface(
                                    color = VelvetSurface,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PlayerAvatar(avatarStyle = p.avatarStyle, size = 44.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(p.name, style = MaterialTheme.typography.titleMedium, color = NeonAqua)
                                            Text("\"${p.clue}\"", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = myClue,
                                onValueChange = { if (it.length <= 60) myClue = it },
                                label = { Text("Drop your own clue (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("spy_my_clue_input")
                            )
                            Button(
                                onClick = { phase = "VOTE" },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("spy_go_vote_button")
                            ) {
                                Text("Vote Out the Spy", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    "VOTE" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                "Who is bluffing?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            players.drop(1).forEach { p ->
                                Surface(
                                    color = VelvetSurface,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, ElectricCoral.copy(0.45f), RoundedCornerShape(18.dp))
                                        .clickable {
                                            votedId = p.id
                                            phase = "RESULT"
                                        }
                                        .testTag("spy_vote_${p.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PlayerAvatar(avatarStyle = p.avatarStyle, size = 46.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                                            Text("\"${p.clue}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Surface(color = ElectricCoral, shape = CircleShape) {
                                            Text("Vote", color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val spy = players[spyIndex]
                        Surface(
                            color = VelvetSurface,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, if (won) LiveEmerald else DangerRed, RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (won) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (won) RadiantGold else DangerRed,
                                    modifier = Modifier.size(54.dp)
                                )
                                Text(
                                    text = if (won) "Spy Caught! Victory!" else "Oops! Wrong Suspect!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (won) LiveEmerald else DangerRed,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${spy.name} was the Spy!\nCivilian: ${pair.civilianWord} • Spy: ${pair.spyWord}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Surface(color = RaisedCard, shape = CircleShape) {
                                    Text(
                                        text = if (won) "+${GameType.WHO_IS_SPY.rewardCoins} 🪙  +${GameType.WHO_IS_SPY.rewardXp} XP" else "+25 🪙  +20 XP",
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
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonAqua, contentColor = ObsidianNight),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("spy_play_again_button")
                                    ) {
                                        Text("Play Again")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
