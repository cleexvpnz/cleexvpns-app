package com.cleex.vpns

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val configUrl = "https://raw.githubusercontent.com/cleexvpnz/cleexvpns-config/main/servers.json"

    private val serverNames = mutableListOf<String>()
    private val serverConfigs = mutableListOf<String>()
    private var selectedIndex = 0
    private var isConnected = false
    private var adminTapCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val btnConnect = findViewById<Button>(R.id.btnConnect)
        val listServers = findViewById<ListView>(R.id.listServers)

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_single_choice, serverNames)
        listServers.adapter = adapter
        listServers.choiceMode = ListView.CHOICE_MODE_SINGLE

        fetchServers(adapter, tvStatus)

        listServers.setOnItemClickListener { _, _, position, _ ->
            selectedIndex = position
        }

        btnConnect.setOnClickListener {
            if (serverConfigs.isEmpty()) {
                Toast.makeText(this, "Kod bulunamadı!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            isConnected = !isConnected
            if (isConnected) {
                btnConnect.text = "KES"
                tvStatus.text = "Bağlandı: ${serverNames[selectedIndex]}"
            } else {
                btnConnect.text = "BAĞLAN"
                tvStatus.text = "Bağlı değil"
            }
        }

        tvTitle.setOnClickListener {
            adminTapCount++
            if (adminTapCount >= 5) {
                adminTapCount = 0
                showAdminDialog()
            }
        }
    }

    private fun fetchServers(adapter: ArrayAdapter<String>, tvStatus: TextView) {
        thread {
            try {
                val jsonText = URL(configUrl).readText()
                val arr = JSONArray(jsonText)
                val names = mutableListOf<String>()
                val configs = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    names.add(obj.getString("name"))
                    configs.add(obj.getString("config"))
                }
                runOnUiThread {
                    serverNames.clear()
                    serverConfigs.clear()
                    serverNames.addAll(names)
                    serverConfigs.addAll(configs)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    tvStatus.text = "Sunucu listesi yüklenemedi"
                }
            }
        }
    }

    private fun showAdminDialog() {
        val input = EditText(this)
        input.hint = "Admin şifresi"
        AlertDialog.Builder(this)
            .setTitle("Admin Girişi")
            .setView(input)
            .setPositiveButton("Giriş") { _, _ ->
                if (input.text.toString() == "1234") {
                    Toast.makeText(this, "Kodları GitHub servers.json dosyasından güncelleyebilirsiniz.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Hatalı şifre!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }
}
