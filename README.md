# Notes-Organizer-Application
A Java Swing based desktop Notes Organizer application with search, categories and local file storage.
# NoteGrid — Notes Organizer Application

NoteGrid is a desktop **Notes Organizer** built with **Java Swing**. It provides a simple graphical interface for creating, organizing, searching, editing, and deleting personal notes.

## Features

- **Create notes** with a title, content, and category.
- **Edit notes** and update their last-modified timestamp.
- **Delete notes** with a confirmation prompt.
- **Organize by category**: General, Work, Personal, Ideas, and Study.
- **Search notes** by title, content, or category.
- **Local persistence**: notes are saved to `notes_data.txt` and loaded when the application starts.
- **Sample notes** are added automatically on the first run when no saved notes exist.
- **Desktop GUI** built using Java Swing.

## Tech Stack

- Java (JDK 8 or later)
- Java Swing and AWT
- File I/O for local data storage

## Project Structure

```text
NoteGrid/
├── NotesOrganizerApp.java   # Main application and UI
├── .gitignore               # Files excluded from Git
├── README.md                # Project documentation
└── RESULTS.md               # Build and feature verification notes
```

> `notes_data.txt` is generated in the application's working directory when notes are saved. It is intentionally excluded from version control so your personal notes are not uploaded accidentally.

## Requirements

- JDK 8 or later
- A desktop environment capable of displaying Java Swing windows

Check that Java is installed:

```bash
java -version
javac -version
```

## Run the Application

Open a terminal in the project directory.

**1. Compile**

```bash
javac NotesOrganizerApp.java
```

**2. Run**

```bash
java NotesOrganizerApp
```

The NoteGrid window should open. On the first launch, the application creates a few sample notes. Use **Create Note** to add your own.

### Run from an IDE

1. Open the project in IntelliJ IDEA, Eclipse, or VS Code with Java support.
2. Ensure a JDK is configured.
3. Open `NotesOrganizerApp.java`.
4. Run the `main` method.

## How to Use

1. Use the category buttons at the top to filter notes.
2. Enter text in the search box to search note titles, content, and categories.
3. Select **+ Create Note** to add a note and choose its category.
4. Select **Edit** on a note card to modify it.
5. Select **Delete** to remove a note after confirmation.
6. Select **Save** to write all notes to `notes_data.txt`. Notes are also saved after create, update, delete, and when the application closes.

## Data Storage

The application stores notes locally in a plain-text file named `notes_data.txt` in the current working directory. Each record contains a note ID, title, category, update timestamp, and content. Newlines in note content are represented by `<BR>` in the data file.

**Important:** This is local file storage, not cloud synchronization or a database. Keep a backup of `notes_data.txt` if you want to preserve your notes when moving the application to another computer.

## Known Limitations

- Notes are stored on the local machine; there is no account system or cloud sync.
- The application uses a simple text-file format rather than a database.
- The interface is designed for desktop use and requires a graphical environment.
- The current file format uses `<BR>` as a newline marker in note content.

## Future Improvements

- Add tags, pinning, and sorting options.
- Add rich-text or Markdown editing.
- Add export/import and backup features.
- Add database storage and optional cloud synchronization.
- Improve validation and make the storage format more robust.

## Author

Add your name, GitHub profile, and contact details here before publishing.

## License

No license has been selected for this repository yet. Add a `LICENSE` file if you want to specify how others may use, modify, and distribute the project.
