package com.example.mongodb.relationships.hybrid;

import com.example.mongodb.relationships.hybrid.model.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.PushOptions;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Demonstrates the <strong>Subset Pattern</strong> (hybrid) for one-to-many
 * relationships between {@link User}, {@link BlogPost}, and {@link Comment}.
 *
 * <p>
 * This example combines the best of both embedded and referenced approaches:
 * <ul>
 * <li><strong>Author:</strong> a single {@code author} field on the post
 * embeds an {@link AuthorSnapshot} that carries both the user's
 * {@code _id} (reference) and the display-critical fields. No second
 * query is needed to render the post header.</li>
 * <li><strong>Comments:</strong> the most recent 3 comments are embedded as
 * {@link CommentSnapshot}s in {@code latest_comments}. Each snapshot
 * carries its {@code _id} from the {@code comments} collection, serving
 * as a cursor for paginating older comments.</li>
 * </ul>
 *
 * <p>
 * Three collections are used:
 * <ol>
 * <li>{@code users} — canonical user profiles</li>
 * <li>{@code blog_posts_hybrid} — posts with embedded author snapshot and
 * latest comment snapshots</li>
 * <li>{@code comments} — all comments (the canonical source)</li>
 * </ol>
 */
public class HybridExample {

        private static final Logger log = LoggerFactory.getLogger(HybridExample.class);
        private static final String DATABASE_NAME = "relationships_demo";
        private static final String USERS_COLLECTION = "users";
        private static final String POSTS_COLLECTION = "blog_posts_hybrid";
        private static final String COMMENTS_COLLECTION = "comments";

        private final MongoCollection<User> usersCollection;
        private final MongoCollection<BlogPost> postsCollection;
        private final MongoCollection<Comment> commentsCollection;

        public HybridExample(MongoClient client) {
                MongoDatabase database = client.getDatabase(DATABASE_NAME);
                this.usersCollection = database.getCollection(USERS_COLLECTION, User.class);
                this.postsCollection = database.getCollection(POSTS_COLLECTION, BlogPost.class);
                this.commentsCollection = database.getCollection(COMMENTS_COLLECTION, Comment.class);
        }

        /**
         * Runs the full hybrid (Subset Pattern) demo:
         * <ol>
         * <li>Inserts {@link User} documents into the {@code users} collection</li>
         * <li>Inserts a {@link BlogPost} with an embedded {@link AuthorSnapshot}</li>
         * <li>Adds comments one by one, maintaining the embedded
         * {@code latest_comments} window using {@code $push} + {@code $slice}</li>
         * <li>Reads the post — author info and latest comments arrive in a single
         * query</li>
         * <li>Fetches the full author profile by resolving {@code author._id}</li>
         * <li>Loads all comments from the {@code comments} collection,
         * using the oldest embedded snapshot's {@code _id} as a cursor</li>
         * </ol>
         */
        public void run() {
                log.info("--- Hybrid (Subset Pattern) Example ---");

                // Clean up from previous runs
                usersCollection.drop();
                postsCollection.drop();
                commentsCollection.drop();

                // ── 1. Create users ──────────────────────────────────────────────

                User alice = new User("alice", "Alice Johnson", "alice@example.com",
                                "Java developer and MongoDB enthusiast.",
                                "https://cdn.example.com/avatars/alice.jpg");
                User bob = new User("bob", "Bob Smith", "bob@example.com",
                                "Backend engineer who loves databases.",
                                "https://cdn.example.com/avatars/bob.jpg");
                User carol = new User("carol", "Carol Williams", "carol@example.com",
                                "Full-stack developer and tech blogger.",
                                "https://cdn.example.com/avatars/carol.jpg");
                User dave = new User("dave", "Dave Brown", "dave@example.com",
                                "DevOps engineer and open source contributor.",
                                "https://cdn.example.com/avatars/dave.jpg");
                User eve = new User("eve", "Eve Davis", "eve@example.com",
                                "Data engineer and MongoDB advocate.",
                                "https://cdn.example.com/avatars/eve.jpg");

                usersCollection.insertMany(Arrays.asList(alice, bob, carol, dave, eve));
                log.info("Inserted 5 users.");

                // ── 2. Create a blog post with the embedded author snapshot ──────

                BlogPost post = new BlogPost(
                                "The Subset Pattern in Practice",
                                "The Subset Pattern is a schema design strategy that combines "
                                                + "embedded documents and references for optimal read performance.",
                                alice);
                postsCollection.insertOne(post);
                ObjectId postId = post.getId();
                log.info("Inserted post '{}' with embedded author: {}", post.getTitle(), post.getAuthor());

                // ── 3. Add 5 comments, keeping only the latest 3 embedded ────────

                addComment(postId, bob, "The index on _id is automatic, right?");
                addComment(postId, carol, "What about compound indexes? Any tips?");
                addComment(postId, dave, "This is exactly what I was looking for.");
                addComment(postId, eve, "Could you write a follow-up on the Bucket Pattern?");
                addComment(postId, bob, "I refactored my schema using this — works great!");

                log.info("Added 5 comments (latest 3 are embedded in the post).");

                // ── 4. Read the post — single query gives us everything for the UI ──

                BlogPost fetched = postsCollection.find(Filters.eq("_id", postId)).first();
                if (fetched != null) {
                        log.info("Fetched post: '{}'", fetched.getTitle());
                        log.info("  Author: {} ({}) — from embedded snapshot",
                                        fetched.getAuthor().getDisplayName(),
                                        fetched.getAuthor().getUsername());
                        log.info("  Total comments: {} | Embedded (latest {}):",
                                        fetched.getCommentCount(), fetched.getLatestComments().size());
                        fetched.getLatestComments().forEach(
                                        cs -> log.info("    [{}] {} — {}", cs.getId(), cs.getAuthor(), cs.getBody()));
                }

                // ── 5. Resolve the full author profile from the users collection ──

                if (fetched != null) {
                        ObjectId authorRefId = fetched.getAuthor().getId();
                        User fullAuthor = usersCollection.find(Filters.eq("_id", authorRefId)).first();
                        if (fullAuthor != null) {
                                log.info("  Full author profile: {} | Bio: {} | Joined: {}",
                                                fullAuthor.getDisplayName(), fullAuthor.getBio(),
                                                fullAuthor.getJoinedAt());
                        }
                }

                // ── 6. Load older comments not in the embedded window ────────────

                if (fetched != null && !fetched.getLatestComments().isEmpty()) {
                        // The oldest embedded snapshot acts as a cursor.
                        // Fetch comments for this post that are NOT in the embedded window.
                        List<ObjectId> embeddedIds = new ArrayList<>();
                        for (CommentSnapshot cs : fetched.getLatestComments()) {
                                embeddedIds.add(cs.getId());
                        }

                        List<Comment> olderComments = commentsCollection
                                        .find(Filters.and(
                                                        Filters.eq("post_id", postId),
                                                        Filters.nin("_id", embeddedIds)))
                                        .sort(Sorts.ascending("posted_at"))
                                        .into(new ArrayList<>());

                        log.info("  Older comments (not embedded): {}", olderComments.size());
                        olderComments.forEach(c -> log.info("    [{}] author_id={} — {}", c.getId(), c.getAuthorId(),
                                        c.getBody()));
                }

                // ── 7. Update the author's snapshot across all posts ─────────────

                log.info("Simulating author profile update (Alice changes display name)...");
                String newDisplayName = "Alice J. (Principal Engineer)";

                // Update the canonical user
                usersCollection.updateOne(
                                Filters.eq("_id", alice.getId()),
                                Updates.set("display_name", newDisplayName));

                // Update the embedded snapshot in every post authored by this user
                postsCollection.updateMany(
                                Filters.eq("author._id", alice.getId()),
                                Updates.set("author.display_name", newDisplayName));
                log.info("Updated author snapshot in all posts where author._id = {}", alice.getId());

                log.info("--- End of Hybrid (Subset Pattern) Example ---\n");
        }

        // ── Helper: add a comment and maintain the embedded snapshot window ───

        /**
         * Inserts a new comment into the {@code comments} collection and
         * atomically updates the parent post by:
         * <ol>
         * <li>Pushing a {@link CommentSnapshot} into {@code latest_comments},
         * using {@code $slice: -LIMIT} to keep only the most recent entries</li>
         * <li>Incrementing {@code comment_count}</li>
         * </ol>
         *
         * <p>
         * This is the key maintenance operation for the Subset Pattern.
         */
        private void addComment(ObjectId postId, User author, String body) {
                // 1. Insert the canonical comment into the comments collection
                Comment comment = new Comment(postId, author.getId(), body);
                commentsCollection.insertOne(comment);

                // 2. Build the lightweight snapshot for embedding
                CommentSnapshot snapshot = CommentSnapshot.fromComment(comment, author.getDisplayName());

                // 3. Update the post in a single round-trip: $push with $slice caps the
                // embedded array, and $inc keeps the counter in sync — both field
                // mutations are atomic within this updateOne call. Note that the
                // insertOne in step 1 and this updateOne are two separate operations
                // and are not atomic as a whole.
                postsCollection.updateOne(
                                Filters.eq("_id", postId),
                                Updates.combine(
                                                Updates.pushEach(
                                                                "latest_comments",
                                                                Arrays.asList(snapshot),
                                                                new PushOptions().slice(
                                                                                -BlogPost.LATEST_COMMENTS_LIMIT)),
                                                Updates.inc("comment_count", 1)));
        }
}
