package Modelo;

/** Entidad del sistema. Representa un documento de la colección Estudiantes. */
public class Estudiante {

    private String id;
    private String cedula;
    private String nombres;
    private String materia;
    private double nota1;
    private double nota2;
    private double promedio;

    public Estudiante() {
    }

    public Estudiante(String cedula, String nombres, String materia,
            double nota1, double nota2, double promedio) {
        this.cedula = cedula;
        this.nombres = nombres;
        this.materia = materia;
        this.nota1 = nota1;
        this.nota2 = nota2;
        this.promedio = promedio;
    }

    public Estudiante(String id, String cedula, String nombres, String materia,
            double nota1, double nota2, double promedio) {
        this.id = id;
        this.cedula = cedula;
        this.nombres = nombres;
        this.materia = materia;
        this.nota1 = nota1;
        this.nota2 = nota2;
        this.promedio = promedio;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public double getNota1() {
        return nota1;
    }

    public void setNota1(double nota1) {
        this.nota1 = nota1;
    }

    public double getNota2() {
        return nota2;
    }

    public void setNota2(double nota2) {
        this.nota2 = nota2;
    }

    public double getPromedio() {
        return promedio;
    }

    public void setPromedio(double promedio) {
        this.promedio = promedio;
    }

    @Override
    public String toString() {
        return "Cédula: " + cedula
                + "\nNombres: " + nombres
                + "\nMateria: " + materia
                + "\nNota 1: " + nota1
                + "\nNota 2: " + nota2
                + "\nPromedio: " + promedio;
    }
}
