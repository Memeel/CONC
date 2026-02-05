package train;

import java.util.Random;

/**
 * Représentation d'un train. Un train est caractérisé par deux valeurs :
 * <ol>
 *   <li>
 *     Son nom pour l'affichage.
 *   </li>
 *   <li>
 *     La position qu'il occupe dans le circuit (un élément avec une direction) : classe {@link Position}.
 *   </li>
 * </ol>
 * 
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 * @author Mayte segarra <mt.segarra@imt-atlantique.fr>
 * Test if the first element of a train is a station
 * @author Philippe Tanguy <philippe.tanguy@imt-atlantique.fr>
 * @version 0.3
 */
public class Train implements Runnable {
	private final String name;
	private Position pos;
    private boolean hasTurned = true;

	public Train(String name, Position p) throws BadPositionForTrainException {
        if (name == null || p == null) 
			throw new NullPointerException();
        if (!(p.getPos() instanceof Station)) 
			throw new BadPositionForTrainException(name);
        
        this.name = name;
        this.pos = p.clone();
        
        try {
            this.pos.getPos().enter(this.pos.getDirection(), null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

	public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                move();
                // Simulation du temps de trajet (entre 0.5 et 1.5 sec)
                Thread.sleep(500 + new Random().nextInt(1000));
            }
        } catch (InterruptedException e) {
            System.out.println("Train " + name + " arrêté.");
        }
    }

	private void move() throws InterruptedException {
        Element currentElement = pos.getPos();
        int currentDir = pos.getDirection();
        
        
        if (currentElement instanceof Station) {
            if (hasTurned) {
                hasTurned = false;
            }else {
                int newDir = (int)(Math.random() * ((Station)currentElement).getMaxDirections()); // Randomly choose a new direction 
                this.pos = new Position(currentElement, newDir);
                System.out.println(">>> " + name + " fait demi-tour à " + currentElement);
                currentDir = newDir;
                hasTurned = true;
                return;
            }
        }
        
        
        Element nextElement = currentElement.getNextElement(currentDir);

        System.out.println(name + " attend pour entrer sur " + nextElement);
        
        nextElement.enter(currentDir, currentElement);
        
        System.out.println(name + " avance : " + currentElement + " -> " + nextElement);
        currentElement.leave(currentDir);

        if (nextElement instanceof Section) {
            Section section = (Section) nextElement;
            if (section.nextElementRL == currentElement) {
                // We came from the "Left" side, so we must move "Left-to-Right" (0)
                currentDir = 0;
            } else if (section.nextElementLR == currentElement) {
                // We came from the "Right" side, so we must move "Right-to-Left" (1)
                currentDir = 1;
            }
        }


        this.pos = new Position(nextElement, currentDir);
        
    }

	@Override
	public String toString() {
		StringBuilder result = new StringBuilder("Train[");
		result.append(this.name);
		result.append("]");
		result.append(" is on ");
		result.append(this.pos);
		return result.toString();
	}
}
