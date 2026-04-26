package com.doc2markdown.util;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.assertThat;

class FilenameUtilsTest {

    @Test
    void baseNameExtractsNameWithoutExtension() {
        assertThat(FilenameUtils.baseName(Path.of("report.doc"))).isEqualTo("report");
        assertThat(FilenameUtils.baseName(Path.of("/path/to/document.doc"))).isEqualTo("document");
    }

    @Test
    void baseNameHandlesNoExtension() {
        assertThat(FilenameUtils.baseName(Path.of("README"))).isEqualTo("README");
    }

    @Test
    void baseNameHandlesHiddenFile() {
        assertThat(FilenameUtils.baseName(Path.of(".hidden"))).isEqualTo(".hidden");
    }

    @Test
    void replaceExtensionToMdChangesDocToMd() {
        assertThat(FilenameUtils.replaceExtensionToMd(Path.of("report.doc")))
                .isEqualTo(Path.of("report.md"));
    }

    @Test
    void replaceExtensionToMdHandlesNoExtension() {
        assertThat(FilenameUtils.replaceExtensionToMd(Path.of("README")))
                .isEqualTo(Path.of("README.md"));
    }

    @Test
    void escapeMarkdownEscapesSpecialChars() {
        assertThat(FilenameUtils.escapeMarkdown("hello*world")).isEqualTo("hello\\*world");
        assertThat(FilenameUtils.escapeMarkdown("hello_world")).isEqualTo("hello\\_world");
        assertThat(FilenameUtils.escapeMarkdown("[link]")).isEqualTo("\\[link\\]");
        assertThat(FilenameUtils.escapeMarkdown("`code`")).isEqualTo("\\`code\\`");
    }

    @Test
    void escapeMarkdownHandlesNull() {
        assertThat(FilenameUtils.escapeMarkdown("normal text")).isEqualTo("normal text");
    }
}
