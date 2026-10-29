package io.github.dodotechhub.androidscheduler.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

const val MAX_INLINE_SINGLE = 4
const val MAX_INLINE_MULTI = 7

// ponytail: label length heuristic stands in for measuring; swap for SubcomposeLayout if real labels misjudge.
private fun <T> fits(options: List<T>, label: (T) -> String) =
    options.sumOf { label(it).length } <= 32 && options.all { label(it).length <= 14 }

/** Single choice from at most [MAX_INLINE_SINGLE] options, all visible: segmented buttons, or a radio list when labels are long. */
@Composable
fun <T> ChoiceRow(options: List<T>, selected: T, onSelect: (T) -> Unit, label: (T) -> String, modifier: Modifier = Modifier) {
    require(options.size <= MAX_INLINE_SINGLE) { "ChoiceRow shows at most $MAX_INLINE_SINGLE options; use ComboBox" }
    if (fits(options, label)) {
        SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
            options.forEachIndexed { i, o ->
                SegmentedButton(
                    selected = o == selected,
                    onClick = { onSelect(o) },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(label(o)) }
            }
        }
    } else {
        Column(modifier.fillMaxWidth()) {
            options.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(o == selected, onClick = { onSelect(o) }, role = Role.RadioButton),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = o == selected, onClick = null)
                    Text(label(o), Modifier.padding(start = 12.dp))
                }
            }
        }
    }
}

/** Multi choice from at most [MAX_INLINE_MULTI] options, all visible as chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> MultiChoiceRow(options: List<T>, selected: Set<T>, onToggle: (T) -> Unit, label: (T) -> String, modifier: Modifier = Modifier) {
    require(options.size <= MAX_INLINE_MULTI) { "MultiChoiceRow shows at most $MAX_INLINE_MULTI options; use ComboBox" }
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o -> FilterChip(selected = o in selected, onClick = { onToggle(o) }, label = { Text(label(o)) }) }
    }
}
