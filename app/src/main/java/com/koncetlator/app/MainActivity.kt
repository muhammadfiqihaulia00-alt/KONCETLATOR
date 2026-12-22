package com.koncetlator.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
        contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Windows app"
        importedApps.add(name to uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan,
                background = Navy,
                surface = Panel,
                onPrimary = Navy,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
                    Column(modifier = Modifier.fillMaxSize().padding(22.dp)) {
                        Text("KONCETLATOR", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Windows, dalam genggaman.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Pusat kendali aplikasi Windows untuk Android", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(24.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Panel)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text("LINGKUNGAN UTAMA", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(10.dp))
                                Text("Belum ada container", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(5.dp))
                                Text("Runtime Windows belum terpasang. Buat fondasi container pada tahap berikutnya.", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { },
                                    enabled = false,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFF26354B))
                                ) {
                                    Text("Buat container • segera hadir")
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("APLIKASI WINDOWS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("${importedApps.size} file", color = Muted, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { exePicker.launch(arrayOf("application/octet-stream", "application/x-msdownload", "*/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("＋  Pilih file EXE")
                        }
                        Spacer(Modifier.height(10.dp))
                        if (importedApps.isEmpty()) {
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                                    Text("Belum ada file yang diimpor", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Pilih file .exe untuk menambahkannya ke pustaka. Impor belum berarti file dapat dijalankan.", color = Muted, fontSize = 12.sp)
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(importedApps) { app ->
                                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                            Text(app.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text("File berhasil diimpor • runtime belum tersedia", color = Muted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("KONCETLATOR  •  versi 0.1.0  •  prototipe awal", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
