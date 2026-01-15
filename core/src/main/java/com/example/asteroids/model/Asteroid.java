package com.example.asteroids.model;

import com.badlogic.gdx.math.Vector2;

public class Asteroid {
    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public float radius;
    public boolean alive = true;

    public Asteroid(float radius) {
        this.radius = radius;
    }
}
