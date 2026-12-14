/**
 * Garage Log - Diálogo de confirmación.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.dialog;

import es.amrp.garagelog.ui.Theme;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Pregunta antes de borrar algo.
 */
public final class Confirm {

    private Confirm() {
    }

    /** Devuelve true si el usuario pulsa "Borrar". */
    public static boolean delete(Window owner, String what, String detail) {
        ButtonType del = new ButtonType("Borrar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.NONE, detail, cancel, del);
        a.initOwner(owner);
        a.setTitle("Confirmar borrado");
        a.setHeaderText("¿Borrar " + what + "?");
        Theme.apply(a.getDialogPane());
        ((Button) a.getDialogPane().lookupButton(del)).getStyleClass().add("btn-danger");
        ((Button) a.getDialogPane().lookupButton(cancel)).getStyleClass().add("btn-ghost");
        return a.showAndWait().filter(b -> b == del).isPresent();
    }
}
