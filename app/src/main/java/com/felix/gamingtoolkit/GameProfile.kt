package com.felix.gamingtoolkit

import android.content.Context

data class GameProfile(
    val game: String,
    val camera: Int,
    val ads: Int,
    val gyro: Int,
    val gyroAds: Int,
    val gyroEnabled: Boolean
)

class ProfileManager(context: Context) {
    private val prefs = context.getSharedPreferences("felix_profiles", Context.MODE_PRIVATE)

    fun save(profile: GameProfile) {
        val key = profile.game
        prefs.edit()
            .putInt("${key}_camera", profile.camera)
            .putInt("${key}_ads", profile.ads)
            .putInt("${key}_gyro", profile.gyro)
            .putInt("${key}_gyro_ads", profile.gyroAds)
            .putBoolean("${key}_gyro_enabled", profile.gyroEnabled)
            .apply()
    }

    fun load(game: String): GameProfile? {
        if (!prefs.contains("${game}_camera")) return null
        return GameProfile(
            game = game,
            camera = prefs.getInt("${game}_camera", 100),
            ads = prefs.getInt("${game}_ads", 100),
            gyro = prefs.getInt("${game}_gyro", 150),
            gyroAds = prefs.getInt("${game}_gyro_ads", 150),
            gyroEnabled = prefs.getBoolean("${game}_gyro_enabled", true)
        )
    }
}
