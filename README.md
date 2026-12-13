# Tetris Game (Java)

A desktop **Java** Tetris game featuring sound effects (`sounds/`), local leaderboard persistence (`leaderboard.txt`, `KetQuaNguoiChoi.txt`), and SQL database integration (`tetris_db.sql`).

## Architecture Overview

- **Game Entry & Loop (`Main.java`)**: Handles board state, tetromino rotation/collision, scoring, and audio playback (`bgm.wav`, `clear.wav`, `lock.wav`, `rotate.wav`, `gameover.wav`).
- **Persistence (`tetris_db.sql`, `leaderboard.txt`)**: Stores player scores and leaderboard rankings.

## Local Setup & Verification

```bash
# 1. (Optional) Initialize database schema from tetris_db.sql

# 2. Compile and run
javac Main.java
java Main
```

[![CI](https://github.com/teddy04092006-sudo/tetris_game/actions/workflows/ci.yml/badge.svg)](https://github.com/teddy04092006-sudo/tetris_game/actions/workflows/ci.yml)
