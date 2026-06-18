package Modelo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import java.util.ArrayList;
import org.bson.Document;
import org.bson.types.ObjectId;

/** Contiene las operaciones CRUD de la colección Estudiantes. */
public class EstudianteDAO {

    private final MongoCollection<Document> coleccion;

    public EstudianteDAO() {
        MongoDatabase baseDatos = ConexionMongo.getDatabase();
        coleccion = baseDatos.getCollection("Estudiantes");
    }

    // CREATE: inserta un estudiante en MongoDB.
    public void insertar(Estudiante estudiante) {
        Document documento = new Document("cedula", estudiante.getCedula())
                .append("nombres", estudiante.getNombres())
                .append("materia", estudiante.getMateria())
                .append("nota1", estudiante.getNota1())
                .append("nota2", estudiante.getNota2())
                .append("promedio", estudiante.getPromedio());

        coleccion.insertOne(documento);
    }

    // READ: obtiene todos los documentos de la colección.
    public ArrayList<Estudiante> listar() {
        ArrayList<Estudiante> estudiantes = new ArrayList<>();

        for (Document documento : coleccion.find()) {
            Estudiante estudiante = new Estudiante(
                    documento.getObjectId("_id").toHexString(),
                    documento.getString("cedula"),
                    documento.getString("nombres"),
                    documento.getString("materia"),
                    obtenerNumero(documento, "nota1"),
                    obtenerNumero(documento, "nota2"),
                    obtenerNumero(documento, "promedio")
            );
            estudiantes.add(estudiante);
        }

        return estudiantes;
    }

    // UPDATE: modifica el documento cuyo _id coincide con el estudiante.
    public boolean actualizar(Estudiante estudiante) {
        if (estudiante.getId() == null || !ObjectId.isValid(estudiante.getId())) {
            return false;
        }

        Document filtro = new Document("_id", new ObjectId(estudiante.getId()));
        Document datos = new Document("cedula", estudiante.getCedula())
                .append("nombres", estudiante.getNombres())
                .append("materia", estudiante.getMateria())
                .append("nota1", estudiante.getNota1())
                .append("nota2", estudiante.getNota2())
                .append("promedio", estudiante.getPromedio());

        UpdateResult resultado = coleccion.updateOne(
                filtro,
                new Document("$set", datos)
        );

        return resultado.getMatchedCount() > 0;
    }

    // DELETE: elimina un documento mediante su _id.
    public boolean eliminar(String id) {
        if (id == null || !ObjectId.isValid(id)) {
            return false;
        }

        DeleteResult resultado = coleccion.deleteOne(
                new Document("_id", new ObjectId(id))
        );

        return resultado.getDeletedCount() > 0;
    }

    private double obtenerNumero(Document documento, String campo) {
        Object valor = documento.get(campo);
        if (valor instanceof Number numero) {
            return numero.doubleValue();
        }
        return 0.0;
    }
}
