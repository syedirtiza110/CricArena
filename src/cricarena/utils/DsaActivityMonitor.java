package cricarena.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Sends real DSA operation messages to NetBeans Output and open dashboard panels. */
public class DsaActivityMonitor {
    private static final CopyOnWriteArrayList<Consumer<String>> listeners = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static void addListener(Consumer<String> listener) { if(listener!=null) listeners.addIfAbsent(listener); }
    public static void removeListener(Consumer<String> listener) { listeners.remove(listener); }
    public static void log(String concept, String className, String method, String operation, String details) {
        String message = "["+LocalTime.now().format(TIME)+"] ["+concept+"] "+operation+" | Class: "+className+" | Method: "+method+" | "+details+" | Status: SUCCESS";
        System.out.println("========== CRICARENA DSA ACTIVITY ==========");
        System.out.println(message);
        System.out.println("=============================================");
        for(Consumer<String> listener:listeners) listener.accept(message);
    }
}
