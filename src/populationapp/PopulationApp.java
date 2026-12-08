package populationapp;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.*;
import javax.swing.plaf.basic.BasicComboPopup;

/**
 * Population Pyramid System - Premium Edition
 * A professional Java GUI implementation for population data visualization.
 */
public class PopulationApp extends JFrame {

    // --- Design System ---
    public static final Color COLOR_BG = new Color(15, 15, 20);
    public static final Color COLOR_SURFACE = new Color(25, 25, 35);
    public static final Color COLOR_ACCENT = new Color(0, 191, 255); // Deep Sky Blue
    public static final Color COLOR_ACCENT_HOVER = new Color(30, 144, 255); // Dodger Blue
    public static final Color COLOR_TEXT = new Color(240, 240, 245);
    public static final Color COLOR_TEXT_DIM = new Color(160, 160, 180);
    
    public static final Color COLOR_MALE = new Color(52, 152, 219, 200); // Soft Blue
    public static final Color COLOR_FEMALE = new Color(231, 76, 60, 200); // Soft Red
    public static final Color COLOR_OTHER = new Color(241, 196, 15, 200); // Soft Amber

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 42);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_UI = new Font("Segoe UI", Font.PLAIN, 14);

    // --- State ---
    private CardLayout layout = new CardLayout();
    private JPanel mainContainer = new JPanel(layout);
    private JComboBox<String> countryBox1, countryBox2;
    private JComboBox<Integer> yearBox1, yearBox2;
    private GraphPanel graphPanel = new GraphPanel();
    private HashMap<String, HashMap<Integer, int[][]>> populationData = new HashMap<>();

    public PopulationApp() {
        setupFrame();
        generateData();
        initializeUI();
    }

    private void setupFrame() {
        setTitle("Population Analytics Pro");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 700));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
    }

    private void initializeUI() {
        mainContainer.setOpaque(false);
        mainContainer.add(createHomeScreen(), "home");
        mainContainer.add(createDashboardScreen(), "dash");

        add(mainContainer);
        layout.show(mainContainer, "home");
    }

    // ================= HOME SCREEN =================
    private JPanel createHomeScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.CENTER;

        // Title with Gradient Effect (using Label)
        JLabel title = new JLabel("POPULATION ANALYTICS PRO") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, COLOR_ACCENT, getWidth(), 0, Color.WHITE);
                g2.setPaint(gp);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 5;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        title.setFont(FONT_TITLE);
        title.setPreferredSize(new Dimension(800, 100));
        gbc.insets = new Insets(0, 0, 40, 0);
        panel.add(title, gbc);

        // Description
        JLabel desc = new JLabel("Professional visualization for global demographic trends.");
        desc.setFont(FONT_HEADER);
        desc.setForeground(COLOR_TEXT_DIM);
        gbc.insets = new Insets(0, 0, 60, 0);
        panel.add(desc, gbc);

        // Start Button
        RoundButton startBtn = new RoundButton("LAUNCH DASHBOARD", 300, 70);
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        startBtn.addActionListener(e -> layout.show(mainContainer, "dash"));
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(startBtn, gbc);

        return panel;
    }

    // ================= DASHBOARD SCREEN =================
    private JPanel createDashboardScreen() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(COLOR_BG);

        // --- Toolbar ---
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        toolbar.setBackground(COLOR_SURFACE);
        toolbar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 20)),
            new EmptyBorder(5, 20, 5, 20)
        ));

        // Selection Controls
        countryBox1 = createStyledComboBox(populationData.keySet().toArray(new String[0]));
        yearBox1 = createStyledComboBox(getYears());
        countryBox2 = createStyledComboBox(populationData.keySet().toArray(new String[0]));
        yearBox2 = createStyledComboBox(getYears());

        toolbar.add(createLabeledGroup("Target Country", countryBox1));
        toolbar.add(createLabeledGroup("Target Year", yearBox1));
        
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 40));
        sep.setForeground(new Color(255,255,255,30));
        toolbar.add(sep);

        toolbar.add(createLabeledGroup("Compare Country", countryBox2));
        toolbar.add(createLabeledGroup("Compare Year", yearBox2));

        // Action Buttons
        RoundButton visualizeBtn = new RoundButton("VISUALIZE", 120, 40);
        RoundButton compareBtn = new RoundButton("COMPARE", 120, 40);
        RoundButton exportBtn = new RoundButton("EXPORT", 100, 40);
        RoundButton exitBtn = new RoundButton("EXIT", 80, 40);
        
        visualizeBtn.setAccent(new Color(46, 204, 113)); // Success Green
        exportBtn.setAccent(new Color(155, 89, 182)); // Purple
        exitBtn.setAccent(new Color(149, 165, 166)); // Gray

        toolbar.add(visualizeBtn);
        toolbar.add(compareBtn);
        toolbar.add(exportBtn);
        toolbar.add(exitBtn);

        // --- Main Content ---
        root.add(toolbar, BorderLayout.NORTH);
        root.add(graphPanel, BorderLayout.CENTER);

        // Button Actions
        visualizeBtn.addActionListener(e -> {
            String c = (String) countryBox1.getSelectedItem();
            int y = (int) yearBox1.getSelectedItem();
            graphPanel.setSingle(populationData.get(c).get(y), c, y);
        });

        compareBtn.addActionListener(e -> {
            String c1 = (String) countryBox1.getSelectedItem();
            int y1 = (int) yearBox1.getSelectedItem();
            String c2 = (String) countryBox2.getSelectedItem();
            int y2 = (int) yearBox2.getSelectedItem();
            graphPanel.setCompare(populationData.get(c1).get(y1), populationData.get(c2).get(y2), c1, c2, y1, y2);
        });

        exportBtn.addActionListener(e -> exportGraph());
        exitBtn.addActionListener(e -> System.exit(0));

        return root;
    }

    private Integer[] getYears() {
        Integer[] years = new Integer[31];
        for (int i = 0; i <= 30; i++) years[i] = 1995 + i;
        return years;
    }

    private JPanel createLabeledGroup(String labelText, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(labelText.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(COLOR_TEXT_DIM);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(FONT_UI);
        box.setBackground(COLOR_SURFACE);
        box.setForeground(COLOR_TEXT);
        box.setPreferredSize(new Dimension(150, 32));
        box.setBorder(BorderFactory.createLineBorder(new Color(255,255,255,30), 1));
        
        // Custom Renderer for the list and the selected item
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? COLOR_ACCENT : COLOR_SURFACE);
                setForeground(COLOR_TEXT);
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        
        // Ensure the popup background is also dark
        Object child = box.getAccessibleContext().getAccessibleChild(0);
        if (child instanceof BasicComboPopup) {
            ((BasicComboPopup)child).getList().setBackground(COLOR_SURFACE);
            ((BasicComboPopup)child).getList().setSelectionBackground(COLOR_ACCENT);
        }
        
        return box;
    }

    private void exportGraph() {
        try {
            BufferedImage img = new BufferedImage(graphPanel.getWidth(), graphPanel.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            graphPanel.paint(g2);
            g2.dispose();
            ImageIO.write(img, "png", new File("population_analysis.png"));
            JOptionPane.showMessageDialog(this, "Analytics exported successfully as population_analysis.png", "Export Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= DATA GENERATION =================
    private void generateData() {
        String[] countries = {
            "Pakistan","India","USA","China","UK","Canada","Germany","France","Italy","Spain",
            "Brazil","Mexico","Japan","South Korea","Turkey","Saudi Arabia","UAE","Iran","Iraq",
            "Afghanistan","Bangladesh","Sri Lanka","Nepal","Russia","Australia","South Africa",
            "Egypt","Nigeria","Indonesia","Malaysia"
        };

        Random r = new Random();
        for (String c : countries) {
            HashMap<Integer, int[][]> map = new HashMap<>();
            for (int y = 1995; y <= 2025; y++) {
                int[] m = new int[5];
                int[] f = new int[5];
                int[] t = new int[5];
                for (int i = 0; i < 5; i++) {
                    m[i] = 10 + r.nextInt(20);
                    f[i] = 10 + r.nextInt(20);
                    t[i] = 2 + r.nextInt(8);
                }
                map.put(y, new int[][]{m, f, t});
            }
            populationData.put(c, map);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PopulationApp().setVisible(true));
    }
}
