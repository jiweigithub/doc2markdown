package com.doc2markdown.util;

import java.nio.file.Path;

public final class FilenameUtils {

    private FilenameUtils() {}

    /**
     * Returns the file name without extension.
     */
    public static String baseName(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    /**
     * Changes the extension of a file name to .md.
     */
    public static Path replaceExtensionToMd(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        return path.resolveSibling(base + ".md");
    }

    /**
     * Escapes Markdown special characters in text.
     */
    public static String escapeMarkdown(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("_", "\\_")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .replace("`", "\\`");
    }
}
