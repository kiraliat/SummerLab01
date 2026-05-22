package org.example;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.*;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private Canvas               canvas;
    @FXML private ScrollPane           scrollPane;
    @FXML private ColorPicker          colorPicker;
    @FXML private CheckBox             eraserCheck;
    @FXML private ComboBox<String>     symmetryCombo;
    @FXML private Spinner<Integer>     cellSizeSpinner;
    @FXML private Spinner<Integer>     rowsSpinner;
    @FXML private Spinner<Integer>     colsSpinner;
    @FXML private Label                statusLabel;

    private GridModel model;
    private int       cellSize = 20;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colorPicker.setValue(Color.web("#990000"));

        symmetryCombo.getItems().addAll("Немає", "Горизонтальна", "Вертикальна", "Обидві");
        symmetryCombo.getSelectionModel().selectFirst();

        model = new GridModel(30, 40);
        NameEmbroidery.generateAuthorName(model);
        syncCanvasSize();
        redraw();

        canvas.setOnMousePressed(this::handleMouse);
        canvas.setOnMouseDragged(this::handleMouse);
    }

    private void handleMouse(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY) return;
        int col = (int)(e.getX() / cellSize);
        int row = (int)(e.getY() / cellSize);

        if (eraserCheck.isSelected()) {
            model.clearCell(row, col);
        } else {
            Color color = colorPicker.getValue();
            model.setCell(row, col, color);
            applyLiveSymmetry(row, col, color);
        }
        redraw();
        statusLabel.setText(String.format("Рядок: %d   Стовпець: %d", row + 1, col + 1));
    }

    private void applyLiveSymmetry(int row, int col, Color color) {
        String sym = symmetryCombo.getValue();
        if (sym == null) return;
        int rows = model.getRows();
        int cols = model.getCols();
        switch (sym) {
            case "Горизонтальна" -> model.setCell(row, cols - 1 - col, color);
            case "Вертикальна"   -> model.setCell(rows - 1 - row, col, color);
            case "Обидві" -> {
                model.setCell(row,            cols - 1 - col, color);
                model.setCell(rows - 1 - row, col,            color);
                model.setCell(rows - 1 - row, cols - 1 - col, color);
            }
        }
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        int rows = model.getRows();
        int cols = model.getCols();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Color cell = model.getCell(r, c);
                if (cell != null) {
                    double x = c * cellSize + 1;
                    double y = r * cellSize + 1;
                    double s = cellSize - 2;
                    gc.setFill(cell);
                    gc.fillRect(x, y, s, s);
                    gc.setStroke(cell.darker());
                    gc.setLineWidth(1.2);
                    gc.strokeLine(x, y, x + s, y + s);
                    gc.strokeLine(x + s, y, x, y + s);
                }
            }
        }

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(0.5);
        for (int r = 0; r <= rows; r++) gc.strokeLine(0, r * cellSize, cols * cellSize, r * cellSize);
        for (int c = 0; c <= cols; c++) gc.strokeLine(c * cellSize, 0, c * cellSize, rows * cellSize);

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1.0);
        for (int r = 0; r <= rows; r += 5) gc.strokeLine(0, r * cellSize, cols * cellSize, r * cellSize);
        for (int c = 0; c <= cols; c += 5) gc.strokeLine(c * cellSize, 0, c * cellSize, rows * cellSize);
    }

    private void syncCanvasSize() {
        canvas.setWidth(model.getCols()  * cellSize);
        canvas.setHeight(model.getRows() * cellSize);
    }

    @FXML private void onNew() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "Очистити полотно і почати новий візерунок?",
            ButtonType.YES, ButtonType.NO);
        a.setTitle("Новий візерунок");
        Optional<ButtonType> res = a.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) { model.clear(); redraw(); }
    }

    @FXML private void onClear() {
        model.clear(); redraw();
        statusLabel.setText("Полотно очищено.");
    }

    @FXML private void onDrawName() {
        NameEmbroidery.generateAuthorName(model);
        redraw();
        statusLabel.setText("Схему імені намальовано.");
    }

    @FXML private void onResize() {
        cellSize = cellSizeSpinner.getValue();
        model.resize(rowsSpinner.getValue(), colsSpinner.getValue());
        syncCanvasSize(); redraw();
        statusLabel.setText(String.format("Розмір: %d × %d, клітинка: %d px",
            model.getRows(), model.getCols(), cellSize));
    }

    @FXML private void onDuplicateV() {
        model.duplicateFragment(0, 0, model.getRows() / 2 - 1, model.getCols() - 1);
        redraw(); statusLabel.setText("Вертикальне дублювання застосовано.");
    }

    @FXML private void onDuplicateH() {
        model.duplicateFragment(0, 0, model.getRows() - 1, model.getCols() / 2 - 1);
        redraw(); statusLabel.setText("Горизонтальне дублювання застосовано.");
    }

    @FXML private void onSavePng() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Зберегти як PNG");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        fc.setInitialFileName("вишивка.png");
        File file = fc.showSaveDialog(canvas.getScene().getWindow());
        if (file == null) return;
        WritableImage img = new WritableImage((int)canvas.getWidth(), (int)canvas.getHeight());
        canvas.snapshot(null, img);
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(img, null), "PNG", file);
            statusLabel.setText("Збережено: " + file.getName());
        } catch (IOException ex) { showError(ex.getMessage()); }
    }

    @FXML private void onSaveScheme() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Зберегти схему");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Embroidery Scheme", "*.emb"));
        fc.setInitialFileName("схема.emb");
        File file = fc.showSaveDialog(canvas.getScene().getWindow());
        if (file == null) return;
        try (PrintWriter pw = new PrintWriter(file, "UTF-8")) {
            pw.print(model.toCsv());
            statusLabel.setText("Схему збережено: " + file.getName());
        } catch (IOException ex) { showError(ex.getMessage()); }
    }

    @FXML private void onOpenScheme() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Відкрити схему");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Embroidery Scheme", "*.emb"));
        File file = fc.showOpenDialog(canvas.getScene().getWindow());
        if (file == null) return;
        try {
            String csv = new String(java.nio.file.Files.readAllBytes(file.toPath()), "UTF-8");
            model = GridModel.fromCsv(csv);
            syncCanvasSize(); redraw();
            statusLabel.setText("Відкрито: " + file.getName());
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    @FXML private void onAbout() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Про програму");
        a.setHeaderText("Редактор орнаменту вишивки v1.0");
        a.setContentText(
            "Автор: Кіра Лятамбур\n\n" +
            "Функції:\n" +
            "• Малювання на сітці клітинок\n" +
            "• Палітра кольорів\n" +
            "• Симетрія (горизонтальна / вертикальна)\n" +
            "• Дублювання фрагменту\n" +
            "• Автогенерація схеми імені (КІРА)\n" +
            "• Збереження PNG та схеми (.emb)\n" +
            "• Відкриття збережених схем"
        );
        a.showAndWait();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
