package com.funjim.fishstory.ui.crud

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funjim.fishstory.model.WaterClarity
import com.funjim.fishstory.ui.utils.celsiusToDbValue
import com.funjim.fishstory.ui.utils.fahrenheitToDbValue
import com.funjim.fishstory.ui.utils.inchesToStorage
import com.funjim.fishstory.ui.selection.WaterClaritySelectionField
import com.funjim.fishstory.ui.utils.toCelsiusDouble
import com.funjim.fishstory.ui.utils.toFahrenheitDouble
import com.funjim.fishstory.ui.utils.toInches
import com.funjim.fishstory.ui.utils.toMm
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

@Composable
fun NewWaterClarityDialog(
    maxLength: Int,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    EditWaterClarityDialog(
        item = WaterClarity(name = ""),
        title = "New",
        maxLength = maxLength,
        onConfirm = { onConfirm(it.name) },
        onDismiss = onDismiss
    )
}

@Composable
fun EditWaterClarityDialog(
    item: WaterClarity,
    title: String = "Rename",
    maxLength: Int,
    onConfirm: (WaterClarity) -> Unit,
    onDismiss: () -> Unit
) {
    val origName = remember(item) { item.name }
    var name by remember { mutableStateOf(origName) }

    val isValid = name.isNotBlank() && (origName != name.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title Water Clarity") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    if (newName.trimStart().length <= maxLength) {
                        name = newName.trimStart()
                    }
                },
                label = { Text("Water Clarity Name") },
                singleLine = true,
                placeholder = { Text("Water Clarity (e.g. Clear)") },
                supportingText = {
                    Text(
                        text = "${name.length} / $maxLength",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(item.copy(name = name.trim())) },
                enabled = isValid
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WaterDialog(
    initialTemp: Long?,
    initialDepth: Long?,
    initialClarity: String?,
    pendingClarity: String?,
    allClarity: List<WaterClarity>,
    useImperial: Boolean,
    title: String,
    thumbnailProvider: @Composable (WaterClarity) -> Unit,
    onToggleImperialUnits: () -> Unit,
    onAddWaterClarity: () -> Unit,
    onConfirm: (Long?, Long?, WaterClarity?) -> Unit,
    onDismiss: () -> Unit
) {
    val oTemp = remember { initialTemp }
    var eTemp by remember { mutableStateOf(oTemp) }

    val oDepth = remember { initialDepth }
    var eDepth by remember { mutableStateOf(oDepth) }

    val oClarity = remember { allClarity.find { it.id == initialClarity } }
    var eClarity by remember { mutableStateOf(oClarity) }

    LaunchedEffect(pendingClarity, allClarity) {
        if (pendingClarity != null) {
            allClarity.find { it.id == pendingClarity }?.let { match ->
                eClarity = match
            }
        }
    }

    var dTemp by remember(useImperial) { mutableStateOf(
        eTemp?.let {
            val rawDouble =
                if (useImperial) it.toFahrenheitDouble() else it.toCelsiusDouble()

            val roundedDouble = BigDecimal(rawDouble)
                .setScale(1, RoundingMode.HALF_UP)
                .toDouble()

            if (roundedDouble % 1.0 == 0.0) {
                roundedDouble.toLong().toString()
            } else {
                roundedDouble.toString()
            }
        } ?: ""
    ) }
    var dFeet by remember(useImperial) { mutableStateOf(
        eDepth?.let { (it.toInches().toLong() / 12).toString() } ?: ""
    ) }
    var dInches by remember(useImperial) { mutableStateOf(
        eDepth?.let { (it.toInches().toLong() % 12).toString() } ?: ""
    ) }
    var dMeters by remember(useImperial) { mutableStateOf(
        eDepth?.let {
            val totalMM = it.toMm()
            val meters = totalMM / 1000
            String.format(Locale.US, "%.2f", meters).trimEnd('0').trimEnd('.')
        } ?: ""
    ) }

    val isChanged = (eTemp != oTemp) || (eDepth != oDepth) || (eClarity != oClarity)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {},
                        onLongClick = onToggleImperialUnits
                    )
            ) {
                Text(title)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Temperature
                OutlinedTextField(
                    value = dTemp,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("""^\d*\.?\d{0,1}$"""))) {
                            dTemp = input
                            eTemp =
                                if (useImperial) dTemp.fahrenheitToDbValue()
                                else dTemp.celsiusToDbValue()
                        }
                    },
                    label = { Text("Temperature") },
                    suffix = { Text(if (useImperial) "°F" else "°C") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Depth Field(s) based on system of measurement
                if (useImperial) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = dFeet,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.all { it.isDigit() }) {
                                    dFeet = input

                                    val vFeet = dFeet.toLongOrNull() ?: 0L
                                    val vInches = dInches.toLongOrNull() ?: 0L
                                    eDepth = (vFeet * 12 + vInches).toDouble().inchesToStorage()
                                }
                            },
                            label = { Text("Depth (ft)") },
                            suffix = { Text("ft") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = dInches,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.all { it.isDigit() }) {
                                    dInches = input

                                    val vFeet = dFeet.toLongOrNull() ?: 0L
                                    val vInches = dInches.toLongOrNull() ?: 0L
                                    eDepth = (vFeet * 12 + vInches).toDouble().inchesToStorage()
                                }
                            },
                            label = { Text("Depth (in)") },
                            suffix = { Text("in") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = dMeters,
                        onValueChange = { input ->
                            // Allows up to 2 decimal places
                            if (input.isEmpty() || input.matches(Regex("""^\d*\.?\d{0,2}$"""))) {
                                dMeters = input
                                eDepth =  dMeters.toDoubleOrNull()?.let { meters ->
                                    val inches = meters / 0.0254
                                    inches.inchesToStorage()
                                }
                            }
                        },
                        label = { Text("Depth (m)") },
                        suffix = { Text("m") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                WaterClaritySelectionField(
                    items = allClarity,
                    selectedItem = eClarity,
                    onSelected = { eClarity = it },
                    onAdd = onAddWaterClarity,
                    onClear = { eClarity = null },
                    modifier = Modifier.fillMaxWidth(),
                    thumbnailProvider = thumbnailProvider
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(eTemp, eDepth, eClarity)
                },
                enabled = isChanged
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}