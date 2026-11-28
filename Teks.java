import greenfoot.*;

public class Teks extends Actor 
{

    private final int ukuran;
    private String isi = "";

    public Teks(String isi, int ukuran) 
    {
        this.ukuran = ukuran;
        setText(isi);
    }

    public void setText(String baru) 
    {
        if (baru.equals(isi)) return;   // hindari membuat gambar ulang tiap frame
        isi = baru;
        setImage(buatGambar(baru));
    }

    // Teks putih dengan garis tepi gelap tipis, tanpa kotak latar
    private GreenfootImage buatGambar(String teks)
    {
        GreenfootImage depan = new GreenfootImage(teks, ukuran, Color.WHITE, new Color(0, 0, 0, 0));
        GreenfootImage tepi = new GreenfootImage(teks, ukuran, Color.BLACK, new Color(0, 0, 0, 0));

        GreenfootImage hasil = new GreenfootImage(depan.getWidth() + 4, depan.getHeight() + 4);
        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dy = -1; dy <= 1; dy++)
            {
                if (dx != 0 || dy != 0) hasil.drawImage(tepi, 2 + dx, 2 + dy);
            }
        }
        hasil.drawImage(depan, 2, 2);
        return hasil;
    }
}