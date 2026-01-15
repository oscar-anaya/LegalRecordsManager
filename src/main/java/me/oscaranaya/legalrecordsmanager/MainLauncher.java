package me.oscaranaya.legalrecordsmanager;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;

public class MainLauncher {
    public static void main(String[] args) {
        // This simple call bypasses the JavaFX runtime check

        /*
         *Generate password for the app_settings. properties file
        */
        //generatePassword("Carmen");

        //Comment out if generating passwords
        RecordsManagerMainClass.main(args);
    }
    public static void generatePassword(String rawPassword) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword("Enter the Master Key HERE!");
        encryptor.setAlgorithm("Enter the Algorithm HERE!");
        String encrypted = encryptor.encrypt(rawPassword);
        System.out.println("Copy this into your properties file: ENC(" + encrypted + ")");
    }

}