package com.nav.loginapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nav.loginapp.NetworkInfo
import com.nav.loginapp.NetworkState
import com.nav.loginapp.R
import kotlinx.coroutines.launch
import org.json.JSONObject

class DetailsActivity : AppCompatActivity() {

    private lateinit var publicIpView: TextView
    private lateinit var location: TextView
    private lateinit var org: TextView
    private lateinit var loader: ProgressBar
    private val repository = NetworkInfo()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)
        publicIpView = findViewById(R.id.publicIpView)
        location = findViewById(R.id.location)
        org = findViewById(R.id.tvOrg)
        loader = findViewById(R.id.detailsLoader)

        lifecycleScope.launch {
            repository.getIpDetails().collect { state ->
                when (state) {
                    is NetworkState.Loading -> {
                        loader.visibility = View.VISIBLE
                    }
                    is NetworkState.Success -> {
                        loader.visibility = View.GONE
                        updateUI(state.publicIp, state.geoData)
                    }
                    is NetworkState.Error -> {
                        loader.visibility = View.GONE
                        publicIpView.text = "Error loading details"
                    }
                }
            }
        }
    }

    private fun updateUI(ip: String, geo: JSONObject) {
        publicIpView.text = ip
        location.text = "${geo.optString("city")}, ${geo.optString("region")}"
        org.text = geo.optString("org")
    }
}