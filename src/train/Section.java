package train;

/**
 * Représentation d'une section de voie ferrée. C'est une sous-classe de la
 * classe {@link Element}.
 *
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 * @author Philippe Tanguy <philippe.tanguy@imt-atlantique.fr>
 */
public class Section extends Element {

    public Element nextElementLR;
    public Element nextElementRL;


    public Station getDestinationStation(Direction d) {
        int dir = (d == Direction.LR) ? 0 : 1;
        Element next = this.getNextElement(dir);
        //if (next == null) return null;
        //if (next instanceof Station) return (Station) next;
        return next.getDestinationStation(d);
    }


    public Section(String name) {
        super(name, 1); // Capacité de 1 train max
    }

    @Override
    public boolean canEnter(Direction d, Element from) {
        // Vérifier la capacité de la section elle-même
        if (currentOccupancy >= getMaxCapacity()) {
            return false;
        }

        // Si on vient d'une gare, on vérifie la voie unique et la destination
        if (from instanceof Station) {
            Direction opposite = (d == Direction.LR) ? Direction.RL : Direction.LR;
            Station dest = getDestinationStation(d);

            // 1. Sécurité anti-collision (Est-ce que quelqu'un vient en face ?)
            if (railway.getNbRunningTrains(opposite) > 0) {
                return false;
            }

            // 2. Sécurité anti-bouchon (Est-ce qu'il y a de la place à l'arrivée ?)
            // On regarde l'occupation ACTUELLE de la gare + les trains qui roulent déjà vers elle.
            // Note : currentOccupancy est accessible car Section hérite de Element (protected)
            if (dest.getTotalExpected() >= dest.getMaxCapacity()) {
                return false;
            }
        }
        return true; 
    }

    @Override
    public void enter(int d, Element from) throws InterruptedException {
        if (from instanceof Station) {
            if (from == nextElementRL) {
                // On vient de l'élément de GAUCHE (nextElementRL), donc on va vers la DROITE (LR = 0)
                d = 0; 
            } else if (from == nextElementLR) {
                // On vient de l'élément de DROITE (nextElementLR), donc on va vers la GAUCHE (RL = 1)
                d = 1;
            }
        }
        Direction direction = (d == 0) ? Direction.LR : Direction.RL;

        // 1. On ne verrouille la ligne GLOBALE que si on vient d'une GARE (Début de ligne)
        if (from instanceof Station) {
            synchronized(railway) {
                railway.addWaitingTrain(direction);
                try {
                    while (!canEnter(direction, from)) {
                        railway.wait();
                    }
                } finally {
                    railway.removeWaitingTrain(direction);
                }

                Station dest = getDestinationStation(direction);
                dest.reserveArrival();
                
                // On prend le jeton global
                railway.addRunningTrain(direction);
                railway.notifyAll();
            }
        }

        // 2. Entrée physique sur la section (Verrou local)
        synchronized(this) {
            while (currentOccupancy >= getMaxCapacity()) {
                wait();
            }
            currentOccupancy++;
        }
    }

    @Override
    public void leave(int d) {
        Direction direction = (d == 0) ? Direction.LR : Direction.RL;

        // 1. Sortie physique de la section (Verrou local)
        synchronized(this) {
            currentOccupancy--;
            notifyAll();
        }

        // 2. On ne libère la ligne GLOBALE que si la prochaine étape est une GARE (Fin de ligne)
        if (getNextElement(d) instanceof Station) {
            synchronized(railway) {
                railway.removeRunningTrain(direction);
                railway.notifyAll();
            }
        }
    }


    public Element getNextElement(int d) {
        if (d == 0) { // d == 0 pour LR
            return nextElementLR;
        } else { // d == 1 pour RL
            return nextElementRL;
        }
    }

    public int countRunningRecursive() {
        int count = currentOccupancy; //(this instanceof Section) ? currentOccupancy : 0;
        //if (nextElementLR == null) return count;
        return count + nextElementLR.countRunningRecursive();
    }
}