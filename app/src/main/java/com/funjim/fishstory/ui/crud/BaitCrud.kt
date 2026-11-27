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
import com.funjim.fishstory.model.Bait

@Composable
fun NewBaitDialog(
    maxLength: Int,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    EditBaitDialog(
        item = Bait(name = ""),
        title = "New",
        maxLength = maxLength,
        onConfirm = {
            onConfirm(it.name)
        },
        onDismiss = onDismiss
    )
}

@Composable
fun EditBaitDialog(
    item: Bait,
    title: String = "Rename",
    maxLength: Int,
    onConfirm: (Bait) -> Unit,
    onDismiss: () -> Unit
) {
    val origName = remember(Bait) { item.name }
    var name by remember { mutableStateOf(origName) }

    val isValid = name.isNotBlank() && (origName != name.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title Bait") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { newName ->
                    if (newName.trimStart().length <= maxLength) {
                        name = newName.trimStart()
                    }
                },
                label = { Text("Bait Name") },
                singleLine = true,
                placeholder = { Text("Bait Name (e.g. Minnow)") },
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
