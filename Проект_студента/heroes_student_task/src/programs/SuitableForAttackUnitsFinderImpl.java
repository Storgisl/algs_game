package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();
        
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return suitableUnits;
        }
        
        for (int rowIndex = 0; rowIndex < unitsByRow.size(); rowIndex++) {
            List<Unit> row = unitsByRow.get(rowIndex);
            if (row == null || row.isEmpty()) continue;
            
            Set<Integer> occupiedPositions = new HashSet<>();
            List<Unit> aliveUnitsInRow = new ArrayList<>();
            
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) {
                    int y = unit.getyCoordinate();
                    occupiedPositions.add(y);
                    aliveUnitsInRow.add(unit);
                }
            }
            
            for (Unit unit : aliveUnitsInRow) {
                int y = unit.getyCoordinate();
                boolean isBlocked;
                
                if (isLeftArmyTarget) {
                    // Атакуем левую армию - проверяем, нет ли союзника слева
                    isBlocked = occupiedPositions.contains(y - 1);
                } else {
                    // Атакуем правую армию - проверяем, нет ли союзника справа
                    isBlocked = occupiedPositions.contains(y + 1);
                }
                
                if (!isBlocked) {
                    suitableUnits.add(unit);
                }
            }
        }
        
        return suitableUnits;
    }
}