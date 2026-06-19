package com.example.racinggameadisimhony

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import kotlin.random.Random

class MainActivity : AppCompatActivity(), SensorEventListener {

    private var chefPosition = 2
    private var distance = 0
    private var coins = 0
    private var lives = 3
    private var coinLane = 0
    private var coinY = 0f
    private var isGameOver = false

    private var isSensorMode = false
    private var fallSpeed = 15f
    private var lastMoveTime: Long = 0

    private lateinit var obstacles: Array<ImageView>
    private lateinit var chefs: Array<ImageView>
    private lateinit var hearts: Array<ImageView>
    private lateinit var odometerText: TextView
    private lateinit var roadLayout: View
    private lateinit var coin: ImageView

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private val handler = Handler(Looper.getMainLooper())
    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!isGameOver) {
                moveElements()
                generateRandomObstacle()
                generateRandomCoin()
                distance++
                odometerText.text = "Distance: $distance m | Coins: $coins"
                checkCollisions()
                handler.postDelayed(this, 50)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val mode = intent.getStringExtra("GAME_MODE") ?: "slow"
        isSensorMode = (mode == "sensor")
        fallSpeed = if (mode == "fast") 25f else 15f

        odometerText = findViewById(R.id.odometer_text)
        roadLayout = findViewById(R.id.road_layout)
        coin = findViewById(R.id.coin)
        obstacles = arrayOf(
            findViewById(R.id.obstacle_0), findViewById(R.id.obstacle_1),
            findViewById(R.id.obstacle_2), findViewById(R.id.obstacle_3), findViewById(R.id.obstacle_4)
        )
        chefs = arrayOf(
            findViewById(R.id.chef0), findViewById(R.id.chef1), findViewById(R.id.chef2),
            findViewById(R.id.chef3), findViewById(R.id.chef4)
        )
        hearts = arrayOf(findViewById(R.id.heart1), findViewById(R.id.heart2), findViewById(R.id.heart3))

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val btnLeft = findViewById<ImageButton>(R.id.btn_left)
        val btnRight = findViewById<ImageButton>(R.id.btn_right)

        if (isSensorMode) {
            btnLeft.visibility = View.GONE
            btnRight.visibility = View.GONE
        } else {
            btnLeft.setOnClickListener { if (chefPosition > 0) { chefPosition--; updateChefVisibility() } }
            btnRight.setOnClickListener { if (chefPosition < 4) { chefPosition++; updateChefVisibility() } }
        }

        // Request location permission so we can tag high scores with a location
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                100
            )
        }

        startGame()
    }

    // ── Location ──────────────────────────────────────────────────────────────

    private fun getLastLocation(): Location? {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return null

        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return try {
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: Exception) {
            null
        }
    }

    // ── Game over ─────────────────────────────────────────────────────────────

    private fun handleGameOver() {
        isGameOver = true
        handler.removeCallbacks(gameRunnable)

        val finalScore = distance + coins
        val location = getLastLocation()
        val lat = location?.latitude ?: 0.0
        val lng = location?.longitude ?: 0.0

        if (ScoreManager.isTopScore(this, finalScore)) {
            val input = EditText(this).apply { hint = "Your name" }
            AlertDialog.Builder(this)
                .setTitle("🏆 New High Score!  $finalScore pts")
                .setMessage("Distance: $distance  |  Coins: $coins")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val name = input.text.toString().trim().ifBlank { "Player" }
                    ScoreManager.addScore(this, ScoreEntry(name, finalScore, lat, lng))
                    goToMenu()
                }
                .setNegativeButton("Skip") { _, _ -> goToMenu() }
                .setCancelable(false)
                .show()
        } else {
            AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage("Score: $finalScore pts\nDistance: $distance  |  Coins: $coins")
                .setPositiveButton("Menu") { _, _ -> goToMenu() }
                .setNegativeButton("Play Again") { _, _ -> startGame() }
                .setCancelable(false)
                .show()
        }
    }

    private fun goToMenu() {
        startActivity(Intent(this, MenuActivity::class.java))
        finish()
    }

    // ── Sensor ────────────────────────────────────────────────────────────────

    override fun onSensorChanged(event: SensorEvent?) {
        if (isSensorMode && event != null) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMoveTime > 500) {
                val x = event.values[0]
                if (x > 6f && chefPosition > 0) {
                    chefPosition--; updateChefVisibility(); lastMoveTime = currentTime
                } else if (x < -6f && chefPosition < 4) {
                    chefPosition++; updateChefVisibility(); lastMoveTime = currentTime
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        if (isSensorMode) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private fun updateChefVisibility() {
        for (i in 0..4) chefs[i].visibility = if (i == chefPosition) View.VISIBLE else View.INVISIBLE
    }

    private fun updateHearts() {
        for (i in 0..2) hearts[i].visibility = if (i < lives) View.VISIBLE else View.INVISIBLE
    }

    // ── Game loop ─────────────────────────────────────────────────────────────

    private fun moveElements() {
        for (i in 0..4) {
            if (obstacles[i].visibility == View.VISIBLE) {
                obstacles[i].y += fallSpeed
                if (obstacles[i].y > roadLayout.height.toFloat()) obstacles[i].visibility = View.INVISIBLE
            }
        }
        if (coin.visibility == View.VISIBLE) {
            coinY += fallSpeed
            val laneWidth = roadLayout.width / 5f
            coin.x = coinLane * laneWidth + laneWidth / 2f - coin.width / 2f
            coin.y = coinY
            if (coinY > roadLayout.height.toFloat()) coin.visibility = View.INVISIBLE
        }
    }

    private fun checkCollisions() {
        // Use the chef row's actual Y position for pixel-perfect collision
        val chefRowY = chefs[2].y.takeIf { it > 0f } ?: (roadLayout.height - 350f)

        for (i in 0..4) {
            if (obstacles[i].visibility == View.VISIBLE &&
                obstacles[i].y + obstacles[i].height >= chefRowY) {
                obstacles[i].visibility = View.INVISIBLE
                if (i == chefPosition) {
                    lives--
                    updateHearts()
                    MediaPlayer.create(this, R.raw.crash)?.start()
                    Toast.makeText(this, "Watch out! 🔪", Toast.LENGTH_SHORT).show()
                    if (lives <= 0) handleGameOver()
                }
            }
        }
        if (coin.visibility == View.VISIBLE && coinY + coin.height >= chefRowY) {
            coin.visibility = View.INVISIBLE
            if (coinLane == chefPosition) coins++
        }
    }

    private fun startGame() {
        isGameOver = false
        distance = 0; coins = 0; lives = 3; chefPosition = 2
        updateChefVisibility()
        updateHearts()
        handler.removeCallbacks(gameRunnable)
        for (o in obstacles) o.visibility = View.INVISIBLE
        coin.visibility = View.INVISIBLE
        handler.post(gameRunnable)
    }

    private fun generateRandomObstacle() {
        if (Random.nextFloat() < 0.08f) {
            val l = Random.nextInt(5)
            if (obstacles[l].visibility == View.INVISIBLE) {
                obstacles[l].visibility = View.VISIBLE
                obstacles[l].y = -100f
            }
        }
    }

    private fun generateRandomCoin() {
        if (coin.visibility == View.INVISIBLE && Random.nextFloat() < 0.02f) {
            coinLane = Random.nextInt(5)
            coin.visibility = View.VISIBLE
            coinY = -100f
        }
    }
}