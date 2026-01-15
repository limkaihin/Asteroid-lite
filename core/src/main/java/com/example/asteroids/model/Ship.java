package com.example.asteroids.model;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class Ship {
    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public float angleDeg = 90f; // pointing up
    public float radius = 12f;

    public float thrustPower = 280f;
    public float maxSpeed = 420f;
    public float angularSpeedDeg = 180f;

    public void thrust(float dt) {
        float rad = angleDeg * MathUtils.degRad;
        float ax = MathUtils.cos(rad) * thrustPower;
        float ay = MathUtils.sin(rad) * thrustPower;
        vel.x += ax * dt;
        vel.y += ay * dt;
        if (vel.len2() > maxSpeed * maxSpeed) vel.setLength(maxSpeed);
    }
}
