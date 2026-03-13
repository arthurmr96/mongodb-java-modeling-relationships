package com.example.mongodb.relationships.embedded.model;

import org.bson.codecs.pojo.annotations.BsonProperty;

/**
 * Represents a user stored as an <strong>embedded document</strong>
 * inside a {@link BlogPost}.
 *
 * <p>Because this class is embedded, it does not have its own MongoDB
 * collection or {@code _id} field — it lives entirely within the parent
 * document. This keeps the author's profile data co-located with the post,
 * so a single read returns everything needed to render the post header.
 *
 * <p>This pattern is ideal when:
 * <ul>
 *   <li>Author information is always displayed alongside the post</li>
 *   <li>You only need a snapshot of the author's profile at the time of writing</li>
 *   <li>You accept that updating a user's profile requires updating every document
 *       where that user is embedded</li>
 * </ul>
 *
 * <p>Example of how this appears inside a {@code BlogPost} document:
 * <pre>{@code
 * {
 *   "_id": ObjectId("..."),
 *   "title": "Getting Started with MongoDB",
 *   "author": {
 *     "username": "alice",
 *     "display_name": "Alice Johnson",
 *     "email": "alice@example.com",
 *     "bio": "Java developer and MongoDB enthusiast."
 *   },
 *   "comments": [ ... ]
 * }
 * }</pre>
 */
public class User {

    @BsonProperty("username")
    private String username;

    @BsonProperty("display_name")
    private String displayName;

    @BsonProperty("email")
    private String email;

    @BsonProperty("bio")
    private String bio;

    // Required by the PojoCodecProvider for deserialization
    public User() {}

    public User(String username, String displayName, String email, String bio) {
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    @Override
    public String toString() {
        return "User{username='" + username + "', displayName='" + displayName + "'}";
    }
}
