package com.mtalha.smartscanner.feature.generator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mtalha.smartscanner.core.designsystem.theme.PrimaryBlue
import com.mtalha.smartscanner.core.designsystem.theme.ScannerCorners
import com.mtalha.smartscanner.core.designsystem.theme.Spacing
import com.mtalha.smartscanner.domain.model.GeneratorInput

/**
 * Dynamic M3 Form Inputs for all 9 QR Generator types.
 * Features live field-level validation and disables the Generate button until inputs are pristine.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorFormInputs(
    activeForm: GeneratorInput,
    isGenerating: Boolean,
    onInputChanged: (GeneratorInput) -> Unit,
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
            Text(
                text = "Enter ${activeForm.type.label} Details",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            when (val form = activeForm) {
                is GeneratorInput.TextForm -> {
                    OutlinedTextField(
                        value = form.text,
                        onValueChange = { onInputChanged(form.copy(text = it)) },
                        label = { Text("Plain Text or Note") },
                        placeholder = { Text("Type anything here...") },
                        minLines = 3,
                        maxLines = 6,
                        isError = form.text.isEmpty(),
                        supportingText = if (form.text.isEmpty()) { { Text("Required field") } } else null,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.UrlForm -> {
                    OutlinedTextField(
                        value = form.url,
                        onValueChange = { onInputChanged(form.copy(url = it)) },
                        label = { Text("Website Link (URL)") },
                        placeholder = { Text("https://www.example.com") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        singleLine = true,
                        isError = form.url.isNotEmpty() && !form.isValid(),
                        supportingText = if (form.url.isNotEmpty() && !form.isValid()) { { Text("Enter a valid URL domain") } } else null,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.WifiForm -> {
                    OutlinedTextField(
                        value = form.ssid,
                        onValueChange = { onInputChanged(form.copy(ssid = it)) },
                        label = { Text("Network Name (SSID)") },
                        singleLine = true,
                        isError = form.ssid.isEmpty(),
                        supportingText = if (form.ssid.isEmpty()) { { Text("SSID is required") } } else null,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )

                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = when (form.encryption) {
                                "WPA" -> "WPA / WPA2 Enterprise"
                                "WEP" -> "WEP"
                                else -> "Open (No Password)"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Security Encryption") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("WPA / WPA2 Enterprise") }, onClick = { onInputChanged(form.copy(encryption = "WPA")); expanded = false })
                            DropdownMenuItem(text = { Text("WEP") }, onClick = { onInputChanged(form.copy(encryption = "WEP")); expanded = false })
                            DropdownMenuItem(text = { Text("Open (No Password)") }, onClick = { onInputChanged(form.copy(encryption = "nopass")); expanded = false })
                        }
                    }

                    if (form.encryption != "nopass") {
                        OutlinedTextField(
                            value = form.password,
                            onValueChange = { onInputChanged(form.copy(password = it)) },
                            label = { Text("WiFi Password") },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                is GeneratorInput.ContactForm -> {
                    OutlinedTextField(
                        value = form.name,
                        onValueChange = { onInputChanged(form.copy(name = it)) },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        isError = form.name.isEmpty(),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.phone,
                        onValueChange = { onInputChanged(form.copy(phone = it)) },
                        label = { Text("Phone Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.email,
                        onValueChange = { onInputChanged(form.copy(email = it)) },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.organization,
                        onValueChange = { onInputChanged(form.copy(organization = it)) },
                        label = { Text("Organization / Company") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.title,
                        onValueChange = { onInputChanged(form.copy(title = it)) },
                        label = { Text("Job Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.PhoneForm -> {
                    OutlinedTextField(
                        value = form.phone,
                        onValueChange = { onInputChanged(form.copy(phone = it)) },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        isError = form.phone.isNotEmpty() && !form.isValid(),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.SmsForm -> {
                    OutlinedTextField(
                        value = form.phone,
                        onValueChange = { onInputChanged(form.copy(phone = it)) },
                        label = { Text("Recipient Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.message,
                        onValueChange = { onInputChanged(form.copy(message = it)) },
                        label = { Text("SMS Message Body") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.EmailForm -> {
                    OutlinedTextField(
                        value = form.address,
                        onValueChange = { onInputChanged(form.copy(address = it)) },
                        label = { Text("Recipient Email Address *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        isError = form.address.isNotEmpty() && !form.isValid(),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.subject,
                        onValueChange = { onInputChanged(form.copy(subject = it)) },
                        label = { Text("Subject") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.body,
                        onValueChange = { onInputChanged(form.copy(body = it)) },
                        label = { Text("Email Body") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.LocationForm -> {
                    OutlinedTextField(
                        value = form.latitude,
                        onValueChange = { onInputChanged(form.copy(latitude = it)) },
                        label = { Text("Latitude (-90.0 to 90.0)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.longitude,
                        onValueChange = { onInputChanged(form.copy(longitude = it)) },
                        label = { Text("Longitude (-180.0 to 180.0)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is GeneratorInput.CalendarForm -> {
                    OutlinedTextField(
                        value = form.title,
                        onValueChange = { onInputChanged(form.copy(title = it)) },
                        label = { Text("Event Title *") },
                        singleLine = true,
                        isError = form.title.isEmpty(),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.location,
                        onValueChange = { onInputChanged(form.copy(location = it)) },
                        label = { Text("Event Location") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = form.description,
                        onValueChange = { onInputChanged(form.copy(description = it)) },
                        label = { Text("Event Description") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.small))

            // Generate Button (Disabled until live validation passes)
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
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.surface, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating Sharp QR...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(imageVector = Icons.Default.Create, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate QR Code", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}
