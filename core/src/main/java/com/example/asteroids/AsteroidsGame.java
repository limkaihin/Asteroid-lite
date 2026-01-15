package com.example.asteroids;

import com.badlogic.gdx.Game;
import com.example.asteroids.screens.MenuScreen;

public class AsteroidsGame extends Game {
    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }
}
