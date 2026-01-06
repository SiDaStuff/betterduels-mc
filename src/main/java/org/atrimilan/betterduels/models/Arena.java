package org.atrimilan.betterduels.models;

import org.bukkit.Location;

public class Arena {
    private String name;
    private Location spawn1;
    private Location spawn2;
    private Location middle;
    private boolean inUse;

    public Arena(String name) {
        this.name = name;
        this.inUse = false;
    }

    public Arena(String name, Location spawn1, Location spawn2, Location middle) {
        this.name = name;
        this.spawn1 = spawn1;
        this.spawn2 = spawn2;
        this.middle = middle;
        this.inUse = false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getSpawn1() {
        return spawn1 != null ? spawn1.clone() : null;
    }

    public void setSpawn1(Location spawn1) {
        this.spawn1 = spawn1 != null ? spawn1.clone() : null;
    }

    public Location getSpawn2() {
        return spawn2 != null ? spawn2.clone() : null;
    }

    public void setSpawn2(Location spawn2) {
        this.spawn2 = spawn2 != null ? spawn2.clone() : null;
    }

    public Location getMiddle() {
        return middle != null ? middle.clone() : null;
    }

    public void setMiddle(Location middle) {
        this.middle = middle != null ? middle.clone() : null;
    }

    public boolean isInUse() {
        return inUse;
    }

    public void setInUse(boolean inUse) {
        this.inUse = inUse;
    }

    public boolean isComplete() {
        return spawn1 != null && spawn2 != null && middle != null;
    }
}

