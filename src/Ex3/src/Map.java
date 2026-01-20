package Ex3.src;

/**
 * This class represents a 2D map as a "screen" or a raster matrix or maze over integers.
 * @author boaz.benmoshe
 *
 */

import java.util.LinkedList;
import java.util.Queue;

public class Map implements Map2D {
	private int[][] _map;
	private boolean _cyclicFlag = true; //

	public Map(int w, int h, int v) { init(w, h, v); }
	public Map(int[][] data) { init(data); }

	@Override
	public void init(int w, int h, int v) {
		_map = new int[w][h];
		for (int i = 0; i < w; i++)
			for (int j = 0; j < h; j++) _map[i][j] = v;
	}

	@Override
	public void init(int[][] arr) {
		if (arr == null || arr.length == 0) throw new RuntimeException("Invalid array");
		_map = new int[arr.length][arr[0].length];
		for (int i = 0; i < arr.length; i++)
			System.arraycopy(arr[i], 0, _map[i], 0, arr[0].length); //
	}

	@Override public int[][] getMap() { return _map; }
	@Override public int getWidth() { return _map.length; }
	@Override public int getHeight() { return _map[0].length; }
	@Override public int getPixel(int x, int y) { return _map[x][y]; }
	@Override public int getPixel(Pixel2D p) { return getPixel(p.getX(), p.getY()); }
	@Override public void setPixel(int x, int y, int v) { _map[x][y] = v; }
	@Override public void setPixel(Pixel2D p, int v) { setPixel(p.getX(), p.getY(), v); }

	@Override public boolean isInside(Pixel2D p) {
		return p != null && p.getX() >= 0 && p.getX() < getWidth() && p.getY() >= 0 && p.getY() < getHeight();
	}

	@Override public boolean isCyclic() { return _cyclicFlag; }
	@Override public void setCyclic(boolean cy) { _cyclicFlag = cy; }

	@Override
	public Map2D allDistance(Pixel2D start, int obsColor) {
		Map res = new Map(getWidth(), getHeight(), -1);
		if (!isInside(start) || getPixel(start) == obsColor) return res;

		java.util.Queue<Pixel2D> q = new java.util.LinkedList<>();
		q.add(start);
		res.setPixel(start, 0);

		while (!q.isEmpty()) {
			Pixel2D curr = q.poll();
			int d = res.getPixel(curr);
			int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

			for (int[] dir : dirs) {
				int nx = curr.getX() + dir[0];
				int ny = curr.getY() + dir[1];

				if (isCyclic()) {
					nx = (nx + getWidth()) % getWidth();
					ny = (ny + getHeight()) % getHeight();
				}

				Index2D next = new Index2D(nx, ny);
				if (isInside(next) && res.getPixel(next) == -1 && getPixel(next) != obsColor) {
					res.setPixel(next, d + 1);
					q.add(next);
				}
			}
		}
		return res;
	}
	@Override
	public Pixel2D[] shortestPath(Pixel2D p1, Pixel2D p2, int obsColor) {
		Map2D dists = allDistance(p1, obsColor);
		int d = dists.getPixel(p2);
		if (d == -1) return null;
		Pixel2D[] path = new Pixel2D[d + 1];
		path[d] = p2;
		Pixel2D curr = p2;
		int[][] dirs = {{0,1}, {0,-1}, {1,0}, {-1,0}};
		for (int i = d - 1; i >= 0; i--) {
			for (int[] dir : dirs) {
				int nx = curr.getX() + dir[0], ny = curr.getY() + dir[1];
				if (isCyclic()) {
					nx = (nx + getWidth()) % getWidth();
					ny = (ny + getHeight()) % getHeight();
				}
				Index2D n = new Index2D(nx, ny);
				if (isInside(n) && dists.getPixel(n) == i) {
					path[i] = n;
					curr = n;
					break;
				}
			}
		}
		return path;
	}

	@Override
	public int fill(Pixel2D p, int new_v) {
		int old_v = getPixel(p);
		if (old_v == new_v) return 0;
		int count = 0;
		Queue<Pixel2D> q = new LinkedList<>();
		q.add(p);
		setPixel(p, new_v);
		while (!q.isEmpty()) {
			Pixel2D curr = q.poll();
			count++;
			int[][] dirs = {{0,1}, {0,-1}, {1,0}, {-1,0}};
			for (int[] dir : dirs) {
				int nx = curr.getX() + dir[0], ny = curr.getY() + dir[1];
				if (isCyclic()) {
					nx = (nx + getWidth()) % getWidth();
					ny = (ny + getHeight()) % getHeight();
				}
				Index2D n = new Index2D(nx, ny);
				if (isInside(n) && getPixel(n) == old_v) {
					setPixel(n, new_v);
					q.add(n);
				}
			}
		}
		return count;
	}
}