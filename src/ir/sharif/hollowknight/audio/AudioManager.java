package ir.sharif.hollowknight.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public final class AudioManager {
    private Clip music;
    private boolean crystalTheme;
    private double fade;

    public void updateMusic(boolean enabled, int volume, boolean crystal) {
        if (!enabled) {
            stopMusic();
            return;
        }
        if (music == null) {
            crystalTheme = crystal;
            music = createToneLoop(crystal ? 174.61 : 130.81, crystal ? 261.63 : 196.00);
            if (music != null) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }
            fade = 0;
        } else if (crystal != crystalTheme) {
            fade = Math.max(0, fade - 0.055);
            applyVolume(volume, fade);
            if (fade <= 0) {
                closeMusic();
                crystalTheme = crystal;
                music = createToneLoop(crystal ? 174.61 : 130.81, crystal ? 261.63 : 196.00);
                if (music != null) {
                    music.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }
            return;
        }
        fade = Math.min(1, fade + 0.035);
        applyVolume(volume, fade);
    }

    private void applyVolume(int volume, double fadeMultiplier) {
        if (music != null && music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) music.getControl(FloatControl.Type.MASTER_GAIN);
            float normalized = Math.max(0.01f, (float) (volume / 100f * fadeMultiplier));
            float decibels = (float) (20.0 * Math.log10(normalized));
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
        }
    }

    public void playEffect(boolean enabled, int pitch) {
        if (!enabled) {
            return;
        }
        Clip effect = createEffect(180 + pitch * 35);
        if (effect != null) {
            effect.addLineListener(event -> {
                if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                    effect.close();
                }
            });
            effect.start();
        }
    }

    private Clip createToneLoop(double firstFrequency, double secondFrequency) {
        int sampleRate = 22_050;
        int seconds = 4;
        byte[] data = new byte[sampleRate * seconds];
        for (int i = 0; i < data.length; i++) {
            double t = i / (double) sampleRate;
            double fade = 0.55 + 0.45 * Math.sin(Math.PI * t / seconds);
            double wave = Math.sin(2 * Math.PI * firstFrequency * t) * 0.55
                    + Math.sin(2 * Math.PI * secondFrequency * t) * 0.25;
            data[i] = (byte) (wave * fade * 18);
        }
        return openClip(data, sampleRate);
    }

    private Clip createEffect(double frequency) {
        int sampleRate = 22_050;
        byte[] data = new byte[sampleRate / 12];
        for (int i = 0; i < data.length; i++) {
            double t = i / (double) sampleRate;
            double fade = 1.0 - i / (double) data.length;
            data[i] = (byte) (Math.sin(2 * Math.PI * frequency * t) * fade * 45);
        }
        return openClip(data, sampleRate);
    }

    private Clip openClip(byte[] data, int sampleRate) {
        try {
            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(format, data, 0, data.length);
            return clip;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void stopMusic() {
        closeMusic();
        fade = 0;
    }

    private void closeMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }
}
