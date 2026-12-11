package com.funjim.fishstory.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.ui.theme.themeMap
import com.funjim.fishstory.ui.selection.ThemeSelectionField
import com.funjim.fishstory.viewmodels.ImportResolution
import com.funjim.fishstory.viewmodels.ImportConflict
import com.funjim.fishstory.viewmodels.ImportViewModel
import com.funjim.fishstory.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    importViewModel: ImportViewModel,
    onThemeChange: (String) -> Unit,
    navigateToManageColors: () -> Unit,
    navigateToManageSkyConditions: () -> Unit,
    navigateToManageWaterClarity: () -> Unit,
    navigateBack: () -> Unit
) {
    val context = LocalContext.current
    val hostState = remember { SnackbarHostState() }

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val conflict = importViewModel.currentConflict

    val isExporting = importViewModel.isExporting
    val isImporting = importViewModel.isImporting

    var includePhotos by remember { mutableStateOf(true) }
    var showExportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        importViewModel.snackBarMessage.collect { message ->
            hostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        importViewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = (isExporting || isImporting)) {
        // Do nothing when back is pressed, preventing navigation away
    }

    val backupFileLauncher: ActivityResultLauncher<String> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            importViewModel.exportFullDatabase(context, uri, includePhotos)
        }
    }
    val restoreFileLauncher: ActivityResultLauncher<Array<String>> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            importViewModel.importFullDatabase(context, uri)
        }
    }

    val pickEventFileLauncher: ActivityResultLauncher<Array<String>> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            importViewModel.importEvent(context, uri)
        }
    }

    val pickTripFileLauncher: ActivityResultLauncher<Array<String>> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            importViewModel.importTrip(context, uri)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = hostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    showExportDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Backup Database")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    restoreFileLauncher.launch(arrayOf("application/json"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore Database")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    pickEventFileLauncher.launch(arrayOf("application/json"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Import Event")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    pickTripFileLauncher.launch(arrayOf("application/json"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Import Trip")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navigateToManageColors() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage Colors")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navigateToManageSkyConditions() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage Sky Conditions")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navigateToManageWaterClarity() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage Water Clarity")
            }

            Spacer(modifier = Modifier.height(16.dp))
            ThemeSelectionField(
                items = themeMap,
                selectedItem = appSettings.display.colorTheme,
                label = "Theme",
                modifier = Modifier.fillMaxWidth(),
                onSelected = { theme ->
                    onThemeChange(theme)
                    viewModel.updateTheme(theme)
                },
                onClear = {
                    onThemeChange("App Default")
                    viewModel.updateTheme("App Default")
                }
            )
        }

        if (isExporting || isImporting) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = false) {},
                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            if (isImporting)
                                Text("Importing database, please wait...")
                            else
                                Text("Exporting database, please wait...")
                        }
                    }
                }
            }
        }
    }

    when (conflict) {
        is ImportConflict.ExistingEvent -> {
            var selectedOption by remember { mutableIntStateOf(2) }

            val options = listOf(
                "Do not import this event",
                "Merge with the existing event",
                "Replace the existing event"
            )

            AlertDialog(
                onDismissRequest = {
                    conflict.onResolve(ImportResolution.SKIP)
                },
                title = {
                    Text(
                        text = "Event Already Exists",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = """The event '${conflict.eventName}' already exists.
                            |
                            |How would you like to proceed with the import?""".trimMargin(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        options.forEachIndexed { index, optionText ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedOption = index }
                            ) {
                                RadioButton(
                                    selected = (selectedOption == index),
                                    onClick = { selectedOption = index }
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            when (selectedOption) {
                                0 -> {
                                    conflict.onResolve(ImportResolution.SKIP)
                                }
                                1 -> {
                                    conflict.onResolve(ImportResolution.MERGE)
                                }
                                2 -> {
                                    conflict.onResolve(ImportResolution.REPLACE)
                                }
                            }
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { conflict.onResolve(ImportResolution.SKIP) }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        is ImportConflict.ExistingTrip -> {
            var selectedOption by remember { mutableIntStateOf(2) }

            val options = listOf(
                "Do not import this trip",
                "Merge with the existing trip",
                "Replace the existing trip"
            )

            AlertDialog(
                onDismissRequest = {
                    conflict.onResolve(ImportResolution.SKIP)
                },
                title = {
                    Text(
                        text = "Trip Already Exists",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = """The event '${conflict.tripName}' already exists.
                            |
                            |How would you like to proceed with the import?""".trimMargin(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        options.forEachIndexed { index, optionText ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedOption = index }
                            ) {
                                RadioButton(
                                    selected = (selectedOption == index),
                                    onClick = { selectedOption = index }
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            when (selectedOption) {
                                0 -> {
                                    conflict.onResolve(ImportResolution.SKIP)
                                }
                                1 -> {
                                    conflict.onResolve(ImportResolution.MERGE)
                                }
                                2 -> {
                                    conflict.onResolve(ImportResolution.REPLACE)
                                }
                            }
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { conflict.onResolve(ImportResolution.SKIP) }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        is ImportConflict.RestorePhotos -> {
            var includePhotos by remember { mutableStateOf(true) }

            AlertDialog(
                onDismissRequest = {
                    conflict.onResolve(true)
                },
                title = {
                    Text(
                        text = "Restore Photo Thumbnails",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "This backup file contains ${conflict.photoCount} photo thumbnails. Would you like to include them in the restore?",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { includePhotos = !includePhotos }
                        ) {
                            Checkbox(
                                checked = includePhotos,
                                onCheckedChange = { includePhotos = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Include photo thumbnails in restore",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            conflict.onResolve(includePhotos)
                        }
                    ) {
                        Text("Continue")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            conflict.onResolve(false)
                        }
                    ) {
                        Text("Skip Photos")
                    }
                }
            )
        }
        else -> { /* No-op or handle other conflicts */ }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = {
                showExportDialog = !showExportDialog
            },
            title = { Text("Backup Options") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Would you like to include photo thumbnails in this backup file?",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includePhotos = !includePhotos }
                    ) {
                        Checkbox(
                            checked = includePhotos,
                            onCheckedChange = { includePhotos = it }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Include photo thumbnails",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportDialog = !showExportDialog
                        // Step 3: User confirmed options, NOW launch the system file picker
                        backupFileLauncher.launch("fishstory-export-v1.json")
                    }
                ) {
                    Text("Backup")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExportDialog = !showExportDialog
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
