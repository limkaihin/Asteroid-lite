package com.example.asteroids.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.example.asteroids.AsteroidsGame;

public class MenuScreen extends ScreenAdapter {
    private final AsteroidsGame game;
    private SpriteBatch batch;
    private BitmapFont font;

    public MenuScreen(AsteroidsGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new PlayScreen(game));
            return;
        }

        Gdx.gl.glClearColor(0.05f, 0.06f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        font.draw(batch, "ASTEROIDS-LITE", 60, 420);
        font.draw(batch, "Controls:", 60, 380);
        font.draw(batch, "A / D or LEFT / RIGHT = Rotate", 60, 360);
        font.draw(batch, "W or UP = Thrust forward", 60, 340);
        font.draw(batch, "S or DOWN = Thrust backward", 60, 320);
        font.draw(batch, "SPACE = Shoot", 60, 300);
        font.draw(batch, "N = Spawn many asteroids (stress test)", 60, 280);
        font.draw(batch, "ESC = Back to menu", 60, 260);
        font.draw(batch, "Press ENTER/SPACE to start", 60, 220);
        batch.end();
        }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}
