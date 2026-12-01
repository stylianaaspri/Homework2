/*
 * Author: Styliana Aspri
 * Written: 29/11/2026
 * Last updated: 29/11/2026
 * Compilation command: javac CellGrid.java
 * Execution command: Tested via AntColonies.java
 * 
 * Represents an N x N Cartesian grid of Cell objects for the ant simulation
 */

import java.awt.Color;

public class CellGrid {
    private int size;
    private Cell[][] grid;

    public CellGrid(int N){
        size = N;
        grid = new Cell[N][N];
        for(int i = 0; i < N; i++)
            for(int j = 0; j < N; j++)
                grid[i][j] = new Cell();
    }

    public int getSize(){
        return size;
    }

    public boolean isValid(int x, int y){
        return x >= 0 && x < size && y >= 0 && y < size;
    }


    public Cell getCell(int x, int y){
        if(!isValid(x,y))
            return null;
        return grid[x][y];
    }


    public void putNest(int x, int y, int[] antIds){
        if(!isValid(x,y))
            return;
        Cell c = grid[x][y];
        c.putNest();
        if(antIds != null)
            for(int i = 0; i < antIds.length; i++){
                int id = antIds[i];
                c.addAnt(id);
            }
    }


    public void putFood(int x, int y, int food){
        if(!isValid(x,y))
            return;
        grid[x][y].putFood(food);
    }


    public void updateScent(int time, int elapsed){
        for(int x = 0; x < size; x++)
            for(int y = 0; y < size; y++)
                grid[x][y].updateScent(time, elapsed);
    }


    public boolean allSeedsCollected(){
        for(int x = 0; x < size; x++)
            for(int y = 0; y < size; y++){
                Cell c = grid[x][y];
                if(!c.withNest() && c.hasFood())
                    return false;
            }
        return true;
    }


    public String toString(){
        String text = "A " + size + "x" + size + " Terain as follows:\n";
        for(int x = 0; x < size; x++)
            for(int y = 0; y < size; y++){
                Cell c = grid[x][y];
                if(c.withNest() || c.hasFood() || c.getScent() > 0 || c.hasAnts()){
                    text += "Cell(" + x + "," + y + "):\n";
                    text += c.toString() + "\n";
                }
            }

        text += "All other cells are empty.";
        return text;

    }

    public void draw() {
    StdDraw.clear(Color.DARK_GRAY);
    StdDraw.setXscale(-0.5, size + 0.5);
    StdDraw.setYscale(-0.5, size + 0.5);

    // Draw grid lines
    StdDraw.setPenColor(Color.WHITE);
    StdDraw.setPenRadius(0.005);
    for (int i = 0; i <= size; i++) {
        StdDraw.line(i, 0, i, size);
        StdDraw.line(0, i, size, i);
    }

    // Draw seed sources inside cells (x + 0.5, y + 0.5)
    for (int x = 0; x < size; x++) 
        for (int y = 0; y < size; y++) {
            Cell c = grid[x][y];
            if (!c.withNest() && c.hasFood()) {
                double cx = x + 0.5;
                double cy = y + 0.5;
                StdDraw.setPenColor(Color.BLACK);
                StdDraw.filledCircle(cx, cy, 0.22);
            }
        }
    

    // Draw nests at grid intersections (x, y)
    for (int x = 0; x < size; x++) 
        for (int y = 0; y < size; y++) {
            Cell c = grid[x][y];
            if (c.withNest()) {
                if (c.hasFood()) {
                    StdDraw.setPenColor(Color.WHITE);
                    StdDraw.filledCircle(x, y, 0.34);
                    StdDraw.setPenColor(Color.BLACK);
                    StdDraw.filledCircle(x, y, 0.22);
                } 
                else {
                    StdDraw.setPenColor(Color.WHITE);
                    StdDraw.filledCircle(x, y, 0.32);
                }
            }
        }
    

    StdDraw.show();
}

    
}
    
    

