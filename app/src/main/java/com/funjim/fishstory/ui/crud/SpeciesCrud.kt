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
import com.funjim.fishstory.model.Species

@Composable
fun NewSpeciesDialog(
    maxLength: Int,
    onDismiss: () -> Unit,
    onConfirm: (name: String) -> Unit
) {
    EditSpeciesDialog(
        item = Species(name = ""),
        title = "New",
        maxLength = maxLength,
        onConfirm = { onConfirm(it.name) },
        onDismiss = onDismiss
    )
}

@Composable
fun EditSpeciesDialog(
    item: Species,
    title: String = "Rename",
    maxLength: Int,
    onDismiss: () -> Unit,
    onConfirm: (Species) -> Unit
) {
    val origName = remember(BodyOfWater) { item.name }
    var name by remember { mutableStateOf(origName) }

    val isValid = name.isNotBlank() && (origName != name.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title Species") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    if (newName.trimStart().length <= maxLength) {
                        name = newName.trimStart()
                    }
                },
                label = { Text("Species Name") },
                singleLine = true,
                placeholder = { Text("Species Name (e.g. Walleye)") },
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