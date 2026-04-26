package com.doc2markdown.extractor;

import com.doc2markdown.model.MdTable;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Table;
import org.apache.poi.hwpf.usermodel.TableCell;
import org.apache.poi.hwpf.usermodel.TableRow;
import java.util.ArrayList;
import java.util.List;

public final class TableExtractor {

    private TableExtractor() {}

    /**
     * Extracts an MdTable from a POI Table object.
     * First row is treated as header if all its cells are bold.
     */
    public static MdTable extractTable(Table table) {
        var allRows = new ArrayList<List<String>>();
        boolean firstRow = true;

        for (int r = 0; r < table.numRows(); r++) {
            TableRow row = table.getRow(r);
            var cells = new ArrayList<String>();

            for (int c = 0; c < row.numCells(); c++) {
                TableCell cell = row.getCell(c);
                String text = cell.text().strip();
                cells.add(text);
            }

            if (firstRow && !cells.isEmpty()) {
                firstRow = false;
                // If first row is all bold, treat as header
                if (isRowAllBold(row)) {
                    allRows.add(cells);
                    continue;
                }
            }
            allRows.add(cells);
        }

        if (allRows.isEmpty()) {
            return new MdTable(List.of(), List.of());
        }

        // First row is header
        return new MdTable(List.of(allRows.getFirst()), allRows.subList(1, allRows.size()));
    }

    private static boolean isRowAllBold(TableRow row) {
        for (int c = 0; c < row.numCells(); c++) {
            TableCell cell = row.getCell(c);
            for (int p = 0; p < cell.numParagraphs(); p++) {
                Paragraph para = cell.getParagraph(p);
                for (int i = 0; i < para.numCharacterRuns(); i++) {
                    if (!para.getCharacterRun(i).isBold()) return false;
                }
            }
        }
        return true;
    }
}
