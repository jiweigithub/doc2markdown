package com.doc2markdown.model;

import java.util.List;

public record MdList(boolean ordered, List<MdListItem> items) implements MdElement {
    public MdList {
        items = List.copyOf(items);
    }

    @Override
    public MdElementType type() {
        return MdElementType.LIST_ITEM;
    }
}
