# PUSH_TO_GITHUB.md

Este proyecto está en `/media/yhas/_dde_data/home/yhas/deepseek_harness/lumi-emberwild-kmp`.

## Repo destino
https://github.com/yhas1984/lumi-emberwild-kmp

## Comandos para subirlo (ejecutar en una terminal con el entorno DSH funcionando)

```bash
cd /media/yhas/_dde_data/home/yhas/deepseek_harness/lumi-emberwild-kmp

# Configurar el remoto (solo la primera vez)
git remote remove origin 2>/dev/null
git remote add origin https://github.com/yhas1984/lumi-emberwild-kmp.git

# Si la rama main local no existe, crearla
git checkout -B main

# Añadir TODO (excluyendo el repo original de Capacitor y builds intermedias)
echo "node_modules/" >> .gitignore
echo "android/app/build/" >> .gitignore
echo "android/build/" >> .gitignore
echo "android/.gradle/" >> .gitignore
echo "android/captures/" >> .gitignore
echo "android/local.properties" >> .gitignore
echo "shared/build/" >> .gitignore
echo "dist/" >> .gitignore
echo ".gradle/" >> .gitignore
echo ".idea/" >> .gitignore
echo "*.iml" >> .gitignore
echo ".kotlin/" >> .gitignore
echo "iosApp/Pods/" >> .gitignore
echo "iosApp/*.xcuserdata/" >> .gitignore

git add -A
git commit -m "Lumi: Fractured Realms V0.1 (KMP rewrite scaffolding)

- Kotlin Multiplatform workspace (Kotlin 2.1.21, AGP 8.10.1, CMP 1.8.2, SDK 36)
- Pure-Kotlin game core: shared simulation, ability runtime, Golem boss,
  GameSession facade, revive flow, chests, save v3 with migration,
  endless mode, account progression, onboarding, event buffer
- Pixel-art assets (Lumi, 6 enemies, Golem, world tiles, pickups, VFX)
- Design documents in docs/
- Android entry + virtual joystick"
git push -u origin main --force
```

## Después de subirlo, los compañeros de juego (futuras rondas)
- Ejecutar Phase 0 → Phase 1 → ... del Prompt maestro cuando bash funcione.
- Implementar las 12 habilidades de V0.1 + fusiones + Evs + ascensiones + companions + Endless + Mutations + Codex.
