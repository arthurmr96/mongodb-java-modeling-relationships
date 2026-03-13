package com.example.mongodb.relationships;

import com.example.mongodb.relationships.config.MongoConfig;
import com.example.mongodb.relationships.embedded.EmbeddedExample;
import com.example.mongodb.relationships.hybrid.HybridExample;
import com.example.mongodb.relationships.referenced.ReferencedExample;
import com.mongodb.client.MongoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the one-to-many relationship demos.
 *
 * <p>Runs all three examples sequentially against a MongoDB Atlas cluster.
 * Set your connection URI in a {@code .env} file at the project root
 * (see {@code .env.example}) or export the {@code MONGODB_URI} environment variable.
 *
 * <p>To run:
 * <pre>{@code
 *   mvn compile exec:java
 * }</pre>
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Starting one-to-many relationships demo...\n");

        try (MongoClient client = MongoConfig.createClient()) {

            // Pattern 1: Embedded documents
            new EmbeddedExample(client).run();

            // Pattern 2: References (separate collection + ObjectId references)
            new ReferencedExample(client).run();

            // Pattern 3: Hybrid — Subset Pattern (embedded snapshots + references)
            new HybridExample(client).run();

            log.info("Demo complete.");

        } catch (IllegalStateException e) {
            log.error("Configuration error: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
