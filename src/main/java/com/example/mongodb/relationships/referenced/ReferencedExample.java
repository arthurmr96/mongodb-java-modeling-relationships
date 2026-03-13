package com.example.mongodb.relationships.referenced;

import com.example.mongodb.relationships.referenced.model.BlogPost;
import com.example.mongodb.relationships.referenced.model.Comment;
import com.example.mongodb.relationships.referenced.model.User;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Demonstrates the <strong>references</strong> pattern for one-to-many
 * relationships between {@link User}, {@link BlogPost}, and {@link Comment}.
 *
 * <p>Users, posts, and comments each live in their own collection.
 * {@link BlogPost} holds an {@code author_id} referencing the {@code users}
 * collection and a {@code List<ObjectId> commentIds} referencing the
 * {@code comments} collection. Each {@link Comment} also references its author
 * via {@code author_id}. Assembling the full object graph requires multiple queries.
 */
public class ReferencedExample {

    private static final Logger log = LoggerFactory.getLogger(ReferencedExample.class);
    private static final String DATABASE_NAME = "relationships_demo";
    private static final String USERS_COLLECTION = "users";
    private static final String POSTS_COLLECTION = "blog_posts_referenced";
    private static final String COMMENTS_COLLECTION = "comments";

    private final MongoCollection<User> usersCollection;
    private final MongoCollection<BlogPost> postsCollection;
    private final MongoCollection<Comment> commentsCollection;

    public ReferencedExample(MongoClient client) {
        MongoDatabase database = client.getDatabase(DATABASE_NAME);
        this.usersCollection = database.getCollection(USERS_COLLECTION, User.class);
        this.postsCollection = database.getCollection(POSTS_COLLECTION, BlogPost.class);
        this.commentsCollection = database.getCollection(COMMENTS_COLLECTION, Comment.class);
    }

    /**
     * Runs the full references demo:
     * <ol>
     *   <li>Inserts {@link User} documents into the {@code users} collection</li>
     *   <li>Inserts a {@link BlogPost} referencing the author by {@code ObjectId}</li>
     *   <li>Inserts {@link Comment} documents referencing both the post and their author</li>
     *   <li>Updates the post to store the {@code commentIds} reference list</li>
     *   <li>Demonstrates the multi-step fetch: post → author → comments → comment authors</li>
     *   <li>Queries the comments collection independently</li>
     *   <li>Queries all posts by a specific author</li>
     * </ol>
     */
    public void run() {
        log.info("--- Referenced Documents Example ---");

        // Clean up from previous runs
        usersCollection.drop();
        postsCollection.drop();
        commentsCollection.drop();

        // 1. Insert users into the users collection
        User alice = new User("alice", "Alice Johnson", "alice@example.com",
                "Java developer and MongoDB enthusiast.");
        User bob = new User("bob", "Bob Smith", "bob@example.com",
                "Backend engineer who loves databases.");
        User carol = new User("carol", "Carol Williams", "carol@example.com",
                "Full-stack developer and tech blogger.");

        usersCollection.insertMany(Arrays.asList(alice, bob, carol));
        log.info("Inserted users: alice={}, bob={}, carol={}", alice.getId(), bob.getId(), carol.getId());

        // 2. Insert the blog post, referencing Alice as the author by ObjectId
        BlogPost post = new BlogPost(
                "Understanding MongoDB Indexes",
                "Indexes support efficient execution of queries in MongoDB.",
                alice.getId()
        );
        postsCollection.insertOne(post);
        ObjectId postId = post.getId();
        log.info("Inserted post with id: {}, author_id: {}", postId, alice.getId());

        // 3. Insert comments referencing the post and their respective authors
        List<Comment> comments = Arrays.asList(
                new Comment(postId, bob.getId(), "The index on _id is automatic, right?"),
                new Comment(postId, carol.getId(), "What about compound indexes? Any tips?")
        );
        commentsCollection.insertMany(comments);

        // Collect the ObjectIds assigned by MongoDB during insert
        List<ObjectId> commentIds = new ArrayList<>();
        comments.forEach(c -> commentIds.add(c.getId()));
        log.info("Inserted {} comments with ids: {}", commentIds.size(), commentIds);

        // 4. Update the post to store the reference list
        postsCollection.updateOne(
                Filters.eq("_id", postId),
                Updates.set("comment_ids", commentIds)
        );
        log.info("Updated post with comment_ids references.");

        // 5. Multi-step fetch: load post, then resolve author and comments
        BlogPost fetchedPost = postsCollection.find(Filters.eq("_id", postId)).first();

        if (fetchedPost != null) {
            log.info("Fetched post: {}", fetchedPost.getTitle());

            // Resolve the post author from the users collection
            User postAuthor = usersCollection
                    .find(Filters.eq("_id", fetchedPost.getAuthorId()))
                    .first();
            if (postAuthor != null) {
                log.info("  Author: {} ({})", postAuthor.getDisplayName(), postAuthor.getUsername());
            }

            // Resolve comments by their ObjectIds
            List<Comment> resolvedComments = commentsCollection
                    .find(Filters.in("_id", fetchedPost.getCommentIds()))
                    .into(new ArrayList<>());

            // Collect all unique author_ids from comments for a single batch lookup
            List<ObjectId> commentAuthorIds = resolvedComments.stream()
                    .map(Comment::getAuthorId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<ObjectId, User> commentAuthors = usersCollection
                    .find(Filters.in("_id", commentAuthorIds))
                    .into(new ArrayList<>())
                    .stream()
                    .collect(Collectors.toMap(User::getId, Function.identity()));

            log.info("Resolved {} comment(s):", resolvedComments.size());
            resolvedComments.forEach(c -> {
                User commentAuthor = commentAuthors.get(c.getAuthorId());
                String authorName = commentAuthor != null ? commentAuthor.getDisplayName() : "Unknown";
                log.info("  Comment by {}: {}", authorName, c.getBody());
            });
        }

        // 6. Query comments independently — key advantage of references
        log.info("Querying comments collection independently for author_id of Bob:");
        commentsCollection
                .find(Filters.eq("author_id", bob.getId()))
                .forEach(c -> log.info("  Found: {}", c));

        // 7. Query all posts by a specific author
        long alicePosts = postsCollection.countDocuments(Filters.eq("author_id", alice.getId()));
        log.info("Posts authored by Alice: {}", alicePosts);

        log.info("--- End of Referenced Documents Example ---\n");
    }
}
