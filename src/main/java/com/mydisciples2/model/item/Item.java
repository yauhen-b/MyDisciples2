package com.mydisciples2.model.item;

public class Item {

    private final ItemType type;

    public Item(ItemType type) {
        this.type = type;
    }

    public ItemType getType() { return type; }
    public String getName() { return type.getDisplayName(); }
    public ItemSlot getSlot() { return type.getSlot(); }
    public boolean isPotion() { return type.isPotion(); }

    @Override
    public String toString() {
        return type.getDisplayName();
    }
}