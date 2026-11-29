import greenfoot.*;
import java.util.*;

public class Suara extends Actor
{
    // Volume (0 sampai 100). Turunkan angkanya kalau terasa terlalu kencang.
    private static final int VOLUME_MENU = 35;       // SoundStart (layar awal)
    private static final int VOLUME_GAMEPLAY = 25;   // SoundGameplay (saat bermain)
    private static final int VOLUME_EFEK = 60;       // efek suara singkat
    private static final int VOLUME_BICARA = 85;     // suara dialog (SoundDialog)

    private static GreenfootSound musik;
    private static String namaMusik = "";
    private static GreenfootSound bicara;
    private static String namaBicara = "";
    private static final Set<String> sudahDilaporkan = new HashSet<>();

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
            lapor(file, e);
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
            lapor(file, e);
        }
    }

    // Suara dialog: diputar berulang selama teks mengetik (aman dipanggil tiap frame)
    public static void mulaiBicara(String file)
    {
        if (bicara != null && file.equals(namaBicara)) return;   // sudah berjalan

        berhentiBicara();
        try
        {
            bicara = new GreenfootSound(file);
            bicara.setVolume(VOLUME_BICARA);
            bicara.playLoop();
            namaBicara = file;
        }
        catch (Exception e)
        {
            lapor(file, e);
            bicara = null;
            namaBicara = "";
        }
    }

    public static void berhentiBicara()
    {
        if (bicara != null) bicara.stop();
        bicara = null;
        namaBicara = "";
    }

    // Mencetak pesan error ke Terminal Greenfoot (sekali saja per file)
    private static void lapor(String file, Exception e)
    {
        if (sudahDilaporkan.add(file))
        {
            System.out.println("Suara gagal diputar: " + file + "  (" + e + ")");
        }
    }
}