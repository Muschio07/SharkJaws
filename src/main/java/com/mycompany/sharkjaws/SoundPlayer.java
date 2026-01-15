package com.mycompany.sharkjaws;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

public class SoundPlayer {
    private Clip clip;
    private FloatControl volumeControl;

    public void loadSound(String path) {
        try {
            URL soundURL = getClass().getResource(path);
            if (soundURL == null) {
                System.err.println("File audio non trovato: " + path);
                return;
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundURL);
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            ex.printStackTrace();
        }
    }

    public void play() {
    if (clip == null) return;
    if (clip.isRunning()) clip.stop();
    clip.setFramePosition(0);
    clip.start();
}


    public void loop() {
        if (clip == null) return;
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void setVolume(float volume) { // volume da 0.0f (muto) a 1.0f (massimo)
        if (volumeControl != null) {
            float min = volumeControl.getMinimum();
            float max = volumeControl.getMaximum();
            float gain = (float) (Math.log10(volume <= 0.01 ? 0.01 : volume) * 20);
            gain = Math.max(min, Math.min(gain, max));
            volumeControl.setValue(gain);
        }
    }
}
