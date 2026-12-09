package com.comp2042;

import javafx.scene.media.AudioClip;

final class GameAudio {
    private static final String SOUND_DIRECTORY = "/resources/views/res/";

    private final AudioClip music;
    private final AudioClip coin;
    private final AudioClip win;
    private final AudioClip loss;

    GameAudio(double volume) {
        music = load("backgroundMusic.wav", 0.24 * volume);
        coin = load("coinSound.wav", 0.45 * volume);
        win = load("roundWon.wav", 0.55 * volume);
        loss = load("roundLost.wav", 0.55 * volume);
        music.setCycleCount(AudioClip.INDEFINITE);
    }

    void startMusic() {
        music.play();
    }

    void pauseMusic() {
        music.stop();
    }

    void playCoin() {
        coin.play();
    }

    void finishRound(boolean won) {
        stopAll();
        (won ? win : loss).play();
    }

    void stopAll() {
        music.stop();
        coin.stop();
        win.stop();
        loss.stop();
    }

    private static AudioClip load(String filename, double volume) {
        AudioClip clip = new AudioClip(GameAudio.class.getResource(SOUND_DIRECTORY + filename).toExternalForm());
        clip.setVolume(volume);
        return clip;
    }
}
