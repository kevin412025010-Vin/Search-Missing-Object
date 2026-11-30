import greenfoot.*;

public class Map_Awal extends World
{
    // true selama panel kontrol atau dialog tampil: karakter diam dan rumah belum bisa diklik
    public static boolean tutorialAktif = false;

    // true jika dialog rumah ke-i (1 sampai 3) sudah pernah ditampilkan
    public static boolean[] dialogDilihat = new boolean[4];

    // Tahap: [0] awal permainan, [1] setelah Rumah 1, [2] setelah Rumah 2, [3] setelah Rumah 3
    private static final int[] SPAWN_X = {30, 478, 745, 458};
    private static final int[] SPAWN_Y = {190, 225, 208, 375};
    private static final String[] ARAH = {"kanan", "depan", "kiri", "kanan"};

    // Game baru (Start atau Reset): progres dihapus dan panel kontrol tampil
    public Map_Awal()
    {
        this(false);
    }

    // dariLevel = true: kembali dari level, progres dipertahankan, tanpa panel kontrol
    public Map_Awal(boolean dariLevel)
    {
        super(960, 540, 1);

        if (!dariLevel)
        {
            LevelBase.levelSelesai = 0;
            LevelBase.dialogSelesaiTertunda = 0;   // game baru: tidak ada ucapan yang menunggu
            LevelBase.dialogGagalTertunda = 0;     // DIALOG GAGAL: game baru, tidak ada dialog gagal menunggu
            LevelBase.mulaiRunBaru();
            dialogDilihat = new boolean[4];        // dialog rumah muncul lagi di game baru
        }

        GreenfootImage bg = new GreenfootImage("Lahan.jpg");
        bg.scale(960, 540);
        setBackground(bg);
        
        Suara.putarMusik("SoundGameplay.mp3");
        
        // urutan pertama = digambar paling atas
        setPaintOrder(Dialog.class, PanelPengaturan.class, PanelKontrol.class, Player.class, Rumah.class);

        addObject(new Rumah("Rumah_Easy.png", "easy", 210), 487, 170);
        addObject(new Rumah("Rumah_Normal.png", "normal", 190), 782, 165);
        addObject(new Rumah("Rumah_Hard.png", "hard", 160), 385, 371);
        addObject(new PortalKeluar(), 481, 505);
        addObject(new Teks(" ", 18), 481, 468); 

        int tahap = Math.min(LevelBase.levelSelesai, SPAWN_X.length - 1);
        Player p = new Player();
        addObject(p, SPAWN_X[tahap], SPAWN_Y[tahap]);
        p.setArah(ARAH[tahap]);
        addObject(new PanelPengaturan("peta"), 45, 45);

        tutorialAktif = !dariLevel;
        if (tutorialAktif)
        {
            addObject(new PanelKontrol(), 480, 270);
        }

        // kembali dari level: ucapan selamat (selesai) atau penyemangat (gagal)
        if (dariLevel && LevelBase.dialogSelesaiTertunda > 0)
        {
            tampilkanUcapanSelesai(LevelBase.dialogSelesaiTertunda);
        }
        else if (dariLevel && LevelBase.dialogGagalTertunda > 0)
        {
            tampilkanUcapanGagal(LevelBase.dialogGagalTertunda);   // DIALOG GAGAL
        }
        LevelBase.dialogSelesaiTertunda = 0;
        LevelBase.dialogGagalTertunda = 0;

        // Papan skor terbaik di kanan atas
        PapanSkor papan = new PapanSkor();
        addObject(papan, 0, 0);
        papan.setLocation(960 - 16 - papan.getImage().getWidth() / 2,
                          12 + papan.getImage().getHeight() / 2);
    }

    private void tampilkanUcapanSelesai(int nomorLevel)
    {
        String[][] cerita;
        if (nomorLevel == 1)      cerita = Dialog.SELESAI_EASY;
        else if (nomorLevel == 2) cerita = Dialog.SELESAI_NORMAL;
        else                      cerita = Dialog.SELESAI_HARD;

        tutorialAktif = true;   // karakter diam dan rumah belum bisa diklik selama dialog
        addObject(new Dialog(cerita), 480, 430);
    }

    // DIALOG GAGAL: dialog penyemangat setelah game over di sebuah level
    private void tampilkanUcapanGagal(int nomorLevel)
    {
        String[][] cerita;
        if (nomorLevel == 1)      cerita = Dialog.GAGAL_EASY;
        else if (nomorLevel == 2) cerita = Dialog.GAGAL_NORMAL;
        else                      cerita = Dialog.GAGAL_HARD;

        tutorialAktif = true;   // karakter diam dan rumah belum bisa diklik selama dialog
        addObject(new Dialog(cerita), 480, 430);
    }

    // SHIFT + DELETE untuk mengosongkan papan skor terbaik.
    public void act()
    {
        if (Greenfoot.isKeyDown("shift") && Greenfoot.isKeyDown("delete"))
        {
            LevelBase.hapusRekor();
            Greenfoot.setWorld(new Map_Awal(true));
        }
    }
}