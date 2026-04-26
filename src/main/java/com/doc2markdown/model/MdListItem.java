package com.doc2markdown.model;

import java.util.List;

public record MdListItem(int indentLevel, List<TextRun> runs) {
    public MdListItem {
        runs = List.copyOf(runs);
    }
}
