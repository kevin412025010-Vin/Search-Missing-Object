import greenfoot.*;
import java.util.*;

public class Level_Hard extends World {

    private enum Fase { INGAT, JAWAB, JEDA_JAWAB, INTIP, MAIN, JEDA_SALAH, JEDA_PASANG, SELESAI }

    private static final int NOMOR_LEVEL = 3;
    private static final int TOTAL_KARTU = 20;

    // Tahap 1: cari kartu yang hilang (seperti Easy)
    private static final int KARTU_A = 8;
    private static final int PILIHAN_A = 5;
    private static final int DETIK_INGAT = 6;

    // Tahap 2: cocokkan pasangan (seperti Normal)
    private static final int PASANG_B = 4;           // 4 gambar x 2 kartu = 8 kartu
    private static final int DETIK_INTIP = 4;

    private static final int JUMLAH_RONDE = 3;       // tiap ronde = tahap 1 lalu tahap 2
    private static final int NYAWA_AWAL = 3;         // dipakai bersama untuk kedua tahap
    private static final int POIN = 10;
    private static final int JEDA_JAWAB_MS = 1500;
    private static final int JEDA_SALAH_MS = 900;
    private static final int JEDA_PASANG_MS = 1300;

    private static final int Y_KARTU = 200;
    private static final int Y_PILIHAN = 410;
    private static final int Y_PESAN = 320;
    private static final int AREA_KIRI = 80;
    private static final int AREA_LEBAR = 800;
    private static final int NPC_X = 810;
    private static final int NPC_Y = 245;

    private int ronde = 0;
    private int nyawa = NYAWA_AWAL;
    private Fase fase;
    private boolean belumMulai = true;
    private long waktuMulai;
    private String namaTahap = "";

    private final List<Kartu> kartuList = new ArrayList<>();
    private final List<Kartu> pilihanList = new ArrayList<>();
    private final Set<Kartu> cocok = new HashSet<>();
    private Kartu kartuHilang;
    private Kartu pertama;
    private Kartu kedua;

    private final Teks teksInfo;
    private final Teks teksPesan;

    public Level_Hard()
    {
        super(960, 540, 1);
        aturLatar("Level_Hard.jpg");

        teksInfo = new Teks(" ", 22);
        teksPesan = new Teks(" ", 30);

        // dialog hanya tampil sekali per permainan (hapus "if" ini kalau mau tampil terus)
        if (!Map_Awal.dialogDilihat[3])
        {
            Map_Awal.dialogDilihat[3] = true;
            addObject(new NPC("Gondrong"), NPC_X, NPC_Y);
            addObject(new Dialog(Dialog.RUMAH_HARD), 480, 430);
            setPaintOrder(Dialog.class, NPC.class);   // kotak dialog menimpa NPC
        }
        // permainan dimulai di act(), setelah dialog selesai
    }

    private void aturLatar(String fileLatar)
    {
        GreenfootImage bg;
        try
        {
            bg = new GreenfootImage(fileLatar);
            bg.scale(960, 540);
        }
        catch (IllegalArgumentException e)
        {
            bg = new GreenfootImage(960, 540);
            bg.setColor(new Color(25, 35, 30));
            bg.fill();
        }
        setBackground(bg);
    }

    // Posisi X kartu ke-i dari n kartu, dibagi rata di sepanjang area
    private int posisiX(int i, int n)
    {
        return AREA_KIRI + (2 * i + 1) * AREA_LEBAR / (2 * n);
    }

    // ===== Alur ronde =====

    private void mulaiRonde()
    {
        ronde++;
        mulaiTahapA();
    }

    private void bersihkan()
    {
        removeObjects(getObjects(Kartu.class));
        kartuList.clear();
        pilihanList.clear();
        cocok.clear();
        kartuHilang = null;
        pertama = null;
        kedua = null;
    }

    private List<Integer> acakId()
    {
        List<Integer> semua = new ArrayList<>();
        for (int i = 1; i <= TOTAL_KARTU; i++) semua.add(i);
        Collections.shuffle(semua);
        return semua;
    }

    // ----- Tahap 1: cari kartu yang hilang -----

    private void mulaiTahapA()
    {
        namaTahap = "Cari Kartu";
        bersihkan();

        List<Integer> pool = acakId();
        for (int i = 0; i < KARTU_A; i++)
        {
            Kartu k = new Kartu(pool.get(i));
            kartuList.add(k);
            addObject(k, posisiX(i, KARTU_A), Y_KARTU);
        }

        fase = Fase.INGAT;
        waktuMulai = System.currentTimeMillis();
        perbaruiInfo();
        teksPesan.setText("Ingat kartunya!  " + DETIK_INGAT);
    }

    private void sembunyikanSatu()
    {
        kartuHilang = kartuList.get(Greenfoot.getRandomNumber(kartuList.size()));
        kartuHilang.sembunyi();

        // 1 jawaban benar + pengecoh dari kartu yang tidak ada di layar
        List<Integer> opsi = new ArrayList<>();
        opsi.add(kartuHilang.getId());

        List<Integer> sisa = acakId();
        for (Kartu k : kartuList) sisa.remove(Integer.valueOf(k.getId()));
        for (int i = 0; i < PILIHAN_A - 1; i++) opsi.add(sisa.get(i));
        Collections.shuffle(opsi);

        for (int i = 0; i < opsi.size(); i++)
        {
            Kartu p = new Kartu(opsi.get(i));
            pilihanList.add(p);
            addObject(p, posisiX(i, opsi.size()), Y_PILIHAN);
        }

        fase = Fase.JAWAB;
        teksPesan.setText("Kartu mana yang hilang?");
    }

    private void jawab(Kartu dipilih)
    {
        removeObjects(pilihanList);
        pilihanList.clear();
        kartuHilang.tampil();

        if (dipilih.getId() == kartuHilang.getId())
        {
            LevelBase.tambahSkor(POIN);
            teksPesan.setText("Benar!  +" + POIN);
        }
        else
        {
            nyawa--;
            teksPesan.setText("Salah!  Nyawa tersisa: " + nyawa);
        }
        perbaruiInfo();

        fase = Fase.JEDA_JAWAB;
        waktuMulai = System.currentTimeMillis();
    }

    // ----- Tahap 2: cocokkan pasangan -----

    private void mulaiTahapB()
    {
        namaTahap = "Cocokkan";
        bersihkan();

        List<Integer> semua = acakId();
        List<Integer> isi = new ArrayList<>();
        for (int i = 0; i < PASANG_B; i++)
        {
            isi.add(semua.get(i));
            isi.add(semua.get(i));
        }
        Collections.shuffle(isi);

        for (int i = 0; i < isi.size(); i++)
        {
            Kartu k = new Kartu(isi.get(i));   // mulai dalam keadaan terbuka
            kartuList.add(k);
            addObject(k, posisiX(i, isi.size()), Y_KARTU);
        }

        fase = Fase.INTIP;
        waktuMulai = System.currentTimeMillis();
        perbaruiInfo();
        teksPesan.setText("Ingat posisi kartunya!  " + DETIK_INTIP);
    }

    private void klik(Kartu k)
    {
        if (cocok.contains(k) || k == pertama) return;   // abaikan kartu yang sudah terbuka

        k.tampil();

        if (pertama == null)
        {
            pertama = k;
            return;
        }

        kedua = k;

        if (pertama.getId() == kedua.getId())
        {
            cocok.add(pertama);
            cocok.add(kedua);
            pertama = null;
            kedua = null;
            LevelBase.tambahSkor(POIN);
            teksPesan.setText("Cocok!  +" + POIN);
            perbaruiInfo();

            if (cocok.size() == kartuList.size())
            {
                teksPesan.setText("Semua pasangan ditemukan!");
                fase = Fase.JEDA_PASANG;
                waktuMulai = System.currentTimeMillis();
            }
        }
        else
        {
            nyawa--;
            teksPesan.setText("Tidak cocok!  Nyawa tersisa: " + nyawa);
            perbaruiInfo();
            fase = Fase.JEDA_SALAH;
            waktuMulai = System.currentTimeMillis();
        }
    }

    public void act()
    {
        // tunggu dialog selesai dulu, baru permainan dimulai
        if (belumMulai)
        {
            if (getObjects(Dialog.class).isEmpty())
            {
                removeObjects(getObjects(NPC.class));   // cadangan, NPC biasanya sudah hilang sendiri
                belumMulai = false;
                addObject(teksInfo, 480, 30);
                addObject(teksPesan, 480, Y_PESAN);
                addObject(new PanelPengaturan("level"), 45, 45);   // PAUSE
                setPaintOrder(PanelPengaturan.class);              // PAUSE: panel selalu di atas
                mulaiRonde();
            }
            return;
        }

        if (PanelPengaturan.terbuka) return;                // PAUSE: game dijeda
        waktuMulai += PanelPengaturan.ambilJeda();          // PAUSE: timer tidak ikut berjalan

        long lewat = System.currentTimeMillis() - waktuMulai;

        if (fase == Fase.INGAT)
        {
            long sisaMs = DETIK_INGAT * 1000L - lewat;
            if (sisaMs <= 0)
            {
                sembunyikanSatu();
            }
            else
            {
                teksPesan.setText("Ingat kartunya!  " + (int) Math.ceil(sisaMs / 1000.0));
            }
        }
        else if (fase == Fase.JAWAB)
        {
            Kartu k = kartuDiKlik();
            if (k != null && pilihanList.contains(k)) jawab(k);
        }
        else if (fase == Fase.JEDA_JAWAB)
        {
            if (lewat >= JEDA_JAWAB_MS)
            {
                if (nyawa <= 0) gameOver();
                else mulaiTahapB();
            }
        }
        else if (fase == Fase.INTIP)
        {
            long sisaMs = DETIK_INTIP * 1000L - lewat;
            if (sisaMs <= 0)
            {
                for (Kartu k : kartuList) k.sembunyi();   // semua kartu menutup bersamaan
                fase = Fase.MAIN;
                teksPesan.setText("Cocokkan 2 gambar yang sama!");
            }
            else
            {
                teksPesan.setText("Ingat posisi kartunya!  " + (int) Math.ceil(sisaMs / 1000.0));
            }
        }
        else if (fase == Fase.MAIN)
        {
            Kartu k = kartuDiKlik();
            if (k != null && kartuList.contains(k)) klik(k);
        }
        else if (fase == Fase.JEDA_SALAH)
        {
            if (lewat >= JEDA_SALAH_MS)
            {
                pertama.sembunyi();
                kedua.sembunyi();
                pertama = null;
                kedua = null;
                if (nyawa <= 0)
                {
                    gameOver();
                }
                else
                {
                    fase = Fase.MAIN;
                    teksPesan.setText("Cocokkan 2 gambar yang sama!");
                }
            }
        }
        else if (fase == Fase.JEDA_PASANG)
        {
            if (lewat >= JEDA_PASANG_MS)
            {
                if (ronde >= JUMLAH_RONDE) selesaiLevel();
                else mulaiRonde();
            }
        }
        else if (fase == Fase.SELESAI)
        {
            if (Greenfoot.mouseClicked(null) || Greenfoot.isKeyDown("space"))
            {
                Greenfoot.setWorld(new Map_Awal(true));
            }
        }
    }

    // kartu yang sedang diklik mouse (null kalau tidak ada)
    private Kartu kartuDiKlik()
    {
        if (!Greenfoot.mouseClicked(null)) return null;
        MouseInfo mi = Greenfoot.getMouseInfo();
        if (mi == null) return null;

        List<Kartu> kena = getObjectsAt(mi.getX(), mi.getY(), Kartu.class);
        return kena.isEmpty() ? null : kena.get(0);
    }

    private void gameOver()
    {
        LevelBase.dialogGagalTertunda = NOMOR_LEVEL;   // DIALOG GAGAL: dialog penyemangat di peta
        fase = Fase.SELESAI;
        teksPesan.setText("Game Over!  Skor: " + LevelBase.ambilSkorSaatIni() + "  (klik untuk kembali)");
        LevelBase.buangSkorLevel();   // skor level yang gagal dibuang
    }

    private void selesaiLevel()
    {
        LevelBase.kunciSkorLevel();   // harus sebelum catatSkorAkhir()
        if (NOMOR_LEVEL > LevelBase.levelSelesai)
        {
            LevelBase.levelSelesai = NOMOR_LEVEL;
            LevelBase.dialogSelesaiTertunda = NOMOR_LEVEL;   // ucapan narator di peta, sekali per level
        }
        LevelBase.catatSkorAkhir();   // skor masuk papan peringkat setelah Level Hard selesai
        fase = Fase.SELESAI;
        teksPesan.setText("Selamat! Semua level selesai. Skor akhir: " + LevelBase.ambilSkorSaatIni()
                + "  (klik untuk kembali)");
    }

    private void perbaruiInfo()
    {
        teksInfo.setText("Level " + NOMOR_LEVEL
                + "   |   Ronde " + ronde + "/" + JUMLAH_RONDE
                + "   |   " + namaTahap
                + "   |   Skor " + LevelBase.ambilSkorSaatIni()
                + "   |   Nyawa " + nyawa);
    }
}