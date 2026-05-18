package org.example;

import javafx.scene.paint.Color;
import java.util.Arrays;

public class GridModel {

    private Color[][] cells;
    private int rows;
    private int cols;

    public GridModel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Color[rows][cols];
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public Color getCell(int row, int col) {
        if (inBounds(row, col)) return cells[row][col];
        return null;
    }

    public void setCell(int row, int col, Color color) {
        if (inBounds(row, col)) cells[row][col] = color;
    }

    public void clearCell(int row, int col) {
        if (inBounds(row, col)) cells[row][col] = null;
    }

    public void clear() {
        for (Color[] row : cells) Arrays.fill(row, null);
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public void resize(int newRows, int newCols) {
        Color[][] next = new Color[newRows][newCols];
        for (int r = 0; r < Math.min(rows, newRows); r++)
            for (int c = 0; c < Math.min(cols, newCols); c++)
                next[r][c] = cells[r][c];
        rows  = newRows;
        cols  = newCols;
        cells = next;
    }

    public void applyHorizontalSymmetry() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols / 2; c++) {
                int m = cols - 1 - c;
                if (cells[r][c] != null)         cells[r][m] = cells[r][c];
                else if (cells[r][m] != null)    cells[r][c] = cells[r][m];
            }
    }

    public void applyVerticalSymmetry() {
        for (int r = 0; r < rows / 2; r++) {
            int m = rows - 1 - r;
            for (int c = 0; c < cols; c++) {
                if (cells[r][c] != null)         cells[m][c] = cells[r][c];
                else if (cells[m][c] != null)    cells[r][c] = cells[m][c];
            }
        }
    }

    public void duplicateFragment(int r0, int c0, int r1, int c1) {
        int fRows = r1 - r0 + 1;
        int fCols = c1 - c0 + 1;
        if (fRows <= 0 || fCols <= 0) return;
        Color[][] frag = new Color[fRows][fCols];
        for (int r = 0; r < fRows; r++)
            for (int c = 0; c < fCols; c++)
                frag[r][c] = cells[r0 + r][c0 + c];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                Color src = frag[r % fRows][c % fCols];
                if (src != null) cells[r][c] = src;
            }
    }

    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append(rows).append(",").append(cols).append("\n");
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (cells[r][c] != null)
                    sb.append(r).append(",").append(c).append(",")
                      .append(toHex(cells[r][c])).append("\n");
        return sb.toString();
    }

    public static GridModel fromCsv(String csv) {
        String[] lines = csv.split("\n");
        String[] dim = lines[0].split(",");
        GridModel m = new GridModel(
            Integer.parseInt(dim[0].trim()),
            Integer.parseInt(dim[1].trim())
        );
        for (int i = 1; i < lines.length; i++) {
            String l = lines[i].trim();
            if (l.isEmpty()) continue;
            String[] p = l.split(",");
            m.setCell(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Color.web(p[2]));
        }
        return m;
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X",
            (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
    }
}
