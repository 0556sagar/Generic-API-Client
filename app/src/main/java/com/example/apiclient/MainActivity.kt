package com.example.apiclient

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etBaseUrl = findViewById<EditText>(R.id.etBaseUrl)
        val etApiKey = findViewById<EditText>(R.id.etApiKey)
        val etParamName = findViewById<EditText>(R.id.etParamName)
        val etQueryValue = findViewById<EditText>(R.id.etQueryValue)
        val btnFetch = findViewById<Button>(R.id.btnFetch)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        val prefs = getSharedPreferences("ApiConfig", Context.MODE_PRIVATE)
        etBaseUrl.setText(prefs.getString("base_url", ""))
        etApiKey.setText(prefs.getString("api_key", ""))
        etParamName.setText(prefs.getString("param_name", ""))

        btnFetch.setOnClickListener {
            val baseUrl = etBaseUrl.text.toString().trim()
            val apiKey = etApiKey.text.toString().trim()
            val paramName = etParamName.text.toString().trim()
            val queryValue = etQueryValue.text.toString().trim()

            if (baseUrl.isEmpty() || queryValue.isEmpty()) {
                Toast.makeText(this, "URL and Value are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().apply {
                putString("base_url", baseUrl)
                putString("api_key", apiKey)
                putString("param_name", paramName)
                apply()
            }

            tvResult.text = "Loading..."
            fetchApiData(baseUrl, apiKey, paramName, queryValue, tvResult)
        }
    }

    private fun fetchApiData(
        baseUrl: String,
        apiKey: String,
        paramName: String,
        queryValue: String,
        tvResult: TextView
    ) {
        val urlBuilder = baseUrl.toHttpUrlOrNull()?.newBuilder()
        if (urlBuilder == null) {
            tvResult.text = "Error: Invalid Base URL"
            return
        }

        if (apiKey.isNotEmpty()) {
            urlBuilder.addQueryParameter("key", apiKey)
        }
        if (paramName.isNotEmpty()) {
            urlBuilder.addQueryParameter(paramName, queryValue)
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    tvResult.text = "Network Error: ${e.message}"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string() ?: "Empty Response"
                runOnUiThread {
                    try {
                        val json = JSONObject(responseBody)
                        tvResult.text = json.toString(4)
                    } catch (e: Exception) {
                        tvResult.text = responseBody
                    }
                }
            }
        })
    }
}
