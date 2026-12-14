package com.smh.resisto

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.smh.resisto.ui.theme.ResistoTheme
import java.io.File
import java.util.UUID

private enum class AppDestination { HOME, RESISTOR_SCANNER, BOARD_ANALYSIS }
private enum class BoardPhotoKind(val title: String, val detail: String) {
    OVERVIEW("Overview", "Whole board"),
    FRONT("Front", "Front side"),
    BACK("Back", "Back side"),
    DETAIL("Detail", "Close-up")
}
private data class SessionImage(val id: String, val uri: Uri, val source: String, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ResistoTheme { ResistoApp(createCaptureUri = { createCaptureUri() }) } }
    }

    private fun createCaptureUri(): Uri {
        val directory = File(cacheDir, "captures").apply { mkdirs() }
        val file = File.createTempFile("resisto_capture_", ".jpg", directory)
        return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    }
}

@Composable
private fun ResistoApp(createCaptureUri: () -> Uri) {
    var destination by remember { mutableStateOf(AppDestination.HOME) }
    val resistorImages = remember { mutableStateListOf<SessionImage>() }
    val boardImages = remember { mutableStateListOf<SessionImage>() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (destination) {
            AppDestination.HOME -> HomeScreen(
                resistorImages.size, boardImages.size,
                { destination = AppDestination.RESISTOR_SCANNER },
                { destination = AppDestination.BOARD_ANALYSIS }
            )
            AppDestination.RESISTOR_SCANNER -> ResistorScannerScreen(resistorImages, createCaptureUri) { destination = AppDestination.HOME }
            AppDestination.BOARD_ANALYSIS -> BoardAnalysisScreen(boardImages, createCaptureUri) { destination = AppDestination.HOME }
        }
    }
}

@Composable
private fun HomeScreen(resistorImageCount: Int, boardImageCount: Int, onOpenScanner: () -> Unit, onOpenBoard: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 26.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("RESISTO", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Electronics, understood.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("A focused workbench for resistor identification and PCB investigation.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        WorkflowCard("01", "Resistor Scanner", "Capture or import a photo containing one or several loose resistors. Each scan stays in its own workspace.", if (resistorImageCount == 0) "No images in this session" else "$resistorImageCount image(s) in this session", onOpenScanner)
        WorkflowCard("02", "Board & Component Analysis", "Build a multi-photo board session with overview, front, back and close-up images.", if (boardImageCount == 0) "No board images in this session" else "$boardImageCount board image(s) in this session", onOpenBoard)
        Spacer(Modifier.weight(1f))
        Text("LOCAL-FIRST  •  PRIVATE IMAGE HANDLING  •  ENGINEERING TOOLS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Image intake is available now. Component recognition is being built and verified separately.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WorkflowCard(number: String, title: String, description: String, countLabel: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), elevation = CardDefaults.cardElevation(0.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.clip(CircleShape), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(number, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(countLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("OPEN WORKSPACE  →", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ResistorScannerScreen(images: MutableList<SessionImage>, createCaptureUri: () -> Uri, onBack: () -> Unit) {
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        if (saved && uri != null) images.add(SessionImage(UUID.randomUUID().toString(), uri, "Camera", "Resistor scan"))
        pendingCapture = null
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        uris.forEach { images.add(SessionImage(UUID.randomUUID().toString(), it, "Gallery", "Resistor scan")) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Resistor Scanner", "Independent image intake for loose resistors.", onBack)
        IntakeCard("Add resistor photos", "Take a new photo or select existing images. You can add multiple images to this scan session.", {
            val uri = createCaptureUri(); pendingCapture = uri; camera.launch(uri)
        }, { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })
        SessionSummary(images.size, "resistor image(s) added")
        ImageSessionList(images, "No resistor photos yet", "Use Camera or Gallery above. Imperfect framing will not block image intake.")
        Text("Recognition status: image intake only. Resistor detection and value decoding are not connected yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BoardAnalysisScreen(images: MutableList<SessionImage>, createCaptureUri: () -> Uri, onBack: () -> Unit) {
    var selectedKind by remember { mutableStateOf(BoardPhotoKind.OVERVIEW) }
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        if (saved && uri != null) images.add(SessionImage(uri.toString(), uri, "Camera", selectedKind.title))
        pendingCapture = null
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
        uris.forEach { images.add(SessionImage(it.toString(), it, "Gallery", selectedKind.title)) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeader("Board Analysis", "A separate multi-image session for PCB investigation.", onBack)
        Text("PHOTO CATEGORY", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            BoardPhotoKind.entries.forEach { kind ->
                if (selectedKind == kind) Button(onClick = { selectedKind = kind }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) { Text(kind.title, style = MaterialTheme.typography.labelMedium) }
                else OutlinedButton(onClick = { selectedKind = kind }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) { Text(kind.title, style = MaterialTheme.typography.labelMedium) }
            }
        }
        Text(selectedKind.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        IntakeCard("Add board photos", "Capture or import images for the selected category. Repeat for overview, front, back and detail views.", {
            val uri = createCaptureUri(); pendingCapture = uri; camera.launch(uri)
        }, { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })
        SessionSummary(images.size, "board image(s) in this session")
        ImageSessionList(images, "Your board session is empty", "Start with an overview, then add front/back and detail images. You can keep building this session.")
        Text("Board matching and component mapping are not active yet. No board identity or component value will be guessed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(onClick = onBack) { Text("←  HOME") }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IntakeCard(title: String, description: String, onCamera: () -> Unit, onGallery: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onCamera, modifier = Modifier.weight(1f)) { Text("Camera") }
                OutlinedButton(onClick = onGallery, modifier = Modifier.weight(1f)) { Text("Gallery") }
            }
        }
    }
}

@Composable
private fun SessionSummary(count: Int, suffix: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("SESSION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text("$count $suffix", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ImageSessionList(images: MutableList<SessionImage>, emptyTitle: String, emptyBody: String) {
    AnimatedVisibility(visible = images.isEmpty(), enter = fadeIn(), exit = fadeOut()) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(emptyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(emptyBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (images.isNotEmpty()) {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(images, key = { it.id }) { image ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                            Text("IMG", Modifier.padding(horizontal = 10.dp, vertical = 9.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(image.category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Added from ${image.source}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { images.remove(image) }) { Text("Remove") }
                    }
                }
            }
        }
    }
}
