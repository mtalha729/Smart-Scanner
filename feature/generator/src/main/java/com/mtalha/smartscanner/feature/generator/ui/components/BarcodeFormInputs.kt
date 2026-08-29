package com.mtalha.smartscanner.feature.generator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorInput
import com.mtalha.smartscanner.domain.model.BarcodeGeneratorType

/**
 * Dynamic input form for all 6 barcode generator types.
 * Each type shows the appropriate field + inline guidance.
 */
@Composable
fun BarcodeFormInputs(
    activeForm: BarcodeGeneratorInput,
    isGenerating: Boolean,
    onInputChanged: (BarcodeGeneratorInput) -> Unit,
    onGenerateClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        shape = ScannerCorners.Card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            // Title + description
            Text(
                text = "${activeForm.type.iconBadge} ${activeForm.type.label} Barcode",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = activeForm.type.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Spacing.extraSmall))

            // Dynamic field per barcode type
            when (val form = activeForm) {

                is BarcodeGeneratorInput.Code128Form -> {
                    OutlinedTextField(
                        value = form.content,
                        onValueChange = { onInputChanged(form.copy(content = it)) },
                        label = { Text("Content") },
                        placeholder = { Text(BarcodeGeneratorType.CODE_128.hint) },
                        singleLine = true,
                        isError = form.content.isNotEmpty() && !form.isValid(),
                        supportingText = { Text(BarcodeGeneratorType.CODE_128.hint) },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is BarcodeGeneratorInput.Ean13Form -> {
                    OutlinedTextField(
                        value = form.digits,
                        onValueChange = { if (it.length <= 12 && it.all { c -> c.isDigit() }) onInputChanged(form.copy(digits = it)) },
                        label = { Text("12 Digits") },
                        placeholder = { Text("e.g. 590123412345") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = form.digits.isNotEmpty() && !form.isValid(),
                        supportingText = {
                            val len = form.digits.trim().length
                            Text(if (len < 12) "$len / 12 digits entered" else "✓ Ready — check digit added automatically")
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is BarcodeGeneratorInput.Ean8Form -> {
                    OutlinedTextField(
                        value = form.digits,
                        onValueChange = { if (it.length <= 7 && it.all { c -> c.isDigit() }) onInputChanged(form.copy(digits = it)) },
                        label = { Text("7 Digits") },
                        placeholder = { Text("e.g. 9638507") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = form.digits.isNotEmpty() && !form.isValid(),
                        supportingText = {
                            val len = form.digits.trim().length
                            Text(if (len < 7) "$len / 7 digits entered" else "✓ Ready — check digit added automatically")
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is BarcodeGeneratorInput.UpcAForm -> {
                    OutlinedTextField(
                        value = form.digits,
                        onValueChange = { if (it.length <= 11 && it.all { c -> c.isDigit() }) onInputChanged(form.copy(digits = it)) },
                        label = { Text("11 Digits") },
                        placeholder = { Text("e.g. 03600029145") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = form.digits.isNotEmpty() && !form.isValid(),
                        supportingText = {
                            val len = form.digits.trim().length
                            Text(if (len < 11) "$len / 11 digits entered" else "✓ Ready — check digit added automatically")
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is BarcodeGeneratorInput.Code39Form -> {
                    OutlinedTextField(
                        value = form.content,
                        onValueChange = { onInputChanged(form.copy(content = it.uppercase())) },
                        label = { Text("Content (uppercase A–Z, 0–9)") },
                        placeholder = { Text("e.g. ITEM-001") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        isError = form.content.isNotEmpty() && !form.isValid(),
                        supportingText = { Text(BarcodeGeneratorType.CODE_39.hint) },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is BarcodeGeneratorInput.ItfForm -> {
                    OutlinedTextField(
                        value = form.digits,
                        onValueChange = { if (it.all { c -> c.isDigit() }) onInputChanged(form.copy(digits = it)) },
                        label = { Text("Even-length Digits") },
                        placeholder = { Text("e.g. 12345678") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = form.digits.isNotEmpty() && !form.isValid(),
                        supportingText = {
                            val t = form.digits.trim()
                            when {
                                t.isEmpty() -> Text("Must be an even number of digits")
                                t.length % 2 != 0 -> Text("${t.length} digit(s) — add one more to make it even")
                                else -> Text("✓ ${t.length} digits — ready")
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.small))

            // Generate button — disabled until valid
            Button(
                onClick = onGenerateClicked,
                enabled = activeForm.isValid() && !isGenerating,
                shape = ScannerCorners.Button,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating Barcode...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Default.Create,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Generate Barcode",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
