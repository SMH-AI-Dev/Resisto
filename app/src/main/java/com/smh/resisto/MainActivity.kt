package com.smh.resisto

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.smh.resisto.ui.theme.ResistoTheme
import java.io.File
import java.util.Locale
import java.util.UUID

private const val PREFERENCES_NAME = "resisto_preferences"
private const val KEY_THEME_MODE = "theme_mode"
private const val KEY_LANGUAGE = "language"

private enum class ThemeMode { SYSTEM, LIGHT, DARK }
private enum class AppDestination { HOME, RESISTOR_SCANNER, BOARD_ANALYSIS, SETTINGS, ABOUT }

private enum class BoardPhotoKind(val titleRes: Int, val detailRes: Int) {
    OVERVIEW(R.string.board_overview, R.string.board_overview_detail),
    FRONT(R.string.board_front, R.string.board_front_detail),
    BACK(R.string.board_back, R.string.board_back_detail),
    DETAIL(R.string.board_detail, R.string.board_detail_detail)
}

private data class SessionImage(
    val id: String,
    val uri: Uri,
    val sourceRes: Int,
    val categoryRes: Int
)

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = newBase
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "fa") ?: "fa"
        val locale = Locale.forLanguageTag(language)
        val configuration = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val initialLanguage = preferences.getString(KEY_LANGUAGE, "fa") ?: "fa"
        val initialTheme = runCatching {
            ThemeMode.valueOf(preferences.getString(KEY_THEME_MODE, "SYSTEM") ?: "SYSTEM")
        }.getOrDefault(ThemeMode.SYSTEM)

        setContent {
            var themeMode by remember { mutableStateOf(initialTheme) }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            ResistoTheme(darkTheme = darkTheme) {
                ResistoApp(
                    themeMode = themeMode,
                    language = initialLanguage,
                    onThemeModeChanged = { selected ->
                        themeMode = selected
                        preferences.edit().putString(KEY_THEME_MODE, selected.name).apply()
                    },
                    onLanguageChanged = { language ->
                        preferences.edit().putString(KEY_LANGUAGE, language).apply()
                        recreate()
                    },
                    createCaptureUri = { createCaptureUri() }
                )
            }
        }
    }

    private fun createCaptureUri(): Uri {
        val directory = File(cacheDir, "captures").apply { mkdirs() }
        val file = File.createTempFile("resisto_capture_", ".jpg", directory)
        return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    }
}

@Composable
private fun ResistoApp(
    themeMode: ThemeMode,
    language: String,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onLanguageChanged: (String) -> Unit,
    createCaptureUri: () -> Uri
) {
    var destination by remember { mutableStateOf(AppDestination.HOME) }
    val resistorImages = remember { mutableStateListOf<SessionImage>() }
    val boardImages = remember { mutableStateListOf<SessionImage>() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (destination) {
            AppDestination.HOME -> HomeScreen(
                resistorImages.size,
                boardImages.size,
                onOpenScanner = { destination = AppDestination.RESISTOR_SCANNER },
                onOpenBoard = { destination = AppDestination.BOARD_ANALYSIS },
                onOpenSettings = { destination = AppDestination.SETTINGS },
                onOpenAbout = { destination = AppDestination.ABOUT }
            )
            AppDestination.RESISTOR_SCANNER -> ResistorScannerScreen(
                resistorImages, createCaptureUri
            ) { destination = AppDestination.HOME }
            AppDestination.BOARD_ANALYSIS -> BoardAnalysisScreen(
                boardImages, createCaptureUri
            ) { destination = AppDestination.HOME }
            AppDestination.SETTINGS -> SettingsScreen(
                themeMode = themeMode,
                language = language,
                onThemeModeChanged = onThemeModeChanged,
                onLanguageChanged = onLanguageChanged,
                onBack = { destination = AppDestination.HOME }
            )
            AppDestination.ABOUT -> AboutScreen(onBack = { destination = AppDestination.HOME })
        }
    }
}

@Composable
private fun HomeScreen(
    resistorImageCount: Int,
    boardImageCount: Int,
    onOpenScanner: () -> Unit,
    onOpenBoard: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onOpenAbout) { Text(stringResource(R.string.about)) }
            TextButton(onClick = onOpenSettings) { Text(stringResource(R.string.settings)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                "RESISTO",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.home_tagline),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.home_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        WorkflowCard(
            number = "01",
            title = stringResource(R.string.resistor_scanner),
            description = stringResource(R.string.resistor_scanner_description),
            countLabel = stringResource(
                if (resistorImageCount == 0) R.string.no_resistor_images else R.string.resistor_image_count,
                resistorImageCount
            ),
            onClick = onOpenScanner
        )
        WorkflowCard(
            number = "02",
            title = stringResource(R.string.board_analysis),
            description = stringResource(R.string.board_analysis_description),
            countLabel = stringResource(
                if (boardImageCount == 0) R.string.no_board_images else R.string.board_image_count,
                boardImageCount
            ),
            onClick = onOpenBoard
        )
        Spacer(Modifier.padding(top = 4.dp))
        Text(
            stringResource(R.string.home_privacy_line),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            stringResource(R.string.home_build_status),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WorkflowCard(
    number: String,
    title: String,
    description: String,
    countLabel: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.clip(CircleShape), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        number,
                        Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(countLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.open_workspace),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ResistorScannerScreen(
    images: MutableList<SessionImage>,
    createCaptureUri: () -> Uri,
    onBack: () -> Unit
) {
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        if (saved && uri != null) images.add(newSessionImage(uri, R.string.source_camera, R.string.resistor_scan))
        pendingCapture = null
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        uris.forEach { images.add(newSessionImage(it, R.string.source_gallery, R.string.resistor_scan)) }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            stringResource(R.string.resistor_scanner),
            stringResource(R.string.resistor_scanner_subtitle),
            onBack
        )
        IntakeCard(
            stringResource(R.string.add_resistor_photos),
            stringResource(R.string.add_resistor_photos_description),
            onCamera = {
                val uri = createCaptureUri()
                pendingCapture = uri
                camera.launch(uri)
            },
            onGallery = {
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )
        SessionSummary(images.size, stringResource(R.string.resistor_images_added))
        ImageSessionList(
            images,
            stringResource(R.string.no_resistor_photos_title),
            stringResource(R.string.no_resistor_photos_body)
        )
        Text(
            stringResource(R.string.recognition_not_connected),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BoardAnalysisScreen(
    images: MutableList<SessionImage>,
    createCaptureUri: () -> Uri,
    onBack: () -> Unit
) {
    var selectedKind by remember { mutableStateOf(BoardPhotoKind.OVERVIEW) }
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        if (saved && uri != null) {
            images.add(newSessionImage(uri, R.string.source_camera, selectedKind.titleRes))
        }
        pendingCapture = null
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
        uris.forEach { images.add(newSessionImage(it, R.string.source_gallery, selectedKind.titleRes)) }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            stringResource(R.string.board_analysis),
            stringResource(R.string.board_analysis_subtitle),
            onBack
        )
        Text(
            stringResource(R.string.photo_category),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            BoardPhotoKind.entries.forEach { kind ->
                if (selectedKind == kind) {
                    Button(onClick = { selectedKind = kind }) {
                        Text(stringResource(kind.titleRes), style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    OutlinedButton(onClick = { selectedKind = kind }) {
                        Text(stringResource(kind.titleRes), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Text(stringResource(selectedKind.detailRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        IntakeCard(
            stringResource(R.string.add_board_photos),
            stringResource(R.string.add_board_photos_description),
            onCamera = {
                val uri = createCaptureUri()
                pendingCapture = uri
                camera.launch(uri)
            },
            onGallery = {
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )
        SessionSummary(images.size, stringResource(R.string.board_images_in_session))
        ImageSessionList(
            images,
            stringResource(R.string.empty_board_title),
            stringResource(R.string.empty_board_body)
        )
        Text(
            stringResource(R.string.board_recognition_not_connected),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    language: String,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onLanguageChanged: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeader(stringResource(R.string.settings), stringResource(R.string.settings_subtitle), onBack)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                ThemeOption(stringResource(R.string.theme_system), themeMode == ThemeMode.SYSTEM) { onThemeModeChanged(ThemeMode.SYSTEM) }
                ThemeOption(stringResource(R.string.theme_light), themeMode == ThemeMode.LIGHT) { onThemeModeChanged(ThemeMode.LIGHT) }
                ThemeOption(stringResource(R.string.theme_dark), themeMode == ThemeMode.DARK) { onThemeModeChanged(ThemeMode.DARK) }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                ThemeOption(stringResource(R.string.language_english), language == "en") { onLanguageChanged("en") }
                ThemeOption(stringResource(R.string.language_persian), language == "fa") { onLanguageChanged("fa") }
                Text(
                    stringResource(R.string.language_restart_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            stringResource(R.string.settings_local_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        TextButton(onClick = onSelect) { Text(label) }
    }
}

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(stringResource(R.string.about), stringResource(R.string.about_subtitle), onBack)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("RESISTO", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.about_description), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.about_capabilities_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.about_capabilities), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.about_privacy_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.about_privacy), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.developed_by), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Seyed Mehdi Hosseini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.developer_role), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(stringResource(R.string.app_version), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.home_back)) }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IntakeCard(title: String, description: String, onCamera: () -> Unit, onGallery: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onCamera, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.camera)) }
                OutlinedButton(onClick = onGallery, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.gallery)) }
            }
        }
    }
}

@Composable
private fun SessionSummary(count: Int, suffix: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.session), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text("$count $suffix", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ImageSessionList(images: MutableList<SessionImage>, emptyTitle: String, emptyBody: String) {
    val animationsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    AnimatedVisibility(
        visible = images.isEmpty(),
        enter = if (animationsEnabled) fadeIn() else EnterTransition.None,
        exit = if (animationsEnabled) fadeOut() else ExitTransition.None
    ) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(emptyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(emptyBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (images.isNotEmpty()) {
        LazyColumn(
            Modifier.fillMaxWidth().heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(images, key = { it.id }) { image ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                stringResource(R.string.image_label),
                                Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(stringResource(image.categoryRes), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                stringResource(R.string.added_from, stringResource(image.sourceRes)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { images.remove(image) }) { Text(stringResource(R.string.remove)) }
                    }
                }
            }
        }
    }
}

private fun newSessionImage(uri: Uri, sourceRes: Int, categoryRes: Int) =
    SessionImage(UUID.randomUUID().toString(), uri, sourceRes, categoryRes)
