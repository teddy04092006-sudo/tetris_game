# Tetris Game (Java)

A desktop **Java** Tetris game featuring sound effects (`sounds/`), local leaderboard persistence (`leaderboard.txt`, `KetQuaNguoiChoi.txt`), and SQL database integration (`tetris_db.sql`).

## Architecture Overview

- **Game Entry & Loop (`Main.java`)**: Handles board state, tetromino rotation/collision, scoring, and audio playback (`bgm.wav`, `clear.wav`, `lock.wav`, `rotate.wav`, `gameover.wav`).
- **Persistence (`tetris_db.sql`, `leaderboard.txt`)**: Stores player scores and leaderboard rankings.
