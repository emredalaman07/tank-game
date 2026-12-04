package com.emredalaman.tankgame.entity;

public interface Damageable {

    boolean takeDamage(int amount);

    boolean isDestroyed();
}
