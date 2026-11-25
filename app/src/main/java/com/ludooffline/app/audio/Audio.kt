package com.ludooffline.app.audio
import android.content.Context
import android.media.*
import android.os.*
import com.ludooffline.app.R
import com.ludooffline.app.model.AppSettings
import kotlinx.coroutines.*

/** Original bundled sounds via SoundPool (short SFX) + MediaPlayer (looping music). Respects settings + audio focus. */
class SoundManager(private val context: Context) {
    private val pool: SoundPool = SoundPool.Builder().setMaxStreams(6)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val ids = mutableMapOf<String, Int>()
    @Volatile var settings: AppSettings = AppSettings()
    init {
        fun load(name: String, res: Int) { ids[name] = pool.load(context, res, 1) }
        load("home", R.raw.sfx_home); load("tap", R.raw.sfx_tap); load("select", R.raw.sfx_select)
        load("dice_shake", R.raw.sfx_dice_shake); load("dice_land", R.raw.sfx_dice_land)
        load("move", R.raw.sfx_move); load("capture", R.raw.sfx_capture); load("home_token", R.raw.sfx_home_token)
        load("extra", R.raw.sfx_extra_turn); load("turn", R.raw.sfx_turn); load("ladder", R.raw.sfx_ladder)
        load("snake", R.raw.sfx_snake); load("win", R.raw.sfx_win); load("complete", R.raw.sfx_complete)
        load("pause", R.raw.sfx_pause)
    }
    fun play(name: String) {
        if (!settings.sfxOn) return
        val id = ids[name] ?: return
        val v = settings.volume.coerceIn(0f, 1f)
        pool.play(id, v, v, 1, 0, 1f)
    }
    fun release() { pool.release() }
}

class MusicManager(private val context: Context) {
    private var player: MediaPlayer? = null
    private var currentRes: Int = 0
    @Volatile var settings: AppSettings = AppSettings()
    private val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusGranted = false
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> player?.pause()
            AudioManager.AUDIOFOCUS_GAIN -> if (settings.musicOn) player?.start()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> player?.setVolume(0.15f, 0.15f)
        }
    }
    fun play(res: Int) {
        if (!settings.musicOn) { stop(); return }
        if (currentRes == res && player != null) { if (player?.isPlaying != true) player?.start(); return }
        stop()
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setOnAudioFocusChangeListener(focusListener).build()
        focusGranted = am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        player = MediaPlayer.create(context, res)?.apply {
            isLooping = true; setVolume(settings.volume * 0.5f, settings.volume * 0.5f); start() }
        currentRes = res
    }
    fun duckForCelebration() { player?.setVolume(0.08f, 0.08f) }
    fun unduck() { player?.setVolume(settings.volume * 0.5f, settings.volume * 0.5f) }
    fun applySettings() { if (!settings.musicOn) stop() else player?.setVolume(settings.volume * 0.5f, settings.volume * 0.5f) }
    fun stop() { try { player?.stop() } catch (_: Exception) {}; player?.release(); player = null; currentRes = 0 }
    fun release() { stop() }
}

class Haptics(private val context: Context) {
    @Volatile var enabled: Boolean = true
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31)
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        else @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    fun tick() = buzz(25)
    fun capture() = buzz(70)
    fun win() { if (!enabled) return; vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 80, 60, 80, 60, 140), -1)) }
    private fun buzz(ms: Long) { if (!enabled) return; vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)) }
}
