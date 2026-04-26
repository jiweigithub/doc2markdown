package com.doc2markdown.model;

import java.util.List;

public record MdParagraph(List<TextRun> runs) implements MdElement {
    public MdParagraph {
        runs = List.copyOf(runs);
    }

    @Override
    public MdElementType type() {
        return MdElementType.PARAGRAPH;
    }
}
