package com.example.mongodb.relationships.referenced.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;

/**
 * Represents a user stored as an <strong>independent document</strong> in
 * its own {@code users} collection.
 *
 * <p>Both {@link BlogPost} and {@link Comment} hold an {@code ObjectId}
 * reference ({@code author_id}) pointing to a document of this class.
 * This is the <em>references</em> pattern applied to the author relationship.
 *
 * <p>Use this when:
 * <ul>
 *   <li>The same user authors many posts and comments — storing the full
 *       profile in every document would waste space and create update anomalies</li>
 *   <li>User profiles are queried or updated independently (e.g., profile page,
 *       account settings)</li>
 *   <li>A user's display name or bio can change, and the change should be
 *       reflected everywhere without rewriting embedded copies</li>
 * </ul>
 *
 * <p>Example resulting MongoDB document:
 * <pre>{@code
 * // users collection:
 * {
 *   "_id": ObjectId("..."),
 *   "username": "alice",
 *   "display_name": "Alice Johnson",
 *   "email": "alice@example.com",
 *   "bio": "Java developer and MongoDB enthusiast.",
 *   "joined_at": ISODate("2024-06-15T00:00:00Z")
 * }
 * }</pre>
 */
public class User {

    @BsonId
    private ObjectId id;

    @BsonProperty("username")
    private String username;

    @BsonProperty("display_name")
    private String displayName;

    @BsonProperty("email")
    private String email;

    @BsonProperty("bio")
    private String bio;

    @BsonProperty("joined_at")
    private Instant joinedAt;

    // Required by the PojoCodecProvider for deserialization
    public User() {}

    public User(String username, String displayName, String email, String bio) {
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.joinedAt = Instant.now();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', displayName='" + displayName + "'}";
    }
}
