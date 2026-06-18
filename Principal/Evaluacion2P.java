package Principal;

import Controlador.ControlEstudiante;
import Modelo.EstudianteDAO;
import Vista.FrmEstudiantes;
import java.awt.EventQueue;
import javax.swing.JOptionPane;

/** Clase principal que crea y relaciona el Modelo, la Vista y el Controlador. */
public class Evaluacion2P {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                EstudianteDAO modelo = new EstudianteDAO();
                FrmEstudiantes vista = new FrmEstudiantes();
                ControlEstudiante controlador = new ControlEstudiante(modelo, vista);
                controlador.iniciar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "No se pudo iniciar la aplicación.\n"
                        + "Verifique que MongoDB esté ejecutándose.\n"
                        + ex.getMessage(),
                        "Error de conexión",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
