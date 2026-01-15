package com.example.asteroids.model;

import com.badlogic.gdx.math.Vector2;

public class Bullet {
    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public float radius = 3f;

    public float life = 1.1f; // seconds
    public boolean alive = true;

    public void update(float dt) {
        pos.mulAdd(vel, dt);
        life -= dt;
        if (life <= 0f) alive = false;
    }
}
