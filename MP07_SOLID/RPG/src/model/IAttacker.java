package model;

public interface IAttacker {
    int getAttackPower();
    String getAttackType();
    void attack(BaseCharacter target);
}
