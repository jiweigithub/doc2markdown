package com.doc2markdown.classifier;

import org.apache.poi.hwpf.usermodel.CharacterRun;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests for HeadingDetector.
 * <p>
 * Uses Mockito to mock Paragraph and CharacterRun since HWPF classes
 * are concrete and heavy to instantiate for unit tests.
 */
class HeadingDetectorTest {

    private HeadingDetector detector;

    @BeforeEach
    void setUp() {
        detector = new HeadingDetector(44, 4);
    }

    @Test
    void detectByStyleIndexHeading1() {
        var paragraph = mock(Paragraph.class);
        when(paragraph.getStyleIndex()).thenReturn((short) 10);
        assertThat(detector.detectLevel(paragraph)).isEqualTo(1);
    }

    @Test
    void detectByStyleIndexHeading3() {
        var paragraph = mock(Paragraph.class);
        when(paragraph.getStyleIndex()).thenReturn((short) 12);
        assertThat(detector.detectLevel(paragraph)).isEqualTo(3);
    }

    @Test
    void detectByStyleIndexNotHeading() {
        var paragraph = mock(Paragraph.class);
        when(paragraph.getStyleIndex()).thenReturn((short) 0);
        // Font size is below threshold, so not a heading
        var cr = mock(CharacterRun.class);
        when(cr.getFontSize()).thenReturn(20);
        when(paragraph.numCharacterRuns()).thenReturn(1);
        when(paragraph.getCharacterRun(0)).thenReturn(cr);
        assertThat(detector.detectLevel(paragraph)).isEqualTo(0);
    }

    @Test
    void zeroForNormalParagraph() {
        var paragraph = mock(Paragraph.class);
        when(paragraph.getStyleIndex()).thenReturn((short) 0);
        var cr = mock(CharacterRun.class);
        when(cr.getFontSize()).thenReturn(20); // 10pt — below H1 threshold
        when(paragraph.numCharacterRuns()).thenReturn(1);
        when(paragraph.getCharacterRun(0)).thenReturn(cr);
        assertThat(detector.detectLevel(paragraph)).isEqualTo(0);
    }
}
