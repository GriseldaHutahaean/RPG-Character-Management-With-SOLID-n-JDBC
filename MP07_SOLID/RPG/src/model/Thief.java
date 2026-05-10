package model;

public class Thief extends BaseCharacter implements IPhysicalAttacker {
    
    private static final int BASE_ATTACK = 30;       // Attack lebih tinggi dari Archer
    private static final int ATTACK_MULTIPLIER = 2;
    private static final int EVASION_CHANCE = 20;    // 20% chance untuk dodge
    private static final String WEAPON = "Dual Daggers";
    
    private int evasionChance;
    private int dodgeCount;
    
    public Thief(String name, int maxHealth, int level) {
        super(name, maxHealth, level);
        this.evasionChance = EVASION_CHANCE + (level * 1);
        this.dodgeCount = 0;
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
        
        // Check jika target bisa menghindari serangan (hanya jika target adalah Thief)
        if (target instanceof Thief) {
            Thief thiefTarget = (Thief) target;
            if (Math.random() * 100 < thiefTarget.getEvasionChance()) {
                thiefTarget.incrementDodgeCount();
                return; // Dodge berhasil, tidak ada damage
            }
        }
        
        int damage = getAttackDamage();
        target.takeDamage(damage);
    }
    
    /**
     * Mengambil status evasion
     */
    public int getEvasionChance() {
        return evasionChance;
    }
    
    /**
     * Mendapatkan jumlah kali dodge
     */
    public int getDodgeCount() {
        return dodgeCount;
    }
    
    /**
     * Increment dodge counter
     */
    private void incrementDodgeCount() {
        this.dodgeCount++;
    }
    
    public void backstab(BaseCharacter target) {
        if (!isAlive() || !target.isAlive()) return;
        
        int backstabDamage = getAttackDamage() * 2;
        target.takeDamage(backstabDamage);
    }
    
    @Override
    public String toString() {
        return String.format(
            "Thief - %s | Weapon: %s | Attack: %d | Evasion: %d%% | Dodges: %d",
            super.toString(), WEAPON, getAttackDamage(), evasionChance, dodgeCount
        );
    }
}
