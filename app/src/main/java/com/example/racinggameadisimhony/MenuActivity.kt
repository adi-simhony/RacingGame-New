package com.example.racinggameadisimhony

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViewById<Button>(R.id.btn_slow).setOnClickListener { startGame("slow") }
        findViewById<Button>(R.id.btn_fast).setOnClickListener { startGame("fast") }
        findViewById<Button>(R.id.btn_sensor).setOnClickListener { startGame("sensor") }
        findViewById<Button>(R.id.btn_high_scores).setOnClickListener {
            startActivity(Intent(this, HighScoresActivity::class.java))
        }
    }

    private fun startGame(mode: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("GAME_MODE", mode)
        startActivity(intent)
        finish()
    }
}