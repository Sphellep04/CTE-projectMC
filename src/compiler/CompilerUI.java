package compiler;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;

public class CompilerUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // Color palette
    private static final Color BG_MAIN   = new Color(30,  30,  30);
    private static final Color BG_EDITOR = new Color(40,  44,  52);
    private static final Color BG_OUTPUT = new Color(35,  38,  45);
    private static final Color BG_GUTTER = new Color(50,  54,  62);
    private static final Color FG_TEXT   = new Color(220, 220, 220);
    private static final Color FG_GUTTER = new Color(100, 104, 120);
    private static final Color FG_OK     = new Color(80,  200, 120);
    private static final Color FG_ERR    = new Color(220, 80,  80);
    private static final Color ACCENT    = new Color(82,  139, 255);

    private final JTextArea sourceEditor = new JTextArea();
    private final JTextArea outputArea   = new JTextArea();
    private final JTextArea astArea      = new JTextArea();
    private final JTextArea irArea       = new JTextArea();
    private final JTextArea codeArea     = new JTextArea();
    private final JLabel    statusBar    = new JLabel("  Ready.");

    public CompilerUI() {
        super("V Language Compiler");
        buildUI();
    }

    private void buildUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);

        Font mono   = new Font(Font.MONOSPACED, Font.PLAIN, 14);
        Font output = new Font(Font.MONOSPACED, Font.PLAIN, 13);

        applyStyle(sourceEditor, mono,   BG_EDITOR, FG_TEXT);
        applyStyle(outputArea,   output, BG_OUTPUT, FG_TEXT);
        applyStyle(astArea,      output, BG_OUTPUT, FG_TEXT);
        applyStyle(irArea,       output, BG_OUTPUT, FG_TEXT);
        applyStyle(codeArea,     output, BG_OUTPUT, FG_TEXT);

        outputArea.setEditable(false);
        astArea.setEditable(false);
        irArea.setEditable(false);
        codeArea.setEditable(false);
        sourceEditor.setText(sampleProgram());

        // Editor with line numbers in the row header
        JTextArea lineNumbers = buildLineNumbers(mono);
        JScrollPane editorPane = new JScrollPane(sourceEditor);
        editorPane.setRowHeaderView(lineNumbers);
        editorPane.setBorder(titledBorder("Source Editor"));
        editorPane.getViewport().setBackground(BG_EDITOR);

        // Tabbed output panes
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_MAIN);
        tabs.setForeground(FG_TEXT);
        tabs.addTab("Output",      scrollOf(outputArea));
        tabs.addTab("AST",         scrollOf(astArea));
        tabs.addTab("IR",          scrollOf(irArea));
        tabs.addTab("Target Code", scrollOf(codeArea));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, editorPane, tabs);
        split.setResizeWeight(0.45);
        split.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        split.setBackground(BG_MAIN);

        statusBar.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        statusBar.setForeground(FG_TEXT);
        statusBar.setBackground(new Color(25, 25, 25));
        statusBar.setOpaque(true);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        setJMenuBar(buildMenuBar());
        add(buildToolbar(), BorderLayout.NORTH);
        add(split,          BorderLayout.CENTER);
        add(statusBar,      BorderLayout.SOUTH);

        // F5 → compile
        KeyStroke f5 = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(f5, "compile");
        getRootPane().getActionMap().put("compile", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { compileSource(); }
        });
    }

    private JTextArea buildLineNumbers(Font font) {
        JTextArea ln = new JTextArea("1");
        ln.setFont(font);
        ln.setBackground(BG_GUTTER);
        ln.setForeground(FG_GUTTER);
        ln.setEditable(false);
        ln.setEnabled(false);
        ln.setMargin(new Insets(0, 6, 0, 8));

        sourceEditor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { sync(); }
            public void removeUpdate(DocumentEvent e) { sync(); }
            public void changedUpdate(DocumentEvent e) { sync(); }

            void sync() {
                int lines = sourceEditor.getLineCount();
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i <= lines; i++) {
                    if (i > 1) sb.append('\n');
                    sb.append(i);
                }
                String text = sb.toString();
                if (!ln.getText().equals(text)) {
                    ln.setText(text);
                }
            }
        });
        return ln;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(45, 48, 55));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 60, 60)));

        JMenu file = darkMenu("File");
        addItem(file, "Clear Editor", e -> sourceEditor.setText(""));
        file.addSeparator();
        addItem(file, "Exit", e -> System.exit(0));

        JMenu run = darkMenu("Run");
        addItem(run, "Compile  [F5]", e -> compileSource());
        addItem(run, "Clear Output",  e -> clearOutput());

        bar.add(file);
        bar.add(run);
        return bar;
    }

    private JMenu darkMenu(String title) {
        JMenu m = new JMenu(title);
        m.setForeground(FG_TEXT);
        return m;
    }

    private void addItem(JMenu menu, String label, ActionListener listener) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(listener);
        menu.add(item);
    }

    private JToolBar buildToolbar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBackground(new Color(45, 48, 55));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 60, 60)));

        JButton compile = styledButton("▶  Compile  (F5)", ACCENT);
        JButton clear   = styledButton("Clear Output", new Color(75, 75, 85));
        compile.addActionListener(e -> compileSource());
        clear.addActionListener(e -> clearOutput());

        JLabel title = new JLabel("  V Language Compiler");
        title.setForeground(new Color(170, 170, 190));
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

        bar.add(Box.createHorizontalStrut(8));
        bar.add(compile);
        bar.add(Box.createHorizontalStrut(6));
        bar.add(clear);
        bar.add(Box.createHorizontalGlue());
        bar.add(title);
        bar.add(Box.createHorizontalStrut(10));
        return bar;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void applyStyle(JTextArea area, Font font, Color bg, Color fg) {
        area.setFont(font);
        area.setBackground(bg);
        area.setForeground(fg);
        area.setCaretColor(FG_TEXT);
        area.setSelectionColor(new Color(70, 100, 180));
        area.setSelectedTextColor(Color.WHITE);
        area.setTabSize(4);
    }

    private JScrollPane scrollOf(JTextArea area) {
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(area.getBackground());
        return sp;
    }

    private Border titledBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80)),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font(Font.SANS_SERIF, Font.PLAIN, 12),
            new Color(150, 150, 170)
        );
    }

    private void compileSource() {
        CompilerEngine engine = new CompilerEngine();
        CompilerEngine.CompilationResult result = engine.compile(sourceEditor.getText());
        outputArea.setText(result.getErrorText());
        astArea.setText(result.astTree);
        irArea.setText(String.join("\n", result.irLines));
        codeArea.setText(String.join("\n", result.targetCodeLines));
        if (result.success) {
            status("  Compilation succeeded.", FG_OK);
        } else {
            status("  Compilation failed — see Output tab.", FG_ERR);
        }
    }

    private void clearOutput() {
        outputArea.setText("");
        astArea.setText("");
        irArea.setText("");
        codeArea.setText("");
        status("  Output cleared.", FG_TEXT);
    }

    private void status(String text, Color color) {
        statusBar.setText(text);
        statusBar.setForeground(color);
    }

    private String sampleProgram() {
        return "BEGIN\n"
            + "INTEGER X, Y, Z\n"
            + "LET X = 5\n"
            + "LET Y = X + 7\n"
            + "WRITE Y\n"
            + "LET Z = Y * 2\n"
            + "WRITE Z\n"
            + "END\n";
    }

    public static void showGui() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            } catch (Exception ignored) { }
            new CompilerUI().setVisible(true);
        });
    }
}
