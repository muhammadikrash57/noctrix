package com.noctrix.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctrix.app.ui.theme.BloodMoonColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    statusMessage: String?,
    onClearStatus: () -> Unit,
    onBack: () -> Unit,
    onExportClick: (passphrase: String) -> Unit,
    onImportClick: (passphrase: String, replaceExisting: Boolean) -> Unit
) {
    var passphrase by remember { mutableStateOf("") }
    var replaceExisting by remember { mutableStateOf(false) }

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
                title = { Text("Noctrix Vault", fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = BloodMoonColors.DeepSurface),
                border = BorderStroke(1.dp, BloodMoonColors.BorderCrimson),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "AES-256 Encrypted (.noctrix)",
                        color = BloodMoonColors.CrimsonGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "Export ki hui file completely unreadable hogi. Kisi aur ko kholne par kuch samajh nahi aayega. Doosre phone par Noctrix APK install karke Import karein.",
                        color = BloodMoonColors.MutedRose,
                        fontSize = 13.sp
                    )
                }
            }

            OutlinedTextField(
                value = passphrase,
                onValueChange = {
                    passphrase = it
                    onClearStatus()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Optional Secret PIN / Password") },
                placeholder = { Text("Khali chhodein ya apna PIN rakhein", color = BloodMoonColors.MutedRose) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BloodMoonColors.BrightCrimson,
                    unfocusedBorderColor = BloodMoonColors.BorderCrimson,
                    focusedTextColor = BloodMoonColors.MoonWhite,
                    unfocusedTextColor = BloodMoonColors.MoonWhite
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Import par purana data replace karein",
                    color = BloodMoonColors.MutedRose,
                    fontSize = 13.sp
                )
                Switch(
                    checked = replaceExisting,
                    onCheckedChange = { replaceExisting = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BloodMoonColors.MoonWhite,
                        checkedTrackColor = BloodMoonColors.BloodRed
                    )
                )
            }

            Button(
                onClick = { onExportClick(passphrase) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloodMoonColors.BloodRed)
            ) {
                Text("Export Encrypted .noctrix File", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { onImportClick(passphrase, replaceExisting) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BloodMoonColors.CrimsonGlow)
            ) {
                Text("Import .noctrix File", color = BloodMoonColors.MoonWhite, fontWeight = FontWeight.SemiBold)
            }

            if (statusMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BloodMoonColors.CardSurface),
                    border = BorderStroke(1.dp, BloodMoonColors.BloodRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = statusMessage,
                        color = BloodMoonColors.MoonWhite,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
