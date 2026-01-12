package com.nav.loginapp

import com.nav.loginapp.models.NetworkState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object NetworkUtils {

    fun getIpDetails() = flow {
        emit(NetworkState.Loading)
        try {
            val ipJson = URL("https://api.ipify.org?format=json").readText()
            val publicIp = JSONObject(ipJson).getString("ip")
            val geoJson = URL("https://ipinfo.io/$publicIp/geo").readText()
            val geoData = JSONObject(geoJson)
            emit(NetworkState.Success(publicIp, geoData))
        } catch (e: Exception) {
            emit(NetworkState.Error(e.localizedMessage ?: "Network Error"))
        }
    }.flowOn(Dispatchers.IO)

    private fun URL.readText(): String {
        val connection = this.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        return try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                throw Exception("HTTP Error: ${connection.responseCode}")
            }
        } finally {
            connection.disconnect()
        }
    }
}