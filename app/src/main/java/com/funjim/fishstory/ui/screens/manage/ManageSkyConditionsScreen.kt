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
import com.funjim.fishstory.model.SkyCondition
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.getCardBorderColor
import com.funjim.fishstory.ui.utils.getCardColor
import com.funjim.fishstory.ui.utils.ThumbnailBox
import com.funjim.fishstory.ui.crud.NewSkyConditionDialog
import com.funjim.fishstory.ui.crud.EditSkyConditionDialog
import com.funjim.fishstory.viewmodels.SkyConditionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageSkyConditionsScreen(
    viewModel: SkyConditionViewModel,
    navigateBack: () -> Unit
) {
    val context = LocalContext.current
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val allItems by viewModel.allSkyConditions.collectAsStateWithLifecycle(initialValue = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<SkyCondition?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<SkyCondition?>(null) }

    var currentItemForPhoto by remember { mutableStateOf<SkyCondition?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val item = currentItemForPhoto
        if (uri != null && item != null) {
            viewModel.updateSkyConditionThumbnail(item.id, uri)
        }
        currentItemForPhoto = null
    }

    val filteredItems = remember(searchQuery, allItems) {
        allItems.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }.sortedBy { it.name }
    }

    val showAddButton = searchQuery.isNotBlank() &&
                allItems.none { it.name.equals(searchQuery.trim(), ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sky Conditions")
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
                    IconButton(onClick = { showAddDialog = true }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.WeatherSet,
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
                                    contentDescription = "Add Sky Condition",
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
                    if (queryString.trimStart().length <= appSettings.length.maxSkyConditionNameLength) {
                        searchQuery = queryString.trimStart()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                placeholder = { Text("Search or add new sky condition ...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (showAddButton) {
                        IconButton(onClick = {
                            viewModel.addSkyCondition(SkyCondition(name = searchQuery.trim())) {
                                // Do nothing on success
                            }
                            searchQuery = ""
                        }) {
                            Icon(
                                Icons.Default.AddCircle,
                                contentDescription = "Add Sky Condition",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "${searchQuery.length} / ${appSettings.length.maxSkyConditionNameLength}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                shape = RoundedCornerShape(12.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                val filteredSize = filteredItems.size
                itemsIndexed(filteredItems, key = { _, s -> s.id }) { index, item ->
                    val thumbnail by viewModel.skyConditionThumbnail(item.id).collectAsStateWithLifecycle(initialValue = null)

                    var menuExpanded by remember { mutableStateOf(false) }
                    var thumbnailMenuExpanded by remember { mutableStateOf(false) }

                    // TODO - support fish caught/kept with sky condition
                    //val preventDelete = item.fishCaught > 0 || item.fishKept > 0
                    val preventDelete = false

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
                                        currentItemForPhoto = item
                                        thumbnailMenuExpanded = true
                                    }
                                )
                            ) {
                                ThumbnailBox(
                                    thumbnail = thumbnail,
                                    imageVector = AppIcons.Default.WeatherSet,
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
                                            currentItemForPhoto = item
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
                                                viewModel.deleteSkyConditionThumbnail(item.id)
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
                                Text(item.name)
                                /*
                                if (item.fishCaught > 0) {
                                    FishCaughtItem(
                                        icon = AppIcons.Default.LeapingFishWithFins,
                                        caughtCount = item.fishCaught,
                                        keptCount = item.fishKept,
                                        onFishClick = null,
                                        contentColor = getOnCardSecondaryColor()
                                    )
                                }
                                if (item.targetFishCaught > 0) {
                                    FishCaughtItem(
                                        icon = AppIcons.Default.TargetFish,
                                        caughtCount = item.targetFishCaught,
                                        keptCount = item.targetFishKept,
                                        onFishClick = null,
                                        contentColor = getOnCardSecondaryColor()
                                    )
                                }
                                */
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
                                            itemToEdit = item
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
                                            currentItemForPhoto = item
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
                                                viewModel.deleteSkyConditionThumbnail(item.id)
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
                                                    "Unable to delete sky condition. There are fish associated with it.",
                                                    Toast.LENGTH_SHORT).show()
                                            } else {
                                                itemToDelete = item
                                                showDeleteDialog = true
                                            }
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete Sky Condition",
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
                title = { Text("Delete Sky Condition?") },
                text = {
                    Text(
                        """Are you sure you want to delete '${item.name}'?

This cannot be undone.

Associated weather conditions will not be deleted, but they will no longer have a sky condition assigned."""
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteSkyCondition(item)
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
        NewSkyConditionDialog(
            maxLength = appSettings.length.maxSkyConditionNameLength,
            onDismiss = { showAddDialog = !showAddDialog },
            onConfirm = { name ->
                viewModel.addSkyCondition(SkyCondition(name = name)) {
                    showAddDialog = !showAddDialog
                }
            }
        )
    }

    // EDIT DIALOG
    if (showEditDialog) {
        itemToEdit?.let { item ->
            EditSkyConditionDialog(
                item = item,
                maxLength = appSettings.length.maxSkyConditionNameLength,
                onDismiss = { showEditDialog = !showEditDialog },
                onConfirm = { confirmedItem ->
                    viewModel.updateSkyCondition(confirmedItem) {
                        showEditDialog = !showEditDialog
                    }
                }
            )
        }
    }
}