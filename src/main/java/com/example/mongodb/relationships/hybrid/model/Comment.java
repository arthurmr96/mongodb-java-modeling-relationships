package com.example.mongodb.relationships.hybrid.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;

/**
 * Represents a comment stored as an <strong>independent document</strong>
 * in the {@code comments} collection — the canonical, authoritative source
 * for all comment data.
 *
 * <p>In the hybrid (Subset Pattern) approach, this document serves as
 * the source of truth for every comment.  A {@link BlogPost} holds:
 * <ol>
 *   <li>A {@code comment_ids} list referencing all comments by {@code ObjectId}</li>
 *   <li>A {@code latest_comments} array with {@link CommentSnapshot}s —
 *       lightweight, denormalized copies of the most recent comments
 *       for quick rendering</li>
 * </ol>
 *
 * <p>When a comment is created, the application:
 * <ol>
 *   <li>Inserts this full {@code Comment} into the {@code comments} collection</li>
 *   <li>Pushes its {@code ObjectId} into the post's {@code comment_ids} list</li>
 *   <li>Pushes a {@link CommentSnapshot} into the post's
 *       {@code latest_comments} array using {@code $push} with
 *       {@code $slice: -3} (or whatever window size you choose)</li>
 * </ol>
 *
 * <p>When a comment is edited or deleted, the application updates this
 * canonical document and, if it is still within the latest window, also
 * updates the corresponding snapshot inside the post.
 *
 * <p>Example resulting MongoDB document:
 * <pre>{@code
 * // comments collection:
 * {
 *   "_id": ObjectId("ccc"),
 *   "post_id": ObjectId("ppp"),
 *   "author_id": ObjectId("uuu"),
 *   "body": "Great article! The subset pattern is exactly what I needed.",
 *   "posted_at": ISODate("...")
 * }
 * }</pre>
 */
public class Comment {

    @BsonId
    private ObjectId id;

    @BsonProperty("post_id")
    private ObjectId postId;

    @BsonProperty("author_id")
    private ObjectId authorId;

    @BsonProperty("body")
    private String body;

    @BsonProperty("posted_at")
    private Instant postedAt;

    // Required by the PojoCodecProvider for deserialization
    public Comment() {}

    public Comment(ObjectId postId, ObjectId authorId, String body) {
        this.postId = postId;
        this.authorId = authorId;
        this.body = body;
        this.postedAt = Instant.now();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public ObjectId getPostId() { return postId; }
    public void setPostId(ObjectId postId) { this.postId = postId; }

    public ObjectId getAuthorId() { return authorId; }
    public void setAuthorId(ObjectId authorId) { this.authorId = authorId; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Instant getPostedAt() { return postedAt; }
    public void setPostedAt(Instant postedAt) { this.postedAt = postedAt; }

    @Override
    public String toString() {
        return "Comment{id=" + id + ", authorId=" + authorId + ", body='" + body + "'}";
    }
}
