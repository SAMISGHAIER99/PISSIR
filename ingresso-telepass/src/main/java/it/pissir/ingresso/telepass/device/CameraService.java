package it.pissir.ingresso.telepass.device;

import java.util.Random;

public class CameraService {
    private final Random rnd = new Random();

    public String leggiTarga() {
        // simulazione semplice
        char a = (char) ('A' + rnd.nextInt(26));
        char b = (char) ('A' + rnd.nextInt(26));
        int num = 100 + rnd.nextInt(900);
        char c = (char) ('A' + rnd.nextInt(26));
        char d = (char) ('A' + rnd.nextInt(26));
        return "" + a + b + num + c + d;
    }
}