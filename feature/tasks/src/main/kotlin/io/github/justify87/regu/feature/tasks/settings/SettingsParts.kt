package io.github.justify87.regu.feature.tasks.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.GroupShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.feature.tasks.IconCircle

/** Was zusammengehört, liegt auf einer gemeinsamen Fläche, ohne Trennlinien. */
@Composable
internal fun Group(title: String? = null, rows: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.padding(horizontal = 12.dp).padding(top = if (title == null) 16.dp else 0.dp)) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = RegisterColors.onBackdrop,
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
            )
        }
        Surface(Modifier.fillMaxWidth(), GroupShape, RegisterColors.group) { Column(content = rows) }
    }
}

/** Eine Einstellung mit ihrem Stand [now] unter dem Namen. */
@Composable
internal fun SettingLine(
    @DrawableRes icon: Int,
    name: String,
    now: String? = null,
    enabled: Boolean = true,
    end: @Composable () -> Unit = {},
    onClick: () -> Unit,
) = Line(icon, name, now, Modifier.clickable(enabled, role = Role.Button, onClick = onClick).alpha(if (enabled) 1f else 0.4f), end)

@Composable
internal fun SwitchLine(@DrawableRes icon: Int, name: String, on: Boolean, explain: String? = null, onChange: (Boolean) -> Unit) =
    Line(icon, name, explain, Modifier.toggleable(on, role = Role.Switch, onValueChange = onChange)) { Switch(on, onCheckedChange = null) }

@Composable
internal fun Line(@DrawableRes icon: Int, name: String, below: String?, modifier: Modifier = Modifier, end: @Composable () -> Unit = {}) =
    Line({ IconCircle(icon) }, name, below, modifier, end)

@Composable
internal fun Line(start: @Composable () -> Unit, name: String, below: String?, modifier: Modifier = Modifier, end: @Composable () -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        start()
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyLarge)
            if (below != null) {
                Text(below, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        end()
    }
}
