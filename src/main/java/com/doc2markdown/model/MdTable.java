package com.doc2markdown.model;

import java.util.ArrayList;
import java.util.List;

public record MdTable(List<List<String>> header, List<List<String>> rows) implements MdElement {
    public MdTable {
        header = List.copyOf(header);
        rows = List.copyOf(rows);
    }

    /**
     * Returns the number of columns, determined by the widest row or header.
     */
    public int columnCount() {
        int max = 0;
        for (var row : header) {
            max = Math.max(max, row.size());
        }
        for (var row : rows) {
            max = Math.max(max, row.size());
        }
        return max;
    }

    /**
     * Returns a new table where all rows have the same column count,
     * padding shorter rows with empty strings.
     */
    public MdTable normalized() {
        int cols = columnCount();
        var normHeader = padRow(header.isEmpty() ? List.of() : header.getFirst(), cols);
        var normRows = new ArrayList<List<String>>();
        for (var row : rows) {
            normRows.add(padRow(row, cols));
        }
        return new MdTable(
                normHeader.isEmpty() ? List.of() : List.of(normHeader),
                normRows
        );
    }

    private static List<String> padRow(List<String> row, int cols) {
        if (row.size() >= cols) {
            return List.copyOf(row);
        }
        var padded = new ArrayList<>(row);
        while (padded.size() < cols) {
            padded.add("");
        }
        return List.copyOf(padded);
    }

    @Override
    public MdElementType type() {
        return MdElementType.TABLE;
    }
}
