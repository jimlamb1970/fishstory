package com.funjim.fishstory.ui.screens.add

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.LureColor
import com.funjim.fishstory.model.LurePhoto
import com.funjim.fishstory.model.LureWithDetails
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.LureColorComposition
import com.funjim.fishstory.ui.utils.PhotoPickerRow
import com.funjim.fishstory.ui.crud.NewColorDialog
import com.funjim.fishstory.ui.selection.LureColorSelectionField
import com.funjim.fishstory.ui.utils.AdvancedColorPickerDialog
import com.funjim.fishstory.ui.utils.StepperField
import com.funjim.fishstory.viewmodels.LureViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLureScreen(
    viewModel: LureViewModel,
    lureId: String? = null,
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val colors by viewModel.lureColors.collectAsState(initial = emptyList())
    val sortedColors = remember(colors) { colors.sortedBy { it.name } }

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    var originalLure by remember { mutableStateOf<LureWithDetails?>(null) }

    // Form State
    var name by remember { mutableStateOf("") }
    var hookCount by remember { mutableIntStateOf(1) }
    var glows by remember { mutableStateOf(false) }
    var photos by remember { mutableStateOf<List<LurePhoto>>(emptyList()) }

    var selectedPrimaryColors by remember { mutableStateOf<List<LureColor>>(emptyList()) }
    var selectedSecondaryColors by remember { mutableStateOf<List<LureColor>>(emptyList()) }
    var selectedGlowColors by remember { mutableStateOf<List<LureColor>>(emptyList()) }

    val hasChanges by remember(
        originalLure, name, hookCount, glows,
        selectedPrimaryColors, selectedSecondaryColors, selectedGlowColors,
        photos
    ) {
        derivedStateOf {
            originalLure?.let { original ->
                name.trim() != original.lure.name ||
                        hookCount != original.lure.hookCount ||
                        glows != original.lure.glows ||
                        selectedPrimaryColors != original.primaryColors ||
                        selectedSecondaryColors != original.secondaryColors ||
                        selectedGlowColors != original.glowColors
            } ?: name.isNotBlank()
        }
    }

    val hasUpdatedPhotos = remember(photos) {
        derivedStateOf {
            originalLure?.let { original ->
                photos != original.photos
            } ?: false
        }
    }

    // Load data if editing
    LaunchedEffect(lureId) {
        if (lureId != null) {
            val lure = viewModel.getLureWithDetails(lureId) // Ensure this exists in your ViewModel
            lure?.let {
                originalLure = it

                name = it.lure.name
                hookCount = it.lure.hookCount
                glows = it.lure.glows

                selectedPrimaryColors = it.primaryColors
                selectedSecondaryColors = it.secondaryColors
                selectedGlowColors = it.glowColors
                photos = it.photos
            }
        }
    }

    // Dropdown/Dialog States
    var showAddColorDialog by remember { mutableStateOf<ColorTarget?>(null) }
    var newColorName by remember { mutableStateOf("") }
    var showColorPickerForNew by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lureId == null) "New Lure" else "Edit Lure") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveLure(
                                lureId = lureId,
                                name = name,
                                hookCount = hookCount,
                                glows = glows,
                                primaryColors = selectedPrimaryColors,
                                secondaryColors = selectedSecondaryColors,
                                glowColors = selectedGlowColors,
                                originalLure = originalLure,
                                currentPhotos = photos,
                                updateLure = hasChanges,
                                updatePhotos = hasUpdatedPhotos.value,
                                onComplete = onNavigateBack
                            )
                        },
                        enabled = name.isNotBlank() && (hasChanges || hasUpdatedPhotos.value)
                    ) {
                        Icon(
                            imageVector = AppIcons.Default.Save,
                            modifier = Modifier.size(28.dp),
                            contentDescription = "Save Lure"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                        .fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            viewModel.saveLure(
                                lureId = lureId,
                                name = name,
                                hookCount = hookCount,
                                glows = glows,
                                primaryColors = selectedPrimaryColors,
                                secondaryColors = selectedSecondaryColors,
                                glowColors = selectedGlowColors,
                                originalLure = originalLure,
                                currentPhotos = photos,
                                updateLure = hasChanges,
                                updatePhotos = hasUpdatedPhotos.value,
                                onComplete = onNavigateBack
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = name.isNotBlank() && (hasChanges || hasUpdatedPhotos.value)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(8.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    if (newName.trimStart().length <= appSettings.length.maxLureNameLength) {
                        name = newName.trimStart()
                    }
                },
                label = { Text("Lure Name") },
                singleLine = true,
                placeholder = { Text("e.g. Rapala Shad Rap") },
                supportingText = {
                    Text(
                        text = "${name.length} / ${appSettings.length.maxLureNameLength}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                StepperField(
                    label = "Hook(s)",
                    value = hookCount.toString(),
                    onValueChange = { count ->
                        hookCount = count.toIntOrNull() ?: 0
                    },
                    onIncrement = {
                        hookCount += 1
                    },
                    onDecrement = {
                        if (hookCount > 1) {
                            hookCount -= 1
                        }
                    },
                    minValue = 1,
                    buttonSize = 32.dp,
                    modifier = Modifier.width(120.dp)
                )
            }

            LureColorSelectionField(
                items = sortedColors,
                selectedItems = selectedPrimaryColors,
                label = "Primary Color",
                onSelected = {
                    selectedPrimaryColors = if (selectedPrimaryColors.contains(it)) {
                        selectedPrimaryColors - it
                    } else {
                        selectedPrimaryColors + it
                    }
                    if (selectedPrimaryColors.isEmpty()) {
                        selectedPrimaryColors = selectedSecondaryColors
                        selectedSecondaryColors = emptyList()
                    }
                },
                onAdd = { showAddColorDialog = ColorTarget.PRIMARY },
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedPrimaryColors.isNotEmpty()) {
                LureColorComposition(
                    primary = selectedPrimaryColors
                )
            }

            if (selectedPrimaryColors.isNotEmpty()) {
                LureColorSelectionField(
                    items = sortedColors,
                    selectedItems = selectedSecondaryColors,
                    label = "Secondary Color",
                    onSelected = {
                        selectedSecondaryColors = if (selectedSecondaryColors.contains(it)) {
                            selectedSecondaryColors - it
                        } else {
                            selectedSecondaryColors + it
                        }
                    },
                    onAdd = { showAddColorDialog = ColorTarget.SECONDARY },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (selectedSecondaryColors.isNotEmpty()) {
                LureColorComposition(
                    secondary = selectedSecondaryColors
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = glows,
                    onCheckedChange = {
                        glows = it
                        if (!glows && selectedGlowColors.isNotEmpty()) {
                            selectedGlowColors = emptyList()
                        }
                    })
                Text("Glows")
            }

            if (glows) {
                LureColorSelectionField(
                    items = sortedColors,
                    selectedItems = selectedGlowColors,
                    label = "Glow Color",
                    onSelected = {
                        selectedGlowColors = if (selectedGlowColors.contains(it)) {
                            selectedGlowColors - it
                        } else {
                            selectedGlowColors + it
                        }
                    },
                    onAdd = { showAddColorDialog = ColorTarget.GLOW },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (selectedGlowColors.isNotEmpty()) {
                LureColorComposition(
                    glows = glows,
                    glow = selectedGlowColors
                )
            }

            PhotoPickerRow(
                photos = photos,
                onPhotoSelected = { uri ->
                    scope.launch {
                        // TODO - see if metadata can be removed
                        val metadata = viewModel.getPhotoMetadata(uri)
                        val exists = photos.find { it.hashcode == metadata.hashcode }
                        if (exists == null) {
                            photos = photos + (LurePhoto(
                                uri = uri.toString(),
                                hashcode = metadata.hashcode,
                                thumbnail = metadata.thumbnail,
                                parentId = ""
                            ))
                        }
                    }
                },
                onPhotoTaken = { uri ->
                    scope.launch {
                        // TODO - get rid of meta data -- not needed
                        val metadata = viewModel.getPhotoMetadata(uri)
                        photos = photos + (LurePhoto(
                            uri = uri.toString(),
                            hashcode = metadata.hashcode,
                            thumbnail = metadata.thumbnail,
                            parentId = ""
                        ))
                    }
                },
                onPhotoDeleted = { photo -> photos = photos.filter { it != photo } },
            )
        }
    }

    // Step 2: Hex picker — reuse AdvancedColorPickerDialog from ManageColorsScreen
    if (showColorPickerForNew) {
        AdvancedColorPickerDialog(
            initialColor = null,
            maxAllowedColors = 4,
            onDismiss = {
                showColorPickerForNew = !showColorPickerForNew
                showAddColorDialog = null
            },
            onConfirm = { hexCode ->
                val newColor = LureColor(name = newColorName, hexCode = hexCode)
                viewModel.addLureColor(newColor) { color ->
                    when (showAddColorDialog) {
                        ColorTarget.PRIMARY -> selectedPrimaryColors = selectedPrimaryColors + color
                        ColorTarget.SECONDARY -> selectedSecondaryColors =
                            selectedSecondaryColors + color

                        ColorTarget.GLOW -> selectedGlowColors = selectedGlowColors + color
                        null -> {}
                    }
                    showColorPickerForNew = !showColorPickerForNew
                    showAddColorDialog = null
                }
            }
        )
    }

    // Step 1: Name dialog — collect the color name, then advance to hex picker
    if (showAddColorDialog != null && !showColorPickerForNew) {
        NewColorDialog(
            maxLength = appSettings.length.maxColorNameLength,
            onConfirm = {
                newColorName = it
                showColorPickerForNew = true
            },
            onDismiss = {
                showAddColorDialog = null
            }
        )
    }
}

private enum class ColorTarget { PRIMARY, SECONDARY, GLOW }