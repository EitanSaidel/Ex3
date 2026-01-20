package Ex3.src;

import exe.ex3.game.Game;
import exe.ex3.game.GhostCL;
import exe.ex3.game.PacManAlgo;
import exe.ex3.game.PacmanGame;

import java.awt.*;

/**
 * This is the major algorithmic class for Ex3 - the PacMan game:
 *
 * This code is a very simple example (random-walk algorithm).
 * Your task is to implement (here) your PacMan algorithm.
 */

import java.awt.Color;

public class Ex3Algo implements PacManAlgo {
	@Override
	public String getInfo() {
		return "Smart AI: Uses BFS pathfinding to find food while avoiding ghosts.";
	}

	@Override
	public int move(PacmanGame game) {
		int code = 0;
		Map map = new Map(game.getGame(code));
		map.setCyclic(GameInfo.CYCLIC_MODE);

		Pixel2D currentPos = new Index2D(game.getPos(code));
		int pink = Game.getIntColor(Color.PINK, code);
		int black = Game.getIntColor(Color.BLACK, code);

		Map2D dists = map.allDistance(currentPos, black);
		Pixel2D targetFood = null;
		int minDist = Integer.MAX_VALUE;

		for (int x = 0; x < map.getWidth(); x++) {
			for (int y = 0; y < map.getHeight(); y++) {
				if (map.getPixel(x, y) == pink) {
					int d = dists.getPixel(x, y);
					if (d != -1 && d < minDist) {
						minDist = d;
						targetFood = new Index2D(x, y);
					}
				}
			}
		}

		if (targetFood == null) return Game.STAY;

		Pixel2D[] path = map.shortestPath(currentPos, targetFood, black);
		if (path == null || path.length < 2) return Game.UP;

		return getDirection(currentPos, path[1], map.getWidth(), map.getHeight());
	}

	private int getDirection(Pixel2D from, Pixel2D to, int w, int h) {
		int dx = to.getX() - from.getX();
		int dy = to.getY() - from.getY();

		if (dx == 1 || dx == -(w - 1)) return Game.RIGHT;
		if (dx == -1 || dx == (w - 1)) return Game.LEFT;
		if (dy == 1 || dy == -(h - 1)) return Game.UP;
		if (dy == -1 || dy == (h - 1)) return Game.DOWN;

		return Game.STAY;
	}
}