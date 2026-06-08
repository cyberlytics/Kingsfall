package site.kingsfall.systems;

import site.kingsfall.systems.GoldSystem.GoldI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import site.kingsfall.entities.GoldMine;


public class GoldMineSystem {
    private final int player;
    private final GoldSystem goldSystem;
// {player:Goldmine}
    Map<Integer, GoldMine> goldMines = new LinkedHashMap<Integer, GoldMine>();
  

    public GoldMineSystem(int player, GoldSystem goldSystem) {
        this.player = player;
        this.goldSystem = goldSystem;
    }
    

    public boolean hasGoldMine(int playerId) {
        return goldMines.containsKey(playerId);
    }

    public boolean buyGoldMine() {
        if (hasGoldMine(player)) {
            return false;
        }

        if (goldSystem.requestPurchase(GoldMine.cost)) {
            goldMines.put(player, new GoldMine(player));
            return true;
        }

     return false;
    }


    public void addIncomeGold(int amount, boolean notifyServer) {
        if (hasGoldMine(player)) {
            amount *= GoldMine.incomeMultipliere;
        }

        goldSystem.changeGold(amount, notifyServer);
    }
}


    