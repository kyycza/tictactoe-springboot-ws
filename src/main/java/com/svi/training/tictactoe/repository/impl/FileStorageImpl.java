package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.exception.StorageException;
import com.svi.training.tictactoe.repository.FileStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

@Repository
public class FileStorageImpl implements FileStorage {

    private static final String EXTENSION = ".txt";

    private final Path recordsPath;

    public FileStorageImpl(@Value("${app.records.path}") String recordsPath) {
        this.recordsPath = Path.of(recordsPath);
    }

    @Override
    public List<String> readLines(String folder, String name) {
        Path file = findFile(folder, name);
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file).stream()
                    .filter(line -> !line.isBlank())
                    .toList();
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.READ_FAILED.format(file), e);
        }
    }

    @Override
    public void appendLine(String folder, String name, String line) {
        Path file = findFile(folder, name);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.WRITE_FAILED.format(file), e);
        }
    }

    @Override
    public void writeLines(String folder, String name, List<String> lines) {
        Path file = findFile(folder, name);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.WRITE_FAILED.format(file), e);
        }
    }

    @Override
    public List<String> listNames(String folder) {
        Path directory = recordsPath.resolve(folder);
        if (!Files.exists(directory)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(directory)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(fileName -> fileName.endsWith(EXTENSION))
                    .map(fileName -> fileName.replace(EXTENSION, ""))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new StorageException(ErrorMessage.READ_FAILED.format(directory), e);
        }
    }

    private Path findFile(String folder, String name) {
        return recordsPath.resolve(folder).resolve(name + EXTENSION);
    }
}
