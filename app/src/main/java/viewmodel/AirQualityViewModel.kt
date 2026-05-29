package com.example.ilmanlaatuapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ilmanlaatuapp.data.AverageResponse
import com.example.ilmanlaatuapp.data.CountResponse
import com.example.ilmanlaatuapp.data.Measurement
import com.example.ilmanlaatuapp.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AirQualityUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val count: CountResponse? = null,
    val average: AverageResponse? = null,
    val measurements: List<Measurement> = emptyList()
)

class AirQualityViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AirQualityUiState())
    val uiState: StateFlow<AirQualityUiState> = _uiState.asStateFlow()

    fun loadData(date: String = "2024-01-15") {
        viewModelScope.launch {
            _uiState.value = AirQualityUiState(loading = true)

            try {
                val locationId = 2178
                val sensorId = 3917

                val count = RetrofitClient.api.getMeasurementCount(locationId)
                val average = RetrofitClient.api.getDailyAverage(locationId, sensorId, date)
                val measurements = RetrofitClient.api.getDailyMeasurements(locationId, date)

                _uiState.value = AirQualityUiState(
                    loading = false,
                    count = count,
                    average = average,
                    measurements = measurements.measurements
                )
            } catch (e: Exception) {
                _uiState.value = AirQualityUiState(
                    loading = false,
                    error = e.message ?: "Datan hakeminen epäonnistui"
                )
            }
        }
    }
}