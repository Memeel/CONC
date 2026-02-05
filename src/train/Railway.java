package train;


/**
 * Représentation d'un circuit constitué d'éléments de voie ferrée : gare ou
 * section de voie
 * 
 * @author Fabien Dagnat <fabien.dagnat@imt-atlantique.fr>
 * @author Philippe Tanguy <philippe.tanguy@imt-atlantique.fr>
 */
public class Railway {
	public static int nbRalway = 0;
	private final Element[] elements;
	private int nbWaitingLR = 0;  
	private int nbWaitingRL = 0;
	private int nbRunningLR = 0;  
	private int nbRunningRL = 0;

	public Railway(Element[] elements) {
		nbRalway++;
		if (elements == null)
			throw new NullPointerException();
		checkRailway(elements);
		
		this.elements = elements;
		for (int i = 1; i < elements.length-1; i++) {
			elements[i].setRailway(this);
			((Section)elements[i]).nextElementLR = elements[i+1];
			((Section)elements[i]).nextElementRL = elements[i-1];
		}

		elements[0].setRailway(this);
		((Station)elements[0]).addAiguillage(elements[1]);

		elements[elements.length - 1].setRailway(this);
		((Station)elements[elements.length - 1]).addAiguillage(elements[elements.length - 2]);
		
	}

	private void checkRailway(Element[] elements) {
		if (elements.length < 2)
			throw new IllegalArgumentException("A railway must have at least two elements (a start and an end).");
		if (!(elements[0] instanceof Station))
			throw new IllegalArgumentException("The first element of the railway must be a Station.");
		if (!(elements[elements.length - 1] instanceof Station))
			throw new IllegalArgumentException("The last element of the railway must be a Station.");
		for (int i = 1; i < elements.length - 1; i++) {
			if (!(elements[i] instanceof Section))
				throw new IllegalArgumentException("The element " + i + " of the railway is not a Section.");
		}
	}

	public synchronized void addWaitingTrain(Direction d) {
		if (d == Direction.LR) {
			nbWaitingLR++;
		} else {
			nbWaitingRL++;
		}
	}

	public synchronized void removeWaitingTrain(Direction d) {
		if (d == Direction.LR) {
			nbWaitingLR--;
		} else {
			nbWaitingRL--;
		}
	}

	public synchronized int getNbWaitingTrains(Direction d) {
		if (d == Direction.LR) {
			return nbWaitingLR;
		} else {
			return nbWaitingRL;
		}
	}

	public synchronized void addRunningTrain(Direction d) {
		if (d == Direction.LR) {
			nbRunningLR++;
		} else {
			nbRunningRL++;
		}
	}

	public synchronized void removeRunningTrain(Direction d) {
		if (d == Direction.LR) {
			nbRunningLR--;
		} else {
			nbRunningRL--;
		}
	}

	public synchronized int getNbRunningTrains(Direction d) {
		if (d == Direction.LR) {
			return nbRunningLR;
		} else {
			return nbRunningRL;
		}
	}

	public synchronized int countTrainsInSections() {
		return elements[0].countRunningRecursive();
	}	

	@Override
	public String toString() {
		StringBuilder result = new StringBuilder();
		boolean first = true;
		for (Element e : this.elements) {
			if (first)
				first = false;
			else
				result.append("--");
			result.append(e);
		}
		return result.toString();
	}
}
