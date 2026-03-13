package com.example.mongodb.relationships.referenced.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a blog post that uses <strong>references</strong> to relate to its
 * author and comments.
 *
 * <p>Instead of embedding a {@link User} object and {@link Comment} objects,
 * this document stores {@code ObjectId} references:
 * <ul>
 *   <li>{@code author_id} — points to a document in the {@code users} collection</li>
 *   <li>{@code comment_ids} — points to documents in the {@code comments} collection</li>
 * </ul>
 *
 * <p>To read the full post with author details and all comments, three queries
 * are required: one for the post, one for the author, and one for the comments.
 * Alternatively, a {@code $lookup} aggregation can resolve these in fewer round trips.
 *
 * <p>This pattern is ideal when:
 * <ul>
 *   <li>The same user authors many posts — referencing avoids duplicating profile data</li>
 *   <li>The number of comments is unbounded or can grow very large</li>
 *   <li>Users, posts, and comments are queried or updated independently</li>
 * </ul>
 *
 * <p>Example resulting MongoDB documents:
 * <pre>{@code
 * // blog_posts_referenced collection:
 * {
 *   "_id": ObjectId("aaa"),
 *   "title": "Understanding MongoDB Indexes",
 *   "content": "Indexes support efficient execution of queries...",
 *   "author_id": ObjectId("uuu"),
 *   "published_at": ISODate("..."),
 *   "comment_ids": [ ObjectId("bbb"), ObjectId("ccc") ]
 * }
 *
 * // users collection:
 * { "_id": ObjectId("uuu"), "username": "alice", "display_name": "Alice Johnson", ... }
 *
 * // comments collection:
 * { "_id": ObjectId("bbb"), "post_id": ObjectId("aaa"), "author_id": ObjectId("uuu2"), ... }
 * }</pre>
 */
public class BlogPost {

    @BsonId
    private ObjectId id;

    @BsonProperty("title")
    private String title;

    @BsonProperty("content")
    private String content;

    @BsonProperty("author_id")
    private ObjectId authorId;

    @BsonProperty("published_at")
    private Instant publishedAt;

    @BsonProperty("comment_ids")
    private List<ObjectId> commentIds = new ArrayList<>();

    // Required by the PojoCodecProvider for deserialization
    public BlogPost() {}

    public BlogPost(String title, String content, ObjectId authorId) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.publishedAt = Instant.now();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public ObjectId getAuthorId() { return authorId; }
    public void setAuthorId(ObjectId authorId) { this.authorId = authorId; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public List<ObjectId> getCommentIds() { return commentIds; }
    public void setCommentIds(List<ObjectId> commentIds) { this.commentIds = commentIds; }

    @Override
    public String toString() {
        return "BlogPost{id=" + id + ", title='" + title + "', authorId=" + authorId +
               ", commentIds=" + commentIds.size() + "}";
    }
}
