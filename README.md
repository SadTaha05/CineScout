# 🎬 CineScout

**A native Android movie discovery app that recommends films from the mood of the scene around you.**

CineScout is built with Kotlin and Jetpack Compose. Users can browse and search movies and actors from [TMDB](https://www.themoviedb.org/). They can rate films, keep a personal watch library and save favourites. The standout feature is **Mood Match**: point the camera at your surroundings, and CineScout analyses the colours and light of the scene and suggests movie genres that fit the vibe.

> Individual project by **Taha Sad**, Computer Science & Technology, Nanjing University of Information Science & Technology (NUIST).

---

## ✨ Features

| Area | What it does |
|---|---|
| **Mood Match (camera)** | Captures a photo with CameraX, samples its pixels, and classifies the scene (e.g. *Dark & moody*, *Warm & cozy*, *Cool & peaceful*, *Colorful & energetic*). It maps the vibe to TMDB genres and fetches matching movies. |
| **Discover** | Popular and top-rated movies, search, and movie details with poster, overview and rating. |
| **Actors** | Browse actors, view details and filmography, and save favourite actors. |
| **Personal library** | Mark movies as ✅ Watched, 🔖 Want to Watch, ⏳ Continue Later or 🚫 Not Interested. |
| **Ratings** | Rate movies with stars and review them in *My Ratings*. |
| **Favourites** | Heart movies and actors, with animated neon buttons. |
| **Accounts** | Local sign up and log in. Passwords are stored as SHA-256 hashes, and each user's data is separate. |
| **UI** | Material 3, a custom animated "cosmic" background, a hero header and a navigation drawer. |

## 🧠 How Mood Match works

`util/MoodAnalyzer.kt` implements a lightweight, rule-based colour analysis:

1. **Sampling:** it reads a grid of about 60 × 60 pixels from the captured bitmap rather than every pixel, which keeps it fast on-device.
2. **Features:** it computes the average R, G and B values and derives
   - **brightness** = (R + G + B) / 3
   - **warmth** = R − B
   - **colour spread** = |R−G| + |G−B| + |B−R|
   - the **dominant channel**
3. **Classification:** thresholds on these features map the scene to one of seven vibes:

   | Vibe | Rule (simplified) | Suggested genres |
   |---|---|---|
   | Dark & moody | brightness ≤ 75 | Thriller, Crime, Horror |
   | Bright & calm | brightness ≥ 185 and low spread | Family, Adventure, Comedy |
   | Warm & cozy | warmth ≥ 30 | Romance, Drama, Comedy |
   | Cool & peaceful | blue dominant | Sci-Fi, Mystery, Romance |
   | Fresh & natural | green dominant | Fantasy, Adventure, Animation |
   | Colorful & energetic | spread ≥ 160 | Action, Sci-Fi, Comedy |
   | Neutral | otherwise | Drama, Mystery, Comedy |

4. **Recommendation:** the genre IDs are sent to TMDB's discover endpoint. Results from up to two genres are merged, de-duplicated and trimmed to 20 movies.

*Planned:* replace the hand-tuned rules with a small on-device CNN (e.g. TensorFlow Lite) trained to predict scene mood.

## 🏗️ Architecture

```
app/src/main/java/com/taha/cinescout/
├── data/
│   ├── remote/       # Retrofit TMDB API + DTOs
│   ├── local/        # Room database, entities and DAOs (users, favourites, ratings, library)
│   ├── repository/   # MovieRepository, ActorRepository (single source of truth)
│   └── di/           # Network module (OkHttp + logging interceptor)
├── model/            # UI models (Movie, Actor, ...)
├── ui/
│   ├── viewmodel/    # MVVM ViewModels + factories, StateFlow
│   ├── auth/         # Local authentication and session
│   ├── components/   # Reusable Compose components
│   ├── theme/        # Material 3 theme
│   └── *Screen.kt    # Compose screens + Navigation
└── util/MoodAnalyzer.kt
```

**Pattern:** MVVM with a repository layer. The UI observes ViewModel state, and ViewModels call repositories, which combine the remote (TMDB) and local (Room) sources.

## 🛠️ Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Async:** Kotlin Coroutines, StateFlow
- **Networking:** Retrofit, Gson, OkHttp logging interceptor
- **Images:** Coil
- **Persistence:** Room (with KSP)
- **Camera:** CameraX
- **API:** The Movie Database (TMDB)
- **Min SDK:** 24 · **Target SDK:** 36

## 🚀 Getting started

1. Clone the repo and open it in **Android Studio**.
2. Get a free API key from [TMDB](https://www.themoviedb.org/settings/api).
3. Add it to `local.properties` in the project root. This file is git-ignored, so never commit it.
   ```properties
   TMDB_API_KEY=your_key_here
   ```
4. Sync Gradle and run on a device or emulator. Mood Match needs a camera.

## 🗺️ Roadmap

- [ ] ML-based mood classification (TFLite) instead of rules
- [ ] Personalised recommendations from the user's ratings
- [ ] Cloud sync of library and ratings
- [ ] Unit and UI tests

## 🙏 Acknowledgements

This product uses the TMDB API but is not endorsed or certified by TMDB.
