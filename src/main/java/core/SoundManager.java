package core;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
/**
 * Manages all sound effects and background music used in the game.
 *
 * <p>The {@code SoundManager} class is responsible for loading,
 * playing, and controlling the volume of both sound effects (SFX)
 * and background music.</p>
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Play sound effects independently</li>
 *   <li>Loop background music</li>
 *   <li>Control global volume levels</li>
 *   <li>Customize volume per sound or music track</li>
 * </ul>
 *
 * <p>Sound effects are played using separate {@link javafx.scene.media.MediaPlayer}
 * instances so that multiple sounds can overlap.</p>
 *
 * <p>Background music uses a single {@link MediaPlayer} instance that
 * loops continuously.</p>
 *
 *
 *
 */
public class SoundManager {
    /** Map storing loaded sound effect media objects */
    private HashMap<String, Media> sfx = new HashMap<>();
    /** Base volume multiplier for each sound effect */
    private HashMap<String, Double> sfxBaseVolume = new HashMap<>();
    /** Media player used for background music */
    private MediaPlayer music;
    /** Base volume multiplier for each music track */
    private HashMap<String, Double> musicBaseVolume = new HashMap<>();
    /** Global volume level for sound effects (0.0 - 1.0) */
    private double sfxVolume = 0.8;
    /** Global volume level for background music (0.0 - 1.0) */
    private double musicVolume = 0.8;
    /**
     * Returns the file path of a sound resource.
     *
     * @param folder folder containing the sound file
     * @param name sound file name
     * @return external URL of the sound resource
     */
    private String path(String folder, String name){
        var url = getClass().getResource("/" + folder + "/" + name);
        if(url == null) throw new RuntimeException("Sound not found: " + folder + "/" + name);
        return url.toExternalForm();
    }

    // โหลด SFX
    /**
     * Loads all sound effects used in the game.
     *
     * <p>Each sound effect is registered with a base volume
     * multiplier that is combined with the global SFX volume.</p>
     */
    public void loadSFX(){
        load("sfxs","Atk.wav", 1.0);
        load("sfxs","Hurt.wav", 1.0);
        load("sfxs","Jump.wav", 0.7);
        load("sfxs","Land.wav", 0.6);
        load("sfxs","Walk1.wav", 0.3);
        load("sfxs","Walk2.wav", 0.3);
        load("sfxs","Walk3.wav", 0.3);
        load("sfxs","Place.wav", 0.3);
        load("sfxs","Break.wav", 0.3);
    }
    /**
     * Loads a sound file and registers its base volume.
     *
     * @param folder folder containing the sound file
     * @param name name of the sound file
     * @param baseVol default volume multiplier for this sound
     */
    private void load(String folder,String name,double baseVol){
        Media m = new Media(path(folder,name));
        sfx.put(name, m);
        sfxBaseVolume.put(name, baseVol);
    }
    /**
     * Plays a sound effect.
     *
     * <p>A new {@link MediaPlayer} instance is created each time
     * so that multiple sound effects can play simultaneously.</p>
     *
     * @param name sound file name
     */
    public void play(String name){
        Media m = sfx.get(name);
        if(m == null) return;

        MediaPlayer mp = new MediaPlayer(m);

        double perSound = sfxBaseVolume.getOrDefault(name,1.0);
        mp.setVolume(sfxVolume * perSound);

        mp.setOnEndOfMedia(() -> {
            mp.dispose();
        });

        mp.play();
    }

    /**
     * Registers background music tracks and their base volumes.
     */
    public void loadMusic(){
        musicBaseVolume.put("Menu.wav",0.8);
        musicBaseVolume.put("CalmWave.wav", 0.2);
        musicBaseVolume.put("HarshWave.wav", 0.2);
        musicBaseVolume.put("Lost.wav", 0.3);
    }

    // เพลง background
    /**
     * Plays background music.
     *
     * <p>If another music track is already playing,
     * it will be stopped and replaced.</p>
     *
     * <p>The music loops indefinitely.</p>
     *
     * @param name music file name
     */
    public void playMusic(String name){

        if(music != null){
            music.stop();
            music.dispose();
        }

        Media m = new Media(path("musics",name));
        music = new MediaPlayer(m);

        double perSong = musicBaseVolume.getOrDefault(name,1.0);

        music.setCycleCount(MediaPlayer.INDEFINITE);
        music.setVolume(Math.min(1.0, musicVolume * perSong));

        music.play();
    }

}