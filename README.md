# Asteroids-lite (libGDX, Desktop)

A small Asteroids-inspired arcade game built with libGDX for **desktop** (LWJGL3 backend).

## Features
- Ship rotation + forward/backward thrust
- Bullets with cooldown
- Asteroids drift and wrap around the screen
- Bullet–asteroid collision (asteroids split)
- Ship–asteroid collision (game over)
- Simple scenes: Menu → Play → Game Over

## Controls (Updated)
- **A / D** or **Left / Right**: Rotate
- **W** or **Up**: Thrust forward
- **S** or **Down**: Thrust backward (reverse/brake)
- **Space**: Shoot
- **N**: Spawn extra asteroids (stress test)
- **Esc**: Back to menu

## Requirements
- Java (JDK 17+ recommended)
- Gradle wrapper included in the project (`gradlew` / `gradlew.bat`)

## How to run (Desktop)

From the project root:

### Windows (PowerShell / CMD)
```powershell
.\gradlew.bat lwjgl3:run
