package ar.edu.utn.frba.ddsi.logistica.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.mapping.MapperOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MorphiaConfig {

    @Value("${spring.data.mongodb.uri:mongodb://localhost:27017}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database:logistica_db}")
    private String databaseName;

    @Bean
    @SuppressWarnings({"deprecation", "removal"})
    public Datastore datastore() {
        MongoClient mongoClient = MongoClients.create(mongoUri);

        MapperOptions mapperOptions = MapperOptions.builder()
                .build();

        Datastore datastore = Morphia.createDatastore(mongoClient, databaseName, mapperOptions);

        datastore.getMapper().mapPackage("ar.edu.utn.frba.ddsi.logistica.models.entities");

        return datastore;
    }
}