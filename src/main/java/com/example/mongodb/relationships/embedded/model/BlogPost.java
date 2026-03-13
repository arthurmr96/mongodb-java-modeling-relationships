package com.example.mongodb.relationships.embedded.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a blog post with comments and author stored as <strong>embedded documents</strong>.
 *
 * <p>Both the {@code author} field (a {@link User}) and the {@code comments} field
 * (a {@code List<Comment>}) are serialized directly into the same MongoDB document.
 * A single read operation fetches the post, its author details, and all its comments
 * at once — no second query needed.
 *
 * <p>This pattern is ideal when:
 * <ul>
 *   <li>Author details and comments are always read together with the post</li>
 *   <li>The number of comments is reasonably bounded</li>
 *   <li>Author information represents a snapshot at the time of writing</li>
 * </ul>
 *
 * <p>Example resulting MongoDB document:
 * <pre>{@code
 * {
 *   "_id": ObjectId("..."),
 *   "title": "Getting Started with MongoDB",
 *   "content": "MongoDB is a document database...",
 *   "author": {
 *     "username": "alice",
 *     "display_name": "Alice Johnson",
 *     "email": "alice@example.com",
 *     "bio": "Java developer and MongoDB enthusiast."
 *   },
 *   "published_at": ISODate("2025-01-01T00:00:00Z"),
 *   "comments": [
 *     { "author": "Bob",   "body": "Great post!",   "posted_at": ISODate("...") },
 *     { "author": "Carol", "body": "Very helpful.",  "posted_at": ISODate("...") }
 *   ]
 * }
 * }</pre>
 */
public class BlogPost {

    @BsonId
    private ObjectId id;

    @BsonProperty("title")
    private String title;

    @BsonProperty("content")
    private String content;

    @BsonProperty("author")
    private User author;

    @BsonProperty("published_at")
    private Instant publishedAt;

    @BsonProperty("comments")
    private List<Comment> comments = new ArrayList<>();

    // Required by the PojoCodecProvider for deserialization
    public BlogPost() {}

    public BlogPost(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.publishedAt = Instant.now();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }

    @Override
    public String toString() {
        return "BlogPost{id=" + id + ", title='" + title + "', author=" + author +
               ", comments=" + comments.size() + "}";
    }
}
