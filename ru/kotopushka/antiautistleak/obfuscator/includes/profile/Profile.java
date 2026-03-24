package ru.kotopushka.antiautistleak.obfuscator.includes.profile;

public class Profile {

    private static String username = System.getenv("username");

    private static int uid = 1;

    private static String expire = "2038-06-06";

    private static String role = "Разработчик";

    public static String getUsername() {
        return username;
    }

    public static int getUid() {
        return uid;
    }

    public static String getExpire() {
        return expire;
    }

    public static String getRole() {
        return role;
    }
}
