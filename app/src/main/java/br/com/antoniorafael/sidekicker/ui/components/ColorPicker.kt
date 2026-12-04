package br.com.antoniorafael.sidekicker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.antoniorafael.sidekicker.R

/** Seletor de cor livre: quadro saturação × brilho, barra de matiz e campo hexadecimal. */
@Composable
fun ColorPickerDialog(
    initial: Long,
    onDismiss: () -> Unit,
    onPick: (Long) -> Unit,
) {
    val hsv = remember(initial) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toInt(), it) }
    }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var sat by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    val current = Color.hsv(hue, sat, value)
    var hexText by remember { mutableStateOf(current.toHex()) }
    var hexEditing by remember { mutableStateOf(false) }
    if (!hexEditing) hexText = current.toHex()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.widthIn(max = 420.dp),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.picker_title), style = MaterialTheme.typography.titleLarge)

                // Saturação (x) × brilho (y) para a matiz atual
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.4f)
                        .clip(RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                fun update(p: Offset) {
                                    hexEditing = false
                                    sat = (p.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (p.y / size.height).coerceIn(0f, 1f)
                                }
                                val down = awaitFirstDown()
                                update(down.position)
                                drag(down.id) { change -> update(change.position); change.consume() }
                            }
                        },
                ) {
                    drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    val c = Offset(sat * size.width, (1f - value) * size.height)
                    drawCircle(Color.White, radius = 12.dp.toPx(), center = c, style = Stroke(3.dp.toPx()))
                    drawCircle(Color.Black.copy(alpha = 0.35f), radius = 14.dp.toPx(), center = c, style = Stroke(1.dp.toPx()))
                }

                // Matiz 0..360
                val hues = remember { (0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) } }
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                fun update(p: Offset) {
                                    hexEditing = false
                                    hue = ((p.x / size.width).coerceIn(0f, 1f) * 360f).coerceAtMost(359.9f)
                                }
                                val down = awaitFirstDown()
                                update(down.position)
                                drag(down.id) { change -> update(change.position); change.consume() }
                            }
                        },
                ) {
                    drawRect(Brush.horizontalGradient(hues))
                    val x = hue / 360f * size.width
                    drawCircle(Color.White, radius = size.height / 2 - 2.dp.toPx(), center = Offset(x, size.height / 2), style = Stroke(3.dp.toPx()))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(current)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Spacer(Modifier.width(16.dp))
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { text ->
                            hexEditing = true
                            hexText = text.uppercase().filter { it.isLetterOrDigit() || it == '#' }.take(7)
                            parseHex(hexText)?.let { argb ->
                                val out = FloatArray(3)
                                android.graphics.Color.colorToHSV(argb, out)
                                hue = out[0]; sat = out[1]; value = out[2]
                            }
                        },
                        label = { Text(stringResource(R.string.picker_hex)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.update_cancel)) }
                    TextButton(onClick = { onPick(current.toArgb().toLong() and 0xFFFFFFFFL) }) {
                        Text(stringResource(R.string.picker_apply))
                    }
                }
            }
        }
    }
}

private fun Color.toHex(): String = "#%06X".format(toArgb() and 0xFFFFFF)

private fun parseHex(text: String): Int? {
    val raw = text.removePrefix("#")
    if (raw.length != 6) return null
    return raw.toIntOrNull(16)?.let { it or 0xFF000000.toInt() }
}
