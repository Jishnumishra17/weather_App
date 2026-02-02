// File: WeatherViewModel.kt
package com.example.weatherapp

import androidx.lifecycle.*
import api.Networkresponse
import api.RetrofitInstance
import api.WheatherModel
import api.constant
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val weatherApi = RetrofitInstance.weatherApi
    private val _weatherResult = MutableLiveData<Networkresponse<WheatherModel>>()
    val weatherResult: LiveData<Networkresponse<WheatherModel>> = _weatherResult


    fun getdata(city: String) {
        _weatherResult.value = Networkresponse.Loading
        viewModelScope.launch {
            try {
                val response = weatherApi.getwheather(constant.apikey, city)
                if (response.isSuccessful) {
                    response.body()?.let {
                        _weatherResult.value = Networkresponse.Success(it)
                    }
                } else {
                    _weatherResult.value = Networkresponse.Error("Failed to load data")
                }
            } catch (e: Exception) {
                _weatherResult.value = Networkresponse.Error("Failed to load data")
            }
        }
    }
}
