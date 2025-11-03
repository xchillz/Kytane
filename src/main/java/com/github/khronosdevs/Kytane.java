package com.github.khronosdevs;

import com.github.khronosdevs.logger.MainLogger;
import com.github.khronosdevs.server.Server;

public final class Kytane {

    public static boolean ANSI = true;

    private Kytane() {}

    public static void main(String[] args) {

        for (String arg : args) {
            if (arg.equals("--disable-ansi")) {
                ANSI = false;
                break;
            }
        }

        MainLogger mainLogger = new MainLogger(ANSI);
        Server server = new Server(mainLogger);
        server.start();

        mainLogger.shutdown();
        mainLogger.interrupt();
    }
}
