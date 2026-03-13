package com.example.mongodb.relationships.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import io.github.cdimascio.dotenv.Dotenv;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

/**
 * Factory for creating a configured {@link MongoClient}.
 *
 * <p>
 * The connection URI is loaded from the {@code MONGODB_URI} environment
 * variable
 * (or from a local {@code .env} file via dotenv). The {@code appName} is set
 * programmatically so it is always applied, regardless of what the user puts
 * in their connection string.
 *
 * <p>
 * A {@link PojoCodecProvider} is registered so that plain Java POJOs are
 * automatically serialized to and deserialized from BSON documents.
 */
public class MongoConfig {

    private static final String APP_NAME = "devrel-tutorial-java-driver-foojay";

    private MongoConfig() {
        // utility class
    }

    /**
     * Creates and returns a {@link MongoClient} configured with:
     * <ul>
     * <li>Connection URI from {@code MONGODB_URI} environment variable</li>
     * <li>Application name set to {@value APP_NAME}</li>
     * <li>POJO codec registry for automatic Java ↔ BSON mapping</li>
     * </ul>
     *
     * @return a ready-to-use {@link MongoClient}
     */
    public static MongoClient createClient() {
        String mongoUri = loadMongoUri();

        CodecRegistry pojoCodecRegistry = fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                fromProviders(PojoCodecProvider.builder().automatic(true).build()));

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .applicationName(APP_NAME)
                .codecRegistry(pojoCodecRegistry)
                .build();

        return MongoClients.create(settings);
    }

    /**
     * Resolves the MongoDB connection URI.
     * Looks first for a system environment variable, then falls back to a .env
     * file.
     *
     * @return the connection string value
     * @throws IllegalStateException if {@code MONGODB_URI} is not set
     */
    private static String loadMongoUri() {
        // Try system environment variable first (e.g., CI/CD pipelines)
        String uri = System.getenv("MONGODB_URI");
        if (uri != null && !uri.isBlank()) {
            return uri;
        }

        // Fall back to .env file for local development
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        uri = dotenv.get("MONGODB_URI");

        if (uri == null || uri.isBlank()) {
            throw new IllegalStateException(
                    "MONGODB_URI is not set. Please define it as an environment variable " +
                            "or in a .env file at the project root. " +
                            "See .env.example for the expected format.");
        }

        return uri;
    }
}
