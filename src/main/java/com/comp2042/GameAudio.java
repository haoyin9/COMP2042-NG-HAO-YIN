package com.comp2042;

import javafx.scene.media.AudioClip;

/**
 * Manages looping music, pickup sounds and round outcomes at the selected volume.
 */
final class GameAudio {
    private static final String SOUND_DIRECTORY = "/resources/views/res/";

    private final AudioClip music;
    private final AudioClip coin;
    private final AudioClip win;
    private final AudioClip loss;

    /**
     * Loads the sound clips and scales each clip by the master volume.
     *
     * @param volume volume scale from zero to one
     */
    GameAudio(double volume) {
        music = load("backgroundMusic.wav", 0.24 * volume);
        coin = load("coinSound.wav", 0.45 * volume);
        win = load("roundWon.wav", 0.55 * volume);
        loss = load("roundLost.wav", 0.55 * volume);
        music.setCycleCount(AudioClip.INDEFINITE);
    }

    /**
     * Starts the background music loop from the beginning.
     */
    void startMusic() {
        music.play();
    }

    /**
     * Stops the music while the round is paused.
     */
    void pauseMusic() {
        music.stop();
    }

    /**
     * Plays the coin collection sound.
     */
    void playCoin() {
        coin.play();
    }

    /**
     * Stops active sounds and plays the appropriate result clip.
     *
     * @param won whether the player won
     */
    void finishRound(boolean won) {
        stopAll();
        (won ? win : loss).play();
    }

    /**
     * Stops music and all effects when leaving or restarting a round.
     */
    void stopAll() {
        music.stop();
        coin.stop();
        win.stop();
        loss.stop();
    }

    /**
     * Loads a bundled sound and sets its playback volume.
     *
     * @param filename WAV file name in the resource directory
     * @param volume volume scale from zero to one
     * @return the configured audio clip
     */
    private static AudioClip load(String filename, double volume) {
        AudioClip clip = new AudioClip(GameAudio.class.getResource(SOUND_DIRECTORY + filename).toExternalForm());
        clip.setVolume(volume);
        return clip;
    }
}
