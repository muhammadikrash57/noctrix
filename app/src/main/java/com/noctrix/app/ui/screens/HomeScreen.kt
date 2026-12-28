package com.noctrix.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctrix.app.data.IdeaEntity
import com.noctrix.app.data.SectionWithCount
import com.noctrix.app.ui.components.BloodMoonHeroBanner
import com.noctrix.app.ui.components.BloodMoonThumbnail
import com.noctrix.app.ui.theme.BloodMoonColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    sections: List<SectionWithCount>,
    allIdeas: List<IdeaEntity>,
    isFloatingEnabled: Boolean,
    hasOverlayPermission: Boolean,
    isVolumeShortcutEnabled: Boolean,
    onToggleFloating: () -> Unit,
    onOpenVolumeSettings: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenBackup: () -> Unit,
    onSelectSection: (SectionWithCount) -> Unit,
    onAddIdea: (sectionId: Long, title: String, details: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddIdeaDialog by remember { mutableStateOf(false) }

    val latestIdea = allIdeas.firstOrNull()
    val latestSection = latestIdea?.let { idea -> sections.find { it.id == idea.sectionId } }
    val timeFormatter = remember { SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()) }

    val filteredIdeas = remember(searchQuery, allIdeas) {
        if (searchQuery.isBlank()) emptyList()
        else allIdeas.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.details.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BloodMoonColors.VoidBlack),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Hero Blood Moon Header matching new reference image
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp)
            ) {
                BloodMoonHeroBanner(modifier = Modifier.fillMaxSize())

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenLibrary) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Library",
                            tint = BloodMoonColors.MoonWhite
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleFloating) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Toggle Floating Bar",
                                tint = if (isFloatingEnabled && hasOverlayPermission)
                                    BloodMoonColors.CrimsonGlow
                                else
                                    BloodMoonColors.MoonWhite
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "WELCOME BACK",
                        color = BloodMoonColors.CrimsonGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Capture & Organize\nYour Ideas",
                        color = BloodMoonColors.MoonWhite,
                        fontFamily = FontFamily.Serif,
                        fontSize = 28.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Capture your midnight ideas • 100% Offline",
                        color = BloodMoonColors.MutedRose,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Search Bar with sliders icon
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = {
                    Text(
                        "Search ideas, projects, or sections...",
                        color = BloodMoonColors.MutedRose,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = BloodMoonColors.MutedRose)
                },
                trailingIcon = {
                    IconButton(onClick = onOpenLibrary) {
                        Icon(Icons.Default.Tune, contentDescription = "Sections", tint = BloodMoonColors.MutedRose)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BloodMoonColors.InputSurface,
                    unfocusedContainerColor = BloodMoonColors.InputSurface,
                    focusedBorderColor = BloodMoonColors.BrightCrimson,
                    unfocusedBorderColor = BloodMoonColors.BorderCrimson,
                    focusedTextColor = BloodMoonColors.MoonWhite,
                    unfocusedTextColor = BloodMoonColors.MoonWhite
                )
            )
            Spacer(Modifier.height(16.dp))
        }

        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    "Results (${filteredIdeas.size})",
                    color = BloodMoonColors.MutedRose,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            items(filteredIdeas, key = { it.id }) { idea ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                    border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(idea.title, color = BloodMoonColors.MoonWhite, fontWeight = FontWeight.SemiBold)
                        if (idea.details.isNotBlank()) {
                            Text(idea.details, color = BloodMoonColors.MutedRose, fontSize = 12.sp, maxLines = 2)
                        }
                    }
                }
            }
        } else {
            // 4 Quick Action Tiles with subtitles matching reference
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTile(
                        icon = Icons.Default.GridView,
                        label = "Sections",
                        subtitle = "Organize",
                        active = true,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenLibrary
                    )
                    QuickTile(
                        icon = Icons.Default.Add,
                        label = "Quick Add",
                        subtitle = "Capture",
                        active = false,
                        modifier = Modifier.weight(1f),
                        onClick = { if (sections.isNotEmpty()) showAddIdeaDialog = true }
                    )
                    QuickTile(
                        icon = Icons.Default.Layers,
                        label = if (isFloatingEnabled && hasOverlayPermission) "Bar: ON" else "Float Bar",
                        subtitle = "Overlay",
                        active = isFloatingEnabled && hasOverlayPermission,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleFloating
                    )
                    QuickTile(
                        icon = Icons.Default.Lock,
                        label = "Vault",
                        subtitle = "Private",
                        active = false,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenBackup
                    )
                }
                Spacer(Modifier.height(20.dp))
            }

            // Recent Capture Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Layers,
                            contentDescription = null,
                            tint = BloodMoonColors.CrimsonGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Recent Capture",
                            color = BloodMoonColors.MoonWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        "View All →",
                        color = BloodMoonColors.CrimsonGlow,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { onOpenLibrary() }
                    )
                }
                Spacer(Modifier.height(10.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable {
                            if (latestSection != null) onSelectSection(latestSection)
                            else if (sections.isNotEmpty()) showAddIdeaDialog = true
                        },
                    colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                    border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Blood Moon Scenery Thumbnail for Recent Capture
                        BloodMoonThumbnail(
                            variant = latestSection?.coverId ?: 0,
                            modifier = Modifier.size(58.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestIdea?.title ?: "Tap + to capture first idea",
                                color = BloodMoonColors.MoonWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (latestIdea != null && latestSection != null)
                                    "${latestSection.name} • ${timeFormatter.format(Date(latestIdea.createdAt))}"
                                else
                                    "Noctrix Offline Vault",
                                color = BloodMoonColors.MutedRose,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(BloodMoonColors.BrightCrimson)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BloodMoonColors.BloodRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Open",
                                tint = BloodMoonColors.MoonWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BloodMoonColors.ActiveTileBg)
                                .clickable { if (sections.isNotEmpty()) showAddIdeaDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Quick Add",
                                tint = BloodMoonColors.MoonWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // My Library Section Cards with Scenery Backgrounds
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = BloodMoonColors.CrimsonGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "My Library",
                            color = BloodMoonColors.MoonWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        "View All →",
                        color = BloodMoonColors.CrimsonGlow,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { onOpenLibrary() }
                    )
                }
                Spacer(Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sections, key = { it.id }) { sec ->
                        Card(
                            modifier = Modifier
                                .width(134.dp)
                                .height(138.dp)
                                .clickable { onSelectSection(sec) },
                            border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                BloodMoonThumbnail(
                                    variant = sec.coverId,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0x33000000),
                                                    Color(0xCC0B0506)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        sec.name,
                                        color = BloodMoonColors.MoonWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${sec.ideaCount} ideas",
                                        color = BloodMoonColors.MutedRose,
                                        fontSize = 11.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x66B91C1C)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BloodMoonColors.MoonWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Volume Up + Down Shortcut Card matching reference bottom card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable { onOpenVolumeSettings() },
                    colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                    border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BloodMoonColors.ActiveTileBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Headphones,
                                contentDescription = null,
                                tint = BloodMoonColors.CrimsonGlow,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Volume Up + Down Shortcut",
                                color = BloodMoonColors.MoonWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                if (isVolumeShortcutEnabled) "Active anywhere on screen"
                                else "Tap to enable Accessibility shortcut",
                                color = BloodMoonColors.MutedRose,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isVolumeShortcutEnabled) BloodMoonColors.ActiveTileBg
                                    else BloodMoonColors.BloodRed
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                if (isVolumeShortcutEnabled) "ACTIVE" else "SETUP →",
                                color = BloodMoonColors.MoonWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddIdeaDialog && sections.isNotEmpty()) {
        QuickAddIdeaModal(
            sections = sections,
            onDismiss = { showAddIdeaDialog = false },
            onSave = { secId, title, details ->
                onAddIdea(secId, title, details)
                showAddIdeaDialog = false
            }
        )
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    subtitle: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (active) BloodMoonColors.ActiveTileBg else BloodMoonColors.CardSurface
        ),
        border = BorderStroke(
            1.dp,
            if (active) BloodMoonColors.BrightCrimson else BloodMoonColors.BorderCrimson
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) BloodMoonColors.CrimsonGlow else BloodMoonColors.MutedRose,
                modifier = Modifier.size(20.dp)
            )
            Text(
                label,
                color = BloodMoonColors.MoonWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                color = BloodMoonColors.MutedRose,
                fontSize = 9.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QuickAddIdeaModal(
    sections: List<SectionWithCount>,
    onDismiss: () -> Unit,
    onSave: (Long, String, String) -> Unit
) {
    var selectedSecId by remember { mutableLongStateOf(sections.first().id) }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BloodMoonColors.DeepSurface,
        title = { Text("Quick Capture", color = BloodMoonColors.MoonWhite, fontFamily = FontFamily.Serif) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Idea / Project Title") },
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sections, key = { it.id }) { sec ->
                        FilterChip(
                            selected = selectedSecId == sec.id,
                            onClick = { selectedSecId = sec.id },
                            label = { Text(sec.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodMoonColors.BloodRed,
                                selectedLabelColor = BloodMoonColors.MoonWhite
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedSecId, title, details) },
                colors = ButtonDefaults.buttonColors(containerColor = BloodMoonColors.BloodRed)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BloodMoonColors.MutedRose)
            }
        }
    )
}
