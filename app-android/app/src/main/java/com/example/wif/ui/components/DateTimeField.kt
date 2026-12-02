package com.example.wif.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

fun dateInputDigits(value: String): String =
    (if (value.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) value.split('-').reversed()
        .joinToString("") else value).filter { it in '0'..'9' }.take(8)

fun dateInputToIso(value: String): String =
    if (value.length == 8) "${value.substring(4, 8)}-${value.substring(2, 4)}-${
        value.substring(
            0,
            2
        )
    }" else value

fun timeInputToLabel(value: String): String =
    if (value.length == 4) "${value.take(2)}:${value.takeLast(2)}" else value

internal class DateTimeMask(private val date: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val breaks = if (date) setOf(2, 4) else setOf(2)
        val formatted = buildString {
            text.text.forEachIndexed { index, char ->
                if (index in breaks) append(if (date) '/' else ':')
                append(char)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + breaks.count { it < offset && it < text.length }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count { it != '/' && it != ':' }.coerceAtMost(text.length)
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
fun DateTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    date: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            onValueChange(if (date) dateInputDigits(it) else it.filter { char -> char in '0'..'9' }
                .take(4))
        },
        label = { Text(label) },
        placeholder = { Text(if (date) "DD/MM/AAAA" else "HH:mm") },
        visualTransformation = DateTimeMask(date),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}

fun displayNoticeDate(date: String): String =
    if (date.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) date.split('-').reversed()
        .joinToString("/") else date
