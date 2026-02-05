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
    
    // Nouveau : Stockage des capacités
    private final Map<String, Integer> stationCapacities = new HashMap<>();

    public RailwayVisualizer(List<Train> trains) {
        this.trains = trains;
        this.setPreferredSize(new Dimension(800, 600));
        this.setBackground(Color.WHITE);

        // --- CALCULE DU TRIANGLE PARFAIT ---
        // Sommets du triangle
        Point pA = new Point(150, 500); // Bas Gauche
        Point pH = new Point(650, 500); // Bas Droite
        Point pG = new Point(400, 100); // Haut Centre

        // 1. Ligne du bas (A vers H)
        positions.put("GareA", pA);
        positions.put("AB",    interpolate(pA, pH, 0.25));
        positions.put("BC",    interpolate(pA, pH, 0.50));
        positions.put("CD",    interpolate(pA, pH, 0.75));
        positions.put("GareH", pH);
        
        // 2. Ligne de droite (H vers G)
        positions.put("DE",    interpolate(pH, pG, 0.25));
        positions.put("EF",    interpolate(pH, pG, 0.50));
        positions.put("FG",    interpolate(pH, pG, 0.75));
        positions.put("GareG", pG);

        // 3. Ligne de gauche (G vers A)
        positions.put("GH",    interpolate(pG, pA, 0.25));
        positions.put("HI",    interpolate(pG, pA, 0.50));
        positions.put("IA",    interpolate(pG, pA, 0.75));

        // Définition des lignes à tracer
        lines.add(new String[]{"GareA", "AB", "BC", "CD", "GareH"});
        lines.add(new String[]{"GareH", "DE", "EF", "FG", "GareG"});
        lines.add(new String[]{"GareG", "GH", "HI", "IA", "GareA"});
    }
    
    // Méthode utilitaire pour trouver un point à X% entre deux autres
    private Point interpolate(Point p1, Point p2, double ratio) {
        int x = (int) (p1.x + (p2.x - p1.x) * ratio);
        int y = (int) (p1.y + (p2.y - p1.y) * ratio);
        return new Point(x, y);
    }
    
    // Méthode pour enregistrer la capacité d'une gare
    public void setStationCapacity(String stationName, int capacity) {
        stationCapacities.put(stationName, capacity);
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
                // GARE
                g2.setColor(Color.BLACK);
                g2.fillRect(p.x - 12, p.y - 12, 24, 24);
                
                // Texte : Nom + Capacité
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                String label = name;
                if (stationCapacities.containsKey(name)) {
                    label += " [Cap:" + stationCapacities.get(name) + "]";
                }

                // Positionnement intelligent du texte pour ne pas chevaucher
                int yOffset = 0;
                int xOffset = -30;
                if (p.y < 200) yOffset = -20;       // Sommet (GareG) -> Texte au-dessus
                else if (p.x < 200) xOffset = -80;  // Gauche (GareA) -> Texte à gauche
                else xOffset = 20;                  // Droite (GareH) -> Texte à droite
                
                // Petit ajustement spécifique pour GareA et H pour être sous le carré
                if (p.y > 400) { yOffset = 35; xOffset = -30; }

                g2.drawString(label, p.x + xOffset, p.y + yOffset);
                
            } else {
                // SECTION
                g2.setColor(Color.DARK_GRAY);
                g2.fillOval(p.x - 4, p.y - 4, 8, 8);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                
                // Décalage du texte des sections pour être lisible
                int yOff = (p.y > 400) ? -10 : -10; // Par défaut au dessus
                if (p.y < 400 && p.x > 400) { yOff = 20; } // Sur la pente descendante, texte en dessous
                
                g2.drawString(name, p.x - 10, p.y + yOff);
            }
        }
    }

    private void drawLegend(Graphics2D g2) {
        // (Même code que précédemment pour la légende)
        int startX = 20; int startY = 20;
        int boxWidth = 150; int boxHeight = 25 + (trains.size() * 20);
        g2.setColor(new Color(240, 240, 240, 200));
        g2.fillRect(startX, startY, boxWidth, boxHeight);
        g2.setColor(Color.BLACK);
        g2.drawRect(startX, startY, boxWidth, boxHeight);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("Légende Trains :", startX + 10, startY + 20);

        Color[] colors = {Color.BLUE, Color.RED, new Color(0, 150, 0), Color.ORANGE, Color.MAGENTA};
        int i = 0;
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        for (Train t : trains) {
            Color c = colors[i % colors.length];
            int yPos = startY + 40 + (i * 20);
            g2.setColor(c);
            g2.fillOval(startX + 10, yPos - 10, 10, 10);
            g2.setColor(Color.BLACK);
            String trainName = t.toString().split("\\[")[1].split("\\]")[0];
            g2.drawString(trainName, startX + 30, yPos);
            i++;
        }
    }

    private void drawTrains(Graphics2D g2) {
        // (Même code que précédemment)
        Color[] colors = {Color.BLUE, Color.RED, new Color(0, 150, 0), Color.ORANGE, Color.MAGENTA};
        int i = 0;
        for (Train t : trains) {
            String locationName = getTrainLocationName(t);
            if (positions.containsKey(locationName)) {
                Point p = positions.get(locationName);
                g2.setColor(colors[i % colors.length]);
                g2.fillOval(p.x - 8, p.y - 8, 16, 16);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(p.x - 8, p.y - 8, 16, 16);
            }
            i++;
        }
    }
    
    private String getTrainLocationName(Train t) {
        try {
            String s = t.toString();
            int start = s.indexOf(" is on ") + 7;
            String pos = s.substring(start);
            return pos.split("\\[")[0];
        } catch (Exception e) { return ""; }
    }
}