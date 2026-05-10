package model;

public interface ISpellCaster {
    int getMana();
    int getMaxMana();
    int getSpellPower();
    void castSpell(BaseCharacter target, String spellName);
    void restoreMana(int amount);
}
