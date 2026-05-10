package model;

public class Mage extends BaseCharacter implements IPhysicalAttacker, ISpellCaster, IHealer {
    private static final int BASE_ATTACK = 10;
    private static final int BASE_MANA = 100;
    private static final int MANA_PER_LEVEL = 10;
    private static final int MAGIC_MULTIPLIER = 3;
    private static final int HEAL_AMOUNT = 20;
    
    private int mana;
    private int maxMana;
    
    public Mage(String name, int maxHealth, int level) {
        super(name, maxHealth, level);
        this.maxMana = BASE_MANA + (level * MANA_PER_LEVEL);
        this.mana = maxMana;
    }
    
    // IPhysicalAttacker implementation
    @Override
    public int getAttackDamage() {
        return BASE_ATTACK + (level * 1);
    }
    
    @Override
    public String getWeaponType() {
        return "Staff (Weak Physical)";
    }
    
    @Override
    public void attackTarget(BaseCharacter target) {
        if (!isAlive()) return;
        target.takeDamage(getAttackDamage());
    }
    
    // ISpellCaster implementation
    @Override
    public int getMana() {
        return mana;
    }
    
    @Override
    public int getMaxMana() {
        return maxMana;
    }
    
    @Override
    public int getSpellPower() {
        return BASE_ATTACK + (level * MAGIC_MULTIPLIER);
    }
    
    @Override
    public void castSpell(BaseCharacter target, String spellName) {
        if (!isAlive() || mana < 20) return;
        
        mana -= 20;
        int damage = getSpellPower();
        target.takeDamage(damage);
    }
    
    @Override
    public void restoreMana(int amount) {
        mana = Math.min(maxMana, mana + amount);
    }
    
    // IHealer implementation
    @Override
    public void healTarget(BaseCharacter target) {
        if (!isAlive() || mana < 15) return;
        
        mana -= 15;
        target.heal(getHealAmount());
    }
    
    @Override
    public int getHealAmount() {
        return HEAL_AMOUNT + (level * 2);
    }
    
    @Override
    public String toString() {
        return String.format(
            "Mage - %s | Spell Power: %d | Mana: %d/%d",
            super.toString(), getSpellPower(), mana, maxMana
        );
    }
}
