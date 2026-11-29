import greenfoot.*;

public class PanelPengaturan extends Actor
{
    // ===== NAMA FILE GAMBAR =====
    private static final String F_GERIGI = "Setting.png";
    private static final String F_PAUSE = "TombolPause.png";
    private static final String F_PLAY = "TombolPlay.png";
    private static final String F_HOME = "Home.png";
    private static final String F_SUARA_ON = "SuaraOn.png";
    private static final String F_SUARA_OFF = "SuaraOff.png";
    private static final String F_SLIDER_BINGKAI = "BingkaiVolume.png";
    private static final String F_SLIDER_ISI = "IsiVolume.png";
    private static final String F_SLIDER_GAGANG = "GagangVolume.png";

    // ===== STATUS BERSAMA =====
    public static boolean terbuka = false;       // true selama panel tampil (game dijeda)
    private static long mulaiJeda = 0;
    private static long jedaTerkumpul = 0;

    // lama jeda sejak terakhir dipanggil (dipakai level untuk menggeser timernya)
    public static long ambilJeda()
    {
        long j = jedaTerkumpul;
        jedaTerkumpul = 0;
        return j;
    }

    // ===== UKURAN =====
    private static final int UKURAN_IKON = 52;
    private static final int PL = 500;           // lebar panel
    private static final int PT = 300;           // tinggi panel
    private static final int FADE_MS = 250;
    private static final int SZ_SUARA = 80;
    private static final int SZ_TOMBOL = 90;
    private static final int SL_X = 110, SL_Y = 70, SL_W = 350, SL_H = 95;
    private static final int SL_PAD = 32;       
    private static final int TINGGI_ISI = 25; 
    private static final int GAGANG = 56;

    private final String mode;                   // "menu", "peta", atau "level"
    private boolean langsungBuka = false;
    private boolean buka = false;
    private boolean geser = false;
    private boolean hover = false;
    private int fade = 0;                        // 0 = tidak, 1 = muncul, 2 = menghilang
    private long tFade;

    private GreenfootImage ikonNormal, ikonHover;
    private GreenfootImage iSuaraOn, iSuaraOff, iHome, iPlay;
    private GreenfootImage sBingkai, sIsi, sGagang;  

    private int[] rSuara, rSlider, rA, rB;       // area klik: {x, y, lebar, tinggi} di dalam panel
    private String kodeA, kodeB;

    public PanelPengaturan(String mode)
    {
        this.mode = mode;
        jedaTerkumpul = 0;

        iSuaraOn = muat(F_SUARA_ON, SZ_SUARA);
        iSuaraOff = muat(F_SUARA_OFF, SZ_SUARA);
        iHome = muat(F_HOME, SZ_TOMBOL);
        iPlay = muat(F_PLAY, SZ_TOMBOL);

        int area = SL_W - 2 * SL_PAD;
        sBingkai = muatPas(F_SLIDER_BINGKAI, SL_W, SL_H);
        sIsi = null;   
        sGagang = muatPas(F_SLIDER_GAGANG, GAGANG, GAGANG);

        // tata letak
        int yB = 185;
        rSuara = new int[] {24, SL_Y + (SL_H - SZ_SUARA) / 2, SZ_SUARA, SZ_SUARA};
        rSlider = new int[] {SL_X, SL_Y, SL_W, SL_H};
        rB = null;
        if (mode.equals("menu"))
        {
            rA = new int[] {PL / 2 - 80, yB + 8, 160, 48};
            kodeA = "tutup";
        }
        else if (mode.equals("peta"))
        {
            rA = new int[] {PL / 2 - SZ_TOMBOL - 20, yB, SZ_TOMBOL, SZ_TOMBOL};
            kodeA = "home";
            rB = new int[] {PL / 2 + 20, yB, SZ_TOMBOL, SZ_TOMBOL};
            kodeB = "main";
        }
        else
        {
            rA = new int[] {PL / 2 - SZ_TOMBOL / 2, yB, SZ_TOMBOL, SZ_TOMBOL};
            kodeA = "main";
        }

        if (mode.equals("menu"))
        {
            terbuka = true;              
            langsungBuka = true;
            setImage(new GreenfootImage(1, 1));
        }
        else
        {
            terbuka = false;            
            String f = mode.equals("peta") ? F_GERIGI : F_PAUSE;
            ikonNormal = muat(f, UKURAN_IKON);
            ikonHover = muat(f, (int) (UKURAN_IKON * 1.12));
            setImage(ikonNormal);
        }
    }

    private GreenfootImage muat(String file, int kotak)
    {
        try
        {
            GreenfootImage img = new GreenfootImage(file);
            double s = Math.min((double) kotak / img.getWidth(), (double) kotak / img.getHeight());
            img.scale(Math.max(1, (int) (img.getWidth() * s)), Math.max(1, (int) (img.getHeight() * s)));
            return img;
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Gambar tidak ditemukan: " + file);
            GreenfootImage p = new GreenfootImage(kotak, kotak);
            p.setColor(new Color(110, 210, 195, 160));
            p.fillRect(0, 0, kotak, kotak);
            return p;
        }
    }

    private GreenfootImage muatPas(String file, int l, int t)
    {
        try
        {
            GreenfootImage img = new GreenfootImage(file);
            img.scale(l, t);
            return img;
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Gambar slider belum ada: " + file + " (dipakai gambar sementara dari kode)");
            return null;
        }
    }

    // ===== MENGGAMBAR PANEL =====

    private GreenfootImage buatPanel()
    {
        GreenfootImage img = new GreenfootImage(PL, PT);
        img.setColor(new Color(10, 18, 22, 235));
        img.fillRect(0, 0, PL, PT);
        img.setColor(new Color(110, 210, 195));
        img.drawRect(0, 0, PL - 1, PT - 1);
        img.drawRect(3, 3, PL - 7, PT - 7);

        String judul = mode.equals("level") ? "Jeda" : "Pengaturan";
        GreenfootImage j = new GreenfootImage(judul, 28, new Color(120, 235, 215), new Color(0, 0, 0, 0));
        img.drawImage(j, (PL - j.getWidth()) / 2, 20);

        GreenfootImage s = Suara.isBisu() ? iSuaraOff : iSuaraOn;
        img.drawImage(s, rSuara[0] + (rSuara[2] - s.getWidth()) / 2,
                         rSuara[1] + (rSuara[3] - s.getHeight()) / 2);

        gambarSlider(img);
        gambarTombol(img, rA, kodeA);
        if (rB != null) gambarTombol(img, rB, kodeB);
        return img;
    }

    private void gambarSlider(GreenfootImage img)
    {
        int area = SL_W - 2 * SL_PAD;
        int tinggiIsi = TINGGI_ISI;
        int isiL = area * Suara.volumeEfektif() / 100;
        int ix = SL_X + SL_PAD;
        int iy = SL_Y + (SL_H - tinggiIsi) / 2;

        if (sBingkai != null)
        {
            img.drawImage(sBingkai, SL_X, SL_Y);
        }
        else
        {
            img.setColor(new Color(20, 30, 33));
            img.fillRect(SL_X, SL_Y, SL_W, SL_H);
            img.setColor(new Color(110, 210, 195));
            img.drawRect(SL_X, SL_Y, SL_W - 1, SL_H - 1);
        }

        if (isiL > 0)
        {
            if (sIsi != null)
            {
                GreenfootImage potong = new GreenfootImage(isiL, tinggiIsi);
                potong.drawImage(sIsi, 0, 0);
                img.drawImage(potong, ix, iy);
            }
            else
            {
                img.setColor(new Color(110, 210, 195));
                int r = tinggiIsi;   // diameter ujung bulat
                if (isiL >= r)
                {
                    img.fillRect(ix + r / 2, iy, isiL - r, tinggiIsi);
                    img.fillOval(ix, iy, r, tinggiIsi);
                    img.fillOval(ix + isiL - r, iy, r, tinggiIsi);
                }
                else
                {
                    img.fillOval(ix, iy, Math.max(isiL, 1), tinggiIsi);
                }
            }
        }

        int gx = ix + isiL - GAGANG / 2;
        int gy = SL_Y + SL_H / 2 - GAGANG / 2;
        if (sGagang != null)
        {
            img.drawImage(sGagang, gx, gy);
        }
        else
        {
            img.setColor(new Color(60, 90, 95));
            img.fillOval(gx, gy, GAGANG, GAGANG);
            img.setColor(new Color(120, 235, 215));
            img.drawOval(gx, gy, GAGANG - 1, GAGANG - 1);
        }
    }

    private void gambarTombol(GreenfootImage img, int[] r, String kode)
    {
        if (kode.equals("tutup"))
        {
            img.setColor(new Color(40, 52, 56));
            img.fillRect(r[0], r[1], r[2], r[3]);
            img.setColor(new Color(110, 210, 195));
            img.drawRect(r[0], r[1], r[2] - 1, r[3] - 1);
            img.drawRect(r[0] + 2, r[1] + 2, r[2] - 5, r[3] - 5);
            GreenfootImage t = new GreenfootImage("Kembali", 24, new Color(120, 235, 215), new Color(0, 0, 0, 0));
            img.drawImage(t, r[0] + (r[2] - t.getWidth()) / 2, r[1] + (r[3] - t.getHeight()) / 2);
        }
        else
        {
            GreenfootImage g = kode.equals("home") ? iHome : iPlay;
            img.drawImage(g, r[0] + (r[2] - g.getWidth()) / 2, r[1] + (r[3] - g.getHeight()) / 2);
        }
    }

    // ===== ALUR =====

    public void act()
    {
        long now = System.currentTimeMillis();

        if (langsungBuka)
        {
            langsungBuka = false;
            bukaPanel();
            return;
        }

        // efek muncul dan menghilang (input diabaikan selama efek berjalan)
        if (fade != 0)
        {
            long t = now - tFade;
            if (t >= FADE_MS)
            {
                if (fade == 1)
                {
                    fade = 0;
                    getImage().setTransparency(255);
                }
                else
                {
                    selesaiTutup();
                }
            }
            else
            {
                int a = (int) (255L * t / FADE_MS);
                getImage().setTransparency(fade == 1 ? a : 255 - a);
            }
            return;
        }

        // belum dibuka: hanya ikon kecil
        if (!buka)
        {
            if (Greenfoot.mouseMoved(this))
            {
                if (!hover) { hover = true; setImage(ikonHover); }
            }
            else if (Greenfoot.mouseMoved(null))
            {
                if (hover) { hover = false; setImage(ikonNormal); }
            }
            if (Greenfoot.mouseClicked(this)) bukaPanel();
            return;
        }

        // sedang terbuka
        MouseInfo mi = Greenfoot.getMouseInfo();
        int kiri = getX() - PL / 2;
        int atas = getY() - PT / 2;

        if (Greenfoot.mousePressed(null) && mi != null)
        {
            if (dalam(mi.getX() - kiri, mi.getY() - atas, rSlider))
            {
                geser = true;
                aturSlider(mi.getX() - kiri);
            }
        }
        else if (geser && Greenfoot.mouseDragged(null) && mi != null)
        {
            aturSlider(mi.getX() - kiri);
        }
        if (Greenfoot.mouseDragEnded(null)) geser = false;

        if (Greenfoot.mouseClicked(null) && mi != null)
        {
            geser = false;
            int rx = mi.getX() - kiri;
            int ry = mi.getY() - atas;

            if (dalam(rx, ry, rSuara))
            {
                Suara.toggleBisu();
                setImage(buatPanel());
            }
            else if (dalam(rx, ry, rA)) aksi(kodeA);
            else if (rB != null && dalam(rx, ry, rB)) aksi(kodeB);
            else if (dalam(rx, ry, rSlider)) aturSlider(rx);
        }
    }

    private void bukaPanel()
    {
        if (mode.equals("peta") && Map_Awal.tutorialAktif) return;   // jangan buka saat dialog atau tutorial

        buka = true;
        terbuka = true;
        mulaiJeda = System.currentTimeMillis();
        if (mode.equals("peta")) Map_Awal.tutorialAktif = true;       // karakter diam

        setImage(buatPanel());
        getImage().setTransparency(0);
        setLocation(480, 270);
        fade = 1;
        tFade = System.currentTimeMillis();
    }

    private void aksi(String kode)
    {
        if (kode.equals("tutup") || kode.equals("main"))
        {
            fade = 2;
            tFade = System.currentTimeMillis();
        }
        else if (kode.equals("home"))
        {
            terbuka = false;
            Map_Awal.tutorialAktif = false;
            Greenfoot.setWorld(new MyWorld());
        }
    }

    private void selesaiTutup()
    {
        fade = 0;
        buka = false;
        terbuka = false;
        if (mode.equals("level")) jedaTerkumpul += System.currentTimeMillis() - mulaiJeda;

        if (mode.equals("menu"))
        {
            getWorld().removeObject(this);
            return;
        }
        if (mode.equals("peta")) Map_Awal.tutorialAktif = false;

        hover = false;
        setImage(ikonNormal);
        setLocation(45, 45);
    }

    private void aturSlider(int rx)
    {
        int area = SL_W - 2 * SL_PAD;
        int nilai = Math.round((rx - SL_X - SL_PAD) * 100f / area);
        Suara.setPengaturan(nilai);       // nilai dibatasi 0 sampai 100 di dalam Suara
        setImage(buatPanel());
    }

    private boolean dalam(int x, int y, int[] r)
    {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }
}