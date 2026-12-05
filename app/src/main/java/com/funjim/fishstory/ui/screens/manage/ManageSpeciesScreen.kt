package com.funjim.fishstory.ui.screens.manage

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.Species
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.FishCaughtItem
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.crud.NewSpeciesDialog
import com.funjim.fishstory.ui.crud.EditSpeciesDialog
import com.funjim.fishstory.ui.utils.VerticalScrollToItemBar
import com.funjim.fishstory.ui.utils.getCardBorderColor
import com.funjim.fishstory.ui.utils.getCardColor
import com.funjim.fishstory.ui.utils.getOnCardSecondaryColor
import com.funjim.fishstory.viewmodels.FishViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageSpeciesScreen(
    viewModel: FishViewModel,
    navigateToFishList: (String, Boolean) -> Unit,
    navigateBack: () -> Unit
) {
    val context = LocalContext.current

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val verbose = appSettings.display.verboseCards

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val speciesSummaries by viewModel.speciesSummaries.collectAsStateWithLifecycle(initialValue = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var speciesToDelete by remember { mutableStateOf<Species?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var speciesToEdit by remember { mutableStateOf<Species?>(null) }

    var currentSpeciesForPhoto by remember { mutableStateOf<Species?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val species = currentSpeciesForPhoto
        if (uri != null && species != null) {
            // TODO -- add ability to crop directly
            viewModel.updateSpeciesThumbnail(species.id, uri)
        }
        currentSpeciesForPhoto = null
    }

    val filteredSpecies = remember(searchQuery, speciesSummaries) {
        speciesSummaries.filter {
            it.species.name.contains(searchQuery, ignoreCase = true)
        }.sortedBy { it.species.name }
    }

    val showAddButton = searchQuery.isNotBlank() &&
            speciesSummaries.none { it.species.name.equals(searchQuery.trim(), ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Species")
                        val total = speciesSummaries.size
                        BadgeCount(
                            count = total,
                            badgeColor = MaterialTheme.colorScheme.onPrimary,
                            textColor = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.Species,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp, y = 4.dp) // Adjust offset to position on the edge
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Species",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { queryString ->
                    if (queryString.trimStart().length <= appSettings.length.maxSpeciesNameLength) {
                        searchQuery = queryString.trimStart()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                placeholder = { Text("Search or add new species ...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (showAddButton) {
                        IconButton(onClick = {
                            viewModel.addSpecies(Species(name = searchQuery.trim())) {
                                // Nothing to do on success
                            }
                            searchQuery = ""
                        }) {
                            Icon(
                                Icons.Default.AddCircle,
                                contentDescription = "Add Species",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "${searchQuery.length} / ${appSettings.length.maxSpeciesNameLength}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                shape = RoundedCornerShape(12.dp)
            )

            val listState = rememberLazyListState()

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val filteredSize = filteredSpecies.size
                    itemsIndexed(
                        filteredSpecies,
                        key = { _, s -> s.species.id }) { index, summary ->
                        val species = summary.species
                        val thumbnail by viewModel.speciesThumbnail(species.id)
                            .collectAsStateWithLifecycle(initialValue = null)

                        var menuExpanded by remember { mutableStateOf(false) }
                        var thumbnailMenuExpanded by remember { mutableStateOf(false) }

                        val preventDelete = summary.fishCaught > 0 || summary.fishKept > 0

                        val backgroundColor = getCardColor(index, filteredSize)
                        val borderColor = getCardBorderColor(index, filteredSize)

                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .border(
                                    width = 1.dp,
                                    color = borderColor,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clip(MaterialTheme.shapes.medium)
                                .combinedClickable(
                                    onClick = { /* do nothing */ },
                                    onLongClick = { menuExpanded = true }
                                ),
                            leadingContent = {
                                // Wrapped in a Box with combinedClickable for long-press registration
                                Box(
                                    modifier = Modifier.combinedClickable(
                                        onClick = { /* Do nothing */ },
                                        onLongClick = {
                                            currentSpeciesForPhoto = species
                                            thumbnailMenuExpanded = true
                                        }
                                    )
                                ) {
                                    ThumbnailBox(
                                        thumbnail = thumbnail,
                                        modifier = Modifier.size(48.dp),
                                        imageVector = AppIcons.Default.Species
                                    )
                                    DropdownMenu(
                                        expanded = thumbnailMenuExpanded,
                                        onDismissRequest = { thumbnailMenuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                if (thumbnail != null) Text("Update Thumbnail")
                                                else Text("Select Thumbnail")
                                            },
                                            onClick = {
                                                currentSpeciesForPhoto = species
                                                thumbnailMenuExpanded = false
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.AddAPhoto,
                                                    contentDescription = "Set Thumbnail"
                                                )
                                            }
                                        )
                                        if (thumbnail != null) {
                                            DropdownMenuItem(
                                                text = { Text("Reset Thumbnail") },
                                                onClick = {
                                                    thumbnailMenuExpanded = false
                                                    // Save out a null reference to clear
                                                    viewModel.deleteSpeciesThumbnail(species.id)
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.HideImage,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            },
                            headlineContent = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(species.name)
                                    if (summary.fishCaught > 0) {
                                        FishCaughtItem(
                                            icon = AppIcons.Default.LeapingFishWithFins,
                                            caughtCount = summary.fishCaught,
                                            keptCount = summary.fishKept,
                                            extraText = if (verbose) "fish" else "",
                                            onClick = {
                                                navigateToFishList(
                                                    summary.species.id,
                                                    false
                                                )
                                            },
                                            contentColor = getOnCardSecondaryColor()
                                        )
                                    }
                                    if (summary.targetFishCaught > 0) {
                                        FishCaughtItem(
                                            icon = AppIcons.Default.TargetFish,
                                            caughtCount = summary.targetFishCaught,
                                            keptCount = summary.targetFishKept,
                                            extraText = if (verbose) "target fish" else "",
                                            onClick = {
                                                navigateToFishList(
                                                    summary.species.id,
                                                    true
                                                )
                                            },
                                            contentColor = getOnCardSecondaryColor()
                                        )
                                    }
                                }
                            },
                            supportingContent = {
                            },
                            trailingContent = {
                                Box(modifier = Modifier.size(24.dp)) {
                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "Options"
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Rename") },
                                            onClick = {
                                                menuExpanded = false
                                                speciesToEdit = species
                                                showEditDialog = true
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = null
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                if (thumbnail != null) Text("Update Thumbnail")
                                                else Text("Select Thumbnail")
                                            },
                                            onClick = {
                                                currentSpeciesForPhoto = species
                                                menuExpanded = false
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.AddAPhoto,
                                                    contentDescription = "Set Thumbnail"
                                                )
                                            }
                                        )
                                        if (thumbnail != null) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text("Reset Thumbnail")
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    // Save out a null reference to clear
                                                    viewModel.deleteSpeciesThumbnail(species.id)
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.HideImage,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("Delete") },
                                            onClick = {
                                                menuExpanded = false
                                                if (preventDelete) {
                                                    Toast.makeText(
                                                        context,
                                                        "Unable to delete species. There are fish associated with it.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    speciesToDelete = species
                                                    showDeleteDialog = true
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete Species",
                                                    tint =
                                                        if (!preventDelete) MaterialTheme.colorScheme.error
                                                        else MaterialTheme.colorScheme.error.copy(alpha = 0.38f)
                                                )
                                            }
                                        )
                                    }
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = backgroundColor)
                        )
                    }
                }

                VerticalScrollToItemBar(
                    state = listState,
                    imageVector = AppIcons.Default.Species,
                    onToggleAlignment = {
                        viewModel.updateScrollbarOnLeft()
                    },
                    modifier = Modifier
                        .align(if (appSettings.display.scrollbarOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp, horizontal = 0.dp)
                )
            }
        }
    }

    if (showDeleteDialog) {
        speciesToDelete?.let { species ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = !showDeleteDialog },
                title = { Text("Delete Species?") },
                text = {
                    Text(
                        """Are you sure you want to delete '${species.name}'?

This cannot be undone."""
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteSpecies(species)
                            showDeleteDialog = !showDeleteDialog
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = !showDeleteDialog }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

    if (showAddDialog) {
        NewSpeciesDialog(
            maxLength = appSettings.length.maxSpeciesNameLength,
            onDismiss = {
                showAddDialog = !showAddDialog
            },
            onConfirm = { name ->
                viewModel.addSpecies(Species(name = name)) {
                    showAddDialog = !showAddDialog
                }
            }
        )
    }

    // EDIT DIALOG
    if (showEditDialog) {
        speciesToEdit?.let { species ->
            EditSpeciesDialog(
                item = species,
                maxLength = appSettings.length.maxSpeciesNameLength,
                onDismiss = { showEditDialog = !showEditDialog },
                onConfirm = { item ->
                    viewModel.updateSpecies(item) {
                        showEditDialog = !showEditDialog
                    }
                }
            )
        }
    }
}