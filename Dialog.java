import greenfoot.*;
import java.util.*;

public class Dialog extends Actor
{
    // ===== CERITA PEMBUKA: format {pembicara, kalimat} =====
    public static final String[][] PEMBUKA = 
    {
        {"Narator", "Hehehe... selamat datang di Gua Kristal! Kamu datang untuk mencari kartu-kartu yang hilang, bukan?"},
        {"Narator", "Di dalam gua ini terdapat tiga rumah yang masing - masing memiliki tantangan yang berbeda. Mulai dari yang mudah hingga yang paling sulit. Apakah kamu berani mencobanya?"},
        {"Kamu",    "Bentar... ini suara narator, ya? Kok tiba-tiba ada teks muncul di layar?"},
        {"Narator", "Hei, jangan merusak suasana dramatisnya dong! Ikuti saja skripnya."},
        {"Kamu",    "Iya, iya, maaf. Lanjutin deh monolognya."},
        {"Narator", "Ekhem. Kalau begitu, bersiaplah! Masuki rumah pertama dan buktikan seberapa kuat ingatanmu!"}
    };

    // ===== DIALOG RUMAH 1: Tuytuy (Level Easy) =====
    public static final String[][] RUMAH_EASY = 
    {
        {"Tuytuy", "Wih, ada pengunjung! Selamat datang di rumahku. Tenang saja, tantanganku masih mudah kok!"},
        {"Tuytuy", "Perhatikan baik-baik semua kartu yang terbuka. Ingat posisi dan gambarnya, karena sebentar lagi semua kartu akan tertutup!"},
        {"Tuytuy", "Sekarang waktunya mencari kartu sesuai gambar yang diminta. Jangan sampai salah pilih, ya! Hehehe!"}
    };

    // ===== DIALOG RUMAH 2: Kunkun (Level Normal) =====
    public static final String[][] RUMAH_NORMAL = 
    {
        {"Kunkun", "Hihihihi... akhirnya kamu sampai juga di rumahku. Tantangan kali ini sedikit lebih sulit, lho!"},
        {"Kunkun", "Di sini kamu harus membuka dua kartu sekaligus dan menemukan pasangan gambar yang sama. Perhatikan setiap kartu baik-baik!"},
        {"Kunkun", "Jangan menyerah sebelum semua pasangan ditemukan. Aku akan menunggumu sampai berhasil! Hihihihi!"}
    };

    // ===== DIALOG RUMAH 3: Gondrong (Level Hard) =====
    public static final String[][] RUMAH_HARD = 
    {
        {"Gondrong", "GRRR... jadi kamu berhasil melewati dua rumah sebelumnya. Sekarang saatnya menghadapi tantangan terakhir!"},
        {"Gondrong", "Di goa ini, kamu harus menggunakan seluruh kemampuanmu. Ingat posisi kartu dan temukan setiap pasangan gambar yang sama!"},
        {"Gondrong", "Tantangan ini tidak akan mudah! Buktikan bahwa ingatanmu benar-benar kuat dan selesaikan semua kartu yang ada!"}
    };

    // ===== UCAPAN SELESAI LEVEL =====
    public static final String[][] SELESAI_EASY = 
    {
        {"Narator", "Selamat! Kamu berhasil menyelesaikan tantangan Tuytuy. Ingatanmu lumayan juga, ya!"},
        {"Kamu",    "Makasih... eh, tunggu. Narator, kok tadi di dalam rumah aku nggak bisa ngomong, ya? Cuma Tuytuy yang ngomong terus dari tadi."},
        {"Narator", "Hehehe... itu bukan salahku, kok. Di skrip, jatah dialogmu cuma ada di luar rumah."},
        {"Kamu",    "Hah? Serius? Jadi dari tadi aku cuma bengong di dalam?"},
        {"Narator", "Anggap saja kamu sedang fokus mengingat kartu. Sudahlah, lanjut ke rumah berikutnya di sebelah kanan!"}
    };

    public static final String[][] SELESAI_NORMAL = 
    {
        {"Narator", "Luar biasa! Kunkun pun berhasil kamu selesaikan. Selamat, ya!"},
        {"Kamu",    "Lagi-lagi aku nggak dikasih kesempatan ngomong di dalam. Kunkun ketawa terus pula, hihihi."},
        {"Narator", "Sabar, sabar. Masih ada satu goa terakhir, dan itu yang paling sulit, lho!"},
        {"Kamu",    "Siap! Kali ini aku nggak bakal bengong."}
    };

    public static final String[][] SELESAI_HARD = 
    {
        {"Narator", "Selamat! Kamu berhasil menaklukkan semua tantangan di Gua Kristal. Ingatanmu benar-benar luar biasa!"},
        {"Kamu",    "Akhirnya selesai juga! Tapi... di goa tadi pun aku tetap nggak boleh ngomong sama sekali, ya?"},
        {"Narator", "Hehehe... anggap saja itu misteri gua. Skormu sudah tercatat di papan skor terbaik. Terima kasih sudah bermain!"}
    };

    private static final int LEBAR = 860;
    private static final int TINGGI = 180;
    private static final int PADDING = 24;
    private static final int UKURAN_TEKS = 22;
    private static final int UKURAN_NAMA = 24;
    private static final int MS_PER_HURUF = 28;      // makin kecil makin cepat mengetik
    private static final int FADE_MS = 250;          // lama efek muncul dan hilang
    private static final int JEDA_AWAL_MS = 300;     // klik dalam 0,3 detik pertama diabaikan
    private static final int SUARA_SETIAP = 2;       // (BARU) bunyi tiap berapa huruf (1 = tiap huruf)

    private final String[][] isiCerita;
    private final String tujuanLevel;                // null = kembali ke peta, atau "easy" / "normal" / "hard"
    private int indeks = 0;
    private List<String> teksBaris = new ArrayList<>();
    private int totalHuruf = 0;
    private int hurufTampil = 0;
    private long mulaiKetik;
    private String teksPenuh = "";                   // (BARU) seluruh kalimat, urutan huruf sama dengan hurufTampil
    private int hurufBerbunyi = 0;                   // (BARU) huruf yang sudah diperiksa untuk suara ketik

    private final long waktuMulai = System.currentTimeMillis();
    private boolean keluar = false;
    private long mulaiKeluar = 0;

    // untuk mendeteksi perubahan, supaya gambar hanya digambar ulang saat perlu
    private int alphaTerakhir = -1;
    private int hurufTerakhir = -1;
    private boolean kedipTerakhir = false;

    // Dialog biasa: setelah selesai, karakter boleh berjalan lagi
    public Dialog(String[][] isiCerita)
    {
        this(isiCerita, null);
    }

    // Dialog rumah: setelah selesai, langsung masuk ke level tujuan
    public Dialog(String[][] isiCerita, String tujuanLevel)
    {
        this.isiCerita = isiCerita;
        this.tujuanLevel = tujuanLevel;
        mulaiKalimat(0);
        gambar(0, false);
    }

    public void act()
    {
        long sekarang = System.currentTimeMillis();
        int alpha;

        if (keluar)
        {
            long e = sekarang - mulaiKeluar;
            if (e >= FADE_MS)
            {
                selesai();
                return;
            }
            alpha = 255 - (int) (255L * e / FADE_MS);
        }
        else
        {
            alpha = (int) Math.min(255L, 255L * (sekarang - waktuMulai) / FADE_MS);
            hurufTampil = Math.min(totalHuruf, (int) ((sekarang - mulaiKetik) / MS_PER_HURUF));

            // (BARU) suara ketik: bunyi tiap beberapa huruf (spasi tidak berbunyi)
            if (hurufTampil > hurufBerbunyi)
            {
                boolean bunyi = false;
                for (int i = hurufBerbunyi; i < hurufTampil; i++)
                {
                    if (teksPenuh.charAt(i) != ' ' && i % SUARA_SETIAP == 0) bunyi = true;
                }
                hurufBerbunyi = hurufTampil;
                if (bunyi) Suara.efekKetik(fileKetik());
            }

            String tombol = Greenfoot.getKey();
            boolean lanjut = Greenfoot.mouseClicked(null)
                             || "space".equals(tombol) || "enter".equals(tombol);

            if (lanjut && sekarang - waktuMulai >= JEDA_AWAL_MS)
            {
                if (hurufTampil < totalHuruf)
                {
                    // kalimat masih mengetik: tampilkan seluruhnya
                    mulaiKetik = sekarang - (long) totalHuruf * MS_PER_HURUF;
                    hurufTampil = totalHuruf;
                    hurufBerbunyi = totalHuruf;   // (BARU) jangan membunyikan semua huruf sekaligus
                }
                else if (indeks + 1 < isiCerita.length)
                {
                    mulaiKalimat(indeks + 1);
                }
                else
                {
                    keluar = true;
                    mulaiKeluar = sekarang;
                    for (NPC n : getWorld().getObjects(NPC.class)) n.mulaiTutup();
                }
            }
        }

        boolean kalimatSelesai = hurufTampil >= totalHuruf;
        boolean kedip = kalimatSelesai && (sekarang / 500) % 2 == 0;

        if (alpha != alphaTerakhir || hurufTampil != hurufTerakhir || kedip != kedipTerakhir)
        {
            gambar(alpha, kedip);
        }
    }

    // dipanggil setelah dialog selesai memudar
    private void selesai()
    {
        if (tujuanLevel == null)
        {
            Map_Awal.tutorialAktif = false;   // karakter boleh jalan lagi
            getWorld().removeObject(this);
        }
        else if (tujuanLevel.equals("easy"))
        {
            Greenfoot.setWorld(new Level_Easy());
        }
        else if (tujuanLevel.equals("normal"))
        {
            Greenfoot.setWorld(new Level_Normal());
        }
        else
        {
            Greenfoot.setWorld(new Level_Hard());
        }
    }

    private void mulaiKalimat(int i)
    {
        indeks = i;
        teksBaris = bungkus(isiCerita[i][1]);
        totalHuruf = 0;
        for (String b : teksBaris) totalHuruf += b.length();
        teksPenuh = String.join("", teksBaris);   // (BARU)
        hurufBerbunyi = 0;                        // (BARU)
        hurufTampil = 0;
        mulaiKetik = System.currentTimeMillis();
    }

    // (BARU) File suara ketik sesuai pembicara. Ganti nama file kalau tiap karakter punya suara sendiri.
    private String fileKetik()
    {
        String pembicara = isiCerita[indeks][0];

        // contoh suara berbeda per karakter (hapus tanda // kalau filenya sudah ada):
        // if (pembicara.equals("Narator"))  return "ketik_narator.wav";
        // if (pembicara.equals("Kamu"))     return "ketik_kamu.wav";
        // if (pembicara.equals("Tuytuy"))   return "ketik_tuytuy.wav";
        // if (pembicara.equals("Kunkun"))   return "ketik_kunkun.wav";
        // if (pembicara.equals("Gondrong")) return "ketik_gondrong.wav";

        return "ketik.wav";
    }

    private void gambar(int alpha, boolean kedip)
    {
        alphaTerakhir = alpha;
        hurufTerakhir = hurufTampil;
        kedipTerakhir = kedip;

        GreenfootImage img = new GreenfootImage(LEBAR, TINGGI);

        // kotak dialog gelap dengan bingkai
        img.setColor(new Color(10, 18, 22, 220));
        img.fillRect(0, 0, LEBAR, TINGGI);
        img.setColor(new Color(110, 210, 195));
        img.drawRect(0, 0, LEBAR - 1, TINGGI - 1);
        img.drawRect(3, 3, LEBAR - 7, TINGGI - 7);

        // nama pembicara
        GreenfootImage nama = new GreenfootImage(isiCerita[indeks][0], UKURAN_NAMA,
                                                 new Color(120, 235, 215), new Color(0, 0, 0, 0));
        img.drawImage(nama, PADDING, 12);

        // teks yang sudah "diketik"
        int sisa = hurufTampil;
        int y = 12 + nama.getHeight() + 10;
        for (String baris : teksBaris)
        {
            int ambil = Math.min(sisa, baris.length());
            if (ambil > 0)
            {
                GreenfootImage potongan = new GreenfootImage(baris.substring(0, ambil), UKURAN_TEKS,
                                                             Color.WHITE, new Color(0, 0, 0, 0));
                img.drawImage(potongan, PADDING, y);
            }
            sisa -= ambil;
            y += UKURAN_TEKS + 10;
        }

        // segitiga berkedip = tanda "klik untuk lanjut"
        if (kedip)
        {
            img.setColor(new Color(120, 235, 215));
            int[] xs = {LEBAR - 44, LEBAR - 22, LEBAR - 33};
            int[] ys = {TINGGI - 32, TINGGI - 32, TINGGI - 18};
            img.fillPolygon(xs, ys, 3);
        }

        img.setTransparency(alpha);
        setImage(img);
    }

    // memecah kalimat menjadi beberapa baris sesuai lebar kotak
    private List<String> bungkus(String teks)
    {
        int maksLebar = LEBAR - 2 * PADDING;
        List<String> hasil = new ArrayList<>();
        String baris = "";

        for (String kata : teks.split(" "))
        {
            String coba = baris.isEmpty() ? kata : baris + " " + kata;
            if (!baris.isEmpty() && lebarTeks(coba) > maksLebar)
            {
                hasil.add(baris);
                baris = kata;
            }
            else
            {
                baris = coba;
            }
        }
        if (!baris.isEmpty()) hasil.add(baris);
        return hasil;
    }

    private int lebarTeks(String s)
    {
        return new GreenfootImage(s, UKURAN_TEKS, Color.WHITE, new Color(0, 0, 0, 0)).getWidth();
    }
}