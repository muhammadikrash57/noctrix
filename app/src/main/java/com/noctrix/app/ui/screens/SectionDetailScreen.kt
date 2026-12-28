package com.noctrix.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctrix.app.data.IdeaEntity
import com.noctrix.app.data.SectionWithCount
import com.noctrix.app.ui.components.BloodMoonHeroBanner
import com.noctrix.app.ui.theme.BloodMoonColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SectionDetailScreen(
    section: SectionWithCount,
    ideas: List<IdeaEntity>,
    onBack: () -> Unit,
    onAddIdea: (title: String, details: String) -> Unit,
    onTogglePin: (IdeaEntity) -> Unit,
    onDeleteIdea: (IdeaEntity) -> Unit,
    onDeleteSection: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val displayed = remember(ideas, selectedTab) {
        if (selectedTab == 1) ideas.filter { it.isPinned } else ideas
    }

    Scaffold(
        containerColor = BloodMoonColors.VoidBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BloodMoonColors.BloodRed,
                contentColor = BloodMoonColors.MoonWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Idea")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Top Blood Moon Banner (matching bottom-right screen in reference)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    BloodMoonHeroBanner(modifier = Modifier.fillMaxSize())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BloodMoonColors.MoonWhite
                            )
                        }
                        IconButton(onClick = onDeleteSection) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete Section",
                                tint = BloodMoonColors.CrimsonGlow
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "${section.icon} ${section.name}",
                            color = BloodMoonColors.MoonWhite,
                            fontFamily = FontFamily.Serif,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "${ideas.size} saved ideas",
                            color = BloodMoonColors.MutedRose,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Filter Tabs (All Notes / Pinned)
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("All Ideas", "Pinned").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) BloodMoonColors.BloodRed else BloodMoonColors.CardSurface)
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                label,
                                color = if (active) BloodMoonColors.MoonWhite else BloodMoonColors.MutedRose,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Abhi koi idea nahi hai.\n+ button se add karein!",
                            color = BloodMoonColors.MutedRose,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(displayed, key = { it.id }) { idea ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                        border = BorderStroke(
                            1.dp,
                            if (idea.isPinned) BloodMoonColors.BrightCrimson else BloodMoonColors.BorderCrimson
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    idea.title,
                                    color = BloodMoonColors.MoonWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                if (idea.details.isNotBlank()) {
                                    Text(
                                        idea.details,
                                        color = BloodMoonColors.MutedRose,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    formatter.format(Date(idea.createdAt)),
                                    color = BloodMoonColors.CrimsonGlow,
                                    fontSize = 11.sp
                                )
                            }
                            Row {
                                IconButton(onClick = { onTogglePin(idea) }) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        contentDescription = "Pin",
                                        tint = if (idea.isPinned) BloodMoonColors.CrimsonGlow else BloodMoonColors.MutedRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteIdea(idea) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = BloodMoonColors.MutedRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = BloodMoonColors.DeepSurface,
            title = { Text("Add to ${section.name}", color = BloodMoonColors.MoonWhite, fontFamily = FontFamily.Serif) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Idea / Project") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodMoonColors.BrightCrimson,
                            unfocusedBorderColor = BloodMoonColors.BorderCrimson,
                            focusedTextColor = BloodMoonColors.MoonWhite,
                            unfocusedTextColor = BloodMoonColors.MoonWhite
                        )
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Notes (Optional)") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodMoonColors.BrightCrimson,
                            unfocusedBorderColor = BloodMoonColors.BorderCrimson,
                            focusedTextColor = BloodMoonColors.MoonWhite,
                            unfocusedTextColor = BloodMoonColors.MoonWhite
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddIdea(title, details)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodMoonColors.BloodRed)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = BloodMoonColors.MutedRose)
                }
            }
        )
    }
}
