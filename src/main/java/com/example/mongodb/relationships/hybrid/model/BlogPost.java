package com.example.mongodb.relationships.hybrid.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a blog post using the <strong>Subset Pattern</strong> — a hybrid
 * of embedded documents and references that combines the read performance of
 * embedding with the scalability of referencing.
 *
 * <h3>Author relationship (Subset Pattern)</h3>
 * <p>The {@code author} field is a single embedded {@link AuthorSnapshot}
 * that carries <strong>both</strong> the reference (the user's {@code _id})
 * and the display-critical fields ({@code username}, {@code display_name},
 * {@code profile_picture_url}).  There is no separate {@code author_id} —
 * the {@code _id} lives inside the snapshot itself.
 *
 * <p>To render the post header you read just one document.  To navigate
 * to the full author profile, you resolve {@code author._id} against the
 * {@code users} collection.
 *
 * <h3>Comments relationship (Subset Pattern)</h3>
 * <p>The {@code latest_comments} array embeds the most recent N comments as
 * {@link CommentSnapshot}s.  Each snapshot carries its own {@code _id}
 * (matching the canonical {@link Comment} in the {@code comments} collection),
 * which acts as a <strong>cursor</strong>: when the reader clicks
 * "View all comments", the application queries the {@code comments}
 * collection for the post's comments, knowing which ones are already
 * displayed from the embedded snapshots.
 *
 * <p>A {@code comment_count} field tracks the total number of comments
 * so the UI can display "View all 47 comments" without a count query.
 *
 * <h3>When to use the Subset Pattern</h3>
 * <ul>
 *   <li>You want single-read performance for the most common view (e.g.,
 *       blog listing, post detail page)</li>
 *   <li>The full dataset is too large or too volatile to embed entirely</li>
 *   <li>You can tolerate a small amount of denormalization and are willing
 *       to update snapshots when the source data changes</li>
 * </ul>
 *
 * <p>Example resulting MongoDB document:
 * <pre>{@code
 * {
 *   "_id": ObjectId("ppp"),
 *   "title": "The Subset Pattern in Practice",
 *   "content": "The Subset Pattern is a schema design strategy...",
 *   "author": {
 *     "_id": ObjectId("uuu"),
 *     "username": "alice",
 *     "display_name": "Alice Johnson",
 *     "profile_picture_url": "https://cdn.example.com/avatars/alice.jpg"
 *   },
 *   "published_at": ISODate("..."),
 *   "latest_comments": [
 *     { "_id": ObjectId("c2"), "author": "Bob Smith",      "body": "Helpful!",  "posted_at": ISODate("...") },
 *     { "_id": ObjectId("c3"), "author": "Carol Williams", "body": "Nice one.", "posted_at": ISODate("...") }
 *   ],
 *   "comment_count": 5
 * }
 * }</pre>
 */
public class BlogPost {

    /** Maximum number of comment snapshots kept in the embedded array. */
    public static final int LATEST_COMMENTS_LIMIT = 3;

    @BsonId
    private ObjectId id;

    @BsonProperty("title")
    private String title;

    @BsonProperty("content")
    private String content;

    // ── Author: single field with reference (_id) + display data ──────

    @BsonProperty("author")
    private AuthorSnapshot author;

    // ── Metadata ──────────────────────────────────────────────────────

    @BsonProperty("published_at")
    private Instant publishedAt;

    // ── Comments: embedded latest snapshots + total count ─────────────

    @BsonProperty("latest_comments")
    private List<CommentSnapshot> latestComments = new ArrayList<>();

    @BsonProperty("comment_count")
    private int commentCount;

    // Required by the PojoCodecProvider for deserialization
    public BlogPost() {}

    public BlogPost(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = AuthorSnapshot.fromUser(author);
        this.publishedAt = Instant.now();
        this.commentCount = 0;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public AuthorSnapshot getAuthor() { return author; }
    public void setAuthor(AuthorSnapshot author) { this.author = author; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public List<CommentSnapshot> getLatestComments() { return latestComments; }
    public void setLatestComments(List<CommentSnapshot> latestComments) { this.latestComments = latestComments; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    @Override
    public String toString() {
        return "BlogPost{id=" + id + ", title='" + title +
               "', author=" + author +
               ", latestComments=" + latestComments.size() +
               ", commentCount=" + commentCount + "}";
    }
}
