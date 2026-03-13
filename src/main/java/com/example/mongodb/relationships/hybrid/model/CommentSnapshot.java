package com.example.mongodb.relationships.hybrid.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;

/**
 * A lightweight, <strong>denormalized snapshot</strong> of a {@link Comment},
 * embedded directly inside a {@link BlogPost} document's
 * {@code latest_comments} array.
 *
 * <p>This is the <em>Subset Pattern</em> applied to the comments relationship.
 * Rather than embedding every comment ever made (which can grow unboundedly)
 * or forcing a second query just to show a preview, we store only the
 * <strong>most recent N comments</strong> as snapshots inside the post.
 *
 * <p>Each snapshot carries:
 * <ul>
 *   <li>{@code _id} — the {@code ObjectId} of the canonical {@link Comment}
 *       document in the {@code comments} collection.  This serves as both an
 *       identifier and a cursor: when the user clicks "View all comments",
 *       the application knows the oldest embedded snapshot's {@code _id} and
 *       can query the {@code comments} collection for everything older</li>
 *   <li>{@code author} — the comment author's display name (a simple string,
 *       kept lightweight since this is preview-only data)</li>
 *   <li>{@code body} — the comment text</li>
 *   <li>{@code posted_at} — when the comment was posted</li>
 * </ul>
 *
 * <p><strong>Maintenance:</strong> when a new comment is added, the
 * application pushes the new snapshot into {@code latest_comments} and, if
 * the array exceeds the desired limit (e.g., 3), pops the oldest entry
 * using MongoDB's {@code $push} + {@code $slice} operator.
 *
 * <p>Example inside a {@code BlogPost} document:
 * <pre>{@code
 * {
 *   "_id": ObjectId("ppp"),
 *   "title": "...",
 *   "latest_comments": [
 *     {
 *       "_id": ObjectId("c2"),
 *       "author": "Bob Smith",
 *       "body": "Great post!",
 *       "posted_at": ISODate("...")
 *     },
 *     {
 *       "_id": ObjectId("c3"),
 *       "author": "Carol Williams",
 *       "body": "Very helpful.",
 *       "posted_at": ISODate("...")
 *     }
 *   ]
 * }
 * }</pre>
 */
public class CommentSnapshot {

    @BsonId
    private ObjectId id;

    @BsonProperty("author")
    private String author;

    @BsonProperty("body")
    private String body;

    @BsonProperty("posted_at")
    private Instant postedAt;

    // Required by the PojoCodecProvider for deserialization
    public CommentSnapshot() {}

    public CommentSnapshot(ObjectId id, String author, String body, Instant postedAt) {
        this.id = id;
        this.author = author;
        this.body = body;
        this.postedAt = postedAt;
    }

    /**
     * Factory method that creates a snapshot from a full {@link Comment}
     * and the display name of its author.
     */
    public static CommentSnapshot fromComment(Comment comment, String authorDisplayName) {
        return new CommentSnapshot(
                comment.getId(),
                authorDisplayName,
                comment.getBody(),
                comment.getPostedAt()
        );
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Instant getPostedAt() { return postedAt; }
    public void setPostedAt(Instant postedAt) { this.postedAt = postedAt; }

    @Override
    public String toString() {
        return "CommentSnapshot{id=" + id + ", author='" + author + "', body='" + body + "'}";
    }
}
