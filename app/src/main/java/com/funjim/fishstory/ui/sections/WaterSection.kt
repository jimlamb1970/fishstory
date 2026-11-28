package com.funjim.fishstory.ui.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.funjim.fishstory.model.Water
import com.funjim.fishstory.model.WaterSummary
import com.funjim.fishstory.model.WaterWithDetails
import com.funjim.fishstory.ui.cards.WaterCard
import com.funjim.fishstory.ui.cards.WaterSummaryCard
import com.funjim.fishstory.ui.utils.BadgeCount
import com.funjim.fishstory.ui.utils.BadgeHelp
import com.funjim.fishstory.ui.utils.getMainButtonColor
import com.funjim.fishstory.ui.utils.getOnMainButtonColor
import com.funjim.fishstory.ui.utils.getOnMainColor

@Composable
fun WaterSection(
    waterList: List<WaterWithDetails>,
    useImperial: Boolean,
    onAddWater: () -> Unit,
    onEdit: (Water) -> Unit,
    onDelete: (Water) -> Unit
) {
    var isWaterSectionExpanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (waterList.size > 1) {
                    IconButton(
                        onClick = {
                            isWaterSectionExpanded = !isWaterSectionExpanded
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector =
                                if (isWaterSectionExpanded) Icons.Default.ExpandLess
                                else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }
                }

                Text(
                    text = "Water Conditions",
                    style = MaterialTheme.typography.titleMedium,
                    color = getOnMainColor()
                )

                if (waterList.size > 1) {
                    BadgeCount(
                        count = waterList.size,
                        badgeColor = getMainButtonColor(),
                        textColor = getOnMainButtonColor()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onAddWater,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Water Conditions"
                )
            }
        }

        if (waterList.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                WaterCard(
                    water = waterList.first(),
                    useImperial = useImperial,
                    index = 0,
                    totalItems = waterList.size,
                    onEdit = onEdit,
                    onDelete = onDelete
                )

                AnimatedVisibility(visible = isWaterSectionExpanded && waterList.size > 1) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        waterList.drop(1).forEachIndexed { index, water ->
                            WaterCard(
                                water = water,
                                useImperial = useImperial,
                                index = index + 1,
                                totalItems = waterList.size,
                                onEdit = onEdit,
                                onDelete = onDelete
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "No water conditions are set.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun WaterSummarySection(
    waterList: List<WaterSummary>,
    verbose: Boolean,
    preserve: Boolean,
    showHelp: Boolean,
    useImperial: Boolean,
    emptyText: String = "No water conditions are specified.",
    helpText: String = "You need help.",
    onAdd: (() -> Unit)? = null,
    onDelete: (WaterSummary) -> Unit,
    onEdit: (Water) -> Unit,
    onFishClick: (Water, Boolean) -> Unit,
    onThumbnailLongClick: (() -> Unit)? = null,
    onToggleHelp: (() -> Unit)? = null
) {
    var isWaterSectionExpanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (waterList.size > 1) {
                    IconButton(
                        onClick = {
                            isWaterSectionExpanded = !isWaterSectionExpanded
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector =
                                if (isWaterSectionExpanded) Icons.Default.ExpandLess
                                else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }
                }

                Text(
                    text = "Water Conditions",
                    style = MaterialTheme.typography.titleMedium,
                    color = getOnMainColor()
                )

                if (waterList.size > 1) {
                    BadgeCount(
                        count = waterList.size,
                        badgeColor = getMainButtonColor(),
                        textColor = getOnMainButtonColor()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (onToggleHelp != null) {
                BadgeHelp(
                    selected = showHelp,
                    badgeColor = getMainButtonColor(),
                    textColor = getOnMainButtonColor(),
                    textStyle = MaterialTheme.typography.titleMedium,
                    size = 24.dp,
                    onClick = onToggleHelp
                )
                if (onAdd != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            if (onAdd != null) {
                IconButton(
                    onClick = onAdd,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Water Conditions"
                    )
                }
            }
        }

        if (waterList.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                if (showHelp) {
                    Text(
                        text = helpText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                WaterSummaryCard(
                    water = waterList.first(),
                    verbose = verbose,
                    preserve = preserve,
                    useImperial = useImperial,
                    index = 0,
                    totalItems = waterList.size,
                    onEdit = onEdit,
                    onFishClick= onFishClick,
                    onDelete = onDelete,
                    onThumbnailLongClick = onThumbnailLongClick
                )

                AnimatedVisibility(visible = isWaterSectionExpanded && waterList.size > 1) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        waterList.drop(1).forEachIndexed { index, water ->
                            WaterSummaryCard(
                                water = water,
                                verbose = verbose,
                                preserve = preserve,
                                useImperial = useImperial,
                                index = index,
                                totalItems = waterList.size,
                                onEdit = onEdit,
                                onFishClick= onFishClick,
                                onDelete = onDelete,
                                onThumbnailLongClick = onThumbnailLongClick
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Text(
                    text = helpText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
