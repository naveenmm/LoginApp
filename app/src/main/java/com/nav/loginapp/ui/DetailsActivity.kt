package com.nav.loginapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nav.loginapp.NetworkUtils
import com.nav.loginapp.R
import com.nav.loginapp.models.NetworkState
import kotlinx.coroutines.launch
import org.json.JSONObject

class DetailsActivity : AppCompatActivity() {

    private lateinit var publicIpView: TextView
    private lateinit var location: TextView
    private lateinit var org: TextView
    private lateinit var loader: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        publicIpView = findViewById(R.id.publicIpView)
        location = findViewById(R.id.location)
        org = findViewById(R.id.tvOrg)
        loader = findViewById(R.id.detailsLoader)

        lifecycleScope.launch {
            NetworkUtils.getIpDetails().collect { state ->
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