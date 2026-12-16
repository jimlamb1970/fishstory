package com.funjim.fishstory.ui.screens.list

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funjim.fishstory.model.LureWithColorsSummary
import com.funjim.fishstory.ui.theme.AppIcons
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.SortChip
import com.funjim.fishstory.ui.utils.VerticalScrollToItemBar
import com.funjim.fishstory.ui.cards.LureItem
import com.funjim.fishstory.ui.utils.getChipColor
import com.funjim.fishstory.ui.utils.getOnChipColor
import com.funjim.fishstory.viewmodels.LureSortOrder
import com.funjim.fishstory.viewmodels.LureViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LureListScreen(
    viewModel: LureViewModel,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    navigateToFishList: (String, Boolean) -> Unit,
    navigateBack: () -> Unit
) {
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val allLures by viewModel.luresWithDisplay.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var lureToDelete by remember { mutableStateOf<LureWithColorsSummary?>(null) }

    val currentOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val reversed by viewModel.isReversed.collectAsStateWithLifecycle()

    // Filter lures based on the search query across common fields
    val filteredLures = remember(allLures, searchQuery) {
        if (searchQuery.isBlank()) {
            allLures
        } else {
            val query = searchQuery.trim()
            allLures.filter { item ->
                item.lure.name.contains(query, ignoreCase = true) ||
                // Check primary colors list
                item.primaryColors.any { color ->
                    color.name.contains(query, ignoreCase = true)
                } ||
                // Check secondary colors list
                item.secondaryColors.any { color ->
                    color.name.contains(query, ignoreCase = true)
                } ||
                // Check glow colors list
                item.glowColors.any { color ->
                    color.name.contains(query, ignoreCase = true)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Lures")
                        val total = filteredLures.size
                        BadgeCount(
                            count = total,
                            badgeColor = MaterialTheme.colorScheme.onPrimary,
                            textColor = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { onAdd() }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                AppIcons.Default.Lure,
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
                                    contentDescription = "Add Lure",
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.trimStart() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 8.dp),
                placeholder = { Text("Search lures...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Sort Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    SortChip(
                        "Name",
                        currentOrder == LureSortOrder.NAME,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.NAME)
                        }
                    )
                    SortChip(
                        "Primary Color",
                        currentOrder == LureSortOrder.PRIMARY_COLOR,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.PRIMARY_COLOR)
                        }
                    )
                    SortChip(
                        "Secondary Color",
                        currentOrder == LureSortOrder.SECONDARY_COLOR,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.SECONDARY_COLOR)
                        }
                    )
                    SortChip(
                        "Glow Color",
                        currentOrder == LureSortOrder.GLOW_COLOR,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.GLOW_COLOR)
                        }
                    )
                    SortChip(
                        "Glows",
                        currentOrder == LureSortOrder.GLOW,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.GLOW)
                        }
                    )
                    SortChip(
                        "Hooks",
                        currentOrder == LureSortOrder.HOOKS,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.HOOKS)
                        }
                    )
                    SortChip(
                        "Fish Caught",
                        currentOrder == LureSortOrder.FISH_CAUGHT,
                        onClick = {
                            viewModel.setSortOrder(LureSortOrder.FISH_CAUGHT)
                        }
                    )
                }

                Spacer(Modifier.width(4.dp))

                IconButton(
                    onClick = { viewModel.toggleReverse() },
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = getChipColor(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .size(34.dp)
                ) {
                    Icon(
                        imageVector =
                            if (reversed) Icons.Default.ArrowUpward
                            else Icons.Default.ArrowDownward,
                        contentDescription = "Reverse Sort",
                        tint = getOnChipColor(),
                    )
                }
            }

            if (filteredLures.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (searchQuery.isBlank()) "No lures found. Add one!"
                        else "No lures match '$searchQuery'"
                    )
                }
            } else {
                val listState = rememberLazyListState()

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                    ) {
                        val totalItems = filteredLures.size
                        itemsIndexed(
                            filteredLures,
                            key = { _, item -> item.lure.id }
                        ) { index, item ->
                            LureItem(
                                item = item,
                                verbose = appSettings.display.verboseCards,
                                preserve = appSettings.fish.preserveFishArtifacts,
                                thumbnailFlow = viewModel.lureThumbnail(item.lure.id),
                                photosFlow = viewModel.lurePhotos(item.lure.id),
                                index = index,
                                totalItems = totalItems,
                                onPhotoAdded = { uri ->
                                    viewModel.addLurePhoto(
                                        lureId = item.lure.id,
                                        uri = uri
                                    )
                                },
                                onPhotoTaken = { uri ->
                                    viewModel.addLurePhoto(
                                        lureId = item.lure.id,
                                        uri = uri
                                    )
                                },
                                onSetThumbnail = { photo ->
                                    viewModel.setLureThumbnail(photo)
                                },
                                onPhotoDeleted = { photo ->
                                    viewModel.deleteLurePhoto(photo)
                                },
                                onFishClick = { lureId, targetOnly ->
                                    navigateToFishList(lureId, targetOnly)
                                },
                                onEdit = { onEdit(item.lure.id) },
                                onDelete = {
                                    lureToDelete = item
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }

                    VerticalScrollToItemBar(
                        state = listState,
                        imageVector = AppIcons.Default.Lure,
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
    }

    // TODO - get fish counts and tackle box counts for lures
    // DELETE CONFIRMATION
    if (showDeleteDialog) {
        lureToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = !showDeleteDialog },
                title = { Text("Delete Lure?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Are you sure you want to delete '${item.lure.name}'?")
                        Text("This cannot be undone.")
                        if ((item.fishCaught > 0) || (item.fishKept > 0)) {
                            Text("You have fish associated with this lure. Deleting it will remove that association.")
                        }
                        Text("If you delete this lure, it will be removed from all tackle boxes that reference it.")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteLure(item.lure)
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
}