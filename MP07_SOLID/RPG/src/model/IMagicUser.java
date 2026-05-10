package model;

public interface IMagicUser {
    int getMana();
    int getMaxMana();
    int getMagicPower();
    void castSpell(BaseCharacter target, String spellName);
    void restoreMana(int amount);
}

