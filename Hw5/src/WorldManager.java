import tester.Tester; // The tester libra
import javalib.worldimages.*; // images, like RectangleImage or OverlayImages
import javalib.funworld.*; // the abstract World class and the big-bang library
import java.util.Random; // The random library;
import java.awt.Color; // general colors (as triples of red,green,blue values)
// and predefined colors (Red, Green, Yellow, Blue, Black, White)

//represents a World program for a group of tasks
class TaskWorld extends World {
  Fish player;
  ILoFish fishGroup;
  Random rand;

  // For testing normal game states
  TaskWorld(Fish player, ILoFish g) {
    this(player, g, new Random());
  }

  // For testing randomness
  TaskWorld(Fish player, ILoFish g, Random rand) {
    this.player = player;
    this.fishGroup = g;
    this.rand = rand;
  }

  /*Fields
   * ... this.player ... -- Fish
   * ... this.fishGroup ... -- ILoFish
   * ... this.rand ... -- int
   * Methods
   * ... this.worldEnds() ... -- WorldEnd
   * ... this.makeScene() ... -- WorldScene
   * ... this.makeAFinalScene() ... -- WorldScene
   * ... this.onKeyEvent() ... -- World
   * ... this.onTick() ... -- World
   * */

  // Decides when to end the game
  public WorldEnd worldEnds() {
    if (this.player.removal()) {
      return new WorldEnd(true, this.makeAFinalScene());
    }
    else {
      return new WorldEnd(false, this.makeScene());
    }
  }

  // renders the state of this TaskWorld
  public WorldScene makeScene() {
    WorldScene ws = new WorldScene(600, 400);
    return this.player.placeImage(this.fishGroup.placeGroup(
        ws.placeImageXY(new RectangleImage(600, 400, "Solid", new Color(24, 160, 217)), 300, 200)));
  }

  // Shows the end scene, depending on if they won or lost
  public WorldScene makeAFinalScene() {
    WorldScene ws = new WorldScene(600, 400);
    ws = ws.placeImageXY(new RectangleImage(600, 400, "Solid", new Color(24, 160, 217)), 300, 200);
    if (this.player.hasWon()) {
      return ws.placeImageXY(
          new TextImage("You Won! You managed to become the largest fish in the pond!", 20,
              Color.white),
          300, 200);
    }
    else {
      return ws.placeImageXY(new TextImage(
          "You Lost... However, You did manage to get a score of " + this.player.score(), 20,
          Color.white), 300, 200);
    }
  }

  // handles key events for this TaskWorld
  public World onKeyEvent(String key) {
    if (key.equals("left")) {
      return new TaskWorld(this.player.moveX(-1), this.fishGroup, this.rand);
    }
    else if (key.equals("right")) {
      return new TaskWorld(this.player.moveX(1), this.fishGroup, this.rand);
    }

    if (key.equals("up")) {
      return new TaskWorld(this.player.moveY(-1), this.fishGroup, this.rand);
    }
    else if (key.equals("down")) {
      return new TaskWorld(this.player.moveY(1), this.fishGroup, this.rand);
    }
    else {
      return this;
    }
  }

  // Runs the World
  public World onTick() {
    int constant = this.player.difficulty();
    int rand = this.rand.nextInt();
    if (Math.abs(rand % constant) <= 3) {
      return new TaskWorld(this.fishGroup.canEat(this.player),
          this.fishGroup.spawnFish(this.rand.nextInt(10000000), constant).eatingList(player)
              .moveX(constant).moveY(constant));
    }
    else {
      return new TaskWorld(this.fishGroup.canEat(this.player),
          this.fishGroup.eatingList(player).moveX(constant).moveY(constant));
    }
  }

}

// Represents Examples of Worlds and tests for those worlds
class ExamplesWorld {
  Fish player = new Fish(300, 300, 10, 10, 4, 0, Color.magenta, true, true, false);
  Fish winner = new Fish(50, 50, 10, 10, 17, 0, Color.magenta, true, true, true);
  Fish loser = new Fish(300, 300, 10, 10, -4, 0, Color.magenta, true, true, false);

  ILoFish mt = new MtLoFish();
  ILoFish random = new ConsLoFish(
      new Fish(0, 254, 4, 1, 5, 0, new Color(58, 66, 70), false, false, false), this.mt);

  Random rand = new Random(6);
  Random rand2 = new Random(803);

  TaskWorld tw = new TaskWorld(this.player, this.mt);
  TaskWorld winWorld = new TaskWorld(this.winner, this.mt);
  TaskWorld loseWorld = new TaskWorld(this.loser, this.mt);
  TaskWorld randomCheck = new TaskWorld(this.player, this.mt, this.rand);
  TaskWorld randomCheck2 = new TaskWorld(this.player, this.mt, this.rand2);
  WorldScene ws = new WorldScene(600, 400);

  boolean testMakeScene(Tester t) {
    return t.checkExpect(tw.makeScene(), this.player.placeImage(
        ws.placeImageXY(new RectangleImage(600, 400, "Solid", new Color(24, 160, 217)), 300, 200)));
  }

  boolean testWorldEnds(Tester t) {
    return t.checkExpect(tw.worldEnds(), new WorldEnd(false, tw.makeScene()))
        && t.checkExpect(winWorld.worldEnds(), new WorldEnd(true, winWorld.makeAFinalScene()))
        && t.checkExpect(loseWorld.worldEnds(), new WorldEnd(true, loseWorld.makeAFinalScene()));
  }

  boolean testMakeAFinalScene(Tester t) {
    return t.checkExpect(winWorld.makeAFinalScene(), ws
        .placeImageXY(new RectangleImage(600, 400, "Solid", new Color(24, 160, 217)), 300, 200)
        .placeImageXY(new TextImage("You Won! You managed to become the largest fish in the pond!",
            20, Color.white), 300, 200))

        && t.checkExpect(loseWorld.makeAFinalScene(), ws
            .placeImageXY(new RectangleImage(600, 400, "Solid", new Color(24, 160, 217)), 300, 200)
            .placeImageXY(new TextImage("You Lost... However, You did manage to get a score of 0",
                20, Color.white), 300, 200));
  }

  boolean testOnKeyEvent(Tester t) {
    return t.checkExpect(randomCheck.onKeyEvent("left"),
        new TaskWorld(this.player.moveX(-1), this.mt, rand))
        && t.checkExpect(randomCheck.onKeyEvent("right"),
            new TaskWorld(this.player.moveX(1), this.mt, rand))
        && t.checkExpect(randomCheck.onKeyEvent("up"),
            new TaskWorld(this.player.moveY(-1), this.mt, rand))
        && t.checkExpect(randomCheck.onKeyEvent("down"),
            new TaskWorld(this.player.moveY(1), this.mt, rand))
        && t.checkExpect(randomCheck.onKeyEvent("@"), this.randomCheck);
  }

  boolean testOnTick(Tester t) {
    return t.checkExpect(this.randomCheck.onTick(), this.randomCheck)
        && t.checkExpect(this.randomCheck2.onTick(), new TaskWorld(this.player, this.random));
  }
}