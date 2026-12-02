package com.stuartp44.smt101;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class Smt101DistanceControl {
    static final String KEY = "distance_min_change";
    static final String NAME = "Minimum distance change";
    static final String[] OPTIONS = {"0 mm", "10 mm", "25 mm", "50 mm", "100 mm", "250 mm", "500 mm", "1000 mm"};
    static final int DEFAULT_MM = 50;
    private final File file;

    Smt101DistanceControl(String directory) {
        file = new File(directory, "distance-min-change.txt");
    }

    static int parseOption(Object option) {
        for (String candidate : OPTIONS) {
            if (candidate.equals(option)) {
                return Integer.parseInt(candidate.substring(0, candidate.indexOf(' ')));
            }
        }
        return -1;
    }

    static String option(int value) {
        return value + " mm";
    }

    int load() throws IOException {
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] data = new byte[32];
            int length = 0;
            int count;
            while (length < data.length && (count = input.read(data, length, data.length - length)) != -1) {
                length += count;
            }
            if (length <= 0 || input.read() != -1) {
                throw new IOException("Invalid saved distance threshold");
            }
            int value = parseOption(new String(data, 0, length, StandardCharsets.UTF_8));
            if (value < 0) {
                throw new IOException("Invalid saved distance threshold");
            }
            return value;
        } catch (FileNotFoundException exception) {
            if (!file.exists()) {
                return DEFAULT_MM;
            }
            throw exception;
        }
    }

    void save(int value) throws IOException {
        File temporary = File.createTempFile("distance-min-change-", ".tmp", file.getParentFile());
        try {
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                output.write(option(value).getBytes(StandardCharsets.UTF_8));
                output.getFD().sync();
            }
            if (!temporary.renameTo(file)) {
                throw new IOException("Could not replace saved distance threshold");
            }
        } finally {
            if (temporary.exists() && !temporary.delete()) {
                throw new IOException("Could not remove temporary distance threshold file");
            }
        }
    }
}
