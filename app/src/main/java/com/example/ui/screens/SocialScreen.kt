package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.DmMessage
import com.example.data.DmThread
import com.example.data.FriendEntry
import com.example.data.PublicProfile
import com.example.ui.components.CharmBadgePill
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.VipBadgePill
import com.example.ui.components.VipNicknameText
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface

@Composable
fun SocialScreen(
    currentUserId: String,
    threads: List<DmThread>,
    friends: List<FriendEntry>,
    players: List<PublicProfile>,
    onOpenThread: (String) -> Unit,
    onStartChat: (String, String, Long) -> Unit,
    onAddFriend: (PublicProfile) -> Unit,
    onRemoveFriend: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Chats, 1 = Friends, 2 = Discover
    val friendIds = remember(friends) { friends.map { it.friendUid }.toSet() }
    val discoverable = remember(players, currentUserId) {
        players.filter { it.userId != currentUserId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Friends & Chat", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Private 1:1 messages & squad list", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(VelvetSurface)
                        .padding(4.dp)
                ) {
                    listOf("Chats", "Friends", "Discover").forEachIndexed { idx, label ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (tab == idx) RoyalPurple else Color.Transparent)
                                .clickable { tab = idx }
                                .testTag("social_tab_${label.lowercase()}")
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (tab == idx) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        when (tab) {
            0 -> {
                if (threads.isEmpty()) {
                    item {
                        EmptySocialCard("No chats yet", "Add players from Discover to start a private DM!")
                    }
                } else {
                    items(threads, key = { it.id }) { thread ->
                        val otherUid = thread.memberUids.firstOrNull { it != currentUserId } ?: ""
                        val otherName = thread.memberNames[otherUid] ?: "Player"
                        val otherAvatar = (thread.memberAvatars[otherUid] ?: 0L).toInt()
                        Surface(
                            color = VelvetSurface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                                .clickable { onOpenThread(thread.id) }
                                .testTag("dm_thread_${thread.id}")
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlayerAvatar(avatarStyle = otherAvatar, frameStyle = 2, size = 48.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(otherName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text(thread.lastMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                Icon(Icons.Rounded.ChatBubbleOutline, null, tint = NeonAqua, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
            1 -> {
                if (friends.isEmpty()) {
                    item {
                        EmptySocialCard("No friends added yet", "Head to Discover to build your gaming squad!")
                    }
                } else {
                    items(friends, key = { it.friendUid }) { friend ->
                        Surface(
                            color = VelvetSurface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlayerAvatar(avatarStyle = friend.avatarStyle.toInt(), frameStyle = 2, size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VipNicknameText(
                                            text = friend.displayName,
                                            vipLevel = friend.vipLevel.toInt(),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        VipBadgePill(friend.vipLevel.toInt())
                                    }
                                    Text("PlayVibe Friend", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                                }
                                IconButton(onClick = { onStartChat(friend.friendUid, friend.displayName, friend.avatarStyle) }) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, "Message", tint = NeonAqua)
                                }
                                IconButton(onClick = { onRemoveFriend(friend.friendUid) }) {
                                    Icon(Icons.Rounded.PersonRemove, "Remove friend", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (discoverable.isEmpty()) {
                    item {
                        EmptySocialCard("Waiting for more players", "Share PlayVibe with friends to play & chat together!")
                    }
                } else {
                    items(discoverable, key = { it.userId }) { player ->
                        val isFriend = friendIds.contains(player.userId)
                        Surface(
                            color = VelvetSurface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlayerAvatar(avatarStyle = player.avatarStyle.toInt(), frameStyle = player.frameStyle.toInt(), size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VipNicknameText(
                                            text = player.displayName,
                                            vipLevel = player.vipLevel.toInt(),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        VipBadgePill(player.vipLevel.toInt())
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CharmBadgePill(player.charm)
                                        Text(
                                            "LV.${player.level} • ${player.wins} wins",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (!isFriend) {
                                    Button(
                                        onClick = { onAddFriend(player) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PersonAdd, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add")
                                    }
                                } else {
                                    IconButton(onClick = { onStartChat(player.userId, player.displayName, player.avatarStyle) }) {
                                        Icon(Icons.Rounded.ChatBubbleOutline, "Message", tint = NeonAqua)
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

@Composable
private fun EmptySocialCard(title: String, subtitle: String) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun DirectChatScreen(
    thread: DmThread,
    messages: List<DmMessage>,
    currentUserId: String,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    BackHandler { onBack() }

    val otherUid = thread.memberUids.firstOrNull { it != currentUserId } ?: ""
    val otherName = thread.memberNames[otherUid] ?: "Player"
    val otherAvatar = (thread.memberAvatars[otherUid] ?: 0L).toInt()
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VelvetSurface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("dm_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            PlayerAvatar(avatarStyle = otherAvatar, frameStyle = 2, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(otherName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("Private Chat", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentUserId
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isMine) Color.Transparent else VelvetSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = if (isMine) {
                            Modifier.clip(RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        } else {
                            Modifier.border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        }
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VelvetSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 280) draft = it },
                placeholder = { Text("Message $otherName...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricViolet,
                    unfocusedBorderColor = GlassBorder,
                    focusedContainerColor = RaisedCard,
                    unfocusedContainerColor = RaisedCard
                ),
                modifier = Modifier.weight(1f).testTag("dm_input")
            )
            IconButton(
                onClick = {
                    if (draft.trim().isNotEmpty()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                modifier = Modifier.clip(CircleShape).background(RoyalPurple).testTag("dm_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = Color.White)
            }
        }
    }
}
