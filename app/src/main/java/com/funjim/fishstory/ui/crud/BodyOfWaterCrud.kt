package com.funjim.fishstory.ui.crud

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.funjim.fishstory.model.BodyOfWater

@Composable
fun NewBodyOfWaterDialog(
    maxLength: Int,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    EditBodyOfWaterDialog(
        item = BodyOfWater(name = ""),
        title = "New",
        maxLength = maxLength,
        onConfirm = {
            onConfirm(it.name)
        },
        onDismiss = onDismiss
    )
}

@Composable
fun EditBodyOfWaterDialog(
    item: BodyOfWater,
    title: String = "Rename",
    maxLength: Int,
    onConfirm: (BodyOfWater) -> Unit,
    onDismiss: () -> Unit
) {
    val origName = remember(BodyOfWater) { item.name }
    var name by remember { mutableStateOf(origName) }

    val isValid = name.isNotBlank() && (origName != name.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title Body of Water") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    if (newName.trimStart().length <= maxLength) {
                        name = newName.trimStart()
                    }
                },
                label = { Text("Body of Water Name") },
                singleLine = true,
                placeholder = { Text("Body of Water (e.g. Lake of the Woods)") },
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