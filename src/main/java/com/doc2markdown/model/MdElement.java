package com.doc2markdown.model;

public sealed interface MdElement
        permits MdParagraph, MdHeading, MdList, MdTable, MdImage, MdHorizontalRule {
    MdElementType type();
}
