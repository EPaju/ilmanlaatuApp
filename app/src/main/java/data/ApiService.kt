package com.example.ilmanlaatuapp.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class MeasurementResponse(
    val location_id: Int,
    val date: String,
    val count: Int,
    val measurements: List<Measurement>
)

data class Measurement(
    val id: Int,
    val sensor_id: Int,
    val parameter_name: String,
    val parameter_display_name: String?,
    val measured_at_utc: String,
    val measured_at_local: String?,
    val value: Double,
    val unit: String,
    val latitude: Double?,
    val longitude: Double?,
    val source_name: String?
)

data class CountResponse(
    val location_id: Int,
    val measurement_count: Int
)

data class AverageResponse(
    val location_id: Int,
    val sensor_id: Int,
    val date: String,
    val parameter_name: String,
    val parameter_display_name: String?,
    val unit: String,
    val measurement_count: Int,
    val average_value: Double?
)

interface ApiService {
    @GET("locations/{locationId}/measurements")
    suspend fun getDailyMeasurements(
        @Path("locationId") locationId: Int,
        @Query("date") date: String
    ): MeasurementResponse

    @GET("locations/{locationId}/measurements/count")
    suspend fun getMeasurementCount(
        @Path("locationId") locationId: Int
    ): CountResponse

    @GET("locations/{locationId}/sensors/{sensorId}/daily-average")
    suspend fun getDailyAverage(
        @Path("locationId") locationId: Int,
        @Path("sensorId") sensorId: Int,
        @Query("date") date: String
    ): AverageResponse
}