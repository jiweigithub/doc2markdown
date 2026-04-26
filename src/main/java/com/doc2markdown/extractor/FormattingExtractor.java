package com.doc2markdown.extractor;

import com.doc2markdown.model.TextRun;
import org.apache.poi.hwpf.usermodel.CharacterRun;
import org.apache.poi.hwpf.usermodel.Range;
import java.util.ArrayList;
import java.util.List;

public final class FormattingExtractor {

    private FormattingExtractor() {}

    /**
     * Extracts TextRun list from a Range (e.g. Paragraph), merging adjacent runs
     * with identical formatting.
     */
    public static List<TextRun> extractTextRuns(Range range) {
        int count = range.numCharacterRuns();
        if (count == 0) {
            return List.of();
        }

        var result = new ArrayList<TextRun>();
        TextRun current = null;

        for (int i = 0; i < count; i++) {
            CharacterRun cr = range.getCharacterRun(i);
            String text = cr.text();
            if (text == null || text.isBlank()) {
                continue;
            }
            boolean bold = cr.isBold();
            boolean italic = cr.isItalic();

            if (current != null && current.bold() == bold && current.italic() == italic) {
                current = new TextRun(current.text() + text, bold, italic);
                result.set(result.size() - 1, current);
            } else {
                current = new TextRun(text, bold, italic);
                result.add(current);
            }
        }
        return result;
    }
}
