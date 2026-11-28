package com.poupoinc.app.domain.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.poupoinc.app.R
import com.poupoinc.app.data.preferences.UserPreferencesRepository
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SoundEffectsManager(
    private val context: Context,
    private val preferencesRepository: UserPreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val audioManager: AudioManager? =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundEnabled: Boolean = true

    @Volatile
    private var released: Boolean = false

    private val loadedSoundIds: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    private val soundPool: SoundPool? = runCatching {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(attributes)
            .build()
            .apply {
                setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSoundIds.add(sampleId)
                    }
                }
            }
    }.getOrNull()

    private val depositSoundId: Int = loadSafe(R.raw.sfx_coin_deposit)
    private val withdrawSoundId: Int = loadSafe(R.raw.sfx_withdraw)
    private val goalReachedSoundId: Int = loadSafe(R.raw.sfx_goal_reached)
    private val oincSoundId: Int = loadSafe(R.raw.sfx_oinc)

    init {
        scope.launch {
            preferencesRepository.preferences
                .catch { /* keep last known preference */ }
                .collect { prefs ->
                    soundEnabled = prefs.soundEnabled
                }
        }
    }

    fun playDeposit() {
        playIfAllowed(depositSoundId, volume = 0.9f)
    }

    fun playWithdraw() {
        playIfAllowed(withdrawSoundId, volume = 0.85f)
    }

    fun playGoalReached() {
        playIfAllowed(goalReachedSoundId, volume = 1.0f)
    }

    fun playOinc() {
        playIfAllowed(oincSoundId, volume = 0.9f)
    }

    fun release() {
        if (released) return
        released = true
        scope.cancel()
        loadedSoundIds.clear()
        runCatching { soundPool?.release() }
    }

    private fun loadSafe(rawResId: Int): Int {
        val pool = soundPool ?: return UNLOADED_ID
        return runCatching { pool.load(appContext, rawResId, 1) }.getOrDefault(UNLOADED_ID)
    }

    private fun playIfAllowed(soundId: Int, volume: Float) {
        if (released || !soundEnabled || soundId == UNLOADED_ID) return
        if (!loadedSoundIds.contains(soundId)) return
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        if (ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        runCatching {
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }

    private companion object {
        const val MAX_STREAMS = 4
        const val UNLOADED_ID = 0
    }
}
