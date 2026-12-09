import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class Main_Final extends JFrame{

    static FileManager admin = new FileManager();
    static Organizer organizer = new Organizer();

    //group and file type pairs
    private final JTextField[] groupNameFields = new JTextField[3];
    private final JTextArea[] fileTypeAreas = new JTextArea[3];

    //jpanel for checkboxes and a hashmap for their detection and correspondance to a workfile
    private final JPanel checkboxListPanel = new JPanel();
    private final Map<JCheckBox, WorkFile> checkboxFileMap = new LinkedHashMap<>();

    //paths for search and deposit area
    private final JTextField searchFolderField = new JTextField("C:/Users/Aayan/Downloads/", 22);
    private final JTextField destinationPathField = new JTextField("C:/Users/Aayan/Documents/CIT130/Final Project/TestEnv/Organized", 22);

    public Main_Final() {
        super("File Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        //just making the title bigger and centered
        JLabel programTitle = new JLabel("File Organizer", SwingConstants.CENTER);
        programTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(programTitle, BorderLayout.NORTH);

        //titles and their sections panel
        JPanel mainContentPanel = new JPanel(new GridLayout(1, 3, 12, 12));

        //software and file types panel
        JPanel groupsSection = new JPanel();
        groupsSection.setLayout(new BoxLayout(groupsSection, BoxLayout.Y_AXIS));
        groupsSection.setBorder(new TitledBorder("Software Groups & File Types"));

        String[] defaultGroupNames = {"KiCAD", "Bambu Studio", "Notes"};
        String[] defaultExtensions = {".kicad_sch, .kicad_pro, .kicad_pcb", ".3mf, .stl", ".txt"};

        for (int i = 0; i < 3; i++) {
            //add pairs of folder labels and file types
            JPanel pairPanel = new JPanel(new BorderLayout(4, 4));
            //use titledborder to make the ui look nice
            pairPanel.setBorder(new TitledBorder("Group " + (i + 1)));

            groupNameFields[i] = new JTextField(defaultGroupNames[i]);

            fileTypeAreas[i] = new JTextArea(defaultExtensions[i], 3, 18);
            fileTypeAreas[i].setLineWrap(true);
            fileTypeAreas[i].setWrapStyleWord(true);

            JScrollPane areaScroll = new JScrollPane(fileTypeAreas[i]);

            pairPanel.add(groupNameFields[i], BorderLayout.NORTH);
            pairPanel.add(areaScroll, BorderLayout.CENTER);

            groupsSection.add(pairPanel);
            if (i < 2) {
                groupsSection.add(Box.createVerticalStrut(8));
            }
        }

        //making list of checkboxes to select for organizing
        JPanel filesSection = new JPanel(new BorderLayout(6, 6));
        filesSection.setBorder(new TitledBorder("Matched Files (Select to Organize)"));

        checkboxListPanel.setLayout(new BoxLayout(checkboxListPanel, BoxLayout.Y_AXIS));
        JScrollPane checkboxScrollPane = new JScrollPane(checkboxListPanel);
        checkboxScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel selectControls = new JPanel(new GridLayout(2, 2, 6, 6));
        JButton selectAllBtn = new JButton("Select All");
        selectAllBtn.addActionListener(e -> setAllCheckboxes(true));
        JButton deselectAllBtn = new JButton("Deselect All");
        deselectAllBtn.addActionListener(e -> setAllCheckboxes(false));

        JButton alphabetButton = new JButton("Display by Letter");
        alphabetButton.addActionListener(e -> sortDisplayedFiles(true));

        JButton timeButton = new JButton("Display by Last Modified");
        timeButton.addActionListener(e -> sortDisplayedFiles(false));

        selectControls.add(selectAllBtn);
        selectControls.add(deselectAllBtn);
        selectControls.add(alphabetButton);
        selectControls.add(timeButton);

        filesSection.add(checkboxScrollPane, BorderLayout.CENTER);
        filesSection.add(selectControls, BorderLayout.SOUTH);

        //search location and destination for the files
        JPanel pathsSection = new JPanel();
        pathsSection.setLayout(new BoxLayout(pathsSection, BoxLayout.Y_AXIS));
        pathsSection.setBorder(new TitledBorder("Directory Paths"));

        JPanel searchFieldWrapper = new JPanel(new BorderLayout(4, 4));
        searchFieldWrapper.setBorder(new TitledBorder("Search Folder Path"));
        searchFieldWrapper.add(searchFolderField, BorderLayout.CENTER);
        searchFieldWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel destFieldWrapper = new JPanel(new BorderLayout(4, 4));
        destFieldWrapper.setBorder(new TitledBorder("Destination Path"));
        destFieldWrapper.add(destinationPathField, BorderLayout.CENTER);
        destFieldWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        pathsSection.add(searchFieldWrapper);
        pathsSection.add(Box.createVerticalStrut(12));
        pathsSection.add(destFieldWrapper);
        pathsSection.add(Box.createVerticalGlue());

        mainContentPanel.add(groupsSection);
        mainContentPanel.add(filesSection);
        mainContentPanel.add(pathsSection);

        add(mainContentPanel, BorderLayout.CENTER);

        //all of the other actions like scan, organize, exit
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton scanButton = new JButton("Scan Files");
        scanButton.addActionListener(e -> scanForFiles());

        JButton organizeButton = new JButton("Organize and Copy Over Selected");
        organizeButton.addActionListener(e -> organizeSelectedFiles());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelected());

        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> System.exit(0));

        JButton viewDbButton = new JButton("Advanced Info(Object Database)");      
        viewDbButton.addActionListener(e -> showDatabaseDialog());

        buttonPanel.add(scanButton);
        buttonPanel.add(organizeButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewDbButton);
        buttonPanel.add(exit);

        add(buttonPanel, BorderLayout.SOUTH);

        setSize(1200, 560);
        setLocationRelativeTo(null);
    }

    // Reads the 3 JTextField + JTextArea pairs into a Map<SoftwareName, List<Extensions>>
    private Map<String, ArrayList<String>> buildUserCategoriesFromUI() {
        Map<String, ArrayList<String>> categories = new LinkedHashMap<>();

        for (int i = 0; i < 3; i++) {
            String softwareName = groupNameFields[i].getText().trim();
            String rawTypes = fileTypeAreas[i].getText().trim();

            if (!softwareName.isEmpty() && !rawTypes.isEmpty()) {
                // Split by commas, spaces, or newlines
                String[] tokens = rawTypes.split("[,\\s\\n]+");
                ArrayList<String> extList = new ArrayList<>();
                for (String token : tokens) {
                    if (!token.isBlank()) {
                        extList.add(token.trim());
                    }
                }
                if (!extList.isEmpty()) {
                    categories.put(softwareName, extList);
                }
            }
        }
        return categories;
    }

    //scans the provided folder and lists out all of the found files in the checkbox list
    private void scanForFiles() {
        String sourceFolder = searchFolderField.getText().trim();
        Map<String, ArrayList<String>> userCategories = buildUserCategoriesFromUI();

        if (sourceFolder.isEmpty() || userCategories.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search folder and at least one group with file types.");
            return;
        }

        try {
            Map<String, ArrayList<WorkFile>> groupedFiles = Finder.findAndGroupFiles(sourceFolder, userCategories);

            checkboxListPanel.removeAll();
            checkboxFileMap.clear();

            int totalFound = 0;
            for (Map.Entry<String, ArrayList<WorkFile>> entry : groupedFiles.entrySet()) {
                for (WorkFile wf : entry.getValue()) {
                    JCheckBox cb = new JCheckBox(wf.toString(), true);
                    checkboxFileMap.put(cb, wf);
                    checkboxListPanel.add(cb);
                    totalFound++;
                }
            }

            checkboxListPanel.revalidate();
            checkboxListPanel.repaint();

            if (totalFound == 0) {
                JOptionPane.showMessageDialog(this, "No matching files found in: " + sourceFolder);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error scanning files: " + ex.getMessage());
        }
        saveObjectsToDatabase();
    }

    //Collects the checked files, groups them by software, and organizes them into destination folders
    private void organizeSelectedFiles() {
        String destinationRoot = destinationPathField.getText().trim();
        if (destinationRoot.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a destination path.");
            return;
        }

        ArrayList<WorkFile> selectedGroupedFiles = new ArrayList<>();
        int selectedCount = 0;

        for (Map.Entry<JCheckBox, WorkFile> entry : checkboxFileMap.entrySet()) {
            if (entry.getKey().isSelected()) {
                WorkFile workfile = entry.getValue();
                selectedGroupedFiles.add(workfile);
                selectedCount++;
            }
        }

        if (selectedCount == 0) {
            JOptionPane.showMessageDialog(this, "No files selected to organize.");
            return;
        }

        try {
            organizer.organizeWorkFiles(destinationRoot, selectedGroupedFiles);
            JOptionPane.showMessageDialog(this, "Successfully organized " + selectedCount + " file(s) into:\n" + destinationRoot);
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, "Error organizing files: " + exception.getMessage());
        }
        saveObjectsToDatabase();
    }

    private void sortDisplayedFiles(boolean byAlphabet) {
        if (checkboxFileMap.isEmpty()) {
            return;
        }

        // Preserve current checked state for each WorkFile
        Map<WorkFile, Boolean> checkedStates = new LinkedHashMap<>();
        for (Map.Entry<JCheckBox, WorkFile> entry : checkboxFileMap.entrySet()) {
            checkedStates.put(entry.getValue(), entry.getKey().isSelected());
        }

        ArrayList<WorkFile> currentFiles = new ArrayList<>(checkedStates.keySet());
        ArrayList<WorkFile> sortedFiles = byAlphabet
                ? organizer.orgFilesAlphabetOrder(currentFiles)
                : organizer.orgFilesLastModified(currentFiles);

        checkboxListPanel.removeAll();
        checkboxFileMap.clear();

        for (WorkFile wf : sortedFiles) {
            boolean wasSelected = checkedStates.getOrDefault(wf, true);
            JCheckBox cb = new JCheckBox(wf.toString(), wasSelected);
            checkboxFileMap.put(cb, wf);
            checkboxListPanel.add(cb);
        }

        checkboxListPanel.revalidate();
        checkboxListPanel.repaint();
    }

    //deletes the selected files
    private void deleteSelected(){
            ArrayList<JCheckBox> selectedCheckboxes = new ArrayList<>();
            for (JCheckBox cb : checkboxFileMap.keySet()) {
                if (cb.isSelected()) {
                    selectedCheckboxes.add(cb);
                }
            }
        

        if (selectedCheckboxes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No files selected to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to permanently delete " + selectedCheckboxes.size() + " selected file(s)?\nThis action cannot be undone.",
            "Confirm Permanent Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
                int deletedCount = 0;
                try {
                    for (JCheckBox cb : selectedCheckboxes) {
                        WorkFile wf = checkboxFileMap.get(cb);
                        
                        // Uses your existing FileManager admin instance (hierarchy = 4 has Delete permission)
                        admin.deleteFile(wf.getPathName(), true);
                        
                        // Remove the deleted file's checkbox from the map and scroll panel
                        checkboxFileMap.remove(cb);
                        checkboxListPanel.remove(cb);
                        deletedCount++;
                    }
                
                    // Refresh the UI list so deleted files disappear from view
                    checkboxListPanel.revalidate();
                    checkboxListPanel.repaint();
                
                    JOptionPane.showMessageDialog(this, "Successfully deleted " + deletedCount + " file(s).");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting file: " + ex.getMessage());
                }
        }
        saveObjectsToDatabase();
    }

    private void saveObjectsToDatabase() {
        ArrayList<Framework> allObjects = new ArrayList<>();
        allObjects.add(admin);
        allObjects.add(organizer);
        allObjects.add(new Finder());
        allObjects.addAll(checkboxFileMap.values());

        try (java.sql.Connection conn = DatabaseFileManagement.getConnection()) {
            DatabaseFileManagement.clearTable(conn); // Keeps the table synced with the current session

            // Runtime polymorphism: each subclass executes its own updateObjectDatabase()
            for (Framework obj : allObjects) {
                obj.updateObjectDatabase(conn);
            }

        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void showDatabaseDialog() {
        String[] columns = {"ID", "Object Type", "Hierarchy", "Name", "Path", "File Type", "File Data"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Keep table read-only
            }
        };

        try {
            java.util.List<Object[]> records = DatabaseFileManagement.getAllRecords();
            for (Object[] row : records) {
                tableModel.addRow(row);
            }
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error reading database: " + ex.getMessage());
            return;
        }

        JTable dbTable = new JTable(tableModel);
        dbTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        dbTable.getColumnModel().getColumn(0).setPreferredWidth(40);   // ID
        dbTable.getColumnModel().getColumn(1).setPreferredWidth(100);  // Object Type
        dbTable.getColumnModel().getColumn(2).setPreferredWidth(70);   // Hierarchy
        dbTable.getColumnModel().getColumn(3).setPreferredWidth(180);  // Name
        dbTable.getColumnModel().getColumn(4).setPreferredWidth(260);  // Path
        dbTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // File Type
        dbTable.getColumnModel().getColumn(6).setPreferredWidth(240);  // File Data

        JScrollPane tableScrollPane = new JScrollPane(dbTable);

        // Create popup dialog with a Close button
        JDialog dbDialog = new JDialog(this, "Database Records (project_objects)", true);
        dbDialog.setLayout(new BorderLayout(8, 8));
        dbDialog.add(tableScrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dbDialog.dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(closeButton);
        dbDialog.add(bottomPanel, BorderLayout.SOUTH);

        dbDialog.setSize(950, 420);
        dbDialog.setLocationRelativeTo(this);
        dbDialog.setVisible(true);
    }

    private void setAllCheckboxes(boolean selected) {
        for (JCheckBox cb : checkboxFileMap.keySet()) {
            cb.setSelected(selected);
        }
    }

    public static void main(String[] args) {
        DatabaseFileManagement.initializeDatabase();
        SwingUtilities.invokeLater(() -> new Main_Final().setVisible(true));
    }
}