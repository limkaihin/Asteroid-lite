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

    public void thrust(float dt, float direction) {
    // direction: +1 forward, -1 backward
    float rad = angleDeg * com.badlogic.gdx.math.MathUtils.degRad;
    float ax = com.badlogic.gdx.math.MathUtils.cos(rad) * thrustPower * direction;
    float ay = com.badlogic.gdx.math.MathUtils.sin(rad) * thrustPower * direction;

    vel.x += ax * dt;
    vel.y += ay * dt;

    if (vel.len2() > maxSpeed * maxSpeed) vel.setLength(maxSpeed);
}

}
