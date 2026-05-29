package com.example.ilmanlaatuapp

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ilmanlaatuapp.ui.theme.IlmanlaatuAppTheme
import com.example.ilmanlaatuapp.viewmodel.AirQualityViewModel
import java.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ButtonDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            IlmanlaatuAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AirQualityScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AirQualityScreen(
    modifier: Modifier = Modifier,
    viewModel: AirQualityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var date by remember { mutableStateOf("2024-01-15") }

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val monthText = (month + 1).toString().padStart(2, '0')
            val dayText = dayOfMonth.toString().padStart(2, '0')
            date = "$year-$monthText-$dayText"
        },
        2024,
        0,
        15
    )

    val minDate = Calendar.getInstance().apply {
        set(2024, 0, 1)
    }

    val maxDate = Calendar.getInstance().apply {
        set(2024, 0, 31)
    }

    datePicker.datePicker.minDate = minDate.timeInMillis
    datePicker.datePicker.maxDate = maxDate.timeInMillis

    LaunchedEffect(Unit) {
        viewModel.loadData(date = date)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ILMANLAATU",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF2E7D32)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Kaupunki: New York")
        Text("Mittauspaikka: Queens College")
        Text("Sensori: pm25")

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Päivämäärä") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { datePicker.show() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            )
        ) {
            Text("Valitse päivämäärä")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.loadData(date = date)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            )
        ) {
            Text("Hae data")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.loading) {
            Text("Ladataan dataa...")
        }

        uiState.error?.let {
            Text(
                text = "Virhe: $it",
                color = MaterialTheme.colorScheme.error
            )
        }

        uiState.count?.let {
            InfoCard(
                title = "Mittausten määrä",
                text = "${it.measurement_count} mittausta"
            )
        }

        uiState.average?.let {
            InfoCard(
                title = "Päivän keskiarvo",
                text = "${it.average_value ?: 0.0} ${it.unit}"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Päivän mittaukset",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF2E7D32),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.measurements) { measurement ->
                MeasurementCard(
                    time = measurement.measured_at_utc,
                    value = measurement.value,
                    unit = measurement.unit
                )
            }
        }
    }
}

@Composable
fun InfoCard(title: String, text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = Color(0xFFE8E8E8)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF2E7D32)
            )
            Text(text = text)
        }
    }
}

@Composable
fun MeasurementCard(time: String, value: Double, unit: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = Color(0xFFF1F1F1)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = time)
            Text(
                text = "$value $unit",
                color = Color(0xFF2E7D32)
            )
        }
    }
}