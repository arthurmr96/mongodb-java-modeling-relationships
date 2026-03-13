package com.example.mongodb.relationships.referenced.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;

/**
 * Represents a comment stored as an <strong>independent document</strong> in
 * its own {@code comments} collection.
 *
 * <p>This document holds two {@code ObjectId} references:
 * <ul>
 *   <li>{@code post_id} — points back to the parent {@link BlogPost}</li>
 *   <li>{@code author_id} — points to the {@link User} who wrote the comment</li>
 * </ul>
 *
 * <p>This is the <em>references</em> pattern applied consistently: the comment
 * author is not stored as a string but as a reference to the {@code users}
 * collection, just like the post author.
 *
 * <p>Use this when:
 * <ul>
 *   <li>Comments can grow unboundedly (e.g., a popular post with thousands of replies)</li>
 *   <li>You need to query or update comments independently of their parent post</li>
 *   <li>You want to look up all comments by a specific user efficiently</li>
 *   <li>User profile changes should be reflected everywhere without rewriting documents</li>
 * </ul>
 *
 * <p>Example resulting MongoDB document:
 * <pre>{@code
 * // comments collection:
 * {
 *   "_id": ObjectId("bbb"),
 *   "post_id": ObjectId("aaa"),
 *   "author_id": ObjectId("uuu"),
 *   "body": "Great post!",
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
