package model;


public interface IPhysicalAttacker {
    int getAttackDamage();
    String getWeaponType();
    void attackTarget(BaseCharacter target);
}
