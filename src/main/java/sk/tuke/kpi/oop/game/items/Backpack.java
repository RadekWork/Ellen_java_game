package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.ActorContainer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Backpack implements ActorContainer<Collectible> {

    private String name;
    private int capacity;
    private List<Collectible> items;

    public Backpack(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public List<Collectible> getContent() {
        return new ArrayList<>(items); // Return a copy
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getSize() {
        return items.size();
    }

    @Override
    public void add(Collectible item) {
        if (items.size() < capacity) {
            items.add(item);
        } else {
            throw new IllegalStateException(name + " is full");
        }
    }

    @Override
    public void remove(Collectible item) {
        items.remove(item);
    }

    @Override
    public Collectible peek() {
        if (items.isEmpty()) {
            return null;
        }
        return items.get(items.size() - 1);
    }

    @Override
    public void shift() {
        if (!items.isEmpty()) {
            Collections.rotate(items, 1);
        }
    }

    @Override
    public Iterator<Collectible> iterator() {
        return items.iterator();
    }
}
