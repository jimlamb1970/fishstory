package com.funjim.fishstory.ui.screens.list

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.FishermanSummary
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.SortChip
import com.funjim.fishstory.ui.utils.VerticalScrollToItemBar
import com.funjim.fishstory.ui.cards.FishermanItem
import com.funjim.fishstory.ui.crud.EditFishermanDialog
import com.funjim.fishstory.ui.crud.NewFishermanDialog
import com.funjim.fishstory.ui.utils.getChipColor
import com.funjim.fishstory.ui.utils.getOnChipColor
import com.funjim.fishstory.viewmodels.FishermanSortOrder
import com.funjim.fishstory.viewmodels.FishermanListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishermanListScreen(
    viewModel: FishermanListViewModel,
    navigateToFishermanDetails: (String) -> Unit,
    navigateToFishList: (String, Boolean) -> Unit,
    navigateBack: () -> Unit
) {
    val context = LocalContext.current

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val fishermanSummaries by viewModel.fishermanSummaries.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var fishermanToDelete by remember { mutableStateOf<FishermanSummary?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var fishermanToRename by remember { mutableStateOf<FishermanSummary?>(null) }

    val currentOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val reversed by viewModel.isReversed.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Fishermen")
                        val total = fishermanSummaries.size
                        BadgeCount(
                            count = total,
                            badgeColor = MaterialTheme.colorScheme.onPrimary,
                            textColor = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.Fisherman,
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
                                    contentDescription = "Add Fisherman",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.trimStart() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 8.dp),
                placeholder = { Text("Search fishermen ...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Sort Buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())) {
                    SortChip(
                        "Name",
                        currentOrder == FishermanSortOrder.NAME_AZ,
                        onClick = {
                            viewModel.updateSortOrder(FishermanSortOrder.NAME_AZ)
                        }
                    )
                    SortChip(
                        "Caught",
                        currentOrder == FishermanSortOrder.MOST_CATCHES,
                        onClick = {
                            viewModel.updateSortOrder(FishermanSortOrder.MOST_CATCHES)
                        }
                    )
                    SortChip(
                        "Kept",
                        currentOrder == FishermanSortOrder.MOST_KEPT,
                        onClick = {
                            viewModel.updateSortOrder(FishermanSortOrder.MOST_KEPT)
                        }
                    )
                    SortChip(
                        "Trips",
                        currentOrder == FishermanSortOrder.MOST_TRIPS,
                        onClick = {
                            viewModel.updateSortOrder(FishermanSortOrder.MOST_TRIPS)
                        }
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleReverse() },
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = getChipColor(),
                            shape = RoundedCornerShape(8.dp)
                        ).size(34.dp)
                ) {
                    Icon(
                        imageVector = if (reversed) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = "Reverse Sort",
                        tint = getOnChipColor()
                    )
                }
            }

            val filteredFishermen = remember(fishermanSummaries, searchQuery) {
                if (searchQuery.isBlank()) {
                    fishermanSummaries
                } else {
                    fishermanSummaries.filter { summary ->
                        summary.fisherman.fullName.contains(searchQuery, ignoreCase = true) ||
                                summary.fisherman.nickname.contains(searchQuery, ignoreCase = true)
                    }
                }
            }

            val listState = rememberLazyListState()

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
                ) {
                    val totalItems = filteredFishermen.size
                    itemsIndexed(
                        items = filteredFishermen,
                        key = { _, fisherman -> fisherman.fisherman.id }
                    ) { index, fisherman ->
                        FishermanItem(
                            fisherman = fisherman,
                            verbose = appSettings.display.verboseCards,
                            index = index,
                            totalItems = totalItems,
                            thumbnailFlow = viewModel.fishermanThumbnail(fisherman.fisherman.id),
                            photosFlow = viewModel.fishermanPhotos(fisherman.fisherman.id),
                            onClick = {
                                navigateToFishermanDetails(fisherman.fisherman.id)
                            },
                            onEdit = {
                                fishermanToRename = fisherman
                                showRenameDialog = true
                            },
                            onFishClick = { fishermanId, targetOnly ->
                                navigateToFishList(fishermanId, targetOnly)
                            },
                            onPhotoAdded = {
                                viewModel.addFishermanPhoto(fisherman.fisherman.id, it)
                            },
                            onPhotoTaken = {
                                viewModel.addFishermanPhoto(fisherman.fisherman.id, it)
                            },
                            onSetThumbnail = { photo ->
                                viewModel.setFishermanThumbnail(photo)
                            },
                            onPhotoDeleted = { photo ->
                                viewModel.deleteFishermanPhoto(photo)
                            },
                            onDelete = {
                                fishermanToDelete = fisherman
                                showDeleteDialog = true
                            }
                        )
                    }
                }

                VerticalScrollToItemBar(
                    state = listState,
                    imageVector = AppIcons.Default.Fisherman,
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

    if (showAddDialog) {
        NewFishermanDialog(
            maxLength = appSettings.length.maxFishermanNameLength,
            onDismiss = { showAddDialog = !showAddDialog },
            onAdd = { first, last, nick ->
                val fisherman = Fisherman(
                    firstName = first.trim(),
                    lastName = last.trim(),
                    nickname = nick.trim()
                )
                viewModel.addFisherman(fisherman) {
                    showAddDialog = !showAddDialog
                }
            }
        )
    }
    if (showDeleteDialog) {
        fishermanToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = !showDeleteDialog
                },
                title = { Text("Delete Fisherman?") },
                text = {
                    Text(
                        """Are you sure you want to delete '${item.fisherman.fullName}'?

This cannot be undone.

If you delete ${item.fisherman.fullName}, they will be removed from all trips (${item.totalTrips}) and events.

Tackle boxes and fish (${item.fishCaught}) logged for ${item.fisherman.fullName} will also be deleted."""
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteFisherman(item.fisherman)
                            showDeleteDialog = !showDeleteDialog
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showDeleteDialog = !showDeleteDialog
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
    if (showRenameDialog) {
        fishermanToRename?.let { item ->
            EditFishermanDialog(
                fisherman = item.fisherman,
                maxLength = appSettings.length.maxFishermanNameLength,
                onDismiss = { showRenameDialog = !showRenameDialog },
                onConfirm = { fisherman ->
                    viewModel.updateFisherman(fisherman) {
                        showRenameDialog = !showRenameDialog
                    }
                }
            )
        }
    }
}
