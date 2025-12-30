package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    
    private static final int COLUMNS = 3;
    private static final int ROWS = 21;
    private static final int MAX_UNITS_PER_TYPE = 11;
    
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army computerArmy = new Army();
        List<Unit> armyUnits = new ArrayList<>();
        int totalCost = 0;
        
        // Сортируем юнитов по эффективности (атака/стоимость, затем здоровье/стоимость)
        List<Unit> sortedUnits = new ArrayList<>(unitList);
        sortedUnits.sort((u1, u2) -> {
            double eff1 = (double) u1.getBaseAttack() / u1.getCost();
            double eff2 = (double) u2.getBaseAttack() / u2.getCost();
            if (Math.abs(eff1 - eff2) < 0.001) {
                double healthEff1 = (double) u1.getHealth() / u1.getCost();
                double healthEff2 = (double) u2.getHealth() / u2.getCost();
                return Double.compare(healthEff2, healthEff1);
            }
            return Double.compare(eff2, eff1);
        });
        
        Map<String, Integer> typeCount = new HashMap<>();
        for (Unit unit : sortedUnits) {
            typeCount.put(unit.getUnitType(), 0);
        }
        
        boolean[][] occupied = new boolean[COLUMNS][ROWS];
        List<int[]> starPositions = generateStarPositions();
        
        // Жадный алгоритм размещения в шахматном порядке
        for (int[] pos : starPositions) {
            if (totalCost >= maxPoints) break;
            
            int x = pos[0];
            int y = pos[1];
            if (occupied[x][y]) continue;
            
            Unit bestTemplate = null;
            double bestScore = -1;
            
            for (Unit template : sortedUnits) {
                String type = template.getUnitType();
                int cost = template.getCost();
                
                if (typeCount.get(type) >= MAX_UNITS_PER_TYPE) continue;
                if (totalCost + cost > maxPoints) continue;
                
                double score = calculatePositionScore(x, y, template, typeCount.get(type));
                if (score > bestScore) {
                    bestScore = score;
                    bestTemplate = template;
                }
            }
            
            if (bestTemplate != null) {
                String type = bestTemplate.getUnitType();
                int cost = bestTemplate.getCost();
                int unitNumber = typeCount.get(type) + 1;
                
                Unit newUnit = new Unit(
                    type + " " + unitNumber,
                    type,
                    bestTemplate.getHealth(),
                    bestTemplate.getBaseAttack(),
                    cost,
                    bestTemplate.getAttackType(),
                    bestTemplate.getAttackBonuses(),
                    bestTemplate.getDefenceBonuses(),
                    x, y
                );
                
                newUnit.setAlive(true);
                armyUnits.add(newUnit);
                totalCost += cost;
                occupied[x][y] = true;
                typeCount.put(type, unitNumber);
            }
        }
        
        // Заполняем оставшиеся очки дешевыми юнитами
        sortedUnits.sort(Comparator.comparingInt(Unit::getCost));
        
        for (Unit template : sortedUnits) {
            String type = template.getUnitType();
            int cost = template.getCost();
            
            while (typeCount.get(type) < MAX_UNITS_PER_TYPE && 
                   totalCost + cost <= maxPoints) {
                
                boolean placed = false;
                for (int y = 0; y < ROWS && !placed; y++) {
                    for (int x = 0; x < COLUMNS && !placed; x++) {
                        if (!occupied[x][y]) {
                            int unitNumber = typeCount.get(type) + 1;
                            
                            Unit newUnit = new Unit(
                                type + " " + unitNumber,
                                type,
                                template.getHealth(),
                                template.getBaseAttack(),
                                cost,
                                template.getAttackType(),
                                template.getAttackBonuses(),
                                template.getDefenceBonuses(),
                                x, y
                            );
                            
                            newUnit.setAlive(true);
                            armyUnits.add(newUnit);
                            totalCost += cost;
                            occupied[x][y] = true;
                            typeCount.put(type, unitNumber);
                            placed = true;
                        }
                    }
                }
                if (!placed) break;
            }
        }
        
        computerArmy.setUnits(armyUnits);
        computerArmy.setPoints(totalCost);
        return computerArmy;
    }
    
    // Генерация позиций в шахматном порядке для минимизации блокировки
    private List<int[]> generateStarPositions() {
        List<int[]> positions = new ArrayList<>();
        
        for (int y = 0; y < ROWS; y++) {
            int startCol = (y % 2 == 0) ? 0 : 1;
            for (int x = startCol; x < COLUMNS; x += 2) {
                positions.add(new int[]{x, y});
            }
        }
        
        for (int y = 0; y < ROWS; y++) {
            int startCol = (y % 2 == 0) ? 1 : 0;
            for (int x = startCol; x < COLUMNS; x += 2) {
                positions.add(new int[]{x, y});
            }
        }
        
        return positions;
    }
    
    // Оценка позиции для типа юнита (ближние - вперед, дальние - назад)
    private double calculatePositionScore(int x, int y, Unit template, int alreadyPlaced) {
        double score = 0;
        String type = template.getUnitType();
        boolean isRanged = "ranged".equals(template.getAttackType());
        
        if (isRanged) {
            if (x == 0) score += 50;
            else if (x == 1) score += 30;
            else score += 10;
            
            if (y >= 7 && y <= 14) score += 30;
        } else {
            if (x == 2) score += 50;
            else if (x == 1) score += 30;
            else score += 10;
            
            if (y < 10) score += 30;
            
            if ("Knight".equals(type) && x == 2 && y < 8) {
                score += 40;
            }
        }
        
        if (alreadyPlaced > 5) {
            score -= (alreadyPlaced - 5) * 5;
        }
        
        return score;
    }
}