package com.example.mongodb.relationships.embedded.model;

import org.bson.codecs.pojo.annotations.BsonProperty;

import java.time.Instant;

/**
 * Represents a comment stored as an <strong>embedded document</strong>
 * inside a {@link BlogPost} document.
 *
 * <p>Because this class is embedded, it does not have its own MongoDB
 * collection or {@code _id} field — it lives entirely within the parent
 * {@code blog_posts} document.
 */
public class Comment {

    @BsonProperty("author")
    private String author;

    @BsonProperty("body")
    private String body;

    @BsonProperty("posted_at")
    private Instant postedAt;

    // Required by the PojoCodecProvider for deserialization
    public Comment() {}

    public Comment(String author, String body) {
        this.author = author;
        this.body = body;
        this.postedAt = Instant.now();
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Instant getPostedAt() { return postedAt; }
    public void setPostedAt(Instant postedAt) { this.postedAt = postedAt; }

    @Override
    public String toString() {
        return "Comment{author='" + author + "', body='" + body + "', postedAt=" + postedAt + "}";
    }
}
