package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundManager {
    private Music backgroundMusic;
    private Sound swooshSound;
    private Sound splatSound;
    private Sound explosionSound;

    public SoundManager() {
        // Загружаем фоновую музыку
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("background_music.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.4f);


        swooshSound = Gdx.audio.newSound(Gdx.files.internal("swoosh.mp3"));
        splatSound = Gdx.audio.newSound(Gdx.files.internal("splat.wav"));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal("explosion.wav"));
    }


    public void playMusic() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void pauseMusic() {
        if (backgroundMusic.isPlaying()) {
            backgroundMusic.pause();
        }
    }

    // Воспроизведение звуков
    public void playSwoosh() {
        swooshSound.play(0.3f);
    }

    public void playSplat() {
        splatSound.play(0.7f);
    }

    public void playExplosion() {
        explosionSound.play(1.0f); // Просто бабахаем на полную громкость
    }

    // Очистка памяти (ОБЯЗАТЕЛЬНО для Android, чтобы не было утечек)
    public void dispose() {
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (swooshSound != null) swooshSound.dispose();
        if (splatSound != null) splatSound.dispose();
        if (explosionSound != null) explosionSound.dispose();
    }
}
