package com.svi.training.tictactoe.repository;

import java.util.List;

/**
 * Reads and writes the text files inside the records folder.
 */
public interface FileStorage {

    /** The lines of a file, or an empty list if the file doesn't exist. */
    List<String> readLines(String folder, String name);

    void appendLine(String folder, String name, String line);

    /** Replaces everything in the file. */
    void writeLines(String folder, String name, List<String> lines);

    /** The names of all files in a folder, without ".txt". */
    List<String> listNames(String folder);
}
