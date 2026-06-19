package com.mycaredoctor_india.chat;

public class ChatUtils {
    public static String generateMessageNodeRef(int myUId, int otherUId) {
        String min = String.valueOf(Math.min(myUId, otherUId));
        String max = String.valueOf(Math.max(myUId, otherUId));
        if (min.equals(String.valueOf(myUId))){
            min = "DR" + min;
        }else {
            min = "PT" + min;
        }
        if (max.equals(String.valueOf(otherUId))){
            max = "PT" + max;
        }else {
            max = "DR" + max;
        }
        return new StringBuilder().append(min).append("_").append(max).toString();
    }
}
