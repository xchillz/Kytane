package com.github.khronosdevs.logger;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.io.PrintWriter;
import java.io.StringWriter;

@RequiredArgsConstructor
public final class ThreadedLogger {
    private final MainLogger mainLogger;
    private final String prefix;

    public void info(String msg) {
        mainLogger.info(format(msg));
    }

    public void warn(String msg) {
        mainLogger.warn(format(msg));
    }

    public void warn(String msg, @NonNull Throwable t) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        t.printStackTrace(printWriter);
        this.warn(msg + "\r\n" + stringWriter);
    }

    public void error(String msg) {
        mainLogger.error(format(msg));
    }

    public void debug(String msg) {
        mainLogger.debug(format(msg));
    }

    private @NonNull String format(String msg) {
        return String.format("[%s] %s", prefix, msg);
    }
}
