import greenfoot.*;
import java.util.*;

public class PortalKeluar extends Actor
{
    private static final int RADIUS_AKTIF = 35;      
    private static final int RADIUS_PETUNJUK = 90;    
    private static final int LEBAR = 70;              
    private static final int TINGGI = 36;
    private static final int DURASI_PINDAH_MS = 450;  
    private static final int LEVEL_SYARAT = 3;        

    private final long waktuMulai = System.currentTimeMillis();
    private final Teks label = new Teks("Terkunci", 18);
    private boolean labelDitambah = false;
    private boolean berpindah = false;
    private long mulaiPindah;
    private Player pemain;

    public PortalKeluar()
    {
        setImage(gambar(1.0, true));
    }

    public void act()
    {
        long sekarang = System.currentTimeMillis();
        boolean terkunci = LevelBase.levelSelesai < LEVEL_SYARAT;

        if (!labelDitambah)
        {
            getWorld().addObject(label, getX(), getY() - TINGGI / 2 - 16);
            labelDitambah = true;
        }

        if (!berpindah)
        {
            double denyut = 0.5 + 0.5 * Math.sin((sekarang - waktuMulai) / 300.0);
            GreenfootImage img = gambar(terkunci ? 1.0 : 1.0 + 0.08 * denyut, terkunci);
            img.setTransparency(terkunci ? 140 : (int) (170 + 85 * denyut));
            setImage(img);

            if (terkunci)
            {
                boolean dekatPetunjuk = !getObjectsInRange(RADIUS_PETUNJUK, Player.class).isEmpty();
                label.setText(dekatPetunjuk ? "Hayooo mau ngapain, Selesaikan tantangan terakhir dulu" : "Terkunci");
            }
            else
            {
                label.setText("Menu Utama");
            }

            if (terkunci || Map_Awal.tutorialAktif || PanelPengaturan.terbuka) return;

            List<Player> dekat = getObjectsInRange(RADIUS_AKTIF, Player.class);
            if (!dekat.isEmpty())
            {
                berpindah = true;
                mulaiPindah = sekarang;
                pemain = dekat.get(0);
                Map_Awal.tutorialAktif = true;  
            }
        }
        else
        {
            long e = sekarang - mulaiPindah;
            if (e >= DURASI_PINDAH_MS)
            {
                Greenfoot.setWorld(new MyWorld());   
                return;
            }

            double p = e / (double) DURASI_PINDAH_MS;
            setImage(gambar(1.0 + 1.2 * p, false));
            pemain.getImage().setTransparency((int) (255 * (1 - p)));
        }
    }

    // Portal: lingkaran lonjong berlapis dengan inti terang (abu-abu kalau terkunci)
    private GreenfootImage gambar(double skala, boolean terkunci)
    {
        int w = Math.max(1, (int) (LEBAR * skala));
        int h = Math.max(1, (int) (TINGGI * skala));
        GreenfootImage img = new GreenfootImage(w, h);

        for (int i = 0; i < 5; i++)
        {
            double f = 1.0 - i * 0.18;
            int ew = Math.max(1, (int) (w * f));
            int eh = Math.max(1, (int) (h * f));
            int a = Math.min(255, 70 + i * 40);

            Color warna;
            if (terkunci)      warna = new Color(130, 140, 150, a);
            else if (i % 2 == 0) warna = new Color(60, 220, 255, a);
            else               warna = new Color(150, 90, 255, a);

            img.setColor(warna);
            img.fillOval((w - ew) / 2, (h - eh) / 2, ew, eh);
        }

        int iw = Math.max(1, w / 4);
        int ih = Math.max(1, h / 4);
        img.setColor(terkunci ? new Color(60, 65, 70, 200) : new Color(255, 255, 255, 200));
        img.fillOval((w - iw) / 2, (h - ih) / 2, iw, ih);

        return img;
    }
}