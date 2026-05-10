package model;

public class Archer extends BaseCharacter implements IPhysicalAttacker {
    private static final int BASE_ATTACK = 20;
    private static final int ATTACK_MULTIPLIER = 3;
    private static final int CRIT_MULTIPLIER = 15;
    private static final String WEAPON = "Bow & Arrow";
    
    private int criticalChance;
    
    public Archer(String name, int maxHealth, int level) {
        super(name, maxHealth, level);
        this.criticalChance = 25 + (level * 2);
    }
    
    @Override
    public int getAttackDamage() {
        return BASE_ATTACK + (level * ATTACK_MULTIPLIER);
    }
    
    @Override
    public String getWeaponType() {
        return WEAPON;
    }
    

    @Override
    public void attackTarget(BaseCharacter target) {
        if (!isAlive()) return;
        
        int damage = getAttackDamage();
        
        // cek jika serangan 
        if (Math.random() * 100 < criticalChance) {
            damage *= CRIT_MULTIPLIER;
        }
        
        target.takeDamage(damage);
    }
    
    public int getCriticalChance() {
        return criticalChance;
    }
    
    @Override
    public String toString() {
        return String.format(
            "Archer - %s | Weapon: %s | Attack: %d | Crit Chance: %d%%",
            super.toString(), WEAPON, getAttackDamage(), criticalChance
        );
    }
}
