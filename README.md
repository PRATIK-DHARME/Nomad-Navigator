# Nomad Navigator

A free, open-source travel guide Android app built with Kotlin and Jetpack Compose for your college mini-project.

## Features
- Suggests nearby hotels, restaurants, attractions, and essentials based on your location
- Combines Geoapify Places API with OpenStreetMap Overpass and Wikidata/Wikipedia enrichment
- Save favorite places for offline access
- Simple, modern UI with category filters and search radius slider
- Built with Jetpack Compose, Hilt, Room, Retrofit, and Google Play Services Location

## Setup Instructions

1. **Clone the project** and open in Android Studio (Giraffe or newer recommended).
2. **Get a free Geoapify Places API key:**
   - Register at https://www.geoapify.com/
   - Copy your API key
3. **Add your API key:**
   - Create a file named `local.properties` in the project root (next to `gradlew`)
   - Add this line:
     ```
   geoapify.apiKey=YOUR_API_KEY_HERE
     ```
4. **Build and run the app** on an emulator or device with location enabled.

## Running & Testing

- **Sync & Build:** In Android Studio, click *Sync Project with Gradle Files* and then *Build > Make Project*.
- **Run on emulator/device:** Click the green Run arrow, choose a device (Pixel emulator API 34 recommended), grant location permission when prompted.
- **Unit tests:** From *Gradle* tool window, run `Tasks > verification > test` or execute `./gradlew test` from the terminal.
- **Instrumented tests:** Connect an emulator/device and run `app > androidTest > ExampleInstrumentedTest` from the *Project* view or with `./gradlew connectedAndroidTest`.

## Tips for the Demo

- Try toggling between categories and expanding the search radius for different recommendations.
- Save a few places and open the Saved screen to show offline-ready favorites.
- If no results appear, double-check the API key and that location services are enabled on the device/emulator.

## Permissions
- Location (foreground): to suggest places near you
- Internet: to fetch data from Geoapify, Overpass, and Wikimedia

## Free & Open Source
- All dependencies are free and open source
- No paid APIs or services required

## Project Structure
- `app/src/main/java/com/example/nomadnavigator/` — Main app code
- `data/` — API, database, and repository logic
- `domain/` — Models and use cases
- `ui/` — Compose screens and navigation

## Customization Ideas
- Add offline map support
- Integrate more APIs (weather, events)
- Add user reviews or ratings

## License
MIT (for your college use)
