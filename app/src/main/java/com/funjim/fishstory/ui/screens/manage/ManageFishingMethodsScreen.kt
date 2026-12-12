package com.funjim.fishstory.ui.screens.manage

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.funjim.fishstory.model.FishingMethod
import com.funjim.fishstory.model.FishingMethodSummary
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.FishCaughtItem
import com.funjim.fishstory.ui.utils.getCardBorderColor
import com.funjim.fishstory.ui.utils.getCardColor
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.crud.NewFishingMethodDialog
import com.funjim.fishstory.ui.crud.EditFishingMethodDialog
import com.funjim.fishstory.ui.utils.getOnCardSecondaryColor
import com.funjim.fishstory.viewmodels.FishingMethodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageFishingMethodsScreen(
    viewModel: FishingMethodViewModel,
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

    val allItems by viewModel.fishingMethodSummaries.collectAsStateWithLifecycle(initialValue = emptyList())
    var addItem by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf< FishingMethodSummary?>(null) }

    var showEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<FishingMethod?>(null) }

    var currentItemForPhoto by remember { mutableStateOf<FishingMethod?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val item = currentItemForPhoto
        if (uri != null && item != null) {
            viewModel.updateFishingMethodThumbnail(item.id, uri)
        }
        currentItemForPhoto = null
    }

    val filteredItems = remember(searchQuery, allItems) {
        allItems.filter {
            it.fishingMethod.name.contains(searchQuery, ignoreCase = true)
        }.sortedBy { it.fishingMethod.name }
    }

    val showAddButton = searchQuery.isNotBlank() &&
                allItems.none { it.fishingMethod.name.equals(searchQuery.trim(), ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Fishing Methods")
                        val total = allItems.size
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
                    IconButton(onClick = { addItem = true }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.FishingRod,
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
                                    contentDescription = "Add Fishing Method",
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
                    if (queryString.trimStart().length <= appSettings.length.maxFishingMethodNameLength) {
                        searchQuery = queryString.trimStart()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                placeholder = { Text("Search or add new fishing method ...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (showAddButton) {
                        IconButton(onClick = {
                            viewModel.addFishingMethod(FishingMethod(name = searchQuery.trim())) {
                                // Do nothing on success
                            }
                            searchQuery = ""
                        }) {
                            Icon(
                                Icons.Default.AddCircle,
                                contentDescription = "Add Fishing Method",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "${searchQuery.length} / ${appSettings.length.maxFishingMethodNameLength}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                shape = RoundedCornerShape(12.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                val filteredSize = filteredItems.size
                itemsIndexed(filteredItems, key = { _, s -> s.fishingMethod.id }) { index, item ->
                    val thumbnail by viewModel.fishingMethodThumbnail(item.fishingMethod.id).collectAsStateWithLifecycle(initialValue = null)

                    var menuExpanded by remember { mutableStateOf(false) }
                    var thumbnailMenuExpanded by remember { mutableStateOf(false) }

                    val preventDelete = (item.fishCaught > 0 || item.fishKept > 0) &&
                            (appSettings.fish.preserveFishArtifacts)

                    val backgroundColor = getCardColor(index, filteredSize)
                    val borderColor = getCardBorderColor(index, filteredSize)

                    ListItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = MaterialTheme.shapes.medium)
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
                                        currentItemForPhoto = item.fishingMethod
                                        thumbnailMenuExpanded = true
                                    }
                                )
                            ) {
                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.FishingRod,
                                    modifier = Modifier.size(48.dp)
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
                                            currentItemForPhoto = item.fishingMethod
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
                                                viewModel.deleteFishingMethodThumbnail(item.fishingMethod.id)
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
                                Text(item.fishingMethod.name)
                                if (item.fishCaught > 0) {
                                    FishCaughtItem(
                                        icon = AppIcons.Default.LeapingFishWithFins,
                                        caughtCount = item.fishCaught,
                                        keptCount = item.fishKept,
                                        extraText = if (verbose) "fish" else "",
                                        onClick = null,
                                        contentColor = getOnCardSecondaryColor()
                                    )
                                }
                                if (item.targetFishCaught > 0) {
                                    FishCaughtItem(
                                        icon = AppIcons.Default.TargetFish,
                                        caughtCount = item.targetFishCaught,
                                        keptCount = item.targetFishKept,
                                        extraText = if (verbose) "target fish" else "",
                                        onClick = null,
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
                                            itemToEdit = item.fishingMethod
                                            showEditDialog = true
                                        },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            if (thumbnail != null) Text("Update Thumbnail")
                                            else Text("Select Thumbnail")
                                        },
                                        onClick = {
                                            currentItemForPhoto = item.fishingMethod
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
                                                viewModel.deleteFishingMethodThumbnail(item.fishingMethod.id)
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
                                                    "Unable to delete fishing method. There are fish associated with it.",
                                                    Toast.LENGTH_SHORT).show()
                                            } else {
                                                itemToDelete = item
                                                showDeleteDialog = true
                                            }
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete Fishing Method",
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
        }
    }

    if (showDeleteDialog) {
        itemToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = !showDeleteDialog },
                title = { Text("Delete Fishing Method?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Are you sure you want to delete '${item.fishingMethod.name}'?")
                        Text("This cannot be undone.")
                        if ((item.fishCaught > 0) || (item.fishKept > 0)) {
                            Text("You have fish associated with this fishing method. Deleting it will remove that association.")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteFishingMethod(item.fishingMethod)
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

    if (addItem) {
        NewFishingMethodDialog(
            onDismiss = {
                addItem = !addItem
            },
            maxLength = appSettings.length.maxFishingMethodNameLength,
            onConfirm = { name ->
                viewModel.addFishingMethod(FishingMethod(name = name)) {
                    addItem = !addItem
                }
            }
        )
    }

    // EDIT DIALOG
    if (showEditDialog) {
        itemToEdit?.let { item ->
            EditFishingMethodDialog(
                item = item,
                maxLength = appSettings.length.maxFishingMethodNameLength,
                onDismiss = {
                    showEditDialog = !showEditDialog
                },
                onConfirm = { item ->
                    viewModel.updateFishingMethod(item) {
                        showEditDialog = !showEditDialog
                    }
                }
            )
        }
    }
}