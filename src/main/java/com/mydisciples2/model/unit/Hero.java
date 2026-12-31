package com.mydisciples2.model.unit;

import com.mydisciples2.model.item.Equipment;
import com.mydisciples2.model.item.Inventory;
import com.mydisciples2.model.item.Item;
import com.mydisciples2.model.item.ItemSlot;

public class Hero extends MeleeUnit {

    private int level = 1;
    private int baseMovePoints = 30;
    private final Equipment equipment = new Equipment();
    private final Inventory inventory = new Inventory();

    public Hero() {
        super(UnitType.HERO);
    }

    public int getLevel() { return level; }
    public Equipment getEquipment() { return equipment; }
    public Inventory getInventory() { return inventory; }

    public int getMovePoints() {
        int bonus = 0;
        if (equipment.get(ItemSlot.BOOTS) != null) {
            bonus += equipment.get(ItemSlot.BOOTS).getType().getBonusMove();
        }
        return baseMovePoints + bonus;
    }

    public void setBaseMovePoints(int v) { this.baseMovePoints = v; }

    @Override
    public int getEffectiveArmor() {
        int bonus = 0;
        Item armor = equipment.get(ItemSlot.ARMOR);
        if (armor != null) bonus += armor.getType().getBonusArmor();
        return Math.min(70, getArmor() + bonus);
    }

    @Override
    public int getDamage() {
        int bonus = 0;
        Item weapon = equipment.get(ItemSlot.WEAPON);
        if (weapon != null) bonus += weapon.getType().getBonusDamage();
        return super.getDamage() + bonus;
    }

    @Override
    public int getAccuracy() {
        int bonus = 0;
        Item banner = equipment.get(ItemSlot.BANNER);
        if (banner != null) bonus += banner.getType().getBonusAccuracy();
        return Math.min(95, super.getAccuracy() + bonus);
    }

    @Override
    public int getMaxHealth() {
        int bonus = 0;
        Item shield = equipment.get(ItemSlot.SHIELD);
        if (shield != null) bonus += shield.getType().getBonusMaxHealth();
        return super.getMaxHealth() + bonus;
    }

    public void levelUp() {
        level++;
        setMaxHealth(super.getMaxHealth() + 15);
        setHealth(getMaxHealth());
        setDamage(super.getDamage() + 10);
        setAccuracy(super.getAccuracy() + 1);
        setArmor(getArmor() + 5);
        setInitiative(getInitiative() + 1);
        baseMovePoints += 5;
        setExperience(0);
    }
}