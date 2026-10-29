package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * For more than [MAX_INLINE_SINGLE] options. The field shows the current value; typing filters the list by substring and one tap picks.
 * Typed text is never a value: closing the list without a pick restores the current value.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ComboBox(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    fieldLabel: String,
    modifier: Modifier = Modifier,
) {
    val current = selected?.let(label).orEmpty()
    var expanded by remember { mutableStateOf(false) }
    var query by remember(current) { mutableStateOf(current) }
    val shown = comboOptions(options, current, query, label)
    ExposedDropdownMenuBox(expanded, { expanded = it }, modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; expanded = true },
            label = { Text(fieldLabel) },
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false; query = current }) {
            shown.forEach { o ->
                DropdownMenuItem(text = { Text(label(o)) }, onClick = { onSelect(o); query = label(o); expanded = false })
            }
        }
    }
}

/** All options while the field still shows the current value; otherwise those whose label contains the typed text. */
internal fun <T> comboOptions(options: List<T>, current: String, query: String, label: (T) -> String) =
    if (query == current) options else options.filter { label(it).contains(query, ignoreCase = true) }
