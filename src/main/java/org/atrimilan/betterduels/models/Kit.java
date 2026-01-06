package org.atrimilan.betterduels.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class Kit {
    private String name;
    private ItemStack icon;
    private Map<Integer, ItemStack> items;

    public Kit(String name, ItemStack icon) {
        this.name = name;
        this.icon = icon != null ? icon.clone() : new ItemStack(Material.DIAMOND_SWORD);
        this.items = new HashMap<>();
    }

    public Kit(String name, ItemStack icon, Map<Integer, ItemStack> items) {
        this.name = name;
        this.icon = icon != null ? icon.clone() : new ItemStack(Material.DIAMOND_SWORD);
        this.items = new HashMap<>(items);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ItemStack getIcon() {
        return icon != null ? icon.clone() : new ItemStack(Material.DIAMOND_SWORD);
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon != null ? icon.clone() : new ItemStack(Material.DIAMOND_SWORD);
    }

    public Map<Integer, ItemStack> getItems() {
        return new HashMap<>(items);
    }

    public void setItems(Map<Integer, ItemStack> items) {
        this.items = new HashMap<>(items);
    }

    public void setItem(int slot, ItemStack item) {
        if (item != null) {
            items.put(slot, item.clone());
        } else {
            items.remove(slot);
        }
    }

    public ItemStack getItem(int slot) {
        ItemStack item = items.get(slot);
        return item != null ? item.clone() : null;
    }
}

