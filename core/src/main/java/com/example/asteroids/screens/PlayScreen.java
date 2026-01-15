package com.example.asteroids.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.example.asteroids.AsteroidsGame;
import com.example.asteroids.model.Asteroid;
import com.example.asteroids.model.Bullet;
import com.example.asteroids.model.Ship;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PlayScreen extends ScreenAdapter {
    private final AsteroidsGame game;

    private static final float WORLD_W = 800f;
    private static final float WORLD_H = 600f;

    private OrthographicCamera cam;
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;

    private Ship ship;
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Asteroid> asteroids = new ArrayList<>();

    private float shootCooldown = 0f;
    private int score = 0;
    private float invuln = 1.0f;

    public PlayScreen(AsteroidsGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        cam = new OrthographicCamera(WORLD_W, WORLD_H);
        cam.position.set(WORLD_W / 2f, WORLD_H / 2f, 0f);
        cam.update();

        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();

        ship = new Ship();
        ship.pos.set(WORLD_W / 2f, WORLD_H / 2f);

        spawnInitialAsteroids();
    }

    private void spawnInitialAsteroids() {
        asteroids.clear();
        for (int i = 0; i < 6; i++) {
            spawnAsteroidRandom(48f);
        }
    }

    private void spawnAsteroidRandom(float radius) {
        Asteroid a = new Asteroid(radius);

        // Spawn away from ship
        Vector2 p = new Vector2();
        do {
            p.set(MathUtils.random(0f, WORLD_W), MathUtils.random(0f, WORLD_H));
        } while (p.dst2(ship.pos) < 140f * 140f);

        a.pos.set(p);

        float speed = MathUtils.random(40f, 130f) * (48f / radius);
        float ang = MathUtils.random(0f, 360f) * MathUtils.degRad;
        a.vel.set(MathUtils.cos(ang), MathUtils.sin(ang)).scl(speed);

        asteroids.add(a);
    }

    private void splitAsteroid(Asteroid a) {
        a.alive = false;
        score += (int)(100f * (48f / a.radius));

        if (a.radius <= 18f) return;

        float newR = a.radius * 0.6f;

        for (int i = 0; i < 2; i++) {
            Asteroid child = new Asteroid(newR);
            child.pos.set(a.pos);

            float speed = MathUtils.random(80f, 170f) * (48f / newR);
            float ang = MathUtils.random(0f, 360f) * MathUtils.degRad;
            child.vel.set(MathUtils.cos(ang), MathUtils.sin(ang)).scl(speed);

            asteroids.add(child);
        }
    }

    private void handleInput(float dt) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // rotate: arrows OR A/D
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A))
            ship.angleDeg += ship.angularSpeedDeg * dt;

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D))
            ship.angleDeg -= ship.angularSpeedDeg * dt;

        // thrust forward: Up OR W
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W))
            ship.thrust(dt, +1f);

        // thrust backward: Down OR S
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S))
            ship.thrust(dt, -1f);


        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            for (int i = 0; i < 40; i++) spawnAsteroidRandom(32f);
        }

        shootCooldown -= dt;
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && shootCooldown <= 0f) {
            shoot();
            shootCooldown = 0.18f;
        }
    }

    private void shoot() {
        Bullet b = new Bullet();

        float rad = ship.angleDeg * MathUtils.degRad;
        Vector2 dir = new Vector2(MathUtils.cos(rad), MathUtils.sin(rad));

        b.pos.set(ship.pos).mulAdd(dir, ship.radius + 6f);
        b.vel.set(ship.vel).mulAdd(dir, 520f);

        bullets.add(b);
    }

    private void updateWorld(float dt) {
        // ship movement
        ship.pos.mulAdd(ship.vel, dt);
        ship.vel.scl(1f - Math.min(1f, 0.35f * dt)); // light damping
        wrap(ship.pos);

        // bullets
        for (Bullet b : bullets) {
            b.update(dt);
            wrap(b.pos);
        }
        bullets.removeIf(b -> !b.alive);

        // asteroids
        for (Asteroid a : asteroids) {
            if (!a.alive) continue;
            a.pos.mulAdd(a.vel, dt);
            wrap(a.pos);
        }

        // collisions: bullets vs asteroids
        for (Bullet b : bullets) {
            if (!b.alive) continue;
            for (Asteroid a : asteroids) {
                if (!a.alive) continue;
                if (circlesOverlap(b.pos, b.radius, a.pos, a.radius)) {
                    b.alive = false;
                    splitAsteroid(a);
                    break;
                }
            }
        }

        // collisions: ship vs asteroids
        if (invuln > 0f) invuln -= dt;
        if (invuln <= 0f) {
            for (Asteroid a : asteroids) {
                if (!a.alive) continue;
                if (circlesOverlap(ship.pos, ship.radius, a.pos, a.radius)) {
                    game.setScreen(new GameOverScreen(game, score));
                    return;
                }
            }
        }

        // cleanup dead asteroids
        Iterator<Asteroid> it = asteroids.iterator();
        while (it.hasNext()) {
            if (!it.next().alive) it.remove();
        }

        // keep some asteroids around
        if (asteroids.size() < 4) {
            spawnAsteroidRandom(48f);
        }
    }

    private boolean circlesOverlap(Vector2 p1, float r1, Vector2 p2, float r2) {
        float rr = r1 + r2;
        return p1.dst2(p2) <= rr * rr;
    }

    private void wrap(Vector2 p) {
        if (p.x < 0) p.x += WORLD_W;
        if (p.x >= WORLD_W) p.x -= WORLD_W;
        if (p.y < 0) p.y += WORLD_H;
        if (p.y >= WORLD_H) p.y -= WORLD_H;
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 1f / 30f);

        handleInput(dt);
        updateWorld(dt);

        Gdx.gl.glClearColor(0.03f, 0.03f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapes.setProjectionMatrix(cam.combined);

        // draw outlines
        shapes.begin(ShapeRenderer.ShapeType.Line);

        // ship (triangle)
        drawShip();

        // bullets
        for (Bullet b : bullets) {
            shapes.circle(b.pos.x, b.pos.y, b.radius, 10);
        }

        // asteroids
        for (Asteroid a : asteroids) {
            shapes.circle(a.pos.x, a.pos.y, a.radius, 18);
        }

        shapes.end();

        // HUD
        batch.setProjectionMatrix(cam.combined);
        batch.begin();
        font.draw(batch, "Score: " + score, 10, WORLD_H - 10);
        font.draw(batch, "Asteroids: " + asteroids.size() + "  Bullets: " + bullets.size(), 10, WORLD_H - 30);
        if (invuln > 0f) font.draw(batch, "Spawn shield...", 10, WORLD_H - 50);
        batch.end();
    }

    private void drawShip() {
        float rad = ship.angleDeg * MathUtils.degRad;
        Vector2 forward = new Vector2(MathUtils.cos(rad), MathUtils.sin(rad));
        Vector2 right = new Vector2(-forward.y, forward.x);

        Vector2 tip = new Vector2(ship.pos).mulAdd(forward, ship.radius + 6f);
        Vector2 left = new Vector2(ship.pos)
                .mulAdd(forward, -ship.radius * 0.6f)
                .mulAdd(right, ship.radius * 0.8f);
        Vector2 rgt = new Vector2(ship.pos)
                .mulAdd(forward, -ship.radius * 0.6f)
                .mulAdd(right, -ship.radius * 0.8f);

        shapes.line(tip, left);
        shapes.line(left, rgt);
        shapes.line(rgt, tip);

        // tiny thrust indicator when holding UP
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            Vector2 back = new Vector2(ship.pos).mulAdd(forward, -ship.radius - 4f);
            shapes.line(back, new Vector2(back).mulAdd(right, 4f));
            shapes.line(back, new Vector2(back).mulAdd(right, -4f));
        }
    }

    @Override
    public void resize(int width, int height) {
        // fixed world; no viewport scaling in this minimal example
    }

    @Override
    public void dispose() {
        if (shapes != null) shapes.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}
