/*
 * Author: Styliana Aspri
 * Written: 29/11/2026
 * Last updated: 29/11/2026
 * Compilation command: javac Ant.java
 * Execution command: Tested via AntColonies.java
 * 
 * Represents an ant that searches for food on a CellGrid,
 * avoids immediate backtracking when searching, prefers
 * higher scent when available, and returns along a shortest
 * path to its nest while depositing scent units. 
 */

import java.util.Random;


public class Ant {
    private CellGrid terain;
    private int id;
    private int []pos;
    private int previousX;
    private int previousY;
    private int []nestPos;
    private boolean carriesFood;
    private String color;
    
    private boolean justFoundFood;
    private boolean justReturnedToNestWithFood;
    private static final Random rand = new Random();

    public Ant(CellGrid grid, int Id, String col, int [] NestPos){
        terain = grid;
        id = Id;
        color = new String(col);
        pos = new int[2];
        nestPos = new int[2];
        nestPos[0] = NestPos[0];
        nestPos[1] = NestPos[1];
        pos[0] = nestPos[0];
        pos[1] = nestPos[1];
        previousX = -1;
        previousY = -1;
        carriesFood = false;
        justFoundFood = false;
        justReturnedToNestWithFood = false;
    }

    public boolean isAtNest(){
        return pos[0] == nestPos[0] && pos[1] == nestPos[1];
    }

    public boolean wasAt(int x, int y){
        return previousX == x && previousY == y;
    }

    public boolean isAt(int x, int y){
        return pos[0] == x && pos[1] == y;
    }

    public int getId(){
        return id;
    }

    public int [] getPos(){
        return new int [] { pos[0], pos[1] };
    }

    public int [] getNestPos(){
        return new int [] { nestPos[0], nestPos[1] };
    }

    public boolean carries_food(){
        return carriesFood;
    }

    public void move(int time){
        justFoundFood = false;
        justReturnedToNestWithFood = false;
        if (!carriesFood)
            searchFood(time);
        else
            goBackNest(time);
    }

    private void stepTo(int nx, int ny) {
        Cell currentCell = terain.getCell(pos[0], pos[1]);
        if (currentCell != null) 
            currentCell.removeAnt(id);
        previousX = pos[0];
        previousY = pos[1];
        pos[0] = nx;
        pos[1] = ny;
        Cell nextCell = terain.getCell(pos[0], pos[1]);
        if (nextCell != null) 
            nextCell.addAnt(id);
    }

    // Takes one step while searching for food without carrying a seed
    private void searchFood(int time) {
        int[][] allNeighbors = new int[4][2];
        int allCount = 0;

        int[][] dirs = { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } };
        int n = terain.getSize();

        // Collect all valid orthogonal neighbors inside the grid
        for (int i = 0; i < dirs.length; i++) {
            int nx = pos[0] + dirs[i][0];
            int ny = pos[1] + dirs[i][1];
            if (nx >= 0 && nx < n && ny >= 0 && ny < n) {
                allNeighbors[allCount][0] = nx;
                allNeighbors[allCount][1] = ny;
                allCount++;
            }
        }

        if (allCount == 0) 
            return;
        

        // Avoid stepping back to the immediately previous cell when alternatives exist
        int[][] candidates = new int[allCount][2];
        int candCount = 0;
        for (int i = 0; i < allCount; i++) {
            int nx = allNeighbors[i][0];
            int ny = allNeighbors[i][1];
            if (!wasAt(nx, ny)) {
                candidates[candCount][0] = nx;
                candidates[candCount][1] = ny;
                candCount++;
            }
        }

        if (candCount == 0) {
            for (int i = 0; i < allCount; i++) {
                candidates[i][0] = allNeighbors[i][0];
                candidates[i][1] = allNeighbors[i][1];
            }
            candCount = allCount;
        }

        // Prefer candidate cells with the highest positive scent
        int maxScent = 0;
        for (int i = 0; i < candCount; i++) {
            Cell c = terain.getCell(candidates[i][0], candidates[i][1]);
            if (c != null && c.getScent() > maxScent) 
                maxScent = c.getScent();
            
        }

        int[][] chosen = new int[candCount][2];
        int chosenCount = 0;

        if (maxScent > 0) {
            for (int i = 0; i < candCount; i++) {
                Cell c = terain.getCell(candidates[i][0], candidates[i][1]);
                if (c != null && c.getScent() == maxScent) {
                    chosen[chosenCount][0] = candidates[i][0];
                    chosen[chosenCount][1] = candidates[i][1];
                    chosenCount++;
                }
            }
        } else {
            for (int i = 0; i < candCount; i++) {
                chosen[i][0] = candidates[i][0];
                chosen[i][1] = candidates[i][1];
            }
            chosenCount = candCount;
        }

        int pick = rand.nextInt(chosenCount);
        stepTo(chosen[pick][0], chosen[pick][1]);

        // Pick up a seed if the destination is not a nest and has food
        Cell landed = terain.getCell(pos[0], pos[1]);
        if (landed != null && !landed.withNest() && landed.hasFood()) {
            landed.getFood();
            carriesFood = true;
            justFoundFood = true;
        }
    }

    // Takes one step back toward the nest while carrying a seed and leaves scent
    private void goBackNest(int time) {
        int[][] neighbors = new int[4][2];
        int count = 0;

        int[][] dirs = { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } };
        int n = terain.getSize();

        for (int i = 0; i < dirs.length; i++) {
            int nx = pos[0] + dirs[i][0];
            int ny = pos[1] + dirs[i][1];
            if (nx >= 0 && nx < n && ny >= 0 && ny < n) {
                neighbors[count][0] = nx;
                neighbors[count][1] = ny;
                count++;
            }
        }

        if (count == 0) 
            return;
        

        // Find minimum Manhattan distance to the ant's nest
        int bestDist = Math.abs(neighbors[0][0] - nestPos[0]) + Math.abs(neighbors[0][1] - nestPos[1]);
        for (int i = 1; i < count; i++) {
            int dist = Math.abs(neighbors[i][0] - nestPos[0]) + Math.abs(neighbors[i][1] - nestPos[1]);
            if (dist < bestDist) 
                bestDist = dist;
        }

        int[][] bestNeighbors = new int[count][2];
        int bestCount = 0;
        for (int i = 0; i < count; i++) {
            int dist = Math.abs(neighbors[i][0] - nestPos[0]) + Math.abs(neighbors[i][1] - nestPos[1]);
            if (dist == bestDist) {
                bestNeighbors[bestCount][0] = neighbors[i][0];
                bestNeighbors[bestCount][1] = neighbors[i][1];
                bestCount++;
            }
        }

        int pick = rand.nextInt(bestCount);
        stepTo(bestNeighbors[pick][0], bestNeighbors[pick][1]);

        Cell landed = terain.getCell(pos[0], pos[1]);
        if (landed != null) {
            // Deposit one unit of scent at the current time step
            landed.addScent(time);

            // Deliver seed upon reaching the nest
            if (isAtNest()) {
                landed.putFood();
                carriesFood = false;
                justReturnedToNestWithFood = true;
            }
        }

        

    }


    public String toString() {
        String label = color + " Ant-" + id + " at (" + pos[0] + "," + pos[1] + "). ";
        if (justReturnedToNestWithFood) 
            return label + "It has returned to its nest and has food to deliver.";
        
        if (justFoundFood) 
            return label + "It has found food!";
        
        if (carriesFood) 
            return label + "It is going back to its nest with food.";
        
        if (isAtNest()) 
            return label + "It is at its nest and does not hold any food.";
        
        return label + "It is out looking for food.";
    }
}


