package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };
    
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return new ArrayList<>();
        }
        
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();
        
        if (startX == endX && startY == endY) {
            List<Edge> path = new ArrayList<>();
            path.add(new Edge(startX, startY));
            return path;
        }
        
        if (!isValidPosition(startX, startY) || !isValidPosition(endX, endY)) {
            return new ArrayList<>();
        }
        
        boolean[][] obstacles = createObstacleMap(existingUnitList, attackUnit, targetUnit);
        
        if (obstacles[endX][endY]) {
            return new ArrayList<>();
        }
        
        return bfsSearch(startX, startY, endX, endY, obstacles);
    }
    
    private boolean[][] createObstacleMap(List<Unit> existingUnitList, Unit attackUnit, Unit targetUnit) {
        boolean[][] obstacles = new boolean[WIDTH][HEIGHT];
        
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit.isAlive()) {
                    if (unit != attackUnit && unit != targetUnit) {
                        int x = unit.getxCoordinate();
                        int y = unit.getyCoordinate();
                        
                        if (isValidPosition(x, y)) {
                            obstacles[x][y] = true;
                        }
                    }
                }
            }
        }
        
        return obstacles;
    }
    
    private List<Edge> bfsSearch(int startX, int startY, int endX, int endY, boolean[][] obstacles) {
        Queue<Node> queue = new LinkedList<>();
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Node[][] parent = new Node[WIDTH][HEIGHT];
        
        Node startNode = new Node(startX, startY);
        queue.add(startNode);
        visited[startX][startY] = true;
        
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            
            if (current.x == endX && current.y == endY) {
                return reconstructPath(parent, startX, startY, endX, endY);
            }
            
            for (int[] dir : DIRECTIONS) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];
                
                if (isValidPosition(newX, newY) && !obstacles[newX][newY] && !visited[newX][newY]) {
                    visited[newX][newY] = true;
                    parent[newX][newY] = current;
                    queue.add(new Node(newX, newY));
                }
            }
        }
        
        return new ArrayList<>();
    }
    
    private List<Edge> reconstructPath(Node[][] parent, int startX, int startY, int endX, int endY) {
        List<Edge> path = new ArrayList<>();
        Stack<Edge> reversePath = new Stack<>();
        
        int x = endX, y = endY;
        while (x != startX || y != startY) {
            reversePath.push(new Edge(x, y));
            Node node = parent[x][y];
            if (node == null) {
                return new ArrayList<>();
            }
            x = node.x;
            y = node.y;
        }
        
        path.add(new Edge(startX, startY));
        while (!reversePath.isEmpty()) {
            path.add(reversePath.pop());
        }
        
        return path;
    }
    
    private boolean isValidPosition(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
    
    private static class Node {
        int x, y;
        Node(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}