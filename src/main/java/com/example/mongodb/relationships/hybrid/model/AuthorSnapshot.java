package com.example.mongodb.relationships.hybrid.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.types.ObjectId;

/**
 * A <strong>denormalized snapshot</strong> of a {@link User}'s profile,
 * stored as the {@code author} field inside a {@link BlogPost} document.
 *
 * <p>This single embedded object carries both a <strong>reference</strong>
 * (the {@code _id} of the canonical {@link User} in the {@code users}
 * collection) and a <strong>read-optimized copy</strong> of the fields
 * needed to render the post header without a second query:
 *
 * <ul>
 *   <li>{@code _id} — the {@code ObjectId} of the canonical {@link User}
 *       document, so you can resolve the full profile when needed</li>
 *   <li>{@code username} — used for URL slugs and @-mentions</li>
 *   <li>{@code display_name} — shown in the "by-line" under the post title</li>
 *   <li>{@code profile_picture_url} — the avatar displayed next to the author name</li>
 * </ul>
 *
 * <p>Heavier fields such as {@code email}, {@code bio}, and {@code joined_at}
 * are <em>not</em> included here — they live in the canonical {@link User}
 * document and are fetched only when the reader navigates to the full
 * author profile page.
 *
 * <p>Because this is an embedded subdocument, the {@code _id} field is
 * <strong>not auto-generated</strong> by MongoDB — it is explicitly set
 * to match the referenced {@link User}'s id.  This means a single
 * {@code author} field on the post serves as both the reference and
 * the display data, instead of requiring separate {@code author_id} and
 * {@code author_snapshot} fields.
 *
 * <p><strong>Trade-off:</strong> if a user changes their display name or
 * avatar, you must update every {@code BlogPost} that embeds this snapshot.
 * For a blogging platform where profile changes are infrequent compared to
 * post reads, this is an excellent trade-off.
 *
 * <p>Example of how this appears inside a {@code BlogPost} document:
 * <pre>{@code
 * {
 *   "_id": ObjectId("ppp"),
 *   "title": "...",
 *   "author": {
 *     "_id": ObjectId("uuu"),
 *     "username": "alice",
 *     "display_name": "Alice Johnson",
 *     "profile_picture_url": "https://cdn.example.com/avatars/alice.jpg"
 *   },
 *   ...
 * }
 * }</pre>
 */
public class AuthorSnapshot {

    @BsonId
    private ObjectId id;

    @BsonProperty("username")
    private String username;

    @BsonProperty("display_name")
    private String displayName;

    @BsonProperty("profile_picture_url")
    private String profilePictureUrl;

    // Required by the PojoCodecProvider for deserialization
    public AuthorSnapshot() {}

    public AuthorSnapshot(ObjectId id, String username, String displayName,
                          String profilePictureUrl) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.profilePictureUrl = profilePictureUrl;
    }

    /**
     * Factory method that creates a snapshot from a full {@link User} object.
     * Copies the user's {@code _id} so the snapshot doubles as a reference.
     */
    public static AuthorSnapshot fromUser(User user) {
        return new AuthorSnapshot(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getProfilePictureUrl()
        );
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    @Override
    public String toString() {
        return "AuthorSnapshot{id=" + id + ", username='" + username +
               "', displayName='" + displayName + "'}";
    }
}
