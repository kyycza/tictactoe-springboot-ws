package com.svi.training.tictactoe.repository;

import java.util.List;

public interface FileStorage {

    List<String> readLines(String folder, String name);

    void appendLine(String folder, String name, String line);

    void writeLines(String folder, String name, List<String> lines);

    List<String> listNames(String folder);
}
