[README.md](https://github.com/user-attachments/files/28948990/README.md)
# movie# MovieRater CLI

A command-line Java application for managing movie viewing habits using SQLite.

---

## Project Structure

```
movierater/
├── pom.xml
├── README.md
├── movie_habits.csv          ← optional: place here to load real data
└── src/
    └── main/
        └── java/
            ├── Main.java
            ├── Database.java
            └── DataSeeder.java
```

---

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

Check your versions:
```bash
java -version
mvn -version
```

---

## How to Run

### 1. Clone / download the project

Place all `.java` files in `src/main/java/` and `pom.xml` in the root.

### 2. Build

```bash
mvn package
```

This downloads the SQLite JDBC driver automatically and creates a runnable JAR in `target/`.

### 3. Run

```bash
java -jar target/movierater-1.0.jar
```

The database file `movierater.db` will be created automatically in the current directory on first run.

### Optional: use your own CSV data

Place `movie_habits.csv` in the same folder as the JAR before running. The file must have this header and column order:

```
UserID,Age,MovieID,Title,ReleaseYear,Director,Genre,MinutesWatched
```

If no CSV is found, the app seeds itself with built-in sample data (10 users, 10 movies).

---

## Menu Options

```
1.  Add a user
2.  View all viewing habits for a user
3.  Change a movie title
4.  Delete a viewing habit record
5.  Mean age of all users
6.  Number of users that watched a specific movie
7.  Total minutes watched by all users
8.  Number of users who watched more than one movie
9.  Add Email column to User table
0.  Exit
```

### 1 — Add a user
Enter the user's age. The system assigns an ID automatically.

### 2 — View viewing habits for a user
Enter a UserID (e.g. `1`). Shows all movies that user has watched with minutes, genre, director, and release year.

### 3 — Change a movie title
Enter the MovieID and the new title. Example: MovieID `3`, new title `The Dark Knight Rises`.

### 4 — Delete a viewing habit record
Enter a UserID and MovieID. Removes that specific row from the ViewingHabit table.

### 5 — Mean age of all users
Displays the average age of all users in the database, calculated using SQL `AVG()`.

### 6 — Users who watched a specific movie
Enter a movie title or part of one (e.g. `Dark`). Shows how many distinct users watched it.

### 7 — Total minutes watched
Displays the sum of all MinutesWatched across every user and movie.

### 8 — Users who watched more than one movie
Shows the count of users who have viewing habit records for at least two different movies.

### 9 — Add Email column
Adds a TEXT column named `Email` to the User table. Safe to run multiple times — does nothing if the column already exists.

---

## Database Schema

```
User
  UserID  INTEGER PRIMARY KEY AUTOINCREMENT
  Age     INTEGER NOT NULL
  Email   TEXT    (added by option 9)

Movie
  MovieID     INTEGER PRIMARY KEY
  Title       TEXT NOT NULL
  ReleaseYear INTEGER
  Director    TEXT
  Genre       TEXT

ViewingHabit
  UserID         INTEGER FK → User.UserID
  MovieID        INTEGER FK → Movie.MovieID
  MinutesWatched INTEGER
  PRIMARY KEY (UserID, MovieID)
```
-rater
