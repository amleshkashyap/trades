package com.trade.engines.holders;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class FileLogger implements AutoCloseable {
    private final BufferedWriter writer;

    // 1. Open the stream in the constructor
    public FileLogger(String filePath) throws IOException {
        // 'true' enables append mode; remove it to overwrite the file
        this.writer = new BufferedWriter(new FileWriter(filePath, true));
    }

    // 2. Write to it throughout the class lifecycle
    public void log(String message) throws IOException {
        // writer.write(message);
        // writer.newLine();
    }

    // 3. Always provide a way to flush and close the stream
    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.close(); // Automatically flushes before closing
        }
    }
}
