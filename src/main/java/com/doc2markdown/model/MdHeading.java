package com.doc2markdown.model;

import java.util.List;

public record MdHeading(int level, List<TextRun> runs) implements MdElement {
    public MdHeading {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Heading level must be 1-6: " + level);
        }
        runs = List.copyOf(runs);
    }

    @Override
    public MdElementType type() {
        return MdElementType.HEADING;
    }
}
