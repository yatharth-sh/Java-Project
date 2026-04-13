package audio;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.FloatControl;

public class SoundManager {

    private Clip bgmClip;

    public void playLoop(String fileName) {
        try {
            URL url = getClass().getResource("/res/audio/" + fileName);
            if (url == null) {
                System.err.println("Could not find BGM: " + fileName);
                return;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            
            if (bgmClip != null && bgmClip.isOpen()) {
                bgmClip.stop();
                bgmClip.close();
            }
            
            bgmClip = AudioSystem.getClip();
            bgmClip.open(ais);
            
            FloatControl gainControl = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(-15.0f); // Lower BGM volume significantly

            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopBGM() {
        if (bgmClip != null && bgmClip.isOpen()) {
            bgmClip.stop();
            bgmClip.close();
        }
    }

    public void playSoundEffect(String fileName) {
        new Thread(() -> {
            try {
                URL url = getClass().getResource("/res/audio/" + fileName);
                if (url == null) {
                    System.err.println("Could not find SFX: " + fileName);
                    return;
                }
                AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                if (fileName.equals("GameOver.wav")) {
                    gainControl.setValue(-10.0f);
                } else {
                    gainControl.setValue(-5.0f); // Lower SFX volume slightly
                }
                
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                
                clip.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
