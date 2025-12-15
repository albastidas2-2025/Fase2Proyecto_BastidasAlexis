package com.alexisbas.db;

import com.alexisbas.model.Alquiler;
import com.alexisbas.model.Vehiculo;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.time.ZoneId;
import java.util.Date;

public class ConexionMongodb {

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> alquileresCollection;

    private static final String CONNECTION_STRING =
            "mongodb+srv://albastidas2_db_user:alexiS_2006@cluster0.qletf6c.mongodb.net/?appName=Cluster0";
    private static final String DATABASE_NAME = "devrental";
    private static final String COLLECTION_NAME = "alquileres";

    public ConexionMongodb() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            alquileresCollection = database.getCollection(COLLECTION_NAME);

            System.out.println("Conexión a MongoDB Atlas establecida correctamente");

        } catch (Exception e) {
            System.err.println("Error al conectar con MongoDB Atlas: " + e.getMessage());
        }
    }

    public boolean guardarAlquiler(Alquiler alquiler) {
        try {
            Document docAlquiler = new Document()
                    .append("idAlquiler", alquiler.getIdAlquiler())
                    .append("fechaInicio", Date.from(
                            alquiler.getFechaInicio()
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()))
                    .append("fechaFin", Date.from(
                            alquiler.getFechaFin()
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()))
                    .append("dias", alquiler.getDias())
                    .append("costoTotal", alquiler.getCostoTotal())
                    .append("estado", alquiler.getEstado());

            Vehiculo vehiculo = alquiler.getVehiculo();
            Document docVehiculo = new Document()
                    .append("placa", vehiculo.getPlaca())
                    .append("marca", vehiculo.getMarca())
                    .append("modelo", vehiculo.getModelo())
                    .append("precioPorDia", vehiculo.getPrecioDia())
                    .append("tipo", vehiculo.getClass().getSimpleName());

            docAlquiler.append("vehiculo", docVehiculo);

            alquileresCollection.insertOne(docAlquiler);
            return true;

        } catch (Exception e) {
            System.err.println("Error al guardar alquiler: " + e.getMessage());
            return false;
        }
    }


    public boolean probarConexion() {
        try {
            database.listCollectionNames().first();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void cerrarConexion() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("Conexión a MongoDB cerrada");
        }
    }
}

