package audio;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Sound {

    Clip bgmClip;
    Clip sfxClip;

    public void playBGM() {
        bgmClip = loadClip("/res/audio/bgm.wav");
        if(bgmClip != null) { bgmClip.loop(Clip.LOOP_CONTINUOUSLY); bgmClip.start();
        }
    }

    public void stopBGM() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
    }

    public void playShootSound() {
        sfxClip = loadClip("/res/audio/shoot.wav");
        if(sfxClip != null) sfxClip.start();
    }

    public void playExplosionSound() {
        sfxClip = loadClip("/res/audio/explosion.wav");
        if(sfxClip != null) sfxClip.start();
    }

    private Clip loadClip(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) {
                System.err.println("Could not find audio file: " + path);
                return null;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            return clip;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
