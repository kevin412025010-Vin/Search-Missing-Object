import greenfoot.*;

public class Button extends Actor
{
    private static final int LEBAR = 260;
    private static final int TINGGI = 75;
    private static final double SKALA_HOVER = 1.08;   // 1.0 = tidak membesar
    private static final int TERANG_HOVER = 40;       // 0 = tidak lebih terang

    private String jenis;
    private int px, py;
    private boolean siap = false;

    private GreenfootImage gambarNormal;
    private GreenfootImage gambarHover;
    private boolean hover = false;

    public Button(String gambar, String jenis)
    {
        this.jenis = jenis;

        GreenfootImage asli = new GreenfootImage(gambar);

        // cari tepi bingkai: abaikan piksel yang hampir transparan
        int minX = asli.getWidth(), minY = asli.getHeight();
        int maxX = -1, maxY = -1;
        for (int y = 0; y < asli.getHeight(); y++)
        {
            for (int x = 0; x < asli.getWidth(); x++)
            {
                if (asli.getColorAt(x, y).getAlpha() > 40)
                {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        GreenfootImage img;
        if (maxX >= minX && maxY >= minY)
        {
            int w = maxX - minX + 1;
            int h = maxY - minY + 1;
            img = new GreenfootImage(w, h);
            img.drawImage(asli, -minX, -minY);
        }
        else
        {
            img = asli;
        }

        // versi normal
        gambarNormal = new GreenfootImage(img);
        gambarNormal.scale(LEBAR, TINGGI);

        // versi hover: sedikit lebih besar dan lebih terang
        gambarHover = new GreenfootImage(img);
        gambarHover.scale((int) (LEBAR * SKALA_HOVER), (int) (TINGGI * SKALA_HOVER));
        terangkan(gambarHover, TERANG_HOVER);

        setImage(gambarNormal);
    }

    // menambah kecerahan semua piksel (transparansi tetap)
    private void terangkan(GreenfootImage img, int tambah)
    {
        for (int y = 0; y < img.getHeight(); y++)
        {
            for (int x = 0; x < img.getWidth(); x++)
            {
                Color c = img.getColorAt(x, y);
                if (c.getAlpha() == 0) continue;
                img.setColorAt(x, y, new Color(
                    Math.min(255, c.getRed() + tambah),
                    Math.min(255, c.getGreen() + tambah),
                    Math.min(255, c.getBlue() + tambah),
                    c.getAlpha()));
            }
        }
    }

    public void act()
    {
        if (!siap)
        {
            px = getX();
            py = getY();
            siap = true;
        }
        setLocation(px, py);

        // efek hover
        if (Greenfoot.mouseMoved(this))
        {
            if (!hover)
            {
                hover = true;
                setImage(gambarHover);
            }
        }
        else if (Greenfoot.mouseMoved(null))
        {
            if (hover)
            {
                hover = false;
                setImage(gambarNormal);
            }
        }

        if (Greenfoot.mouseClicked(this) && !PanelPengaturan.terbuka)
        {
            if (jenis.equals("start"))
            {
                Greenfoot.setWorld(new Map_Awal());
            }
            else if (jenis.equals("setting"))
            {
                getWorld().addObject(new PanelPengaturan("menu"), 480, 270);
            }
            else if (jenis.equals("quit"))
            {
                Greenfoot.stop();
            }
        }
    }
}