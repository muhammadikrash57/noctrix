package com.noctrix.app

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.noctrix.app.service.FloatingCaptureService
import com.noctrix.app.service.VolumeShortcutService
import com.noctrix.app.ui.VaultViewModel
import com.noctrix.app.ui.screens.BackupScreen
import com.noctrix.app.ui.screens.HomeScreen
import com.noctrix.app.ui.screens.LibraryScreen
import com.noctrix.app.ui.screens.SectionDetailScreen
import com.noctrix.app.ui.theme.NoctrixTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private var refreshTick by mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        refreshTick++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        setContent {
            NoctrixTheme {
                val vm: VaultViewModel = viewModel()
                val sections by vm.sections.collectAsState()
                val allIdeas by vm.allIdeas.collectAsState()
                val statusMsg by vm.statusMessage.collectAsState()
                val scope = rememberCoroutineScope()

                var selectedSectionId by remember { mutableStateOf<Long?>(null) }
                var showLibrary by remember { mutableStateOf(false) }
                var showBackup by remember { mutableStateOf(false) }
                var isFloatingEnabled by remember(refreshTick) { mutableStateOf(FloatingCaptureService.isRunning) }

                val hasOverlayPermission = remember(refreshTick) { Settings.canDrawOverlays(this) }
                val isVolumeShortcutEnabled = remember(refreshTick) { isAccessibilityEnabled(this) }

                var pendingPassphrase by remember { mutableStateOf("") }
                var pendingReplace by remember { mutableStateOf(false) }

                val exportLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/octet-stream")
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val encrypted = vm.buildEncryptedBackup(pendingPassphrase)
                            withContext(Dispatchers.IO) {
                                contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(encrypted.toByteArray(Charsets.UTF_8))
                                }
                            }
                            Toast.makeText(this@MainActivity, "Encrypted .noctrix exported!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                val importLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val payload = withContext(Dispatchers.IO) {
                                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                            }
                            vm.restoreEncryptedBackup(payload, pendingPassphrase, pendingReplace)
                        }
                    }
                }

                val activeSection = sections.find { it.id == selectedSectionId }

                when {
                    showBackup -> {
                        BackupScreen(
                            statusMessage = statusMsg,
                            onClearStatus = { vm.clearStatus() },
                            onBack = { showBackup = false },
                            onExportClick = { pass ->
                                pendingPassphrase = pass
                                exportLauncher.launch("noctrix_backup.noctrix")
                            },
                            onImportClick = { pass, replace ->
                                pendingPassphrase = pass
                                pendingReplace = replace
                                importLauncher.launch(arrayOf("*/*"))
                            }
                        )
                    }
                    activeSection != null -> {
                        val ideas by vm.observeIdeasForSection(activeSection.id).collectAsState(initial = emptyList())
                        SectionDetailScreen(
                            section = activeSection,
                            ideas = ideas,
                            onBack = { selectedSectionId = null },
                            onAddIdea = { title, details -> vm.addIdea(activeSection.id, title, details) },
                            onTogglePin = { vm.togglePin(it) },
                            onDeleteIdea = { vm.deleteIdea(it) },
                            onDeleteSection = {
                                vm.deleteSection(activeSection)
                                selectedSectionId = null
                            }
                        )
                    }
                    showLibrary -> {
                        LibraryScreen(
                            sections = sections,
                            onBack = { showLibrary = false },
                            onSelectSection = { selectedSectionId = it.id },
                            onCreateSection = { name, coverId -> vm.addSection(name, coverId) }
                        )
                    }
                    else -> {
                        HomeScreen(
                            sections = sections,
                            allIdeas = allIdeas,
                            isFloatingEnabled = isFloatingEnabled,
                            hasOverlayPermission = hasOverlayPermission,
                            isVolumeShortcutEnabled = isVolumeShortcutEnabled,
                            onToggleFloating = {
                                if (!Settings.canDrawOverlays(this)) {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:$packageName")
                                    )
                                    startActivity(intent)
                                } else if (FloatingCaptureService.isRunning) {
                                    val stopIntent = Intent(this, FloatingCaptureService::class.java).apply {
                                        action = FloatingCaptureService.ACTION_STOP
                                    }
                                    startService(stopIntent)
                                    isFloatingEnabled = false
                                } else {
                                    val startIntent = Intent(this, FloatingCaptureService::class.java)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        startForegroundService(startIntent)
                                    } else {
                                        startService(startIntent)
                                    }
                                    isFloatingEnabled = true
                                }
                            },
                            onOpenVolumeSettings = {
                                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            },
                            onOpenLibrary = { showLibrary = true },
                            onOpenBackup = { showBackup = true },
                            onSelectSection = { selectedSectionId = it.id },
                            onAddIdea = { secId, title, details -> vm.addIdea(secId, title, details) }
                        )
                    }
                }
            }
        }
    }

    private fun isAccessibilityEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabledServices.any {
            it.resolveInfo.serviceInfo.packageName == context.packageName &&
                it.resolveInfo.serviceInfo.name == VolumeShortcutService::class.java.name
        }
    }
}
