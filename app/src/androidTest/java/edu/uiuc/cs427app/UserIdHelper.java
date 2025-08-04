package edu.uiuc.cs427app;

public class UserIdHelper {

    public static  String userId = "";

    public static String getUserId(){
        if (userId == null || userId.isEmpty()) {
            int twoDigit = (int)(Math.random() * 90) + 10;
            userId = "User:" + twoDigit;
        }
        return userId;
    }
}
