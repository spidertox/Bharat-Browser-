package com.bharat.browser.feature.farmer

import androidx.lifecycle.ViewModel
import com.bharat.browser.R
import com.bharat.browser.data.local.IndianStatesData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.math.abs

data class WeatherData(
    val locationLabel: String,
    val temperatureCelsius: Int,
    val condition: String,
    val humidityPercent: Int,
    val windSpeedKmh: Int,
    val rainForecast: String,
)

data class MandiPriceItem(
    val commodity: String,
    val commodityHindi: String,
    val pricePerQuintal: String,
    val market: String,
    val date: String,
)

data class FarmerSchemeItem(
    val title: String,
    val titleHindi: String,
    val description: String,
    val url: String,
    val icon: String,
    val logoResId: Int? = null,
)

/**
 * ViewModel for Farmer Mode providing state/district selection, sample weather, mandi prices, and official schemes.
 */
@HiltViewModel
class FarmerViewModel @Inject constructor() : ViewModel() {

    private val allStates: List<String> = IndianStatesData.states.keys.toList()
    private val initialState: String = allStates.firstOrNull() ?: "Uttar Pradesh"
    private val initialDistricts: List<String> = IndianStatesData.states[initialState].orEmpty()
    private val initialDistrict: String = initialDistricts.firstOrNull() ?: ""

    private val _states = MutableStateFlow(allStates)
    val states: StateFlow<List<String>> = _states.asStateFlow()

    private val _selectedState = MutableStateFlow(initialState)
    val selectedState: StateFlow<String> = _selectedState.asStateFlow()

    private val _districts = MutableStateFlow(initialDistricts)
    val districts: StateFlow<List<String>> = _districts.asStateFlow()

    private val _selectedDistrict = MutableStateFlow(initialDistrict)
    val selectedDistrict: StateFlow<String> = _selectedDistrict.asStateFlow()

    private val _weatherData = MutableStateFlow(buildSampleWeather(initialState, initialDistrict, offset = 0))
    val weatherData: StateFlow<WeatherData> = _weatherData.asStateFlow()

    private val _mandiPrices = MutableStateFlow(buildSampleMandiPrices(initialState, initialDistrict, offset = 0))
    val mandiPrices: StateFlow<List<MandiPriceItem>> = _mandiPrices.asStateFlow()

    private val _refreshCount = MutableStateFlow(0)
    val refreshCount: StateFlow<Int> = _refreshCount.asStateFlow()

    val govtSchemes: List<FarmerSchemeItem> = listOf(
        FarmerSchemeItem(
            title = "PM Kisan Samman Nidhi",
            titleHindi = "पीएम किसान सम्मान निधि",
            description = "₹6,000 annual direct income support for eligible farmer families.",
            url = "https://pmkisan.gov.in",
            icon = "🌾",
        ),
        FarmerSchemeItem(
            title = "Pradhan Mantri Fasal Bima Yojana",
            titleHindi = "प्रधानमंत्री फसल बीमा योजना",
            description = "Crop insurance protection against natural calamities and yield loss.",
            url = "https://pmfby.gov.in",
            icon = "🛡️",
        ),
        FarmerSchemeItem(
            title = "Kisan Credit Card (KCC)",
            titleHindi = "किसान क्रेडिट कार्ड",
            description = "Affordable short-term credit for seeds, fertilizers, and farm needs.",
            url = "https://www.myscheme.gov.in/schemes/kcc",
            icon = "💳",
            logoResId = R.drawable.shortcut_kisan_card,
        ),
    )

    fun selectState(state: String) {
        if (state !in IndianStatesData.states) return
        val newDistricts = IndianStatesData.states[state].orEmpty()
        val newDistrict = newDistricts.firstOrNull().orEmpty()
        _selectedState.value = state
        _districts.value = newDistricts
        _selectedDistrict.value = newDistrict
        updateSampleData(state, newDistrict)
    }

    fun selectDistrict(district: String) {
        val currentDistricts = _districts.value
        if (district !in currentDistricts) return
        _selectedDistrict.value = district
        updateSampleData(_selectedState.value, district)
    }

    fun refreshData() {
        _refreshCount.value += 1
        updateSampleData(_selectedState.value, _selectedDistrict.value)
    }

    private fun updateSampleData(state: String, district: String) {
        val offset = _refreshCount.value
        _weatherData.value = buildSampleWeather(state, district, offset)
        _mandiPrices.value = buildSampleMandiPrices(state, district, offset)
    }

    private fun buildSampleWeather(state: String, district: String, offset: Int): WeatherData {
        val seed = abs((state + district).hashCode()) + offset
        val temp = 22 + (seed % 15)
        val humidity = 42 + (seed % 40)
        val wind = 6 + (seed % 16)
        val conditions = listOf("Clear & Sunny", "Partly Cloudy", "Light Breeze", "Humid & Warm")
        val rainForecasts = listOf(
            "10% chance • Dry conditions expected",
            "25% chance • Light evening showers possible",
            "5% chance • Ideal for harvesting",
            "40% chance • Moderate rain likely tomorrow",
        )
        return WeatherData(
            locationLabel = if (district.isNotBlank()) "$district, $state" else state,
            temperatureCelsius = temp,
            condition = conditions[seed % conditions.size],
            humidityPercent = humidity,
            windSpeedKmh = wind,
            rainForecast = rainForecasts[seed % rainForecasts.size],
        )
    }

    private fun buildSampleMandiPrices(state: String, district: String, offset: Int): List<MandiPriceItem> {
        val seed = abs((state + district).hashCode()) + offset
        val marketName = if (district.isNotBlank()) "$district Mandi" else "$state Central Mandi"
        val sampleDate = "Demo • Today"

        fun formatPrice(base: Int, variance: Int): String {
            val delta = ((seed % variance) - (variance / 2))
            return "₹${base + delta}"
        }

        return listOf(
            MandiPriceItem("Wheat", "गेहूँ", formatPrice(2350, 220), marketName, sampleDate),
            MandiPriceItem("Rice", "धान / चावल", formatPrice(2980, 300), marketName, sampleDate),
            MandiPriceItem("Cotton", "कपास", formatPrice(6850, 450), marketName, sampleDate),
            MandiPriceItem("Sugarcane", "गन्ना", formatPrice(355, 40), marketName, sampleDate),
            MandiPriceItem("Onion", "प्याज", formatPrice(1820, 400), marketName, sampleDate),
            MandiPriceItem("Tomato", "टमाटर", formatPrice(1640, 480), marketName, sampleDate),
        )
    }
}
