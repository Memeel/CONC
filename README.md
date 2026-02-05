# Trains et circuits

## Auteurs

- MARBOEUF Kéwan
- NEHLIL Kamel
- WANG Mélina

## Exercice 1

### Question 1.1
Dans la réalisation d'un déplacement d'un train, les classes ont les rôles suivants :

- `Railway`: Cette classe représente l'entièreté du chemin de fer, il comprend tous les éléments, les stations, les sections de rails et les endroits où se trouvent les trains, il possède une méthode `toString` qui permet d’afficher l'état réel du réseau.
- `Element`: C’est la classe parent de `Section` et de `Station` qui sont les 2 types d'éléments de notre réseau. Dans une section il peut, ou non, y avoir un Train.
- `Section`: Une simple section de rail
- `Station`: Cette classe prend un entier en plus de son nom (`String`). Cet entier représente le nombre de train que peut accueillir la station simultanément.
- `Position`: La classe position permet de relier un train à un élément. Elle indique dans quelle `Direction` (droite ou gauche) il va et dans quel `Element` il se trouve. 
- `Train`: La classe `Train` est une classe qui permet de définir un train sur le réseau, il porte un nom et se trouve a une certaine `Position`.

### Question 1.2
Après ajout des méthodes, et attributs, nécessaires à la réalisation du déplacement d'un train, nous obtenons le diagramme de classe suivant : 

![Diagramme de classe après modification](doc/img/DiagrammeClasse.jpg)

## Exercice 2

### Question 2.2

D'après l'énoncé, l'invariant de sureté est défini par : 
- Les trains qui circulent dans le même sens ne se doublent pas : il faut garantir qu’il y a au
maximum un train dans une section 
- Si un train est en déplacement dans un sens, aucun autre train n’est en déplacement dans le sens contraire.

Les variables qui permettent d'exprimer l'invariant de sûreté de trains sont donc :
- Pour la première condition : `currentOccupancy` et `maxCapacity` avec `maxCapacity = 1` dans le cas d'une section  
- Pour la deuxième condition : `nbWaitingLR/RL` et `nbRunningLR/RL`

### Question 2.3

En termes de variables, on peut exprimer l'invariant de sûreté de la manière suivante :  
$$(0 <= currentOccupancy <= maxCapacity) ∧ ((nbRunningLR = 0) \lor (nbRunningRL = 0)) ∧ (dest.maxCapacity \ge nbRunning(d) + nbWaiting(d))$$

Avec $d \in \{LR, RL\}$ et $dest$ une `Station`

### Question 2.4

Comme actions "critiques", le train peut entrer ou sortir d'un élément (section ou gare). Ce sont ces actions qui ont un impact sur l'invariant de sûreté.

### Question 2.5

Ces actions doivent être ajoutées dans la classe `Element`, être appelées dans `Train` et synchronisées avec `Railway`.

### Question 2.6

Selon la méthode de construction d'une solution de synchronisation donnée plus haut, nous avons implémenté une méthode `canEnter(Direction d, Element from)` qui renvoie un booléen. Cette méthode centralise la vérification de l'invariant de sûreté avant qu'un train ne progresse sur le circuit.

## Exercice 3

### Question 3.1

On cherche à empêcher les sorties de gare si des trains dans l'autre sens sont sur la ligne. Pour cela, on introduit des compteurs globaux :
- `nbRunningLR / RL` : Nombre de trains actuellement dans des sections pour chaque direction
- `nbWaitingLR / RL` : Nombre de trains en attente en gare souhaitant partir dans une direction donnée

L'invariant de sûreté pour sortir d'une gare est :
- Absence de conflit (sens unique): Aucun train ne doit circuler dans le sens opposé sur l'ensemble des sections
- Garantie de place : La capacité de la gare de destination doit être suffisante pour accueillir tous les trains déjà en route ainsi que ceux qui attendent de partir dans la même direction 

### Question 3.2

En reprenant les variables définies précédemment, cette extension de l'invariant de sûreté (condition pour qu'un train puisse entrer dans la première section d'une ligne) s'exprime formellement ainsi :

$$(nbRunning(opposite) = 0) ∧ (maxCapacity(dest) >= countRunning() + nbWaiting(d))$$

Où :
- $nbRunning(opposite)$ est le compteur de trains en mouvement dans le sens inverse
- $maxCapacity(dest)$ est la capacité de la gare identifiée par la fonction récursive `getDestinationStation(d)`
- $countRunning()$ est le nombre total de trains actuellement sur les sections de la ligne (calculé via `countRunningRecursive()`)
- $nbWaiting(d)$ est le nombre de trains en attente dans la même direction

### Question 3.3

C'est `Railway` qui est responsable de ces variables car c'est cette classe qui a une vue d'ensemble du circuit.


## Exercice 4

### Question 4.1
Pour réaliser cela, nous avons décidé qu'il serait plus simple de garder un maximum de code déjà existant. Pour ce faire, nous avons décidé de conserver la structure d'un `Railway` comme étant une succession `Station1` --- `Section1` --- `Section2` ... --- `Station2`. L'idée est de simplement concaténer les `Railway` entre eux en faisant en sorte qu'ils puissent partager une station (cf. image ci-dessous).

![alt text](image.png)

Mais pour aller plus loin, nous avons permis de connecter une gare à un nombre plus grand de chemins et de faire des lignes plus complexes. Cela nous a forcés à revoir une bonne partie de notre programme.

Premièrement, il se trouve que le concept de droite et de gauche ne faisait plus sens dans le cas d'une gare qui aurait plusieurs destinations. Le principal changement a donc été de mettre une liste de prochaines destinations, ne laissant la droite et la gauche que pour les sections de ligne.

### Question 4.2 
Nous avons, dans une seconde partie, rencontré d'autres types de problèmes. En effet, dans le cas d'une gare accessible des deux côtés, si un train ne regarde que les trains qui sont sur sa ligne, il y aura un interblocage au niveau de la gare centrale.

Mathématiquement, s'il y a N places dans la `gare intermédiaire` et qu'il y a N+2 trains sur la ligne, il peut y avoir N trains bloqués dans la `gare centrale` tandis que 2 trains arrivent de chaque côté.

Nous avons donc réglé cela en nous assurant qu'un train ne puisse aller vers une gare que s'il y a moins de N trains au total (en comptant l'occupation actuelle et ceux en approche) qui se dirigent vers celle-ci.

