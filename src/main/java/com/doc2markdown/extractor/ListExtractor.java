package com.doc2markdown.extractor;

import com.doc2markdown.model.MdListItem;
import com.doc2markdown.model.TextRun;
import org.apache.poi.hwpf.usermodel.Paragraph;
import java.util.ArrayList;
import java.util.List;

public final class ListExtractor {

    private ListExtractor() {}

    /**
     * Determines if a paragraph is a list item.
     */
    public static boolean isListItem(Paragraph paragraph) {
        return paragraph.isInList();
    }

    /**
     * Returns true if the list is ordered (numbered).
     */
    public static boolean isOrdered(Paragraph paragraph) {
        if (!paragraph.isInList()) return false;
        var hwpfList = paragraph.getList();
        if (hwpfList == null) return false;
        var listData = hwpfList.getListData();
        if (listData == null) return false;
        var level = listData.getLevel(paragraph.getIlvl());
        if (level == null) return false;
        int numberFormat = level.getNumberFormat();
        return numberFormat != 0xFF; // 0xFF = bullet/unordered
    }

    /**
     * Extracts a single MdListItem from a list paragraph.
     */
    public static MdListItem extractItem(Paragraph paragraph) {
        List<TextRun> runs = FormattingExtractor.extractTextRuns(paragraph);
        int indent = paragraph.getIlvl();
        return new MdListItem(indent, runs);
    }

    /**
     * Groups consecutive list paragraphs into MdListItems.
     * Caller should pass paragraphs that are all list items.
     */
    public static List<MdListItem> extractItems(List<Paragraph> paragraphs) {
        var items = new ArrayList<MdListItem>();
        for (var p : paragraphs) {
            items.add(extractItem(p));
        }
        return items;
    }
}
