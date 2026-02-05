package train;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class RailwayVisualizer extends JPanel {
    private final List<Train> trains;
    private final Map<String, Point> positions = new HashMap<>();
    private final List<String[]> lines = new ArrayList<>();
    private final Map<String, Integer> stationCapacities = new HashMap<>();

    public RailwayVisualizer(List<Train> trains) {
        this.trains = trains;
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.WHITE);

        // --- Configuration du Triangle (Inchangé) ---
        Point pA = new Point(150, 500); 
        Point pH = new Point(650, 500); 
        Point pG = new Point(400, 100); 

        // Ligne A -> H
        positions.put("GareA", pA);
        positions.put("AB",    interpolate(pA, pH, 0.25));
        positions.put("BC",    interpolate(pA, pH, 0.50));
        positions.put("CD",    interpolate(pA, pH, 0.75));
        positions.put("GareH", pH);
        
        // Ligne H -> G
        positions.put("DE",    interpolate(pH, pG, 0.25));
        positions.put("EF",    interpolate(pH, pG, 0.50));
        positions.put("FG",    interpolate(pH, pG, 0.75));
        positions.put("GareG", pG);

        // Ligne G -> A
        positions.put("GH",    interpolate(pG, pA, 0.25));
        positions.put("HI",    interpolate(pG, pA, 0.50));
        positions.put("IA",    interpolate(pG, pA, 0.75));

        lines.add(new String[]{"GareA", "AB", "BC", "CD", "GareH"});
        lines.add(new String[]{"GareH", "DE", "EF", "FG", "GareG"});
        lines.add(new String[]{"GareG", "GH", "HI", "IA", "GareA"});
    }
    
    private Point interpolate(Point p1, Point p2, double ratio) {
        int x = (int) (p1.x + (p2.x - p1.x) * ratio);
        int y = (int) (p1.y + (p2.y - p1.y) * ratio);
        return new Point(x, y);
    }
    
    public void setStationCapacity(String stationName, int capacity) {
        stationCapacities.put(stationName, capacity);
    }

    // --- Génération de couleur dynamique ---
    // Permet d'avoir une couleur unique par train quel que soit le nombre
    private Color getTrainColor(int index) {
        // HSB (Hue, Saturation, Brightness)
        // On divise le cercle chromatique par le nombre de trains
        float hue = (float) index / trains.size();
        return Color.getHSBColor(hue, 0.9f, 0.9f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawTracks(g2);
        drawStationsAndSections(g2);
        drawLegend(g2);
        drawTrains(g2);
    }

    private void drawTracks(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        for (String[] line : lines) {
            for (int i = 0; i < line.length - 1; i++) {
                Point p1 = positions.get(line[i]);
                Point p2 = positions.get(line[i+1]);
                if (p1 != null && p2 != null) g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
    }

    private void drawStationsAndSections(Graphics2D g2) {
        for (Map.Entry<String, Point> entry : positions.entrySet()) {
            String name = entry.getKey();
            Point p = entry.getValue();

            if (name.startsWith("Gare")) {
                g2.setColor(Color.BLACK);
                g2.fillRect(p.x - 12, p.y - 12, 24, 24);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                String label = name;
                if (stationCapacities.containsKey(name)) {
                    label += " [" + stationCapacities.get(name) + "]";
                }
                int yOffset = 0; int xOffset = -30;
                if (p.y < 200) yOffset = -20;
                else if (p.x < 200) xOffset = -80;
                else xOffset = 20;
                if (p.y > 400) { yOffset = 35; xOffset = -30; }
                g2.drawString(label, p.x + xOffset, p.y + yOffset);
            } else {
                g2.setColor(Color.DARK_GRAY);
                g2.fillOval(p.x - 4, p.y - 4, 8, 8);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                int yOff = (p.y > 400) ? -10 : -10;
                if (p.y < 400 && p.x > 400) { yOff = 20; }
                g2.drawString(name, p.x - 10, p.y + yOff);
            }
        }
    }

    private void drawLegend(Graphics2D g2) {
        int startX = 20; int startY = 20;
        int boxWidth = 150; 
        int boxHeight = 25 + (Math.min(trains.size(), 15) * 20); // Limite visuelle si trop de trains

        g2.setColor(new Color(240, 240, 240, 200));
        g2.fillRect(startX, startY, boxWidth, boxHeight);
        g2.setColor(Color.BLACK);
        g2.drawRect(startX, startY, boxWidth, boxHeight);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("Légende :", startX + 10, startY + 20);

        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // On n'affiche que les 15 premiers dans la légende pour ne pas déborder
        int limit = Math.min(trains.size(), 15);
        for (int i = 0; i < limit; i++) {
            Train t = trains.get(i);
            Color c = getTrainColor(i);
            int yPos = startY + 40 + (i * 20);
            
            g2.setColor(c);
            g2.fillOval(startX + 10, yPos - 10, 10, 10);
            g2.setColor(Color.BLACK);
            
            String trainName = getTrainNameSimple(t);
            g2.drawString(trainName, startX + 30, yPos);
        }
        if (trains.size() > 15) {
            g2.drawString("... et " + (trains.size() - 15) + " autres", startX + 30, startY + 40 + (15 * 20));
        }
    }

    private void drawTrains(Graphics2D g2) {
        for (int i = 0; i < trains.size(); i++) {
            Train t = trains.get(i);
            String locationName = getTrainLocationName(t);
            
            if (positions.containsKey(locationName)) {
                Point p = positions.get(locationName);
                
                // Utilisation de la couleur dynamique
                g2.setColor(getTrainColor(i));
                g2.fillOval(p.x - 8, p.y - 8, 16, 16);
                
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(p.x - 8, p.y - 8, 16, 16);
            }
        }
    }
    
    // Extraction propre du nom
    private String getTrainNameSimple(Train t) {
        try {
            return t.toString().split("\\[")[1].split("\\]")[0];
        } catch (Exception e) { return "Train"; }
    }

    // Extraction propre de la position
    private String getTrainLocationName(Train t) {
        try {
            String s = t.toString();
            int start = s.indexOf(" is on ") + 7;
            String pos = s.substring(start);
            return pos.split("\\[")[0];
        } catch (Exception e) { return ""; }
    }
}