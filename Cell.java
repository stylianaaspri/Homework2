/*
 * Author: Styliana Aspri
 * Written: 29/11/2026
 * Last updated: 29/11/2026
 * Compilation command: javac Cell.java
 * Execution command: Tested via AntColonies.java
 * 
 * Represents a single cell (x,y) in the ant terrain grid, holding nest status,
 * seed count, scent units with timestamps, and IDs of ants currently on the cell
 */

import java.util.Arrays;

public class Cell {
    private boolean hasNest;
    private int foodAmount;
    private int  scentAmount;
    private int [] times;
    private int [] antIds;
    
    public Cell(){
        hasNest = false;
        foodAmount = 0;
        scentAmount = 0;
        times = null;
        antIds = null;
    }

    public boolean hasFood(){
        return foodAmount > 0;
    }

   

    public void getFood(){
        if (foodAmount > 0)
            foodAmount--;
    }
    

    public void putFood(){
        foodAmount++;
    }
    

    public void putFood(int food){
        if(food > 0)
            foodAmount += food;
    }
    
    
    public boolean hasAnts(){
        return antIds != null && antIds.length > 0;
    }


    public int getAntCount (){
        if(antIds == null)
            return 0;
        else
            return antIds.length;
    }


    public void putNest(){
        hasNest = true;
    }

    public boolean withNest(){
        return hasNest;
    }

    public int getScent(){
        return scentAmount;
    }
    
    public void addAnt(int antID){
        if(antIds == null){
            antIds = new int[] { antID };
            return;
        }
        for(int id : antIds){
            if(id == antID)
                return;
        }
        int[] updated = Arrays.copyOf(antIds, antIds.length + 1);
        updated[antIds.length] = antID;
        antIds = updated;
    }


    public void removeAnt(int antID){
        if(antIds == null || antIds.length == 0)
            return;
        int index = -1;
        for(int i = 0; i < antIds.length; i++){
            if(antIds[i] == antID){
                index = i;
                break;
            }
        }
        if(index == -1)
            return;
        if(antIds.length == 1){
            antIds = null;
            return;
        }
        int[] updated = new int[antIds.length - 1];
        for(int i = 0, j = 0; i < antIds.length; i++)
            if(i != index)
                updated[j++] = antIds[i];
        antIds = updated;
    }

    public void addScent(int time){
        if(times == null)
            times = new int[] { time };
        else{
            int [] updated = Arrays.copyOf(times, times.length + 1);
            updated[times.length] = time;
            times = updated;
        }
        scentAmount++;
    }

    public void updateScent(int curTime, int elapsed){
        if(times == null || times.length == 0){
            scentAmount = 0;
            times = null;
            return;
        }
        int[] remaining = new int[times.length];
        int keepCount = 0;
        for(int t : times){
            // A scent unit expires when (curTime - t) > elapsed
            if (curTime - t <= elapsed)
                remaining[keepCount++] = t; 
        }
        if(keepCount == 0){
            times = null;
            scentAmount = 0;
        }
        else{
            times = Arrays.copyOf(remaining, keepCount);
            scentAmount = keepCount;
        }

    }

    public boolean isEmptyState(){
        int antsCount = getAntCount();
        return !hasNest && foodAmount == 0 && scentAmount == 0 && antsCount == 0;
    }

     
    public String toString(){
        String text = "";

        if (hasNest){
            text += "Cell thet has a nest.\n";
            if(foodAmount > 0)
                text += "The nest has " + foodAmount + " stored seeds.\n";
            else
                text += "There are no seeds.\n";
            }
            else{
                text += "Cell that does not have a nest.\n";
                if(foodAmount > 0)
                    text += "The cell has "  + foodAmount + " seeds for collection.\n";
                else
                    text += "There are no seeds.\n";
            }
            if(scentAmount > 0)
                text += "Currently it is annotated with " + scentAmount + " units of scent.\n";
            
            int antsCount = 0 ;
            if(antIds == null)
                antsCount = 0;
            else
                antsCount = antIds.length;

            if(antsCount == 0)
                text += "At present there are no ants on it.";
            else
                text += "At present there are " + antsCount + " ants on it.";
            return text;
        }
       
}

