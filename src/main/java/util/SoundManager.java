package util;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
import java.util.Random;

public class SoundManager {
    private static MediaPlayer bgmPlayer;
    private static final String[] BGM_FILES = {"bgm_1.mp3", "bgm_2.mp3", "bgm_3.mp3"}; // รายชื่อเพลงสุ่ม

    // เล่นเสียง Effect (สั้นๆ)
    public static void playSFX(String fileName) {
        try {
            URL resource = SoundManager.class.getResource("/sounds/" + fileName);
            if (resource != null) {
                AudioClip clip = new AudioClip(resource.toString());
                clip.play();
            }
        } catch (Exception e) {
            System.out.println("SFX not found: " + fileName);
        }
    }

    // เริ่มเล่นเพลง Background Music (สุ่มและวนลูป)
    public static void startRandomBGM() {
        stopBGM(); // หยุดเพลงเก่าก่อน
        try {
            Random rand = new Random();
            String selectedBGM = BGM_FILES[rand.nextInt(BGM_FILES.length)];
            URL resource = SoundManager.class.getResource("/sounds/" + selectedBGM);

            if (resource != null) {
                Media media = new Media(resource.toString());
                bgmPlayer = new MediaPlayer(media);
                bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE); // วนลูป
                bgmPlayer.setVolume(0.3); // ปรับระดับเสียง BGM
                bgmPlayer.play();
            }
        } catch (Exception e) {
            System.out.println("BGM not found. Make sure files are in resources/sounds/");
        }
    }

    public static void stopBGM() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
        }
    }
}