package train;

/**
 * Représentation d'une section de voie ferrée. C'est une sous-classe de la
 * classe {@link Element}.
 *
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 * @author Philippe Tanguy <philippe.tanguy@imt-atlantique.fr>
 */
public class Section extends Element {
    public Section(String name) {
        super(name, 1); // Capacité de 1 train max
    }

    @Override
    public boolean canEnter(Direction d, Element from) {
        // Vérifier la capacité de la section
        if (currentOccupancy >= getMaxCapacity()) {
            return false;
        }

        // Si le train vient d'une gare, vérifier la contrainte de non-croisement
        if (from instanceof Station) {
            Direction opposite = (d == Direction.LR) ? Direction.RL : Direction.LR;
            Station dest = getDestinationStation(d);

            // Vérifier s'il y a des trains en attente ou en cours dans la direction opposée
            if (railway.getNbRunningTrains(opposite) > 0) {
                return false;
            }

            // Vérifier la capacité de la gare de destination
            int totalExpected = railway.countTrainsInSections() + railway.getNbWaitingTrains(d);
            if (dest.getMaxCapacity() < totalExpected) {
                return false;
            }
        }
        return true; 
    }

    @Override
    public void enter(Direction d, Element from) throws InterruptedException {
        // Si le train vient d'une gare, gérer l'attente au niveau du circuit
        if (from instanceof Station) {
            synchronized(railway) {
                railway.addWaitingTrain(d);
                try {
                    while (!canEnter(d, from)) {
                        railway.wait();
                    }
                } finally {
                    railway.removeWaitingTrain(d);
                }
            }
        }

        // Entrée dans la section
        synchronized(this) {
            while (currentOccupancy >= getMaxCapacity()) {
                wait();
            }
            currentOccupancy++;
        }

        // Mettre à jour le nombre de trains en cours dans le circuit
        synchronized(railway) {
            railway.addRunningTrain(d);
            railway.notifyAll();
        }
    }

    @Override
    public void leave(Direction d) {
        synchronized(this) {
            currentOccupancy--;
            notifyAll();
        }
        synchronized(railway) {
            railway.removeRunningTrain(d);
            railway.notifyAll();
        }
    }
}