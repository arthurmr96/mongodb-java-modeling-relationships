package com.example.mongodb.relationships.embedded;

import com.example.mongodb.relationships.embedded.model.BlogPost;
import com.example.mongodb.relationships.embedded.model.Comment;
import com.example.mongodb.relationships.embedded.model.User;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * Demonstrates the <strong>embedded documents</strong> pattern for one-to-many
 * relationships between {@link BlogPost}, {@link User}, and {@link Comment}.
 *
 * <p>The {@link User} who authored the post is embedded directly inside the
 * {@code BlogPost} document, alongside the list of {@link Comment}s.
 * All operations target the {@code blog_posts_embedded} collection so they
 * don't conflict with the referenced-documents example.
 */
public class EmbeddedExample {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedExample.class);
    private static final String DATABASE_NAME = "relationships_demo";
    private static final String COLLECTION_NAME = "blog_posts_embedded";

    private final MongoCollection<BlogPost> collection;

    public EmbeddedExample(MongoClient client) {
        MongoDatabase database = client.getDatabase(DATABASE_NAME);
        this.collection = database.getCollection(COLLECTION_NAME, BlogPost.class);
    }

    /**
     * Runs the full embedded-documents demo:
     * <ol>
     *   <li>Creates a {@link User} and a {@link BlogPost} with two embedded {@link Comment}s</li>
     *   <li>Inserts the post — author and comments are all in a single document</li>
     *   <li>Retrieves the post and prints it — everything included in a single read</li>
     *   <li>Adds a new comment using {@code $push} — no second collection touched</li>
     *   <li>Queries all posts that have a comment from a specific author</li>
     *   <li>Queries posts by the embedded author's username</li>
     * </ol>
     */
    public void run() {
        log.info("--- Embedded Documents Example ---");

        // Clean up from previous runs
        collection.drop();

        // 1. Build the author as an embedded User object
        User alice = new User("alice", "Alice Johnson", "alice@example.com",
                "Java developer and MongoDB enthusiast.");

        // 2. Build the post with the embedded author and comments
        BlogPost post = new BlogPost(
                "Getting Started with MongoDB",
                "MongoDB is a document database that stores data in flexible, JSON-like documents.",
                alice
        );

        post.setComments(Arrays.asList(
                new Comment("Bob", "Great introduction, very clear!"),
                new Comment("Carol", "I never thought of it that way. Thanks!")
        ));

        // 3. Insert — one document containing author, content, and comments
        collection.insertOne(post);
        log.info("Inserted post with id: {}", post.getId());

        // 4. Fetch the post — author and comments come back in the same object, no second query
        BlogPost fetched = collection.find(Filters.eq("_id", post.getId())).first();

        if (fetched != null) {
            log.info("Fetched: {}", fetched.getTitle());
            log.info("  Author: {} ({})", fetched.getAuthor().getDisplayName(),
                    fetched.getAuthor().getUsername());
            fetched.getComments().forEach(c ->
                    log.info("  Comment by {}: {}", c.getAuthor(), c.getBody())
            );
        }

        // 5. Add a new comment using $push — atomic update on the parent document
        collection.updateOne(
                Filters.eq("_id", post.getId()),
                Updates.push("comments", new Comment("Dave", "Looking forward to the next post!"))
        );
        log.info("Pushed a new comment to the embedded array.");

        // 6. Query: find all posts that have at least one comment from "Bob"
        long count = collection.countDocuments(Filters.eq("comments.author", "Bob"));
        log.info("Posts with a comment from Bob: {}", count);

        // 7. Query: find all posts by the embedded author's username
        long alicePosts = collection.countDocuments(Filters.eq("author.username", "alice"));
        log.info("Posts authored by 'alice': {}", alicePosts);

        log.info("--- End of Embedded Documents Example ---\n");
    }
}
