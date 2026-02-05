package train;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFrame;

public class Main {
    // Change ce nombre pour tester avec 5, 10, 20 trains !
    private static final int NB_TRAINS = 6; 

    public static void main(String[] args) {
        // --- 1. Création du Réseau (Inchangé) ---
        Station A = new Station("GareA", 3);
        Station D = new Station("GareH", 3);
        Station G = new Station("GareG", 3);
        
        Section AB = new Section("AB");
        Section BC = new Section("BC");
        Section CD = new Section("CD");
        Section DE = new Section("DE");
        Section EF = new Section("EF");
        Section FG = new Section("FG");
        Section GH = new Section("GH");
        Section HI = new Section("HI");
        Section IA = new Section("IA");
        
        Railway r1 = new Railway(new Element[] { A, AB, BC, CD, D });
        Railway r2 = new Railway(new Element[] { D, DE , EF, FG, G });
        Railway r3 = new Railway(new Element[] { G, GH , HI, IA, A });

        System.out.println("The railway 1 is: \t" + r1);
        System.out.println("The railway 2 is: \t" + r2);
        System.out.println("The railway 3 is: \t" + r3);
        System.out.println("--------------------------------------------------");

        // --- 2. Création Dynamique des Trains ---
        List<Train> trainList = new ArrayList<>();
        
        // Positions de départ possibles
        Position posGareA = new Position(A, 1); 
        Position posGareH = new Position(D, 1);

        try {
            for (int i = 0; i < NB_TRAINS; i++) {
                String nom;
                Position depart;

                // On alterne les départs pour répartir la charge
                if (i % 2 == 0) {
                    nom = "TGV_" + (i + 1);
                    depart = posGareA;
                } else {
                    nom = "Fret_" + (i + 1);
                    depart = posGareH;
                }
                
                // On crée le train et on l'ajoute à la liste
                Train t = new Train(nom, depart);
                trainList.add(t);
            }

            // --- 3. Visualisation ---
            JFrame frame = new JFrame("Railway Simulation (" + NB_TRAINS + " trains)");
            RailwayVisualizer visualizer = new RailwayVisualizer(trainList);
            
            visualizer.setStationCapacity(A.getName(), A.getMaxCapacity());
            visualizer.setStationCapacity(D.getName(), D.getMaxCapacity());
            visualizer.setStationCapacity(G.getName(), G.getMaxCapacity());
            
            frame.add(visualizer);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);

            // Thread d'actualisation de l'image
            new Thread(() -> {
                while (true) {
                    visualizer.repaint();
                    try { Thread.sleep(40); } catch (InterruptedException e) {}
                }
            }).start();

            // --- 4. Lancement des Threads ---
            System.out.println("Lancement des " + NB_TRAINS + " trains...");
            for (Train t : trainList) {
                new Thread(t).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}