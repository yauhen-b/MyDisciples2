package com.mydisciples2.model.item;

public class Equipment {

    private Item weapon;
    private Item armor;
    private Item shield;
    private Item boots;
    private Item banner;
    private Item artifact;

    public Item get(ItemSlot slot) {
        return switch (slot) {
            case WEAPON -> weapon;
            case ARMOR -> armor;
            case SHIELD -> shield;
            case BOOTS -> boots;
            case BANNER -> banner;
            case ARTIFACT -> artifact;
        };
    }

    public Item equip(Item item) {
        ItemSlot slot = item.getSlot();
        Item previous = get(slot);
        switch (slot) {
            case WEAPON -> weapon = item;
            case ARMOR -> armor = item;
            case SHIELD -> shield = item;
            case BOOTS -> boots = item;
            case BANNER -> banner = item;
            case ARTIFACT -> artifact = item;
        }
        return previous;
    }

    public Item unequip(ItemSlot slot) {
        Item previous = get(slot);
        switch (slot) {
            case WEAPON -> weapon = null;
            case ARMOR -> armor = null;
            case SHIELD -> shield = null;
            case BOOTS -> boots = null;
            case BANNER -> banner = null;
            case ARTIFACT -> artifact = null;
        }
        return previous;
    }
}