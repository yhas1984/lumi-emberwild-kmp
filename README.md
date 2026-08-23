# Lumi: Emberwild — Kotlin Multiplatform

Reescritura nativa del juego para Android + iOS con monetización (ads + IAP).

## Módulos
- `shared`: lógica y datos del juego en commonMain (port de la versión TypeScript, con tests).
- `androidApp`: app Android (Compose, minSdk 24 / target 36).
- `iosApp`: app iOS (pendiente F0+, requiere macOS/Xcode o CI).

## Requisitos
- JDK 17+
- Android SDK (platforms;android-36, build-tools) con `ANDROID_HOME` definido
- Para iOS: macOS con Xcode

## Comandos (cuando el wrapper esté generado)
```
./gradlew :shared:allTests        # tests multiplataforma
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:bundleRelease
```

## Estado (F0)
- [x] Workspace Gradle KMP (Kotlin 2.1.21, AGP 8.10.1, compileSdk 36)
- [x] Port de datos/balance: habilidades (10), enemigos (6), dificultades (4), misiones (13)
- [x] Core: RNG determinista + matemáticas
- [x] Tests comunes
- [ ] Gradle wrapper (generar con `gradle wrapper --gradle-version 8.11.1`)
- [ ] Primer build Android
