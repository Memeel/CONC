package train;

import java.util.ArrayList;

/**
 * Représentation d'une gare. C'est une sous-classe de la classe {@link Element}.
 * Une gare est caractérisée par un nom et un nombre de quais (donc de trains
 * qu'elle est susceptible d'accueillir à un instant donné).
 * 
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 * @author Philippe Tanguy <philippe.tanguy@imt-atlantique.fr>
 */

public class Station extends Element {

    private int max_directions = 0;
    //private int aiguillage_nb = 0; // tell which direction is the train
    private ArrayList<Element> aiguillage = new ArrayList<Element>();


    private int incoming = 0; // Nombre de trains sur les sections adjacentes qui arrivent ici

    public synchronized void reserveArrival() {
        incoming++;
    }

    public synchronized void cancelArrival() {
        incoming--;
    }

    public synchronized int getTotalExpected() {
        return currentOccupancy + incoming;
    }

    @Override
    public Element getNextElement(int d) {
        return aiguillage.get(d);
    }

    @Override
    public int countRunningRecursive() {
        return currentOccupancy;
    }

    @Override
    public Station getDestinationStation(Direction d) {
        return this;
    }

    public void addAiguillage(Element e) {
        aiguillage.add(e);
        max_directions++;
    }

    public int getMaxDirections() {
        return max_directions;
    }

    public Station(String name, int size) {
        super(name, size); 
        if (size <= 0) throw new NullPointerException();
    }

    @Override
    public boolean canEnter(Direction d, Element from) {
        // Vérifier la capacité de la gare
        return currentOccupancy < getMaxCapacity();
    }

    @Override
    public void enter(int d, Element from) throws InterruptedException {
        Direction direction = (d == 0) ? Direction.LR : Direction.RL;
        synchronized(this) {
            while (!canEnter(direction, from)) {
                wait();
            }
            if (from instanceof Section) {
                incoming--;
            }
            currentOccupancy++;
        }
    }

    @Override
    public void leave(int d) {
        synchronized(this) {
            currentOccupancy--;
            notifyAll();
        }
    }
}


