package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.sp
import com.example.data.db.entities.Seat
import com.example.ui.theme.PrimaryBlue

@Composable
fun OneWayRegisterScreen(
    availableSeats: List<Seat>,
    onRegisterSuccess: (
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
    var autoAssignSeat by remember { mutableStateOf(true) }
    var selectedSeatNo by remember { mutableStateOf(availableSeats.firstOrNull()?.seatNumber ?: 0) }
    var monthlyFeeText by remember { mutableStateOf("600") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var isDemo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text(
            text = "⚡ 1-Way Express Register",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Fast 1-tap student registration & seat auto-assignment",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Gender", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = gender == "Boy", onClick = { gender = "Boy" })
                    Text("Boy", modifier = Modifier.padding(end = 16.dp))
                    RadioButton(selected = gender == "Girl", onClick = { gender = "Girl" })
                    Text("Girl")
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Shift Timing Plan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = shift == "Full Day", onClick = { shift = "Full Day"; monthlyFeeText = "800" })
                    Text("Full Day (₹800)", modifier = Modifier.padding(end = 8.dp))
                    RadioButton(selected = shift == "Morning", onClick = { shift = "Morning"; monthlyFeeText = "600" })
                    Text("Morning (₹600)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = shift == "Evening", onClick = { shift = "Evening"; monthlyFeeText = "600" })
                    Text("Evening (₹600)", modifier = Modifier.padding(end = 8.dp))
                    RadioButton(selected = shift == "Night", onClick = { shift = "Night"; monthlyFeeText = "1000" })
                    Text("Night 24h (₹1000)")
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = monthlyFeeText,
                    onValueChange = { monthlyFeeText = it },
                    label = { Text("Monthly Subscription Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Seat Assignment", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoAssignSeat, onCheckedChange = { autoAssignSeat = it })
                    Text("Auto Assign First Open Seat (${if (availableSeats.isNotEmpty()) "Seat #${availableSeats.first().seatNumber}" else "None"})")
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Payment Method", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = paymentMethod == "Cash", onClick = { paymentMethod = "Cash" })
                    Text("Cash Payment", modifier = Modifier.padding(end = 16.dp))
                    RadioButton(selected = paymentMethod == "Digital", onClick = { paymentMethod = "Digital" })
                    Text("UPI / Digital")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDemo, onCheckedChange = { isDemo = it })
                    Text("Demo Trial Mode (3 Days Free)")
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            val seatNo = if (autoAssignSeat && availableSeats.isNotEmpty()) availableSeats.first().seatNumber else selectedSeatNo
                            onRegisterSuccess(
                                name,
                                phone,
                                gender,
                                shift,
                                seatNo,
                                monthlyFeeText.toDoubleOrNull() ?: 600.0,
                                paymentMethod,
                                isDemo
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("⚡ Complete 1-Way Register", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
