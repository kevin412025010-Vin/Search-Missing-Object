import greenfoot.*;
import java.util.*;

public class Suara extends Actor
{
    // Volume dasar (0 sampai 100). Hasil akhirnya dikalikan dengan pengaturan pemain.
    private static final int VOLUME_MENU = 35;       // SoundStart (layar awal)
    private static final int VOLUME_GAMEPLAY = 25;   // SoundGameplay (saat bermain)
    private static final int VOLUME_EFEK = 60;       // efek suara singkat
    private static final int VOLUME_BICARA = 85;     // suara dialog (SoundDialog)

    // ===== Pengaturan pemain =====
    private static int pengaturan = 100;             // 0 sampai 100 (100 = sama seperti sebelumnya)
    private static boolean bisu = false;

    private static GreenfootSound musik;
    private static String namaMusik = "";
    private static GreenfootSound bicara;
    private static String namaBicara = "";
    private static final Set<String> sudahDilaporkan = new HashSet<>();

    public static int getPengaturan() { return pengaturan; }
    public static boolean isBisu() { return bisu; }

    // nilai yang ditampilkan di slider (0 kalau dibisukan)
    public static int volumeEfektif() { return bisu ? 0 : pengaturan; }

    public static void setPengaturan(int nilai)
    {
        pengaturan = Math.max(0, Math.min(100, nilai));
        bisu = false;
        perbaruiVolume();
    }

    public static void toggleBisu()
    {
        bisu = !bisu;
        perbaruiVolume();
    }

    // dasar x pengaturan pemain
    private static int atur(int dasar)
    {
        return dasar * volumeEfektif() / 100;
    }

    private static int dasarMusik(String file)
    {
        return file.equals("SoundStart.mp3") ? VOLUME_MENU : VOLUME_GAMEPLAY;
    }

    // terapkan volume baru ke suara yang sedang jalan
    public static void perbaruiVolume()
    {
        if (musik != null) musik.setVolume(atur(dasarMusik(namaMusik)));
        if (bicara != null) bicara.setVolume(atur(VOLUME_BICARA));
    }

    public static void putarMusik(String file)
    {
        if (file.equals(namaMusik) && musik != null && musik.isPlaying()) return;

        hentikanMusik();
        try
        {
            musik = new GreenfootSound(file);
            musik.setVolume(atur(dasarMusik(file)));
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

    public static void efek(String file)
    {
        try
        {
            GreenfootSound s = new GreenfootSound(file);
            s.setVolume(atur(VOLUME_EFEK));
            s.play();
        }
        catch (Exception e)
        {
            lapor(file, e);
        }
    }

    public static void mulaiBicara(String file)
    {
        if (bicara != null && file.equals(namaBicara)) return;

        berhentiBicara();
        try
        {
            bicara = new GreenfootSound(file);
            bicara.setVolume(atur(VOLUME_BICARA));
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

    private static void lapor(String file, Exception e)
    {
        if (sudahDilaporkan.add(file))
        {
            System.out.println("Suara gagal diputar: " + file + "  (" + e + ")");
        }
    }
}