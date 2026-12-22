package com.koncetlator.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF62D9E8)
private val Muted = Color(0xFF9AA8BF)

class MainActivity : ComponentActivity() {
    private val importedApps = mutableStateListOf<Pair<String, Uri>>()

    private val exePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@registerForActivityResult
        runCatching {
            contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Windows app"
        importedApps.add(name to uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("koncetlator_profiles", MODE_PRIVATE)
        setContent {
            val profiles = remember {
                mutableStateListOf<String>().apply {
                    addAll(preferences.getStringSet("names", emptySet()) ?: emptySet())
                }
            }
            var showCreateDialog by remember { mutableStateOf(false) }
            var newProfileName by remember { mutableStateOf("") }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan,
                background = Navy,
                surface = Panel,
                onPrimary = Navy,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Spacer(Modifier.height(16.dp))
                            Text("KONCETLATOR", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Windows, dalam genggaman.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text("Pusat kendali aplikasi Windows untuk Android", color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(12.dp))
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = Panel)
                            ) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("LINGKUNGAN WINDOWS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("${profiles.size} profil konfigurasi", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        "Profil menyimpan nama lingkungan. Mesin Wine/Box64 belum dipasang, jadi profil belum dapat menjalankan program Windows.",
                                        color = Muted, fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    Button(onClick = { newProfileName = ""; showCreateDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text("＋  Buat profil container")
                                    }
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("PROFIL CONTAINER", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("${profiles.size} profil", color = Muted, fontSize = 12.sp)
                            }
                        }

                        if (profiles.isEmpty()) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                        Text("Belum ada profil", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Buat profil untuk menyiapkan pengaturan lingkungan Windows.", color = Muted, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            items(profiles, key = { it }) { profile ->
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                                        Text(profile, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Profil tersimpan • runtime belum dipasang", color = Muted, fontSize = 11.sp)
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(onClick = {
                                            profiles.remove(profile)
                                            preferences.edit().putStringSet("names", profiles.toSet()).apply()
                                        }) { Text("Hapus profil") }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("APLIKASI WINDOWS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("${importedApps.size} file", color = Muted, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { exePicker.launch(arrayOf("application/octet-stream", "application/x-msdownload", "*/*")) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("＋  Pilih file EXE") }
                        }

                        if (importedApps.isEmpty()) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                        Text("Belum ada file yang diimpor", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Pilih file .exe untuk menambahkannya ke pustaka. Impor belum berarti file dapat dijalankan.", color = Muted, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            items(importedApps) { app ->
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                        Text(app.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("File berhasil dipilih • runtime belum tersedia", color = Muted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(12.dp))
                            Text("KONCETLATOR • versi 0.2.0 • prototipe", color = Muted, fontSize = 10.sp)
                            Spacer(Modifier.height(18.dp))
                        }
                    }
                }
            }

            if (showCreateDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    title = { Text("Buat profil container") },
                    text = {
                        Column {
                            Text("Nama profil untuk pengaturan lingkungan Windows.", color = Muted, fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = newProfileName,
                                onValueChange = { newProfileName = it },
                                label = { Text("Nama profil") },
                                singleLine = true
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            enabled = newProfileName.isNotBlank() && profiles.none { it.equals(newProfileName.trim(), true) },
                            onClick = {
                                profiles.add(newProfileName.trim())
                                preferences.edit().putStringSet("names", profiles.toSet()).apply()
                                showCreateDialog = false
                            }
                        ) { Text("Simpan") }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = { showCreateDialog = false }) { Text("Batal") }
                    },
                    containerColor = Panel,
                    titleContentColor = Color.White,
                    textContentColor = Color.White
                )
            }
        }
    }
}
