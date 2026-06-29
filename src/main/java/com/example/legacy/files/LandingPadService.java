package com.example.legacy.files;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * File I/O against the Mainframe MSFT landing pad, represented locally by a
 * filesystem directory. Files retrieved from MSFT are read/written here for
 * application I/O (production volume is ~165 GB on the mainframe share).
 */
public class LandingPadService {

    private final Path root;

    public LandingPadService(String path) {
        this.root = Paths.get(path).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ignored) {
            // created lazily on first write if this fails
        }
    }

    public String getRoot() {
        return root.toString();
    }

    public Path write(String name, String content) throws IOException {
        Path target = resolveSafe(name);
        Files.createDirectories(root);
        Files.write(target, content.getBytes(StandardCharsets.UTF_8));
        return target;
    }

    public String read(String name) throws IOException {
        Path target = resolveSafe(name);
        return new String(Files.readAllBytes(target), StandardCharsets.UTF_8);
    }

    public List<String> list() throws IOException {
        if (!Files.exists(root)) {
            return Collections.emptyList();
        }
        try (Stream<Path> stream = Files.list(root)) {
            return stream.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    /** Guards against path traversal (OWASP) by keeping the target inside the landing pad. */
    private Path resolveSafe(String name) throws IOException {
        Path target = root.resolve(name).normalize();
        if (!target.startsWith(root)) {
            throw new IOException("Invalid file name: " + name);
        }
        return target;
    }
}
