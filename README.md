# Racing Game – Adi Simhony

An Android dodge game with a kitchen theme. Play as a chef navigating 5 lanes, avoiding falling knives and collecting coins.

## Gameplay

- The chef starts in the center lane (lane 3 of 5)
- Knives fall from the top — dodge them or lose a life
- Collect coins to boost your score
- You have 3 lives; losing all ends the game
- **Score = Distance (meters) + Coins collected**

## Game Modes

| Mode | Speed | Controls |
|------|-------|----------|
| Slow | 15 px/tick | Left / Right buttons |
| Fast | 25 px/tick | Left / Right buttons |
| Sensor | 15 px/tick | Tilt the device |

In Sensor Mode, tilt left/right to move the chef. A 500ms debounce and a threshold of ±6 on the accelerometer X-axis prevent jittery movement.

## Screens

### Menu (`MenuActivity`)
Three play buttons (Slow / Fast / Sensor) and a shortcut to the High Scores screen.

### Game (`MainActivity`)
- Odometer displays real-time distance and coin count
- Heart icons track remaining lives
- On game over: if the score enters the top 10, a dialog prompts for a player name and the result is saved with the device's last known GPS location

### High Scores (`HighScoresActivity`)
Two fragments displayed vertically:
- **Top – Scores table (`ScoresFragment`):** ranks 1–10 with player name, score, and date; height adjusts dynamically to the number of entries
- **Bottom – Map (`MapFragment`):** OpenStreetMap (OSMDroid) showing a marker for each recorded score location; tapping a row in the table animates the map to that location

## Architecture

```
com.example.racinggameadisimhony
├── MenuActivity          – entry point, mode selection
├── MainActivity          – game loop, collision detection, score saving
├── HighScoresActivity    – hosts the two fragments
├── ScoresFragment        – RecyclerView top-10 table
├── MapFragment           – OSMDroid map with score markers
├── ScoreAdapter          – RecyclerView adapter for score rows
├── ScoreEntry            – data class (name, score, lat, lng, timestamp)
└── ScoreManager          – SharedPreferences persistence (top 10, Gson serialization)
```

## Permissions

| Permission | Purpose |
|------------|---------|
| `INTERNET` | Load OpenStreetMap tiles |
| `ACCESS_FINE_LOCATION` | Tag high scores with GPS coordinates |
| `ACCESS_COARSE_LOCATION` | Fallback location |

## Dependencies

```kotlin
implementation("org.osmdroid:osmdroid-android:6.1.17")
implementation("com.google.code.gson:gson:2.10.1")
```

## Assets required

| File | Location | Description |
|------|----------|-------------|
| `kitchen_background` | `res/drawable` | Background image |
| `chef_icon` | `res/drawable` | Player character |
| `knife_icon` | `res/drawable` | Obstacle |
| `ic_coin` | `res/drawable` | Collectible coin |
| `heart_icon` | `res/drawable` | Life indicator |
| `arrow_icon` | `res/drawable` | Left/right control buttons |
| `crash.mp3/ogg` | `res/raw` | Sound on collision |

## Minimum SDK

API 26 (Android 8.0)
