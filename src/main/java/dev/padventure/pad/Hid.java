package dev.padventure.pad;

import java.io.IOException;

/** A controller's raw line: reports in, reports out. The first byte is always the kind of report. */
public interface Hid extends AutoCloseable {
    /** the next report, or null when none came in time */
    byte[] read(int ms) throws IOException;
    void write(byte[] b) throws IOException;
    /** a feature report, for controllers that have to be woken up that way */
    default void feature(byte[] b) throws IOException { throw new IOException("not here"); }
    default boolean usb() { return false; }
    @Override void close();
    /** something plugged in or paired */
    record Found(String path, int vendor, int product, boolean usb) {}
}
