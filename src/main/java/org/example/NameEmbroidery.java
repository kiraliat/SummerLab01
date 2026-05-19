package org.example;

import javafx.scene.paint.Color;

/**
 * Pixel-font bitmaps (5x7) for the letters К, І, Р, А.
 * Used to render "КІРА" on canvas at startup.
 */
public class NameEmbroidery {

    // 7 rows x 5 cols per glyph. '1' = filled cell, '0' = empty.
    private static final java.util.Map<Character, String[]> GLYPHS = new java.util.HashMap<>();

    static {
        put('К', "10001",
                 "10010",
                 "10100",
                 "11000",
                 "10100",
                 "10010",
                 "10001");

        put('І', "11111",
                 "00100",
                 "00100",
                 "00100",
                 "00100",
                 "00100",
                 "11111");

        put('Р', "11110",
                 "10001",
                 "10001",
                 "11110",
                 "10000",
                 "10000",
                 "10000");

        put('А', "01110",
                 "10001",
                 "10001",
                 "11111",
                 "10001",
                 "10001",
                 "10001");

        put(' ', "00000",
                 "00000",
                 "00000",
                 "00000",
                 "00000",
                 "00000",
                 "00000");
    }

    private static void put(char ch, String... rows) {
        GLYPHS.put(ch, rows);
    }

    public static void paintName(GridModel model, String name,
                                  int startRow, int startCol,
                                  Color color) {
        int col = startCol;
        for (char ch : name.toCharArray()) {
            String[] glyph = GLYPHS.get(ch);
            if (glyph == null) { col += 6; continue; }
            for (int r = 0; r < glyph.length; r++)
                for (int c = 0; c < glyph[r].length(); c++)
                    if (glyph[r].charAt(c) == '1')
                        model.setCell(startRow + r, col + c, color);
            col += 6;
            if (col + 5 > model.getCols()) break;
        }
    }

    public static void generateAuthorName(GridModel model) {
        model.clear();

        Color primary   = Color.web("#990000");
        Color secondary = Color.web("#CC4400");
        Color border    = Color.web("#006600");

        for (int c = 0; c < model.getCols(); c++) {
            model.setCell(0, c, border);
            model.setCell(1, c, secondary);
            model.setCell(model.getRows() - 2, c, secondary);
            model.setCell(model.getRows() - 1, c, border);
        }
        for (int r = 0; r < model.getRows(); r++) {
            model.setCell(r, 0, border);
            model.setCell(r, 1, secondary);
            model.setCell(r, model.getCols() - 2, secondary);
            model.setCell(r, model.getCols() - 1, border);
        }

        String name = "КІРА";
        int textCols = name.length() * 6 - 1;
        int startRow = (model.getRows() - 7) / 2;
        int startCol = (model.getCols() - textCols) / 2;

        paintName(model, name, startRow, startCol, primary);

        int crossRow = startRow + 9;
        for (int i = 0; i < 5; i++)
            paintCross(model, crossRow, startCol + i * 8, secondary);
    }

    private static void paintCross(GridModel m, int r, int c, Color col) {
        int[][] pts = {{0,0},{0,2},{1,1},{2,0},{2,2}};
        for (int[] p : pts) m.setCell(r + p[0], c + p[1], col);
    }
}
