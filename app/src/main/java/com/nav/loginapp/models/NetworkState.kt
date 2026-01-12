package com.nav.loginapp.models

import org.json.JSONObject

sealed class NetworkState {
    data object Loading : NetworkState()
    data class Success(val publicIp: String, val geoData: JSONObject) : NetworkState()
    data class Error(val message: String) : NetworkState()
}