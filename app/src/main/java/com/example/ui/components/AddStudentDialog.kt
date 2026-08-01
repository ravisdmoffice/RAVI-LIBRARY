package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.window.Dialog
import com.example.data.db.entities.Seat
import com.example.ui.theme.PrimaryBlue

@Composable
fun AddStudentDialog(
    availableSeats: List<Seat>,
    onDismiss: () -> Unit,
    onAddStudent: (
        name: String,
        phone: String,
        gender: String,
        shift: String,
        assignedSeatNo: Int,
        monthlyFee: Double,
        paymentMethod: String,
        isDemo: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Boy") }
    var shift by remember { mutableStateOf("Full Day") }
    var selectedSeatNo by remember { mutableStateOf(availableSeats.firstOrNull()?.seatNumber ?: 0) }
    var monthlyFeeText by remember { mutableStateOf("600") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var isDemo by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "👤 Add New Student",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("Gender", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = gender == "Boy", onClick = { gender = "Boy" })
                    Text("Boy", modifier = Modifier.padding(end = 16.dp))
                    RadioButton(selected = gender == "Girl", onClick = { gender = "Girl" })
                    Text("Girl")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Shift Timing", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = shift == "Full Day", onClick = { shift = "Full Day" })
                    Text("Full Day", modifier = Modifier.padding(end = 8.dp))
                    RadioButton(selected = shift == "Morning", onClick = { shift = "Morning" })
                    Text("Morning", modifier = Modifier.padding(end = 8.dp))
                    RadioButton(selected = shift == "Evening", onClick = { shift = "Evening" })
                    Text("Evening")
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = monthlyFeeText,
                    onValueChange = { monthlyFeeText = it },
                    label = { Text("Monthly Fee Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Seat Assignment (Available: ${availableSeats.size})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedSeatNo == 0, onClick = { selectedSeatNo = 0 })
                    Text("Unseated", modifier = Modifier.padding(end = 16.dp))
                    if (availableSeats.isNotEmpty()) {
                        RadioButton(selected = selectedSeatNo > 0, onClick = { selectedSeatNo = availableSeats.first().seatNumber })
                        Text("Auto (Seat #${availableSeats.first().seatNumber})")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Payment Method", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = paymentMethod == "Cash", onClick = { paymentMethod = "Cash" })
                    Text("Cash", modifier = Modifier.padding(end = 16.dp))
                    RadioButton(selected = paymentMethod == "Digital", onClick = { paymentMethod = "Digital" })
                    Text("Digital / UPI")
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDemo, onCheckedChange = { isDemo = it })
                    Text("Register as Free Demo Student (3 Days Trial)")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                onAddStudent(
                                    name,
                                    phone,
                                    gender,
                                    shift,
                                    selectedSeatNo,
                                    monthlyFeeText.toDoubleOrNull() ?: 600.0,
                                    paymentMethod,
                                    isDemo
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add Student")
                    }
                }
            }
        }
    }
}
