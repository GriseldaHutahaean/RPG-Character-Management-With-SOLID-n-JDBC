package model;

public interface IHealer {
    void healTarget(BaseCharacter target);
    int getHealAmount();
}
