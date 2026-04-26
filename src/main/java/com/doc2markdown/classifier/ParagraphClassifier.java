package com.doc2markdown.classifier;

import com.doc2markdown.config.ConversionConfig;
import com.doc2markdown.extractor.FormattingExtractor;
import com.doc2markdown.model.*;
import org.apache.poi.hwpf.usermodel.Paragraph;

public final class ParagraphClassifier {

    private final HeadingDetector headingDetector;

    public ParagraphClassifier(ConversionConfig config) {
        this.headingDetector = new HeadingDetector(config.headingH1Min(), config.headingStep());
    }

    /**
     * Classifies a single paragraph into an MdElement.
     * Returns null if the paragraph should be skipped (e.g. empty).
     */
    public MdElement classify(Paragraph paragraph) {
        String text = paragraph.text().strip();

        if (text.isEmpty() && paragraph.numCharacterRuns() == 0) {
            return null;
        }

        // Check for horizontal rule (3+ dashes/asterisks on a line)
        if (isHorizontalRule(text)) {
            return new MdHorizontalRule();
        }

        // Check heading
        int headingLevel = headingDetector.detectLevel(paragraph);
        if (headingLevel > 0) {
            var runs = FormattingExtractor.extractTextRuns(paragraph);
            return new MdHeading(headingLevel, runs);
        }

        // Default: paragraph
        var runs = FormattingExtractor.extractTextRuns(paragraph);
        return new MdParagraph(runs);
    }

    private static boolean isHorizontalRule(String text) {
        String stripped = text.replace(" ", "");
        if (stripped.length() < 3) return false;
        char first = stripped.charAt(0);
        if (first != '-' && first != '*' && first != '_') return false;
        for (int i = 1; i < stripped.length(); i++) {
            if (stripped.charAt(i) != first) return false;
        }
        return true;
    }
}
