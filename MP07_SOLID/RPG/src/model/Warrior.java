package model;

public class Warrior extends BaseCharacter implements IPhysicalAttacker {
    private static final int BASE_ATTACK = 25; //damage dasar untuk warrior
    private static final int ATTACK_MULTIPLIER = 2; //damage tambahan per level
    private static final String WEAPON = "Sword & Shield"; //jenis senjata yang digunakan warrior
    
    public Warrior(String name, int maxHealth, int level) {
        super(name, maxHealth, level);
    }
    
    @Override
    public int getAttackDamage() {
        return BASE_ATTACK + (level * ATTACK_MULTIPLIER);
    }
    
    @Override
    public String getWeaponType() { 
        return WEAPON;
    }
    
    /**
     * SRP: melakukan perhitungan damage dan menggunakan ke target
     */
    @Override
    public void attackTarget(BaseCharacter target) {
        if (!isAlive()) {
            return;
        }
        target.takeDamage(getAttackDamage());
    }
    
    @Override
    public String toString() {
        return String.format(
            "Warrior - %s | Weapon: %s | Attack: %d",
            super.toString(), WEAPON, getAttackDamage()
        );
    }
}
