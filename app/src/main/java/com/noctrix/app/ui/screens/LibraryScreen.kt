package com.noctrix.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctrix.app.data.SectionWithCount
import com.noctrix.app.ui.components.BloodMoonSceneryNames
import com.noctrix.app.ui.components.BloodMoonThumbnail
import com.noctrix.app.ui.theme.BloodMoonColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    sections: List<SectionWithCount>,
    onBack: () -> Unit,
    onSelectSection: (SectionWithCount) -> Unit,
    onCreateSection: (name: String, coverId: Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(sections, selectedTab) {
        when (selectedTab) {
            1 -> sections.filter { it.ideaCount > 0 }
            2 -> sections.filter { it.ideaCount == 0 }
            else -> sections
        }
    }

    Scaffold(
        containerColor = BloodMoonColors.VoidBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BloodMoonColors.VoidBlack,
                    titleContentColor = BloodMoonColors.MoonWhite
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BloodMoonColors.MoonWhite
                        )
                    }
                },
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Library", fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BloodMoonColors.BloodRed)
                            .clickable { showCreateDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Section", tint = BloodMoonColors.MoonWhite)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("All Sections", "Active", "Empty").forEachIndexed { idx, label ->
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

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { sec ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSection(sec) },
                        colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                        border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BloodMoonThumbnail(variant = sec.coverId, modifier = Modifier.size(54.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    sec.name,
                                    color = BloodMoonColors.MoonWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    "${sec.ideaCount} Ideas",
                                    color = BloodMoonColors.MutedRose,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                Icons.Default.MoreHoriz,
                                contentDescription = "Open",
                                tint = BloodMoonColors.MutedRose
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var selectedCover by remember { mutableIntStateOf(0) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = BloodMoonColors.DeepSurface,
            title = { Text("New Section", color = BloodMoonColors.MoonWhite, fontFamily = FontFamily.Serif) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Section Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodMoonColors.BrightCrimson,
                            unfocusedBorderColor = BloodMoonColors.BorderCrimson,
                            focusedTextColor = BloodMoonColors.MoonWhite,
                            unfocusedTextColor = BloodMoonColors.MoonWhite
                        )
                    )
                    Text("Choose Blood Moon Cover:", color = BloodMoonColors.MutedRose, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BloodMoonSceneryNames.indices.toList()) { idx ->
                            val isSelected = selectedCover == idx
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { selectedCover = idx }
                            ) {
                                BloodMoonThumbnail(
                                    variant = idx,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .then(
                                            if (isSelected) Modifier.border(
                                                2.dp,
                                                BloodMoonColors.CrimsonGlow,
                                                RoundedCornerShape(12.dp)
                                            )
                                            else Modifier
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    BloodMoonSceneryNames[idx],
                                    color = if (isSelected) BloodMoonColors.CrimsonGlow else BloodMoonColors.MutedRose,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateSection(name, selectedCover)
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodMoonColors.BloodRed)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = BloodMoonColors.MutedRose)
                }
            }
        )
    }
}
