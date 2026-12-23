package com.felix.gamingtoolkit

import android.app.Activity
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Choreographer
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity(), SensorEventListener, Choreographer.FrameCallback {
    private lateinit var sensorManager: SensorManager
    private var gyroSensor: Sensor? = null
    private lateinit var profileManager: ProfileManager
    private lateinit var deviceMonitor: DeviceMonitor

    private lateinit var fpsText: TextView
    private lateinit var refreshText: TextView
    private lateinit var memoryText: TextView
    private lateinit var thermalText: TextView
    private lateinit var gyroText: TextView
    private lateinit var gameSpinner: Spinner
    private lateinit var speedSpinner: Spinner
    private lateinit var gyroSpinner: Spinner
    private lateinit var intensity: SeekBar
    private lateinit var intensityText: TextView
    private lateinit var resultText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var frameCount = 0
    private var lastFrameTime = 0L
    private var toolkitFps = 0
    private var gyroX = 0f
    private var gyroY = 0f
    private var gyroZ = 0f

    private val monitorRunnable = object : Runnable {
        override fun run() {
            updateDeviceStats()
            handler.postDelayed(this, 2000)
        }
    }

    private val games = listOf("PUBG Mobile", "Blood Strike", "COD Mobile", "Roblox", "Other")
    private val speeds = listOf("Slow", "Balanced", "Fast", "Very Fast")
    private val gyroModes = listOf("No Gyroscope", "Gyroscope", "ADS Gyroscope", "Both")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profileManager = ProfileManager(this)
        deviceMonitor = DeviceMonitor(this)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        buildInterface()
        updateDeviceStats()
        loadSelectedProfile()
    }

    private fun buildInterface() {
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(0xFF10151B.toInt())
        }
        scroll.addView(page)
        setContentView(scroll)

        fun heading(text: String, size: Float = 18f) {
            page.addView(TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(0xFF7CFFB2.toInt())
                setPadding(0, dp(14), 0, dp(8))
            })
        }
        fun label(text: String): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = 14f
                setTextColor(0xFFE8EDF2.toInt())
                setPadding(0, dp(7), 0, dp(5))
                page.addView(this)
            }
        }
        fun spinner(items: List<String>): Spinner {
            val view = Spinner(this)
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
            view.adapter = adapter
            page.addView(view, matchWrap())
            return view
        }
        fun actionButton(text: String, action: () -> Unit) {
            page.addView(Button(this).apply {
                this.text = text
                setOnClickListener { action() }
            }, matchWrap())
        }

        heading("FELIX GAMING TOOLKIT", 23f)
        label("Device profile: TECNO Spark 40 • 4GB RAM")
        heading("LIVE DEVICE MONITOR")
        fpsText = label("Toolkit FPS: measuring…")
        refreshText = label("Display refresh rate: reading…")
        memoryText = label("Memory: reading…")
        thermalText = label("Thermal status: reading…")
        gyroText = label("Gyroscope: checking sensor…")

        heading("SENSITIVITY PROFILE")
        label("Select game")
        gameSpinner = spinner(games)
        gameSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadSelectedProfile()
            }
        }

        label("Aim response")
        speedSpinner = spinner(speeds)
        label("Gyroscope mode")
        gyroSpinner = spinner(gyroModes)
        label("Sensitivity strength")
        intensity = SeekBar(this).apply {
            max = 100
            progress = 55
        }
        page.addView(intensity, matchWrap())
        intensityText = label("Strength: 55%")
        intensity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                intensityText.text = "Strength: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        actionButton("GENERATE SENSITIVITY") { generateProfile() }
        actionButton("SAVE PROFILE") { saveProfile() }
        actionButton("SHARE PROFILE") { shareProfile() }

        heading("GENERATED SETTINGS")
        resultText = label("Generate a profile to see suggested starting values.")
        heading("IMPORTANT")
        label("FPS shown here measures this toolkit's own UI rendering, not the FPS inside another game. Sensitivity values are starting estimates; enter and fine-tune them inside the game's own settings. This app does not modify games, unlock paid skins, or bypass anti-cheat.")
    }

    private fun generateProfile(): GameProfile {
        val strength = intensity.progress
        val speedFactor = when (speedSpinner.selectedItemPosition) {
            0 -> 0.82
            1 -> 1.0
            2 -> 1.15
            else -> 1.28
        }
        val base = (70 + strength * 1.1) * speedFactor
        val gyroMode = gyroSpinner.selectedItemPosition
        val gyroOn = gyroMode != 0
        val camera = base.roundToInt().coerceIn(30, 300)
        val ads = (base * 0.82).roundToInt().coerceIn(25, 250)
        val gyro = if (gyroOn) (base * 1.65).roundToInt().coerceIn(50, 400) else 0
        val gyroAds = if (gyroOn) (base * 1.35).roundToInt().coerceIn(40, 350) else 0
        val profile = GameProfile(
            game = gameSpinner.selectedItem.toString(),
            camera = camera,
            ads = ads,
            gyro = gyro,
            gyroAds = gyroAds,
            gyroEnabled = gyroOn
        )
        resultText.text = formatProfile(profile) + "\n\nThese are generic starting estimates, not official game presets."
        return profile
    }

    private fun saveProfile() {
        val profile = generateProfile()
        profileManager.save(profile)
        Toast.makeText(this, "Profile saved on this device", Toast.LENGTH_SHORT).show()
    }

    private fun loadSelectedProfile() {
        if (!::gameSpinner.isInitialized || !::resultText.isInitialized) return
        val game = gameSpinner.selectedItem?.toString() ?: return
        val saved = profileManager.load(game) ?: return
        resultText.text = "Saved profile\n" + formatProfile(saved)
    }

    private fun shareProfile() {
        val profile = generateProfile()
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "FELIX Gaming Toolkit profile")
            putExtra(Intent.EXTRA_TEXT, "FELIX GAMING TOOLKIT\n${formatProfile(profile)}\nGeneric starting estimates; tune in-game.")
        }
        startActivity(Intent.createChooser(send, "Share gaming profile"))
    }

    private fun formatProfile(p: GameProfile): String {
        return "Game: ${p.game}\nCamera: ${p.camera}\nADS: ${p.ads}\nGyroscope: ${p.gyro}\nGyro ADS: ${p.gyroAds}\nGyro enabled: ${if (p.gyroEnabled) "Yes" else "No"}"
    }

    private fun updateDeviceStats() {
        val stats = deviceMonitor.collect()
        memoryText.text = "App memory: ${stats.appMemoryMb} MB • Available RAM: ${stats.availableRamMb} MB / ${stats.totalRamMb} MB"
        thermalText.text = "Thermal status: ${stats.thermalStatus}"
        val hz = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display?.refreshRate ?: 0f else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.refreshRate
        }
        refreshText.text = String.format(Locale.US, "Display refresh rate: %.0f Hz", hz)
        fpsText.text = "Toolkit FPS: $toolkitFps (not game FPS)"
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_GYROSCOPE) return
        gyroX = event.values[0]
        gyroY = event.values[1]
        gyroZ = event.values[2]
        gyroText.text = String.format(Locale.US, "Gyroscope: X %.2f • Y %.2f • Z %.2f rad/s", gyroX, gyroY, gyroZ)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun doFrame(frameTimeNanos: Long) {
        if (lastFrameTime != 0L) {
            frameCount++
            val elapsed = frameTimeNanos - lastFrameTime
            if (elapsed >= 1_000_000_000L) {
                toolkitFps = (frameCount * 1_000_000_000.0 / elapsed).roundToInt()
                frameCount = 0
                lastFrameTime = frameTimeNanos
                fpsText.text = "Toolkit FPS: $toolkitFps (not game FPS)"
            }
        } else {
            lastFrameTime = frameTimeNanos
        }
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onResume() {
        super.onResume()
        handler.post(monitorRunnable)
        gyroSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        lastFrameTime = 0L
        frameCount = 0
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(monitorRunnable)
        sensorManager.unregisterListener(this)
        Choreographer.getInstance().removeFrameCallback(this)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()
    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}
