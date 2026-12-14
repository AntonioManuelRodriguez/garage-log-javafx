/**
 * Garage Log - Base para los formularios en diálogo.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.dialog;

import es.amrp.garagelog.ui.Theme;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Diálogo con un formulario en dos columnas, botones Guardar/Cancelar
 * y validación: si los datos no son válidos, enseña el error y no se cierra.
 *
 * @param <T> tipo de objeto que devuelve el formulario
 */
public class FormDialog<T> {

    private final Dialog<T> dialog = new Dialog<>();
    private final GridPane grid = new GridPane();
    private final Label error = new Label();
    private int row = 0;
    private T result;

    public FormDialog(Window owner, String title, String subtitle) {
        dialog.initOwner(owner);
        dialog.setTitle(title);
        Theme.apply(dialog.getDialogPane());

        Label h = new Label(title);
        h.getStyleClass().add("dialog-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("dialog-subtitle");

        grid.setHgap(14);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(130);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        c2.setMinWidth(300);
        grid.getColumnConstraints().addAll(c1, c2);

        error.getStyleClass().add("form-error");
        error.setManaged(false);
        error.setVisible(false);
        error.setWrapText(true);

        VBox content = new VBox(4, h, s, new VBox(14, grid, error));
        VBox.setMargin(grid, new javafx.geometry.Insets(14, 0, 0, 0));
        dialog.getDialogPane().setContent(content);

        ButtonType save = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(cancel, save);
        ((Button) dialog.getDialogPane().lookupButton(save)).getStyleClass().add("btn-primary");
        ((Button) dialog.getDialogPane().lookupButton(cancel)).getStyleClass().add("btn-ghost");
    }

    /** Añade una fila "etiqueta + campo". */
    public FormDialog<T> field(String label, Node control) {
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        grid.addRow(row++, l, control);
        if (control instanceof javafx.scene.control.Control c) {
            c.setMaxWidth(Double.MAX_VALUE);
        }
        return this;
    }

    /**
     * Muestra el diálogo. {@code builder} construye el objeto a partir de los campos;
     * si lanza IllegalArgumentException, el mensaje se muestra y el diálogo sigue abierto.
     */
    public Optional<T> showAndWait(Supplier<T> builder) {
        Button ok = (Button) dialog.getDialogPane().lookupButton(dialog.getDialogPane().getButtonTypes().get(1));
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                result = builder.get();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                error.setManaged(true);
                error.setVisible(true);
                ev.consume(); // No cerrar
            }
        });
        dialog.setResultConverter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE ? result : null);
        return dialog.showAndWait();
    }

    // ------------------------------------------------------------ Ayudas de parseo

    /** Texto obligatorio. */
    public static String required(TextField f, String name) {
        String v = f.getText() == null ? "" : f.getText().trim();
        if (v.isEmpty()) {
            throw new IllegalArgumentException("El campo «" + name + "» es obligatorio");
        }
        return v;
    }

    /** Entero (acepta 248.500 o 248500). */
    public static int integer(TextField f, String name) {
        String v = f.getText() == null ? "" : f.getText().trim().replace(".", "").replace(" ", "");
        if (v.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("«" + name + "» tiene que ser un número entero");
        }
    }

    /** Decimal (acepta 1.234,50 o 1234.50). */
    public static double decimal(TextField f, String name) {
        String v = f.getText() == null ? "" : f.getText().trim().replace("€", "").replace(" ", "");
        if (v.isEmpty()) {
            return 0;
        }
        if (v.contains(",")) {
            v = v.replace(".", "").replace(",", ".");
        }
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("«" + name + "» tiene que ser un número (ej: 149,90)");
        }
    }

    /** Campo de texto con placeholder. */
    public static TextField text(String value, String prompt) {
        TextField t = new TextField(value == null ? "" : value);
        t.setPromptText(prompt);
        return t;
    }
}
