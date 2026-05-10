package model;


public abstract class BaseCharacter {
    protected int id;
    protected String name;
    protected int health;
    protected int maxHealth;
    protected int level;
    protected int experience;
    protected String characterClass;
    
    public BaseCharacter(String name, int maxHealth, int level) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.level = level;
        this.experience = 0;
        this.characterClass = this.getClass().getSimpleName();
    }
    
    // Getters
    public int getId() {
        return id;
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
    
    public int getExperience() {
        return experience;
    }
    
    public String getCharacterClass() {
        return characterClass;
    }
    
    // Setters
    public void setId(int id) {
        this.id = id;
    }
    
    public void setHealth(int health) {
        this.health = health;
    }
    
    public void setExperience(int experience) {
        this.experience = experience;
    }
    
    // Core methods
    public void takeDamage(int damage) {
        this.health = Math.max(0, health - damage);
    }
    
    public void heal(int amount) {
        this.health = Math.min(maxHealth, health + amount);
    }
    
    public void gainExperience(int exp) {
        this.experience += exp;
    }
    
    public boolean isAlive() {
        return health > 0;
    }
    
    @Override
    public String toString() {
        return String.format(
            "%s (Class: %s, Lvl %d, HP: %d/%d, EXP: %d)",
            name, characterClass, level, health, maxHealth, experience
        );
    }
}
