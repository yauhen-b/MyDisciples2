package com.mydisciples2.model.item;

import java.util.ArrayList;
import java.util.List;

public class Inventory {

    private final List<Item> items = new ArrayList<>();
    private int potionCount = 0;

    public void add(Item item) {
        if (item.isPotion()) {
            potionCount++;
        } else {
            items.add(item);
        }
    }

    public List<Item> getItems() { return items; }
    public int getPotionCount() { return potionCount; }

    public boolean usePotion() {
        if (potionCount <= 0) return false;
        potionCount--;
        return true;
    }

    public void remove(Item item) {
        items.remove(item);
    }

    public boolean isEmpty() {
        return items.isEmpty() && potionCount == 0;
    }
}