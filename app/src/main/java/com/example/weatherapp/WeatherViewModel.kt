package com.example.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.Constant
import com.example.weatherapp.api.NetworkResponse
import com.example.weatherapp.api.RetrofitInstance
import com.example.weatherapp.api.WeatherModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WeatherViewModel: ViewModel() {
    private  val weatherApi = RetrofitInstance.weatherApi
    private val _weatherResult = MutableLiveData<NetworkResponse<WeatherModel>>()
   val weatherResult : LiveData<NetworkResponse<WeatherModel>> = _weatherResult
    fun getData(city: String) {
        val query = city.trim()
        if (query.isEmpty()) {
            _weatherResult.value = NetworkResponse.Error("Enter a city name")
            return
        }
        _weatherResult.value = NetworkResponse.Loading
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    weatherApi.getWeather(Constant.apiKey, query)
                }
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        _weatherResult.value = NetworkResponse.Success(body)
                    } else {
                        _weatherResult.value =
                            NetworkResponse.Error("Could not read weather (check API key / network)")
                    }
                } else {
                    _weatherResult.value =
                        NetworkResponse.Error("Failed to load: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _weatherResult.value =
                    NetworkResponse.Error("Failed to load: ${e.message ?: "unknown error"}")
            }
        }
    }
}