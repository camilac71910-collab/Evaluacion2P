package Modelo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/** Administra una sola conexión con el servidor local de MongoDB. */
public class ConexionMongo {

    private static MongoClient cliente;

    private ConexionMongo() {
    }

    public static MongoDatabase getDatabase() {
        if (cliente == null) {
            cliente = MongoClients.create("mongodb://localhost:27017");
        }
        return cliente.getDatabase("Evaluacion2P");
    }
}
