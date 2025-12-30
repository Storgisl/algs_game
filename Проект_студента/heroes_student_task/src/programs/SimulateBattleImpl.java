package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;
    
    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = getAliveUnits(playerArmy);
        List<Unit> computerUnits = getAliveUnits(computerArmy);
        int round = 1;
        
        while (!playerUnits.isEmpty() && !computerUnits.isEmpty()) {
            List<Unit> allUnits = new ArrayList<>();
            allUnits.addAll(playerUnits);
            allUnits.addAll(computerUnits);
            allUnits.sort((u1, u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));
            
            for (Unit attacker : allUnits) {
                if (!attacker.isAlive()) continue;
                if (playerUnits.isEmpty() || computerUnits.isEmpty()) break;
                
                Unit target = attacker.getProgram().attack();
                if (target != null && target.isAlive()) {
                    if (printBattleLog != null) {
                        printBattleLog.printBattleLog(attacker, target);
                    }
                    
                    int damage = attacker.getBaseAttack();
                    int newHealth = target.getHealth() - damage;
                    target.setHealth(newHealth);
                    
                    if (newHealth <= 0) {
                        target.setAlive(false);
                        if (playerUnits.contains(target)) {
                            playerUnits.remove(target);
                        } else {
                            computerUnits.remove(target);
                        }
                    }
                }
                Thread.sleep(50);
            }
            
            playerUnits = getAliveUnits(playerArmy);
            computerUnits = getAliveUnits(computerArmy);
            round++;
            
            if (round > 100) {
                break;
            }
        }
    }
    
    private List<Unit> getAliveUnits(Army army) {
        List<Unit> aliveUnits = new ArrayList<>();
        if (army != null && army.getUnits() != null) {
            for (Unit unit : army.getUnits()) {
                if (unit.isAlive()) {
                    aliveUnits.add(unit);
                }
            }
        }
        return aliveUnits;
    }
    
    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }
}