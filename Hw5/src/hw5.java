import tester.*; // The tester library
import javalib.worldimages.*; // images, like RectangleImage or OverlayImages
import javalib.funworld.*; // the abstract World class and the big-bang library
import java.awt.Color; // general colors (as triples of red,green,blue values)
// and predefined colors (Red, Green, Yellow, Blue, Black, White)

// To represent an individual fish
class Fish {
  int x; // x-pos
  int y; // y-pos
  int dx; // x-velocity
  int dy; // y-velocity
  int size; // size of fish
  int subSize; // EXP to next size-level
  Color color; // color of fish
  boolean facingRight; // Whether or not the fish is facing right, aka direction
  boolean isPlayer; // Helps identify the player fish
  boolean hasWon; // Identifies if the player fish has won.

  // If I were allowed mutations, I could initalise subSize as 0 and haswon as
  // false. unfortunately not though.
  Fish(int x, int y, int dx, int dy, int size, int subSize, Color color, boolean facingRight,
      boolean isPlayer, boolean hasWon) {
    this.x = x;
    this.y = y;
    this.dx = dx;
    this.dy = dy;
    this.size = size;
    this.subSize = subSize;
    this.color = color;
    this.facingRight = facingRight;
    this.isPlayer = isPlayer;
    this.hasWon = hasWon;
  }

  /* Parameters
   * ... this.x ... -- int
   * ... this.y ... -- int
   * ... this.dx ... -- int
   * ... this.dy ... -- int
   * ... this.size ... -- int
   * ... this.subSize ... -- int
   * ... this.color ... -- Color
   * ... this.facingRight ... -- boolean
   * ... this.isPlauer ... -- boolean
   * ... this.hasWon ... -- booleans
   * Methods
   * ... this.draw() ... -- WorldImage
   * ... this.placeImage(WorldScene) ... -- WorldScene
   * ... this.changeDir(int) ... -- int
   * ... this.moveX(int) ... -- Fish
   * ... this.moveY(int) ... -- Fish
   * ... this.eatingAttempt(Fish) ... -- Fish
   * ... this.canBeEaten(Fish) ... -- boolean
   * ... this.eatingPlayer() ... -- Fish
   * ... this.removal() ... -- int
   * ... this.hasWon() ... -- boolean
   * ... this.difficulty() ... -- int
   * ... this.score() ... -- int
   * ... this.sizeIncrease(Fish) ... -- Fish
   * */

  //draw the fish
  WorldImage draw() {
    WorldImage bg = new EllipseImage(7 * size, 6 * size, "solid", this.color);

    if (this.facingRight) {

      bg = new OverlayImage(new TriangleImage(new Posn(0, 0), new Posn(3 * size, -3 * size),
          new Posn(3 * size, 3 * size), OutlineMode.SOLID, this.color).movePinhole(-4 * size, 0),
          bg);
    }
    else {
      bg = new OverlayImage(new TriangleImage(new Posn(0, 0), new Posn(-3 * size, -3 * size),
          new Posn(-3 * size, 3 * size), OutlineMode.SOLID, this.color).movePinhole(4 * size, 0),
          bg);

    }
    bg = new OverlayImage(new TextImage(Integer.toString(this.size), Color.white), bg);
    return bg;
  }

  // Makes the fish individual fishes as well as the scoreboard, which needs to go
  // above the fish.
  WorldScene placeImage(WorldScene ws) {
    WorldImage bg = new RectangleImage(600, 75, "solid", Color.blue);
    bg = new OverlayOffsetImage(new TextImage("Score: " + this.score(), Color.white), 250, 0, bg);
    bg = new OverlayOffsetImage(new TextImage(
        "To next Level: " + this.subSize + " / " + this.size * this.size,
        Color.white), 150, 0, bg);
    return ws.placeImageXY(this.draw(), this.x, this.y).placeImageXY(bg, 300, 365);
  }

  // Randomises the direction of the fish based on the seed
  int changeDir(int seed) {
    boolean dir = this.facingRight;
    if (seed % 100 <= 1) {
      dir = !dir;
    }
    if (dir) {
      return -1;
    }
    else {
      return 1;
    }
  }

  // Controls moving in the x-axis
  Fish moveX(int dir) {
    boolean direction = this.facingRight;
    if (dir < 0) {
      direction = true;
    }
    else {
      direction = false;
    }
    int x = this.x + (this.dx * dir);
    if (x >= 600) {
      return new Fish(0, this.y, this.dx, this.dy, this.size, this.subSize, this.color, direction,
          this.isPlayer, this.hasWon);
    }
    else if (x <= 0) {
      return new Fish(600, this.y, this.dx, this.dy, this.size, this.subSize, this.color,
          direction, this.isPlayer, this.hasWon);
    }
    else {
      return new Fish(x, this.y, this.dx, this.dy, this.size, this.subSize, this.color, direction,
          this.isPlayer, this.hasWon);
    }
  }

  //Controls moving in the y-axis
  Fish moveY(int dir) {
    int y = this.y + (this.dy * dir);
    if (y <= 3 * this.size) {
      y = 3 * this.size;
    }
    else if (y > 326 - (3 * this.size)) {
      y = 326 - (3 * this.size);
    }
    return new Fish(this.x, y, this.dx, this.dy, this.size, this.subSize, this.color,
        this.facingRight, this.isPlayer, this.hasWon);
  }

  // fish attempts to eat this
  Fish eatingAttempt(Fish fish) {
    /* Fields
     * ... this.x ... -- int
     * ... this.y ... -- int
     * ... this.dx ... -- int
     * ... this.dy ... -- int
     * ... this.size ... -- int
     * ... this.subsize ... -- int
     * ... this.color ... -- Color
     * ... this.facingRight ... -- boolean
     * ... this.isPlauer ... -- boolean
     * ... this.hasWon ... -- booleans
     * Methods
     * ... this.draw() ... -- WorldImage
     * ... this.placeImage(WorldScene) ... -- WorldScene
     * ... this.changeDir(int) ... -- int
     * ... this.moveX(int) ... -- Fish
     * ... this.moveY(int) ... -- Fish
     * ... this.eatingAttempt(Fish) ... -- Fish
     * ... this.canBeEaten(Fish) ... -- boolean
     * ... this.eatingPlayer() ... -- Fish
     * ... this.removal() ... -- int
     * ... this.hasWon() ... -- boolean
     * ... this.difficulty() ... -- int
     * ... this.score() ... -- int
     * ... this.sizeIncrease(Fish) ... -- Fish
     * Methods on Fields
     * Methods on Parameters
     * ... fish.draw() ... -- WorldImage
     * ... fish.placeImage(WorldScene) ... -- WorldScene
     * ... fish.changeDir(int) ... -- int
     * ... fish.moveX(int) ... -- Fish
     * ... fish.moveY(int) ... -- Fish
     * ... fish.eatingAttempt(Fish) ... -- Fish
     * ... fish.canBeEaten(Fish) ... -- boolean
     * ... fish.eatingPlayer() ... -- Fish
     * ... fish.removal() ... -- int
     * ... fish.hasWon() ... -- boolean
     * ... fish.difficulty() ... -- int
     * ... fish.score() ... -- int
     * ... fish.sizeIncrease(Fish) ... -- Fish
     * */
    if (this.canBeEaten(fish)) {
      return new Fish(this.x, this.y, 0, 0, this.size * -1, this.subSize, Color.red,
          this.facingRight, this.isPlayer, this.hasWon);
    }
    else {
      return this;
    }
  }

  // Checks if a fish can be eaten by another fish (fish attempts to eat this)
  boolean canBeEaten(Fish fish) {
    /* Fields
     * ... this.x ... -- int
     * ... this.y ... -- int
     * ... this.dx ... -- int
     * ... this.dy ... -- int
     * ... this.size ... -- int
     * ... this.subsize ... -- int
     * ... this.color ... -- Color
     * ... this.facingRight ... -- boolean
     * ... this.isPlauer ... -- boolean
     * ... this.hasWon ... -- booleans
     * Methods
     * ... this.draw() ... -- WorldImage
     * ... this.placeImage(WorldScene) ... -- WorldScene
     * ... this.changeDir(int) ... -- int
     * ... this.moveX(int) ... -- Fish
     * ... this.moveY(int) ... -- Fish
     * ... this.eatingAttempt(Fish) ... -- Fish
     * ... this.canBeEaten(Fish) ... -- boolean
     * ... this.eatingPlayer() ... -- Fish
     * ... this.removal() ... -- int
     * ... this.hasWon() ... -- boolean
     * ... this.difficulty() ... -- int
     * ... this.score() ... -- int
     * ... this.sizeIncrease(Fish) ... -- Fish
     * Methods on Fields
     * Methods on Parameters
     * ... fish.draw() ... -- WorldImage
     * ... fish.placeImage(WorldScene) ... -- WorldScene
     * ... fish.changeDir(int) ... -- int
     * ... fish.moveX(int) ... -- Fish
     * ... fish.moveY(int) ... -- Fish
     * ... fish.eatingAttempt(Fish) ... -- Fish
     * ... fish.canBeEaten(Fish) ... -- boolean
     * ... fish.eatingPlayer() ... -- Fish
     * ... fish.removal() ... -- int
     * ... fish.hasWon() ... -- boolean
     * ... fish.difficulty() ... -- int
     * ... fish.score() ... -- int
     * ... fish.sizeIncrease(Fish) ... -- Fish
     * */
    return (this.size <= fish.size)
        && (this.x <= fish.x + (5 * fish.size) && this.x >= fish.x - (5 * fish.size))
        && (this.y <= fish.y + (4 * fish.size) && this.y >= fish.y - (4 * fish.size));
  }

  // kills the player
  Fish eatingPlayer() {
    return new Fish(this.x, this.y, 0, 0, this.size * -1, this.subSize, this.color,
        this.facingRight, this.isPlayer, this.hasWon);
  }

  // Checks if the player is either dead or has won the game
  boolean removal() {
    return (this.size <= 0) || this.hasWon();
  }

  // returns a winning fish if the fish has won the game.
  boolean hasWon() {
    return this.size >= 17;
  }

  // Increases the difficulty of the game based on the size of the player
  int difficulty() {
    if (this.size <= 5) {
      return 5;
    }
    else if (this.size <= 10) {
      return 10;
    }
    else {
      return 15;
    }
  }

  // Gives the score of the player
  int score() {
    return (this.size * this.size) + this.subSize - 16;
  }

  // Increases the player size if they have accumulated enough EXP(fish eaten)
  public Fish sizeIncrease(Fish fish) {
    /* Fields
     * ... this.x ... -- int
     * ... this.y ... -- int
     * ... this.dx ... -- int
     * ... this.dy ... -- int
     * ... this.size ... -- int
     * ... this.subsize ... -- int
     * ... this.color ... -- Color
     * ... this.facingRight ... -- boolean
     * ... this.isPlauer ... -- boolean
     * ... this.hasWon ... -- booleans
     * Methods
     * ... this.draw() ... -- WorldImage
     * ... this.placeImage(WorldScene) ... -- WorldScene
     * ... this.changeDir(int) ... -- int
     * ... this.moveX(int) ... -- Fish
     * ... this.moveY(int) ... -- Fish
     * ... this.eatingAttempt(Fish) ... -- Fish
     * ... this.canBeEaten(Fish) ... -- boolean
     * ... this.eatingPlayer() ... -- Fish
     * ... this.removal() ... -- int
     * ... this.hasWon() ... -- boolean
     * ... this.difficulty() ... -- int
     * ... this.score() ... -- int
     * ... this.sizeIncrease(Fish) ... -- Fish
     * Methods on Fields
     * Methods on Parameters
     * ... fish.draw() ... -- WorldImage
     * ... fish.placeImage(WorldScene) ... -- WorldScene
     * ... fish.changeDir(int) ... -- int
     * ... fish.moveX(int) ... -- Fish
     * ... fish.moveY(int) ... -- Fish
     * ... fish.eatingAttempt(Fish) ... -- Fish
     * ... fish.canBeEaten(Fish) ... -- boolean
     * ... fish.eatingPlayer() ... -- Fish
     * ... fish.removal() ... -- int
     * ... fish.hasWon() ... -- boolean
     * ... fish.difficulty() ... -- int
     * ... fish.score() ... -- int
     * ... fish.sizeIncrease(Fish) ... -- Fish
     * */
    if (this.subSize + fish.size >= this.size * this.size) {
      return new Fish(this.x, this.y, this.dx, this.dy, this.size + 1,
          this.subSize + fish.size - (this.size * this.size), this.color, this.facingRight,
          this.isPlayer, this.hasWon);
    }
    else {
      return new Fish(this.x, this.y, this.dx, this.dy, this.size, this.subSize + fish.size,
          this.color, this.facingRight, this.isPlayer, this.hasWon);
    }
  }
}

// Represents a List of Fish
interface ILoFish {

  // Cycles through the group to place all the background fish
  public WorldScene placeGroup(WorldScene ws);

  // Cycles through the group to move each fish in the x-direction
  public ILoFish moveX(int seed);

  // Cycles through the group to move each fish in the y-direction
  public ILoFish moveY(int seed);

  // Randomly creates new fish using a seed and a difficulty based on player size.
  public ILoFish spawnFish(int seed, int cons);

  // Checks if any fish were eaten
  public ILoFish eatingList(Fish fish);

  // Handles player's effects for eating / being eaten by a fish
  public Fish canEat(Fish player);
}

// Represents an Empty list of Fish
class MtLoFish implements ILoFish {
  MtLoFish() {
  }

  /* Fields
   * Methods
   * ... this.placeGroup(WorldScene) ... -- WorldScene
   * ... this.moveX(int) ... -- ILoFish
   * ... this.moveY(int) ... -- ILoFish
   * ... this.spawnFish(int, int) ... -- ILoFish
   * ... this.eatingList(Fish) ... -- ILoFish
   * ... this.canEat(Fish) ... -- Fish
   * Methods on Fields
   * */
  // Cycles through the group to place all the background fish
  @Override
  public WorldScene placeGroup(WorldScene ws) {
    return ws;
  }

  // Cycles through the group to move each fish in the x-direction
  @Override
  public ILoFish moveX(int seed) {
    return new MtLoFish();
  }

  // Cycles through the group to move each fish in the y-direction
  @Override
  public ILoFish moveY(int seed) {
    return new MtLoFish();
  }

  // Randomly creates new fish using a seed and a difficulty based on player size.
  @Override
  public ILoFish spawnFish(int seed, int cons) {
    int x;
    boolean facingRight;

    int size = seed % cons + 1;

    if (seed % 2 >= 1) {
      x = 1;
      facingRight = true;
    }
    else {
      x = 600;
      facingRight = false;
    }

    return new ConsLoFish(
        new Fish(x, seed % 275 + 25, ((cons * 4) / (size + ((seed % 2 - 1) * (seed % 2)))),
            cons / size, size, 0, new Color(seed), facingRight, false, false),
        new MtLoFish());
  }

  // Checks if any fish were eaten
  @Override
  public ILoFish eatingList(Fish fish) {
    /* Fields
     * Methods
     * ... this.placeGroup(WorldScene) ... -- WorldScene
     * ... this.moveX(int) ... -- ILoFish
     * ... this.moveY(int) ... -- ILoFish
     * ... this.spawnFish(int, int) ... -- ILoFish
     * ... this.eatingList(Fish) ... -- ILoFish
     * ... this.canEat(Fish) ... -- Fish
     * Methods on Fields
     * Methods on Parameters
     * ... fish.draw() ... -- WorldImage
     * ... fish.placeImage(WorldScene) ... -- WorldScene
     * ... fish.changeDir(int) ... -- int
     * ... fish.moveX(int) ... -- Fish
     * ... fish.moveY(int) ... -- Fish
     * ... fish.eatingAttempt(Fish) ... -- Fish
     * ... fish.canBeEaten(Fish) ... -- boolean
     * ... fish.eatingPlayer() ... -- Fish
     * ... fish.removal() ... -- int
     * ... fish.hasWon() ... -- boolean
     * ... fish.difficulty() ... -- int
     * ... fish.score() ... -- int
     * ... fish.sizeIncrease(Fish) ... -- Fish
     * */
    return this;
  }

  // Handles player's effects for eating / being eaten by a fish
  @Override
  public Fish canEat(Fish player) {
    /* Fields
     * Methods
     * ... this.placeGroup(WorldScene) ... -- WorldScene
     * ... this.moveX(int) ... -- ILoFish
     * ... this.moveY(int) ... -- ILoFish
     * ... this.spawnFish(int, int) ... -- ILoFish
     * ... this.eatingList(Fish) ... -- ILoFish
     * ... this.canEat(Fish) ... -- Fish
     * Methods on Fields
     * Methods on Parameters
     * ... fish.draw() ... -- WorldImage
     * ... fish.placeImage(WorldScene) ... -- WorldScene
     * ... fish.changeDir(int) ... -- int
     * ... fish.moveX(int) ... -- Fish
     * ... fish.moveY(int) ... -- Fish
     * ... fish.eatingAttempt(Fish) ... -- Fish
     * ... fish.canBeEaten(Fish) ... -- boolean
     * ... fish.eatingPlayer() ... -- Fish
     * ... fish.removal() ... -- int
     * ... fish.hasWon() ... -- boolean
     * ... fish.difficulty() ... -- int
     * ... fish.score() ... -- int
     * ... fish.sizeIncrease(Fish) ... -- Fish
     * */
    return player;
  }

}

//Represents a Non-empty List of Fish
class ConsLoFish implements ILoFish {
  Fish first; // First item in the list
  ILoFish rest; // Rest of the list

  ConsLoFish(Fish first, ILoFish rest) {
    this.first = first;
    this.rest = rest;
  }
  /* Fields
   * ... this.first ... -- Fish
   * ... this.rest ... -- ILoFish
   * Methods
   * ... this.placeGroup(WorldScene) ... -- WorldScene
   * ... this.moveX(int) ... -- ILoFish
   * ... this.moveY(int) ... -- ILoFish
   * ... this.spawnFish(int, int) ... -- ILoFish
   * ... this.eatingList(Fish) ... -- ILoFish
   * ... this.canEat(Fish) ... -- Fish
   * Methods on Fields
   * ... first.draw() ... -- WorldImage
   * ... first.placeImage(WorldScene) ... -- WorldScene
   * ... first.changeDir(int) ... -- int
   * ... first.moveX(int) ... -- Fish
   * ... first.moveY(int) ... -- Fish
   * ... first.eatingAttempt(Fish) ... -- Fish
   * ... first.canBeEaten(Fish) ... -- boolean
   * ... first.eatingPlayer() ... -- Fish
   * ... first.removal() ... -- int
   * ... first.hasWon() ... -- boolean
   * ... first.difficulty() ... -- int
   * ... first.score() ... -- int
   * ... first.sizeIncrease(Fish) ... -- Fish
   * */

  // Cycles through the group to place all the background fish
  @Override
  public WorldScene placeGroup(WorldScene ws) {
    return this.rest.placeGroup(this.first.placeImage(ws));
  }

  // Cycles through the group to move each fish in the x-direction
  @Override
  public ILoFish moveX(int seed) {
    return new ConsLoFish(this.first.moveX(this.first.changeDir(seed)),
        this.rest.moveX(seed + 2));
  }

  // Cycles through the group to move each fish in the y-direction
  @Override
  public ILoFish moveY(int seed) {
    if (seed % 5 >= 3) {
      return new ConsLoFish(this.first.moveY(1), this.rest.moveY(seed / 2));
    }
    else if (seed % 3 >= 1) {
      return new ConsLoFish(this.first.moveY(0), this.rest.moveY(seed * 3 + 1));
    }
    else {
      return new ConsLoFish(this.first.moveY(-1), this.rest.moveY(seed * 2 - 1));
    }
  }

  // Randomly creates new fish using a seed and a difficulty based on player size.
  @Override
  public ILoFish spawnFish(int seed, int cons) {
    int x;
    boolean facingRight;
    int size = seed % cons + 2;

    if (seed % 2 == 1) {
      x = 1;
      facingRight = true;
    }
    else {
      x = 600;
      facingRight = false;
    }

    return new ConsLoFish(new Fish(x, seed % 275 + 25, cons * 4 / size, cons * 3 / size, size, 0,
        new Color(seed), facingRight, false, false), this);

  }

  // Checks if any fish were eaten
  @Override
  public ILoFish eatingList(Fish player) {
    /* Fields
     * ... this.first ... -- Fish
     * ... this.rest ... -- ILoFish
     * Methods
     * ... this.placeGroup(WorldScene) ... -- WorldScene
     * ... this.moveX(int) ... -- ILoFish
     * ... this.moveY(int) ... -- ILoFish
     * ... this.spawnFish(int, int) ... -- ILoFish
     * ... this.eatingList(Fish) ... -- ILoFish
     * ... this.canEat(Fish) ... -- Fish
     * Methods on Fields
     * ... first.draw() ... -- WorldImage
     * ... first.placeImage(WorldScene) ... -- WorldScene
     * ... first.changeDir(int) ... -- int
     * ... first.moveX(int) ... -- Fish
     * ... first.moveY(int) ... -- Fish
     * ... first.eatingAttempt(Fish) ... -- Fish
     * ... first.canBeEaten(Fish) ... -- boolean
     * ... first.eatingPlayer() ... -- Fish
     * ... first.removal() ... -- int
     * ... first.hasWon() ... -- boolean
     * ... first.difficulty() ... -- int
     * ... first.score() ... -- int
     * ... first.sizeIncrease(Fish) ... -- Fish
     * Methods on Parameters
     * ... player.draw() ... -- WorldImage
     * ... player.placeImage(WorldScene) ... -- WorldScene
     * ... player.changeDir(int) ... -- int
     * ... player.moveX(int) ... -- Fish
     * ... player.moveY(int) ... -- Fish
     * ... player.eatingAttempt(Fish) ... -- Fish
     * ... player.canBeEaten(Fish) ... -- boolean
     * ... player.eatingPlayer() ... -- Fish
     * ... player.removal() ... -- int
     * ... player.hasWon() ... -- boolean
     * ... player.difficulty() ... -- int
     * ... player.score() ... -- int
     * ... player.sizeIncrease(Fish) ... -- Fish
     * */
    if (this.first.eatingAttempt(player).removal()) {
      return this.rest;
    }
    else {
      return new ConsLoFish(this.first, this.rest.eatingList(player));
    }
  }

  // Handles player's effects for eating / being eaten by a fish
  @Override
  public Fish canEat(Fish player) {
    /* Fields
     * ... this.first ... -- Fish
     * ... this.rest ... -- ILoFish
     * Methods
     * ... this.placeGroup(WorldScene) ... -- WorldScene
     * ... this.moveX(int) ... -- ILoFish
     * ... this.moveY(int) ... -- ILoFish
     * ... this.spawnFish(int, int) ... -- ILoFish
     * ... this.eatingList(Fish) ... -- ILoFish
     * ... this.canEat(Fish) ... -- Fish
     * Methods on Fields
     * ... first.draw() ... -- WorldImage
     * ... first.placeImage(WorldScene) ... -- WorldScene
     * ... first.changeDir(int) ... -- int
     * ... first.moveX(int) ... -- Fish
     * ... first.moveY(int) ... -- Fish
     * ... first.eatingAttempt(Fish) ... -- Fish
     * ... first.canBeEaten(Fish) ... -- boolean
     * ... first.eatingPlayer() ... -- Fish
     * ... first.removal() ... -- int
     * ... first.hasWon() ... -- boolean
     * ... first.difficulty() ... -- int
     * ... first.score() ... -- int
     * ... first.sizeIncrease(Fish) ... -- Fish
     * Methods on Parameters
     * ... player.draw() ... -- WorldImage
     * ... player.placeImage(WorldScene) ... -- WorldScene
     * ... player.changeDir(int) ... -- int
     * ... player.moveX(int) ... -- Fish
     * ... player.moveY(int) ... -- Fish
     * ... player.eatingAttempt(Fish) ... -- Fish
     * ... player.canBeEaten(Fish) ... -- boolean
     * ... player.eatingPlayer() ... -- Fish
     * ... player.removal() ... -- int
     * ... player.hasWon() ... -- boolean
     * ... player.difficulty() ... -- int
     * ... player.score() ... -- int
     * ... player.sizeIncrease(Fish) ... -- Fish
     * */
    if (this.first.canBeEaten(player)) {
      return player.sizeIncrease(this.first);
    }
    else if (player.canBeEaten(this.first)) {
      return player.eatingPlayer();
    }
    else {
      return this.rest.canEat(player);
    }
  }

}

// Represents examples and tests for singular and lists of fish.
class ExamplesFish {
  Fish player = new Fish(300, 300, 10, 10, 4, 0, Color.magenta, true, true, false);

  Fish red = new Fish(100, 70, 85, 10, 2, 0, Color.red, true, false, false);
  Fish blue = new Fish(30, 50, 10, 0, 4, 0, Color.blue, false, false, false);
  Fish green = new Fish(100, 20, 20, 0, 5, 0, Color.green, true, false, false);
  Fish yellow = new Fish(30, 50, 85, 10, 4, 0, Color.yellow, true, false, false);
  Fish black = new Fish(100, 20, 85, 10, 4, 0, Color.black, true, false, false);

  Fish loser = new Fish(50, 50, 10, 10, -4, 0, Color.magenta, true, true, false);
  Fish almostWinner = new Fish(50, 50, 10, 10, 17, 0, Color.magenta, true, true, false);
  Fish winner = new Fish(50, 50, 10, 10, 17, 0, Color.magenta, true, true, true);

  Fish subSize = new Fish(300, 300, 10, 10, 4, 14, Color.magenta, true, true, false);

  ILoFish mt = new MtLoFish();
  ILoFish rgb = new ConsLoFish(this.blue,
      new ConsLoFish(this.red, new ConsLoFish(this.green, new MtLoFish())));

  WorldScene ws = new WorldScene(600, 400);

  boolean testDraw(Tester t) {
    return t
        .checkExpect(this.red.draw(),
            new OverlayImage(new TextImage("2", Color.white),
                new OverlayImage(new TriangleImage(new Posn(0, 0), new Posn(3 * 2, -3 * 2),
                    new Posn(3 * 2, 3 * 2), OutlineMode.SOLID, Color.red).movePinhole(-4 * 2, 0),
                    new EllipseImage(7 * 2, 6 * 2, "solid", Color.red))))
        && t.checkExpect(this.player.draw(),
            new OverlayImage(new TextImage("4", Color.white), new OverlayImage(
                new TriangleImage(new Posn(0, 0), new Posn(3 * 4, -3 * 4), new Posn(3 * 4, 3 * 4),
                    OutlineMode.SOLID, Color.magenta).movePinhole(-4 * 4, 0),
                new EllipseImage(7 * 4, 6 * 4, "solid", Color.magenta))))
        && t.checkExpect(this.blue.draw(),
            new OverlayImage(new TextImage("4", Color.white),
                new OverlayImage(new TriangleImage(new Posn(0, 0), new Posn(-3 * 4, -3 * 4),
                    new Posn(-3 * 4, 3 * 4), OutlineMode.SOLID, Color.blue).movePinhole(4 * 4, 0),
                    new EllipseImage(7 * 4, 6 * 4, "solid", Color.blue))));
  }

  boolean testPlaceImage(Tester t) {
    return t.checkExpect(this.red.placeImage(ws),
        ws.placeImageXY(this.red.draw(), 100, 70)
            .placeImageXY(new OverlayOffsetImage(
                new TextImage("To next Level: " + 0 + " / " + 2 * 2, Color.white), 150, 0,
                new OverlayOffsetImage(new TextImage("Score: " + this.red.score(), Color.white),
                    250, 0, new RectangleImage(600, 75, "solid", Color.blue))),
                300, 365))
        && t.checkExpect(this.player.placeImage(ws),
            ws.placeImageXY(this.player.draw(), 300, 300).placeImageXY(new OverlayOffsetImage(
                new TextImage("To next Level: " + 0 + " / " + 4 * 4, Color.white), 150, 0,
                new OverlayOffsetImage(new TextImage("Score: " + this.blue.score(), Color.white),
                    250, 0, new RectangleImage(600, 75, "solid", Color.blue))),
                300, 365))
        && t.checkExpect(this.blue.placeImage(ws),
            ws.placeImageXY(this.blue.draw(), 30, 50).placeImageXY(new OverlayOffsetImage(
                new TextImage("To next Level: " + 0 + " / " + 4 * 4, Color.white), 150, 0,
                new OverlayOffsetImage(new TextImage("Score: " + this.blue.score(), Color.white),
                    250, 0, new RectangleImage(600, 75, "solid", Color.blue))),
                300, 365));
  }

  boolean testChangeDir(Tester t) {
    return t.checkExpect(this.red.changeDir(7), -1)
        && t.checkExpect(this.red.changeDir(1), 1)
        && t.checkExpect(this.blue.changeDir(7), 1);
  }

  boolean testMoveX(Tester t) {
    return t.checkExpect(this.red.moveX(-1),
        new Fish(15, 70, 85, 10, 2, 0, Color.red, true, false, false))
        && t.checkExpect(this.red.moveX(1),
            new Fish(185, 70, 85, 10, 2, 0, Color.red, false, false, false))
        && t.checkExpect(this.blue.moveX(-1),
            new Fish(20, 50, 10, 0, 4, 0, Color.blue, true, false, false));
  }

  boolean testMoveY(Tester t) {
    return t.checkExpect(this.red.moveY(-1),
        new Fish(100, 60, 85, 10, 2, 0, Color.red, true, false, false))
        && t.checkExpect(this.red.moveY(1),
            new Fish(100, 80, 85, 10, 2, 0, Color.red, true, false, false))
        && t.checkExpect(this.blue.moveY(-1),
            new Fish(30, 50, 10, 0, 4, 0, Color.blue, false, false, false));
  }

  boolean testEatingAttempt(Tester t) {
    return t.checkExpect(this.blue.eatingAttempt(this.yellow), new Fish(30, 50, 0, 0, -4, 0,
        Color.red, false, false,false))
        && t.checkExpect(this.blue.eatingAttempt(this.red), this.blue)
        && t.checkExpect(this.yellow.eatingAttempt(blue), new Fish(30, 50, 0, 0, -4, 0, Color.red,
            true, false,false));
  }

  boolean testCanBeEaten(Tester t) {
    return t.checkExpect(this.blue.canBeEaten(this.yellow), true)
        && t.checkExpect(this.blue.canBeEaten(this.red), false)
        && t.checkExpect(this.yellow.canBeEaten(blue), true);
  }

  boolean testEatingPlayer(Tester t) {
    return t.checkExpect(this.blue.eatingPlayer(), new Fish(30, 50, 0, 0, -4,
        0, Color.blue, false, false, false))
        && t.checkExpect(this.red.eatingPlayer(), new Fish(100, 70, 0, 0, -2,
            0, Color.red, true, false, false))
        && t.checkExpect(this.player.eatingPlayer(), new Fish(300, 300, 0, 0,
            -4, 0, Color.magenta, true, true, false));
  }

  boolean testRemoval(Tester t) {
    return t.checkExpect(this.almostWinner.removal(), true)
        && t.checkExpect(this.loser.removal(), true)
        && t.checkExpect(this.yellow.removal(), false);
  }

  boolean testHasWon(Tester t) {
    return t.checkExpect(this.almostWinner.hasWon(), true)
        && t.checkExpect(this.loser.hasWon(), false)
        && t.checkExpect(this.winner.hasWon(), true);
  }

  boolean difficulty(Tester t) {
    return t.checkExpect(this.almostWinner.difficulty(), 10)
        && t.checkExpect(this.player.difficulty(), 6)
        && t.checkExpect(this.red.difficulty(), 3);
  }

  boolean score(Tester t) {
    return t.checkExpect(this.almostWinner.score(), 17 * 17 - 16)
        && t.checkExpect(this.player.score(), 0)
        && t.checkExpect(this.subSize.score(), 14);
  }

  boolean testSizeIncrease(Tester t) {
    return t.checkExpect(this.blue.sizeIncrease(this.yellow), new Fish(30, 50, 10, 0, 4, 4,
        Color.blue, false, false,false))
        && t.checkExpect(this.blue.sizeIncrease(this.red), new Fish(30, 50, 10, 0, 4, 2,
            Color.blue, false, false,false))
        && t.checkExpect(this.subSize.sizeIncrease(blue), new Fish(300, 300, 10, 10, 5, 2,
            Color.magenta, true, true,false));
  }

  boolean testGroupMoveX(Tester t) {
    return t.checkExpect(this.mt.moveX(0), this.mt)
        && t.checkExpect(this.rgb.moveX(100),
            new ConsLoFish(new Fish(20, 50, 10, 0, 4, 0, Color.blue, true, false, false),
                new ConsLoFish(new Fish(15, 70, 85, 10, 2, 0, Color.red, true, false, false),
                    new ConsLoFish(new Fish(80, 20, 20, 0, 5, 0, Color.green, true, false, false),
                        this.mt))));
  }

  boolean testGroupMoveY(Tester t) {
    return t.checkExpect(this.mt.moveY(0), this.mt)
        && t.checkExpect(this.rgb.moveY(84),
            new ConsLoFish(new Fish(30, 50, 10, 0, 4, 0, Color.blue, false, false, false),
                new ConsLoFish(new Fish(100, 60, 85, 10, 2, 0, Color.red, true, false, false),
                    new ConsLoFish(new Fish(100, 20, 20, 0, 5, 0, Color.green, true, false, false),
                        this.mt))));
  }

  boolean testGroupSpawnFish(Tester t) {
    return t.checkExpect(this.mt.spawnFish(0, 3), new ConsLoFish(new Fish(600, 25, 12, 3, 1, 0,
        new Color(0), false, false, false), this.mt))
        && t.checkExpect(this.rgb.spawnFish(100,3), new ConsLoFish(new Fish(600, 125, 4, 3, 3, 0,
            new Color(100), false, false, false),  this.rgb))
        && t.checkExpect(this.rgb.spawnFish(1000,10), new ConsLoFish(
            new Fish(600, 200, 20, 15, 2, 0, new Color(1000),false, false, false),  this.rgb));
  }

  boolean testGroupEatingList(Tester t) {
    return t.checkExpect(this.mt.eatingList(this.player), this.mt)
        && t.checkExpect(this.rgb.eatingList(this.player), this.rgb)
        && t.checkExpect(this.rgb.eatingList(this.yellow),
        new ConsLoFish(this.red, new ConsLoFish(this.green, this.mt)));
  }

  boolean testGroupCanEat(Tester t) {
    return t.checkExpect(this.mt.canEat(this.player), this.player)
        && t.checkExpect(this.rgb.canEat(this.player), this.player)
        && t.checkExpect(this.rgb.canEat(this.yellow), this.yellow.sizeIncrease(this.blue))
        && t.checkExpect(this.rgb.canEat(this.black), this.black.eatingPlayer());
  }

  //calls big bang to launch the task manager
  boolean testBigBang(Tester t) {
    TaskWorld world = new TaskWorld(this.player, new MtLoFish());
    int worldWidth = 600;
    int worldHeight = 400;
    double tickRate = .1;
    return world.bigBang(worldWidth, worldHeight, tickRate);
  }
}

class frenzy {
  public static void main(String[] args) {
    Fish player = new Fish(300, 300, 10, 10, 4, 0, Color.magenta, true, true, false);
    TaskWorld world = new TaskWorld(player, new MtLoFish());
    int worldWidth = 600;
    int worldHeight = 400;
    double tickRate = .1;
    world.bigBang(worldWidth, worldHeight, tickRate);
  }
}