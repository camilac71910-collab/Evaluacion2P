package Controlador;

    import Excepciones.NotaNegativaException;
    import Modelo.Estudiante;
    import Modelo.EstudianteDAO;
    import Vista.FrmEstudiantes;
    import java.awt.event.ActionEvent;
    import java.awt.event.ActionListener;
    import java.awt.event.KeyAdapter;
    import java.awt.event.KeyEvent;
    import java.awt.event.MouseAdapter;
    import java.awt.event.MouseEvent;
    import javax.swing.JOptionPane;
    import javax.swing.table.DefaultTableModel;

    public class ControlEstudiante implements ActionListener {

        private final EstudianteDAO estudianteDAO;
        private final FrmEstudiantes ventana;

        public ControlEstudiante(EstudianteDAO estudianteDAO, FrmEstudiantes ventana) {
            this.estudianteDAO = estudianteDAO;
            this.ventana = ventana;
        }

        public void iniciar() {

            ventana.getBtnAgregar().addActionListener(this);
            ventana.getBtnActualizar().addActionListener(this);
            ventana.getBtnEliminar().addActionListener(this);
            ventana.getBtnLimpiar().addActionListener(this);

            ventana.getTblEstudiantes().addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    seleccionarFila();
                }
            });

            KeyAdapter eventoNotas = new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    calcularPromedioAutomatico();
                }
            };
            ventana.getTxtNota1().addKeyListener(eventoNotas);
            ventana.getTxtNota2().addKeyListener(eventoNotas);

            ventana.setVisible(true);
            cargarTabla();
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                if (e.getSource() == ventana.getBtnAgregar()) {
                    agregarEstudiante();
                } else if (e.getSource() == ventana.getBtnActualizar()) {
                    actualizarEstudiante();
                } else if (e.getSource() == ventana.getBtnEliminar()) {
                    eliminarEstudiante();
                } else if (e.getSource() == ventana.getBtnLimpiar()) {
                    limpiarCampos();
                }
            } catch (NotaNegativaException ex) {
                JOptionPane.showMessageDialog(
                        ventana,
                        ex.getMessage(),
                        "Nota inválida",
                        JOptionPane.ERROR_MESSAGE
                );
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        ventana,
                        "Las notas deben ser valores numéricos.",
                        "Error de formato",
                        JOptionPane.ERROR_MESSAGE
                );
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        ventana,
                        ex.getMessage(),
                        "Validación",
                        JOptionPane.WARNING_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        ventana,
                        "Ocurrió un error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        private void agregarEstudiante() throws NotaNegativaException {
            Estudiante estudiante = obtenerDatosFormulario(false);
            estudianteDAO.insertar(estudiante);

            JOptionPane.showMessageDialog(ventana, "Estudiante agregado correctamente.");
            limpiarCampos();
            cargarTabla();
        }

        private void actualizarEstudiante() throws NotaNegativaException {
            if (ventana.getTxtId().getText().isBlank()) {
                throw new IllegalArgumentException("Seleccione un estudiante de la tabla.");
            }

            Estudiante estudiante = obtenerDatosFormulario(true);
            boolean actualizado = estudianteDAO.actualizar(estudiante);

            if (actualizado) {
                JOptionPane.showMessageDialog(ventana, "Estudiante actualizado correctamente.");
                limpiarCampos();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(ventana, "No se encontró el estudiante.");
            }
        }

        private void eliminarEstudiante() {
            String id = ventana.getTxtId().getText().trim();
            if (id.isEmpty()) {
                throw new IllegalArgumentException("Seleccione un estudiante de la tabla.");
            }

            int respuesta = JOptionPane.showConfirmDialog(
                    ventana,
                    "¿Está seguro de eliminar el registro seleccionado?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );

            if (respuesta == JOptionPane.YES_OPTION) {
                boolean eliminado = estudianteDAO.eliminar(id);
                if (eliminado) {
                    JOptionPane.showMessageDialog(ventana, "Estudiante eliminado correctamente.");
                    limpiarCampos();
                    cargarTabla();
                } else {
                    JOptionPane.showMessageDialog(ventana, "No se encontró el estudiante.");
                }
            }
        }

        private Estudiante obtenerDatosFormulario(boolean incluirId)
                throws NotaNegativaException {

            String cedula = ventana.getTxtCedula().getText().trim();
            String nombres = ventana.getTxtNombres().getText().trim();
            String materia = ventana.getTxtMateria().getText().trim();
            String textoNota1 = ventana.getTxtNota1().getText().trim().replace(',', '.');
            String textoNota2 = ventana.getTxtNota2().getText().trim().replace(',', '.');

            if (cedula.isEmpty() || nombres.isEmpty() || materia.isEmpty()
                    || textoNota1.isEmpty() || textoNota2.isEmpty()) {
                throw new IllegalArgumentException("Todos los campos son obligatorios.");
            }

            double nota1 = Double.parseDouble(textoNota1);
            double nota2 = Double.parseDouble(textoNota2);

            if (nota1 < 0 || nota2 < 0) {
                throw new NotaNegativaException("Las notas no pueden ser negativas.");
            }

            double promedio = (nota1 + nota2) / 2.0;
            ventana.getTxtPromedio().setText(String.format("%.2f", promedio));

            if (incluirId) {
                return new Estudiante(
                        ventana.getTxtId().getText().trim(),
                        cedula,
                        nombres,
                        materia,
                        nota1,
                        nota2,
                        promedio
                );
            }

            return new Estudiante(cedula, nombres, materia, nota1, nota2, promedio);
        }

        private void cargarTabla() {
            DefaultTableModel modelo = (DefaultTableModel) ventana
                    .getTblEstudiantes().getModel();
            modelo.setRowCount(0);

            for (Estudiante estudiante : estudianteDAO.listar()) {
                modelo.addRow(new Object[]{
                    estudiante.getId(),
                    estudiante.getCedula(),
                    estudiante.getNombres(),
                    estudiante.getMateria(),
                    estudiante.getNota1(),
                    estudiante.getNota2(),
                    String.format("%.2f", estudiante.getPromedio())
                });
            }
        }

        private void seleccionarFila() {
            int fila = ventana.getTblEstudiantes().getSelectedRow();
            if (fila < 0) {
                return;
            }

            DefaultTableModel modelo = (DefaultTableModel) ventana
                    .getTblEstudiantes().getModel();

            ventana.getTxtId().setText(modelo.getValueAt(fila, 0).toString());
            ventana.getTxtCedula().setText(modelo.getValueAt(fila, 1).toString());
            ventana.getTxtNombres().setText(modelo.getValueAt(fila, 2).toString());
            ventana.getTxtMateria().setText(modelo.getValueAt(fila, 3).toString());
            ventana.getTxtNota1().setText(modelo.getValueAt(fila, 4).toString());
            ventana.getTxtNota2().setText(modelo.getValueAt(fila, 5).toString());
            ventana.getTxtPromedio().setText(modelo.getValueAt(fila, 6).toString());
        }

        private void calcularPromedioAutomatico() {
            try {
                String texto1 = ventana.getTxtNota1().getText().trim().replace(',', '.');
                String texto2 = ventana.getTxtNota2().getText().trim().replace(',', '.');

                if (texto1.isEmpty() || texto2.isEmpty()) {
                    ventana.getTxtPromedio().setText("");
                    return;
                }

                double nota1 = Double.parseDouble(texto1);
                double nota2 = Double.parseDouble(texto2);

                if (nota1 < 0 || nota2 < 0) {
                    ventana.getTxtPromedio().setText("");
                    return;
                }

                ventana.getTxtPromedio().setText(
                        String.format("%.2f", (nota1 + nota2) / 2.0)
                );
            } catch (NumberFormatException ex) {
                ventana.getTxtPromedio().setText("");
            }
        }

        private void limpiarCampos() {
            ventana.getTxtId().setText("");
            ventana.getTxtCedula().setText("");
            ventana.getTxtNombres().setText("");
            ventana.getTxtMateria().setText("");
            ventana.getTxtNota1().setText("");
            ventana.getTxtNota2().setText("");
            ventana.getTxtPromedio().setText("");
            ventana.getTblEstudiantes().clearSelection();
            ventana.getTxtCedula().requestFocus();
        }
    }
