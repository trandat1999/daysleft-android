package com.datnuclear.daysleft.ui.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.domain.parseHexColor
import com.datnuclear.daysleft.ui.editor.themeLabel

@Composable
fun ThemePickerDialog(
    selectedId: String,
    isPro: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Theme) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = { Text(stringResource(R.string.theme_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Theme.all.forEach { theme ->
                    val locked = theme.isPremium && !isPro
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(theme.backgroundHexes.map { Color(parseHexColor(it)) }))
                            .clickable { onSelect(theme) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(themeLabel(theme.id), color = Color(parseHexColor(theme.primaryHex)))
                        if (locked) {
                            Text(stringResource(R.string.theme_premium), color = Color(parseHexColor(theme.primaryHex)))
                        } else if (theme.id == selectedId) {
                            Box(Modifier.height(8.dp).fillMaxWidth(0.08f).background(Color(parseHexColor(theme.accentHex))))
                        }
                    }
                }
            }
        },
    )
}
