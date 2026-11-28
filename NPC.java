import greenfoot.*;

public class NPC extends Actor
{
    private static final String[] EKSTENSI = {"png", "jpg", "jpeg"};
    private static final int TINGGI_GAMBAR = 250;   // tinggi karakter di layar
    private static final int FADE_MS = 300;         // lama efek muncul
    private static final int TUTUP_MS = 250;        // lama efek hilang (samakan dengan FADE_MS di Dialog)
    private static final int AYUN_PIKSEL = 0;       // seberapa naik-turun karakter (0 = diam)

    private final long waktuMulai = System.currentTimeMillis();
    private int yDasar = -1;
    private boolean penuh = false;

    private boolean menutup = false;
    private long waktuTutup;

    public NPC(String namaDasar)
    {
        GreenfootImage img = muatGambar(namaDasar);
        if (img != null)
        {
            int lebar = img.getWidth() * TINGGI_GAMBAR / img.getHeight();
            img.scale(lebar, TINGGI_GAMBAR);
            img.setTransparency(0);
            setImage(img);
        }
        else
        {
            System.out.println("Gambar NPC tidak ditemukan: " + namaDasar);
            setImage(new GreenfootImage(1, 1));   // gambar tidak ada: dialog tetap jalan
        }
    }

    public void act()
    {
        // efek hilang: ikut memudar bersama kotak dialog
        if (menutup)
        {
            long t = System.currentTimeMillis() - waktuTutup;
            if (t >= TUTUP_MS)
            {
                getWorld().removeObject(this);
            }
            else
            {
                getImage().setTransparency(255 - (int) (255L * t / TUTUP_MS));
            }
            return;
        }

        if (yDasar < 0) yDasar = getY();
        long lewat = System.currentTimeMillis() - waktuMulai;

        // muncul perlahan
        if (!penuh)
        {
            if (lewat >= FADE_MS)
            {
                getImage().setTransparency(255);
                penuh = true;
            }
            else
            {
                getImage().setTransparency((int) (255L * lewat / FADE_MS));
            }
        }

        // naik-turun pelan seperti bernapas (nonaktif kalau AYUN_PIKSEL = 0)
        setLocation(getX(), yDasar + (int) Math.round(Math.sin(lewat / 350.0) * AYUN_PIKSEL));
    }

    // dipanggil oleh Dialog saat kotak dialog mulai memudar
    public void mulaiTutup()
    {
        if (menutup) return;
        menutup = true;
        waktuTutup = System.currentTimeMillis();
    }

    private GreenfootImage muatGambar(String namaDasar)
    {
        for (String ext : EKSTENSI)
        {
            try
            {
                return new GreenfootImage(namaDasar + "." + ext);
            }
            catch (IllegalArgumentException e)
            {
                // coba ekstensi berikutnya
            }
        }
        return null;
    }
}