package model;


public abstract class Character {
    protected String name;
    protected int health;
    protected int maxHealth;
    protected int level;
    
    public Character(String name, int maxHealth, int level) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.level = level;
    }
    
    public String getName() {
        return name;
    }
    
    public int getHealth() {
        return health;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void takeDamage(int damage) {
        this.health = Math.max(0, health - damage);
    }
    
    public void heal(int amount) {
        this.health = Math.min(maxHealth, health + amount);
    }
    
    public boolean isAlive() {
        return health > 0;
    }
    
    @Override
    public String toString() {
        return String.format("%s (Lvl %d) - HP: %d/%d", name, level, health, maxHealth);
    }
}
