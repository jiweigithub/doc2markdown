package com.doc2markdown.classifier;

import org.apache.poi.hwpf.usermodel.Paragraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HeadingDetector {
    private static final Logger log = LoggerFactory.getLogger(HeadingDetector.class);

    private final int headingH1Min;
    private final int headingStep;

    public HeadingDetector(int headingH1Min, int headingStep) {
        this.headingH1Min = headingH1Min;
        this.headingStep = headingStep;
    }

    /**
     * Detects heading level for a paragraph. Returns 0 if not a heading.
     *
     * Priority:
     * 1. Style name matching (via style index)
     * 2. Font size heuristic
     */
    public int detectLevel(Paragraph paragraph) {
        // Strategy 1: Style name (via style index mapping)
        int styleLevel = detectByStyle(paragraph);
        if (styleLevel > 0) {
            return styleLevel;
        }

        // Strategy 2: Font size heuristic
        return detectByFontSize(paragraph);
    }

    private int detectByStyle(Paragraph paragraph) {
        // In POI HWPF, we can check the style index.
        // Standard heading styles are typically at indices 10-15 (Heading 1-6).
        short styleIndex = paragraph.getStyleIndex();
        if (styleIndex >= 10 && styleIndex <= 15) {
            return styleIndex - 9; // 10->1, 11->2, ..., 15->6
        }
        return 0;
    }

    private int detectByFontSize(Paragraph paragraph) {
        int maxFontSize = 0;
        for (int i = 0; i < paragraph.numCharacterRuns(); i++) {
            int fontSize = paragraph.getCharacterRun(i).getFontSize();
            if (fontSize > maxFontSize) {
                maxFontSize = fontSize;
            }
        }
        if (maxFontSize < headingH1Min) {
            return 0;
        }
        int diff = maxFontSize - headingH1Min;
        int level = 1 + (diff / headingStep);
        return Math.min(level, 6);
    }
}
