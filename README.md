# Modeling One-to-Many Relationships in Java with MongoDB

Source code companion for the foojay.io tutorial:
**[Modeling One-to-Many Relationships in Java with MongoDB](https://foojay.io/today/modeling-one-to-many-relationships-in-java-with-mongodb/)**

---

## What's in This Repo

This project demonstrates three schema design patterns for modeling one-to-many relationships in MongoDB using plain Java POJOs and the [MongoDB Java Sync Driver](https://www.mongodb.com/docs/languages/java/sync-driver/current/). The domain used throughout is a simple blogging platform — a `BlogPost` with `Comment`s and a `User` author.

| Package | Pattern | Description |
|---|---|---|
| `embedded` | Embedded Documents | Comments and author stored directly inside the `BlogPost` document. Single-read access, atomic updates. |
| `referenced` | References | Users, posts, and comments each in their own collection, linked by `ObjectId` references. |
| `hybrid` | Subset Pattern | Author stored as a lightweight snapshot inside the post; only the N most recent comments are embedded, with the full comment history in a separate collection. |

---

## Prerequisites

- Java 11+
- Maven 3.6+
- A MongoDB Atlas cluster ([free tier](https://www.mongodb.com/cloud/atlas/register)) or a local MongoDB instance

## Getting Started

**1. Clone the repository**

```bash
git clone https://github.com/mongodb-developer/java-modeling-relationships-mongodb.git
cd java-modeling-relationships-mongodb
```

**2. Set your connection string**

Copy `.env.example` to `.env` and fill in your MongoDB URI:

```bash
cp .env.example .env
```

```
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?retryWrites=true&w=majority
```

**3. Run the examples**

```bash
mvn compile exec:java
```

This runs all three patterns in sequence against your cluster and prints the results to the console.

---

## Project Structure

```
src/main/java/com/example/mongodb/relationships/
├── config/
│   └── MongoConfig.java          # MongoClient factory with PojoCodecProvider
├── embedded/
│   ├── model/
│   │   ├── BlogPost.java
│   │   ├── Comment.java
│   │   └── User.java
│   └── EmbeddedExample.java      # Insert, query, and update with embedded docs
├── referenced/
│   ├── model/
│   │   ├── BlogPost.java
│   │   ├── Comment.java
│   │   └── User.java
│   └── ReferencedExample.java    # Insert across collections, multi-step fetch
├── hybrid/
│   ├── model/
│   │   ├── BlogPost.java
│   │   ├── AuthorSnapshot.java
│   │   ├── Comment.java
│   │   ├── CommentSnapshot.java
│   │   └── User.java
│   └── HybridExample.java        # Subset Pattern: embedded snapshot + full reference
└── Main.java                     # Entry point — runs all three examples
```

---

## Related Article

| Platform | Article |
|---|---|
| foojay.io | [Modeling One-to-Many Relationships in Java with MongoDB](https://foojay.io/today/modeling-one-to-many-relationships-in-java-with-mongodb/) |

---

## Additional Resources

- [MongoDB Java Sync Driver documentation](https://www.mongodb.com/docs/languages/java/sync-driver/current/)
- [MongoDB Schema Design Patterns](https://www.mongodb.com/blog/post/building-with-patterns-a-summary)
- [MongoDB Atlas — free cluster](https://www.mongodb.com/cloud/atlas/register)
