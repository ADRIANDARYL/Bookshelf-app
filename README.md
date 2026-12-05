# BookShelf

BookShelf is an Android application that helps users manage their personal book collections. It provides a simple interface for adding, viewing, editing, deleting, and searching for books.

## Features

- **Add Books:** Save books with their details.
- **View Books:** Display all saved books.
- **Edit Books:** Update existing book information.
- **Delete Books:** Remove books from the collection with confirmation.
- **Search Books:** Find books by title or author.
- **Book Count:** Display the total number of saved books.
- **Local Storage:** Store book records using SQLite.

## Technologies Used

- Kotlin
- Android Studio
- XML (User Interface)
- SQLite
- Android SDK
- RecyclerView
- Material Components
- Gradle (Kotlin DSL)

## Requirements

- Android Studio
- Android SDK
- Minimum Android version: Android 6.0 (API 23)

## Getting Started

1. Clone this repository:

   ```bash
   git clone https://github.com/ADRIANDARYL/Bookshelf.git
   ```

2. Open the project in Android Studio.
3. Allow Gradle to sync and download the required dependencies.
4. Connect an Android device or start an emulator.
5. Build and run the application.

## Project Structure

```text
Bookshelf/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/bookshelf/
│   │   │   │   ├── adapters/
│   │   │   │   ├── database/
│   │   │   │   ├── models/
│   │   │   │   ├── BookListActivity.kt
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Storage

BookShelf uses SQLite for local data storage. Book records are stored on the device, allowing users to manage their collection without requiring an online account.

## Author

**Daryl Chacha**

GitHub: [ADRIANDARYL](https://github.com/ADRIANDARYL)