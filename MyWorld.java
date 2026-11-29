import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

public class MyWorld extends World
{

    /**
     * Constructor for objects of class MyWorld.
     * 
     */
    public MyWorld()
    {    
        super(960, 540, 1);
        
        PanelPengaturan.terbuka = false;

        GreenfootImage bg = new GreenfootImage("Hutan.jpeg");
        bg.scale(960, 540);
        
        GreenfootImage judul = new GreenfootImage("Judul.png");
        judul.scale(480, judul.getHeight() * 480 / judul.getWidth());
        bg.drawImage(judul, (960 - judul.getWidth()) / 2, 2);
        
        setBackground(bg);

        Suara.putarMusik("SoundStart.mp3");

        int tengah = getWidth() / 2;
        
        addObject(new Button("ButtonStart.png", "start"), tengah, 270);
        addObject(new Button("ButtonSetting.png", "setting"), tengah, 360);
        addObject(new Button("ButtonQuit.png", "quit"), tengah, 450);
    }
}