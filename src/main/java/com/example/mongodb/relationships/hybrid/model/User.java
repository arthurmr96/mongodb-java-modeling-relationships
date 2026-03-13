package com.example.mongodb.relationships.hybrid.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

import java.time.Instant;

/**
 * Represents a user stored as an <strong>independent document</strong> in
 * the {@code users} collection — the canonical, authoritative source
 * for all user profile data.
 *
 * <p>In the hybrid (Subset Pattern) approach, a {@link BlogPost} stores:
 * <ol>
 *   <li>An {@code author_id} ({@code ObjectId}) referencing this document</li>
 *   <li>An {@link AuthorSnapshot} with a lightweight, denormalized copy
 *       of the display-critical fields ({@code username},
 *       {@code display_name}, {@code profile_picture_url})</li>
 * </ol>
 *
 * <p>This full {@code User} document is only fetched when the reader
 * navigates to the author's profile page, where fields like {@code email},
 * {@code bio}, and {@code joined_at} are actually needed.
 *
 * <p>Compared to the referenced-only pattern, the hybrid approach saves
 * a round-trip on every post read.  Compared to the embedded-only pattern,
 * it avoids duplicating the entire user profile in every post and keeps
 * profile updates to a manageable number of snapshot refreshes.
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
 *   "profile_picture_url": "https://cdn.example.com/avatars/alice.jpg",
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

    @BsonProperty("profile_picture_url")
    private String profilePictureUrl;

    @BsonProperty("joined_at")
    private Instant joinedAt;

    // Required by the PojoCodecProvider for deserialization
    public User() {}

    public User(String username, String displayName, String email, String bio,
                String profilePictureUrl) {
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.profilePictureUrl = profilePictureUrl;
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

    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', displayName='" + displayName + "'}";
    }
}
