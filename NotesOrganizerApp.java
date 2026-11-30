import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class NotesOrganizerApp extends JFrame {

    private static final Color CANVAS_BG = new Color(248, 245, 240);
    private static final Color HEADER_BG = new Color(33, 37, 41);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_HOVER_BORDER = new Color(13, 148, 136);
    private static final Color CARD_BORDER = new Color(228, 222, 213);
    private static final Color INK_DARK = new Color(30, 32, 36);
    private static final Color INK_SUBTLE = new Color(115, 120, 128);
    private static final Color ACCENT_TEAL = new Color(13, 148, 136);
    private static final Color ACCENT_CORAL = new Color(224, 90, 71);
    private static final Color ACCENT_SLATE = new Color(71, 85, 105);

    private static final String[] CATEGORIES = {"All", "General", "Work", "Personal", "Ideas", "Study"};
    private static final String FILE_NAME = "notes_data.txt";

    private final List<Note> notes = new ArrayList<>();
    private final List<JButton> categoryButtons = new ArrayList<>();
    private int noteCounter = 1;

    private String selectedCategory = "All";
    private JTextField searchBox;
    private JPanel cardsGrid;
    private JLabel countLabel;
    private JLabel statusLabel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NotesOrganizerApp().setVisible(true));
    }

    public NotesOrganizerApp() {
        setTitle("NoteGrid — Modern Notes Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 700);
        setMinimumSize(new Dimension(780, 520));
        setLocationRelativeTo(null);

        buildUI();
        loadNotes();
        if (notes.isEmpty()) {
            addSampleNotes();
            saveNotes();
        }
        renderNotesGrid();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveNotes();
            }
        });
    }

    private String nextId() {
        return "NOTE_" + System.currentTimeMillis() + "_" + (noteCounter++);
    }

    private String nowTime() {
        return new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault()).format(new Date());
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS_BG);
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createCenterArea(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel appTitle = new JLabel("NoteGrid");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 21));
        appTitle.setForeground(Color.WHITE);

        countLabel = new JLabel("0 notes");
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        countLabel.setForeground(new Color(180, 188, 196));

        titleGroup.add(appTitle);
        titleGroup.add(countLabel);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        searchBox = new JTextField(20);
        searchBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchBox.setPreferredSize(new Dimension(220, 36));
        searchBox.setToolTipText("Search notes...");
        searchBox.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { renderNotesGrid(); }
            public void removeUpdate(DocumentEvent e) { renderNotesGrid(); }
            public void changedUpdate(DocumentEvent e) { renderNotesGrid(); }
        });

        JButton addBtn = makeButton("+ Create Note", ACCENT_TEAL, Color.WHITE);
        addBtn.addActionListener(e -> openNoteDialog(null));

        JButton saveBtn = makeButton("Save", ACCENT_SLATE, Color.WHITE);
        saveBtn.addActionListener(e -> {
            saveNotes();
            setStatus("Saved all notes to " + FILE_NAME, ACCENT_TEAL);
        });

        controls.add(searchBox);
        controls.add(addBtn);
        controls.add(saveBtn);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JPanel createCenterArea() {
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(CANVAS_BG);
        center.setBorder(new EmptyBorder(16, 22, 10, 22));

        center.add(createCategoryBar(), BorderLayout.NORTH);

        cardsGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        cardsGrid.setBackground(CANVAS_BG);

        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setBackground(CANVAS_BG);
        gridHolder.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridHolder);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CANVAS_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        center.add(scroll, BorderLayout.CENTER);
        return center;
    }

    private JPanel createCategoryBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        bar.setBackground(CANVAS_BG);
        categoryButtons.clear();

        for (String cat : CATEGORIES) {
            JButton pill = new JButton(cat);
            pill.setFont(new Font("SansSerif", Font.BOLD, 12));
            pill.setFocusPainted(false);
            pill.setOpaque(true);
            pill.setContentAreaFilled(true);
            pill.setBorder(new EmptyBorder(6, 14, 6, 14));
            pill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pill.addActionListener(e -> {
                selectedCategory = cat;
                refreshCategoryPills();
                renderNotesGrid();
            });
            categoryButtons.add(pill);
            bar.add(pill);
        }

        refreshCategoryPills();
        return bar;
    }

    private void refreshCategoryPills() {
        for (JButton btn : categoryButtons) {
            boolean active = btn.getText().equals(selectedCategory);
            btn.setBackground(active ? ACCENT_TEAL : CARD_BG);
            btn.setForeground(active ? Color.WHITE : INK_DARK);
        }
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CANVAS_BG);
        footer.setBorder(new EmptyBorder(6, 22, 12, 22));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(INK_SUBTLE);
        footer.add(statusLabel, BorderLayout.WEST);
        return footer;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void renderNotesGrid() {
        cardsGrid.removeAll();
        String query = searchBox == null ? "" : searchBox.getText().trim().toLowerCase();

        List<Note> shown = new ArrayList<>();
        for (Note n : notes) {
            boolean catOk = "All".equals(selectedCategory) || n.category.equalsIgnoreCase(selectedCategory);
            boolean searchOk = query.isEmpty()
                    || n.title.toLowerCase().contains(query)
                    || n.content.toLowerCase().contains(query)
                    || n.category.toLowerCase().contains(query);
            if (catOk && searchOk) {
                shown.add(n);
            }
        }

        countLabel.setText(shown.size() + " of " + notes.size() + " notes shown");

        if (shown.isEmpty()) {
            JLabel empty = new JLabel("No matching notes found.");
            empty.setFont(new Font("SansSerif", Font.ITALIC, 14));
            empty.setForeground(INK_SUBTLE);
            cardsGrid.add(empty);
        } else {
            for (Note n : shown) {
                cardsGrid.add(makeNoteCard(n));
            }
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel makeNoteCard(Note note) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        JLabel title = new JLabel(note.title);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(INK_DARK);

        JLabel badge = new JLabel(note.category);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(ACCENT_TEAL);

        top.add(title, BorderLayout.CENTER);
        top.add(badge, BorderLayout.EAST);

        JTextArea snippet = new JTextArea(note.content);
        snippet.setFont(new Font("SansSerif", Font.PLAIN, 13));
        snippet.setForeground(INK_SUBTLE);
        snippet.setBackground(CARD_BG);
        snippet.setEditable(false);
        snippet.setLineWrap(true);
        snippet.setWrapStyleWord(true);
        snippet.setRows(3);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JLabel date = new JLabel(note.updatedAt);
        date.setFont(new Font("SansSerif", Font.PLAIN, 11));
        date.setForeground(INK_SUBTLE);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);

        JButton editBtn = new JButton("Edit");
        editBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        editBtn.setFocusPainted(false);
        editBtn.addActionListener(e -> openNoteDialog(note));

        JButton delBtn = new JButton("Delete");
        delBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        delBtn.setForeground(ACCENT_CORAL);
        delBtn.setFocusPainted(false);
        delBtn.addActionListener(e -> deleteNote(note));

        actions.add(editBtn);
        actions.add(delBtn);

        bottom.add(date, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(snippet, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_HOVER_BORDER, 1),
                        new EmptyBorder(14, 16, 14, 16)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER, 1),
                        new EmptyBorder(14, 16, 14, 16)
                ));
            }
        });

        return card;
    }

    private void openNoteDialog(Note existing) {
        boolean isNew = (existing == null);
        JDialog dialog = new JDialog(this, isNew ? "Create Note" : "Edit Note", true);
        dialog.setSize(480, 380);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel topInputs = new JPanel(new BorderLayout(8, 8));
        topInputs.setOpaque(false);

        JTextField titleInput = new JTextField(isNew ? "" : existing.title);
        titleInput.setFont(new Font("SansSerif", Font.BOLD, 15));

        String[] editableCats = Arrays.copyOfRange(CATEGORIES, 1, CATEGORIES.length);
        JComboBox<String> catBox = new JComboBox<>(editableCats);
        catBox.setSelectedItem(isNew ? ("All".equals(selectedCategory) ? "General" : selectedCategory) : existing.category);

        JPanel catRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        catRow.setOpaque(false);
        catRow.add(new JLabel("Category:  "));
        catRow.add(catBox);

        topInputs.add(new JLabel("Title:"), BorderLayout.NORTH);
        topInputs.add(titleInput, BorderLayout.CENTER);
        topInputs.add(catRow, BorderLayout.SOUTH);

        JTextArea bodyInput = new JTextArea(isNew ? "" : existing.content);
        bodyInput.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bodyInput.setLineWrap(true);
        bodyInput.setWrapStyleWord(true);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton okBtn = makeButton(isNew ? "Create" : "Update", ACCENT_TEAL, Color.WHITE);
        okBtn.addActionListener(e -> {
            String title = titleInput.getText().trim();
            if (title.isEmpty()) title = "Untitled Note";
            String cat = (String) catBox.getSelectedItem();
            String body = bodyInput.getText();
            String time = nowTime();

            if (isNew) {
                notes.add(0, new Note(nextId(), title, body, cat, time));
                setStatus("Created \"" + title + "\".", ACCENT_TEAL);
            } else {
                existing.title = title;
                existing.category = cat;
                existing.content = body;
                existing.updatedAt = time;
                setStatus("Updated \"" + title + "\".", ACCENT_TEAL);
            }

            saveNotes();
            renderNotesGrid();
            dialog.dispose();
        });

        btnRow.add(cancelBtn);
        btnRow.add(okBtn);

        panel.add(topInputs, BorderLayout.NORTH);
        panel.add(new JScrollPane(bodyInput), BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void deleteNote(Note note) {
        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete \"" + note.title + "\"?", "Delete Note",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            notes.remove(note);
            saveNotes();
            renderNotesGrid();
            setStatus("Deleted \"" + note.title + "\".", ACCENT_CORAL);
        }
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void addSampleNotes() {
        String now = nowTime();
        notes.add(new Note(nextId(), "Sprint Priorities", "Finish API integration, verify edge cases, and prepare demo slides.", "Work", now));
        notes.add(new Note(nextId(), "App Architecture Idea", "Keep UI components modular and persist state cleanly to local storage.", "Ideas", now));
        notes.add(new Note(nextId(), "Java Swing Notes", "Use GridLayout inside a JScrollPane for responsive multi-column cards.", "Study", now));
        notes.add(new Note(nextId(), "Groceries & Errands", "Pick up coffee beans, fruit, and post office parcel before evening.", "Personal", now));
    }

    private void saveNotes() {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILE_NAME)))) {
            for (Note n : notes) {
                out.println("---NOTE---");
                out.println(n.id);
                out.println(n.title);
                out.println(n.category);
                out.println(n.updatedAt);
                out.println(n.content.replace("\n", "<BR>"));
            }
        } catch (IOException ex) {
            setStatus("Save error: " + ex.getMessage(), ACCENT_CORAL);
        }
    }

    private void loadNotes() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            notes.clear();
            String line;
            while ((line = br.readLine()) != null) {
                if ("---NOTE---".equals(line)) {
                    String id = br.readLine();
                    String title = br.readLine();
                    String cat = br.readLine();
                    String updated = br.readLine();
                    String content = br.readLine();
                    if (id != null && title != null && cat != null && updated != null && content != null) {
                        notes.add(new Note(id, title, content.replace("<BR>", "\n"), cat, updated));
                    }
                }
            }
        } catch (IOException ex) {
            setStatus("Load error: " + ex.getMessage(), ACCENT_CORAL);
        }
    }

    private static class Note {
        String id, title, content, category, updatedAt;

        Note(String id, String title, String content, String category, String updatedAt) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.category = category;
            this.updatedAt = updatedAt;
        }
    }
}