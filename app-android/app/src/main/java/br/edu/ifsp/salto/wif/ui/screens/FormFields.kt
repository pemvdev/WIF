package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.ui.theme.WifColors
import androidx.compose.ui.platform.testTag

@Composable
fun LabeledTextField( label: String, value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, minLines: Int = 1, singleLine: Boolean = true ) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text( text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WifColors.TextPrimary )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.take(if (singleLine) 120 else 5000)) },
            placeholder = { Text(placeholder, color = WifColors.TextMuted, fontSize = 14.sp) },
            singleLine = singleLine,
            minLines = minLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors( focusedContainerColor = WifColors.Surface, unfocusedContainerColor = WifColors.Surface, focusedBorderColor = WifColors.IfspGreen, unfocusedBorderColor = WifColors.CardBorder ),
            modifier = Modifier.fillMaxWidth().testTag(label)
        )
    }
}
