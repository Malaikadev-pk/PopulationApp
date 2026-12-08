package populationapp;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.util.Arrays;

public class GraphPanel extends JPanel {
    private int[] m1, f1, t1;
    private int[] m2, f2, t2;
    private String c1, c2;
    private int y1, y2;
    private boolean compareMode = false;
    private String[] ages = {"0-18 (Child)", "19-35 (Youth)", "36-55 (Adult)", "56-75 (Mature)", "76+ (Elderly)"};

    public GraphPanel() {
        setBackground(PopulationApp.COLOR_BG);
    }

    public void setSingle(int[][] d, String c, int y) {
        compareMode = false;
        m1 = d[0]; f1 = d[1]; t1 = d[2];
        c1 = c; y1 = y;
        repaint();
    }

    public void setCompare(int[][] d1, int[][] d2, String c1, String c2, int y1, int y2) {
        compareMode = true;
        this.c1 = c1; this.c2 = c2; this.y1 = y1; this.y2 = y2;
        m1 = d1[0]; f1 = d1[1]; t1 = d1[2];
        m2 = d2[0]; f2 = d2[1]; t2 = d2[2];
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (m1 == null) {
            drawPlaceholder(g2);
            return;
        }

        drawLegend(g2);

        if (!compareMode) {
            drawSinglePyramid(g2);
        } else {
            drawComparisonPyramid(g2);
        }
        g2.dispose();
    }

    private void drawPlaceholder(Graphics2D g2) {
        g2.setColor(PopulationApp.COLOR_TEXT_DIM);
        g2.setFont(PopulationApp.FONT_HEADER);
        String msg = "Select a country and click VISUALIZE to begin analytics";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg))/2, getHeight()/2);
    }

    private void drawSinglePyramid(Graphics2D g2) {
        int centerX = getWidth() / 2;
        int startY = 150;
        int barHeight = 40;
        int spacing = 60;

        // Header
        g2.setColor(PopulationApp.COLOR_TEXT);
        g2.setFont(PopulationApp.FONT_HEADER);
        g2.drawString("Demographic Distribution: " + c1 + " (" + y1 + ")", 50, 70);

        for (int i = 0; i < m1.length; i++) {
            int y = startY + (i * spacing);
            
            // Male (Left)
            int mW = m1[i] * 15;
            g2.setPaint(new GradientPaint(centerX - mW, y, PopulationApp.COLOR_MALE, centerX, y, PopulationApp.COLOR_MALE.darker()));
            g2.fillRoundRect(centerX - mW - 5, y, mW, barHeight, 8, 8);

            // Female (Right)
            int fW = f1[i] * 15;
            g2.setPaint(new GradientPaint(centerX, y, PopulationApp.COLOR_FEMALE.darker(), centerX + fW, y, PopulationApp.COLOR_FEMALE));
            g2.fillRoundRect(centerX + 5, y, fW, barHeight, 8, 8);

            // Third Gender (Extra Offset)
            int tW = t1[i] * 15;
            g2.setPaint(new GradientPaint(centerX + fW + 10, y, PopulationApp.COLOR_OTHER, centerX + fW + 10 + tW, y, PopulationApp.COLOR_OTHER.darker()));
            g2.fillRoundRect(centerX + fW + 15, y, tW, barHeight, 8, 8);

            // Age Label
            g2.setColor(PopulationApp.COLOR_TEXT_DIM);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(ages[i], centerX - 40, y - 5);
        }

        drawStats(g2, m1, f1, t1, 50, getHeight() - 100);
    }

    private void drawComparisonPyramid(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        int startY = 150;
        int barHeight = 25;
        int spacing = 50;

        g2.setColor(PopulationApp.COLOR_TEXT);
        g2.setFont(PopulationApp.FONT_HEADER);
        g2.drawString(c1 + " (" + y1 + ")  VS  " + c2 + " (" + y2 + ")", 50, 70);

        // Left Side (Country 1)
        drawMiniPyramid(g2, m1, f1, t1, w/4, startY, barHeight, spacing, c1);
        // Right Side (Country 2)
        drawMiniPyramid(g2, m2, f2, t2, 3*w/4, startY, barHeight, spacing, c2);
    }

    private void drawMiniPyramid(Graphics2D g2, int[] m, int[] f, int[] t, int cx, int sy, int bh, int sp, String title) {
        for (int i = 0; i < m.length; i++) {
            int y = sy + (i * sp);
            
            int mW = m[i] * 10;
            g2.setColor(PopulationApp.COLOR_MALE);
            g2.fillRoundRect(cx - mW - 5, y, mW, bh, 5, 5);

            int fW = f[i] * 10;
            g2.setColor(PopulationApp.COLOR_FEMALE);
            g2.fillRoundRect(cx + 5, y, fW, bh, 5, 5);

            int tW = t[i] * 10;
            g2.setColor(PopulationApp.COLOR_OTHER);
            g2.fillRoundRect(cx + fW + 10, y, tW, bh, 5, 5);

            g2.setColor(PopulationApp.COLOR_TEXT_DIM);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(ages[i], cx - 20, y - 3);
        }
        drawStats(g2, m, f, t, cx - 100, getHeight() - 100);
    }

    private void drawLegend(Graphics2D g2) {
        int lx = getWidth() - 180;
        int ly = 100;
        
        g2.setColor(PopulationApp.COLOR_SURFACE);
        g2.fillRoundRect(lx - 10, ly - 30, 160, 120, 15, 15);
        g2.setColor(new Color(255,255,255,20));
        g2.drawRoundRect(lx - 10, ly - 30, 160, 120, 15, 15);

        g2.setColor(PopulationApp.COLOR_TEXT);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString("LEGEND", lx, ly - 10);

        drawLegendItem(g2, lx, ly + 10, PopulationApp.COLOR_MALE, "Male Population");
        drawLegendItem(g2, lx, ly + 35, PopulationApp.COLOR_FEMALE, "Female Population");
        drawLegendItem(g2, lx, ly + 60, PopulationApp.COLOR_OTHER, "Others / Non-binary");
    }

    private void drawLegendItem(Graphics2D g2, int x, int y, Color c, String text) {
        g2.setColor(c);
        g2.fillOval(x, y - 10, 12, 12);
        g2.setColor(PopulationApp.COLOR_TEXT_DIM);
        g2.setFont(PopulationApp.FONT_UI);
        g2.drawString(text, x + 20, y);
    }

    private void drawStats(Graphics2D g2, int[] m, int[] f, int[] t, int x, int y) {
        int totalM = Arrays.stream(m).sum();
        int totalF = Arrays.stream(f).sum();
        int totalT = Arrays.stream(t).sum();
        int grandTotal = totalM + totalF + totalT;

        g2.setColor(PopulationApp.COLOR_SURFACE);
        g2.fillRoundRect(x - 10, y - 20, 200, 100, 10, 10);
        
        g2.setColor(PopulationApp.COLOR_TEXT);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString("STATISTICAL SUMMARY", x, y);

        g2.setFont(PopulationApp.FONT_UI);
        g2.setColor(PopulationApp.COLOR_MALE);
        g2.drawString("M: " + totalM + " (" + (totalM * 100 / grandTotal) + "%)", x, y + 25);
        g2.setColor(PopulationApp.COLOR_FEMALE);
        g2.drawString("F: " + totalF + " (" + (totalF * 100 / grandTotal) + "%)", x, y + 45);
        g2.setColor(PopulationApp.COLOR_OTHER);
        g2.drawString("O: " + totalT + " (" + (totalT * 100 / grandTotal) + "%)", x, y + 65);
    }
}
