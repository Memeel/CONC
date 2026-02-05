package train;

import java.util.Arrays;

import javax.swing.JFrame;

/**
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 */

public class Main {
    public static void main(String[] args) {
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
        
        Railway r = new Railway(new Element[] { A, AB, BC, CD, D });
        Railway r2 = new Railway(new Element[] { D, DE , EF, FG, G });
        Railway r3 = new Railway(new Element[] { G, GH , HI, IA, A });

        System.out.println("The railway 1 is:");
        System.out.println("\t" + r);
        System.out.println("--------------------------------------------------");
        System.out.println("The railway 2 is:");
        System.out.println("\t" + r2);
        System.out.println("--------------------------------------------------");
        System.out.println("The railway 3 is:");
        System.out.println("\t" + r3);
        System.out.println("--------------------------------------------------");


        Position p = new Position(A, 0); // for now I way out of the station
        Position p2 = new Position(D, 0); // for now I way out of the station

        try {
            Train t1 = new Train("TGV_1", p);
            Train t2 = new Train("TER_2", p);
            Train t3 = new Train("Fret_3", p2);

            // --- AJOUT VISUALISATION ---
            JFrame frame = new JFrame("Railway Simulation");
            RailwayVisualizer visualizer = new RailwayVisualizer(Arrays.asList(t1, t2, t3));
            visualizer.setStationCapacity(A.getName(), A.getMaxCapacity()); // GareA
            visualizer.setStationCapacity(D.getName(), D.getMaxCapacity()); // GareH
            visualizer.setStationCapacity(G.getName(), G.getMaxCapacity()); // GareG
            frame.add(visualizer);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);

            // Thread d'actualisation de l'image (25 FPS)
            new Thread(() -> {
                while (true) {
                    visualizer.repaint();
                    try { Thread.sleep(40); } catch (InterruptedException e) {}
                }
            }).start();
            // ---------------------------

            System.out.println("Lancement des trains...");
            new Thread(t1).start();
            new Thread(t2).start();
            new Thread(t3).start();

        } catch (Exception e) { e.printStackTrace(); }
    }
}