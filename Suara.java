import greenfoot.*;
import java.util.*;

public class Suara extends Actor
{
    // Volume (0 sampai 100). Turunkan angkanya kalau terasa terlalu kencang.
    private static final int VOLUME_MENU = 35;       // SoundStart (layar awal)
    private static final int VOLUME_GAMEPLAY = 25;   // SoundGameplay (saat bermain)
    private static final int VOLUME_EFEK = 60;       // efek suara singkat
    private static final int VOLUME_KETIK = 40;      // suara ketik dialog

    private static GreenfootSound musik;
    private static String namaMusik = "";
    private static final Map<String, GreenfootSound> cacheKetik = new HashMap<>();

    // Memutar musik latar berulang. Kalau musik yang sama sudah jalan, dibiarkan (tidak mulai ulang).
    public static void putarMusik(String file)
    {
        if (file.equals(namaMusik) && musik != null && musik.isPlaying()) return;

        hentikanMusik();
        try
        {
            musik = new GreenfootSound(file);
            musik.setVolume(file.equals("SoundStart.mp3") ? VOLUME_MENU : VOLUME_GAMEPLAY);
            musik.playLoop();
            namaMusik = file;
        }
        catch (Exception e)
        {
            musik = null;      
            namaMusik = "";
        }
    }

    public static void hentikanMusik()
    {
        if (musik != null) musik.stop();
        musik = null;
        namaMusik = "";
    }

    // Efek suara singkat
    public static void efek(String file)
    {
        try
        {
            GreenfootSound s = new GreenfootSound(file);
            s.setVolume(VOLUME_EFEK);
            s.play();
        }
        catch (Exception e)
        {
            // file tidak ditemukan: abaikan
        }
    }

    public static void efekKetik(String file)
    {
        try
        {
            GreenfootSound s = cacheKetik.get(file);
            if (s == null)
            {
                s = new GreenfootSound(file);
                s.setVolume(VOLUME_KETIK);
                cacheKetik.put(file, s);
            }
            s.stop();   // mulai dari awal, jadi tidak menumpuk
            s.play();
        }
        catch (Exception e)
        {
        }
    }
}