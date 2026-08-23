Actúa como un **Lead Game Developer, Gameplay Programmer, Technical Game Designer y Software Architect**.

Debes construir un videojuego web mobile-first llamado:

# Lumi: Fractured Realms

Lee todas las instrucciones antes de modificar código.

Tu prioridad NO es implementar la mayor cantidad posible de funcionalidades.

Tu prioridad es crear primero un **vertical slice extremadamente jugable, estable y divertido**.

---

# PRINCIPIO FUNDAMENTAL

El juego es un survivor roguelite.

La fantasía principal es:

> El jugador empieza relativamente débil y durante aproximadamente 10 minutos crea una build progresivamente más poderosa hasta poder generar combinaciones visualmente absurdas capaces de destruir hordas enteras.

La diversión debe proceder principalmente de:

- movimiento;
- hordas;
- ataques automáticos;
- XP;
- Level Ups;
- decisiones;
- evolución;
- sinergias;
- fusiones.

No priorices tienda, backend ni monetización durante las primeras fases.

---

# STACK

Utiliza:

- TypeScript;
- Phaser 3;
- Vite;
- HTML5;
- CSS.

Persistencia inicial:

- localStorage.

Preparar arquitectura para integrar posteriormente:

- React;
- Supabase;
- Capacitor;
- Android;
- Google Play Billing;
- AdMob.

NO integrar servicios externos todavía.

---

# MOBILE FIRST

Orientación principal:

**portrait**

Resolución lógica recomendada:

**720x1280**

Debe funcionar también en desktop.

Desktop:

- WASD;
- arrows;
- Space para habilidad activa.

Mobile:

- joystick virtual;
- botón de habilidad activa.

---

# REGLA DE DESARROLLO

NO construyas todo el documento en una única iteración.

Trabaja por fases.

Después de cada fase:

1. ejecuta TypeScript checks;
2. ejecuta build;
3. corrige errores;
4. verifica manualmente la funcionalidad;
5. solo entonces continúa.

Si una fase no funciona, NO avances a la siguiente.

---

# FASE 0 — INSPECCIÓN

Antes de escribir código:

1. inspecciona completamente el repositorio;
2. identifica archivos existentes;
3. identifica dependencias;
4. identifica posibles conflictos;
5. determina si existe ya un proyecto Phaser/Vite;
6. no borres trabajo existente sin necesidad.

Después crea un breve plan técnico.

---

# ARQUITECTURA

Organiza aproximadamente:

```text
src/

game/
  scenes/
  entities/
  systems/
  abilities/
  enemies/
  bosses/
  companions/

data/
  abilities/
  enemies/
  bosses/
  companions/
  loot/
  fusionRecipes/

managers/
  GameManager
  SaveManager
  AbilityManager
  FusionManager
  EnemyManager
  SpawnManager
  AudioManager

services/
  AnalyticsService
  AdService
  PurchaseService

ui/

types/

utils/
```

No crear un único archivo gigantesco.

Intentar mantener archivos por debajo de aproximadamente 300 líneas cuando tenga sentido.

---

# DATA-DRIVEN

Habilidades, enemigos, evoluciones, fusiones y companions deben definirse mediante configuraciones.

NO hardcodear toda la lógica de contenido dentro de las escenas.

Ejemplo conceptual:

```ts
interface AbilityDefinition {
  id: string;
  name: string;
  element: ElementType;
  maxLevel: number;
  rarity: Rarity;
}
```

Las recetas de fusión deben tener su propio sistema.

---

# FASE 1 — GAMEPLAY MÍNIMO

Construir exclusivamente:

- arena;
- Lumi;
- movimiento;
- cámara;
- enemigos básicos;
- auto attack;
- daño;
- HP;
- muerte;
- XP drops;
- recolección de XP;
- Level Up.

No implementar todavía fusiones.

El resultado debe ser ya jugable.

---

# LUMI

Forma inicial:

## Wanderer Lumi

Ataque:

**Star Bolt**

Ataca automáticamente al enemigo más cercano.

Pasiva:

cada 20 enemigos derrotados:

+3% Attack Speed temporal.

Máximo 5 stacks.

---

# ACTIVE ABILITY

Implementar:

## Celestial Burst

Se carga mediante eliminaciones.

Mostrar indicador visible.

Al activarse:

- pequeña ralentización;
- explosión circular;
- proyectiles astrales;
- Attack Speed temporal.

Cooldown/carga deben ser configurables.

---

# FASE 2 — JUICE

Antes de añadir profundidad implementar:

- hit flash;
- screen shake;
- partículas;
- floating damage;
- enemy death feedback;
- XP attraction;
- Level Up animation;
- button feedback;
- pequeñas transiciones.

Debe sentirse como videojuego, no como demo técnica.

Evitar efectos que reduzcan demasiado la legibilidad.

---

# FASE 3 — HABILIDADES

Implementar inicialmente:

1. Star Bolt
2. Fire Orb
3. Meteor
4. Chain Lightning
5. Static Field
6. Frost Nova
7. Ice Spears
8. Tornado
9. Wind Blades
10. Astral Mines
11. Shooting Stars
12. Gravity Well

Cada una debe tener:

- nivel 1–5;
- configuración;
- stats;
- comportamiento individual;
- mejoras perceptibles.

---

# LEVEL UP

Mostrar 3 opciones aleatorias.

Permitir:

## Reroll

Cambia las tres opciones.

## Banish

Elimina una habilidad del pool durante esa run.

El sistema debe preservar suficiente RNG para que las runs no sean idénticas.

---

# SLOTS

Número inicial:

5.

Las habilidades ocupan slots.

Una fusión puede consumir dos habilidades y devolver una nueva habilidad fusionada ocupando solamente un slot.

Esto libera espacio.

---

# FASE 4 — EVOLUCIONES

Al alcanzar nivel máximo:

NO evolucionar automáticamente.

Presentar varias rutas.

Ejemplo:

## Fire Orb

- Inferno Core;
- Dragonfire;
- Solar Orbit.

La elección debe modificar la habilidad.

Diseñar el sistema de evoluciones de forma genérica.

No implementar cada evolución mediante hacks específicos dentro de GameScene.

---

# FASE 5 — ELEMENTOS

Implementar inicialmente:

```text
Fire
Storm
Frost
Wind
Astral
```

Crear sistema preparado para reacciones.

Ejemplos:

```text
Fire + Wind
→ Firestorm
```

```text
Frozen + Impact
→ Shatter
```

No implementar ventajas simples estilo piedra-papel-tijera.

---

# FASE 6 — FUSIONES

Crear FusionManager.

Implementar recetas configurables.

Recetas iniciales:

```text
Fire Orb + Tornado
→ Hellfire Tornado

Chain Lightning + Tornado
→ Tempest

Meteor + Frost Nova
→ Comet Impact

Meteor + Chain Lightning
→ Thunder Meteors

Ice Spears + Wind Blades
→ Crystal Storm

Gravity Well + Meteor
→ Gravity Star

Gravity Well + Chain Lightning
→ Blackout

Fire Orb + Frost Nova
→ Thermal Shock

Tornado + Frost Nova
→ Whiteout

Star Bolt + Chain Lightning
→ Starstorm

Shooting Stars + Meteor
→ Starfall

Astral Mines + Ice Spears
→ Astral Crystals

Wind Blades + Fire Orb
→ Razor Inferno

Ice Spears + Static Field
→ Supernova Shards

Gravity Well + Tornado
→ Singularity
```

Las fusiones deben:

- cambiar claramente el gameplay;
- tener efectos visuales propios;
- sentirse considerablemente más fuertes;
- liberar slots cuando corresponda.

---

# FUSIONES SECRETAS

Implementar arquitectura que permita recetas ocultas.

Primeras:

```text
Hellfire Tornado
+
Gravity Star
→
Solar Apocalypse
```

```text
Starstorm
+
Whiteout
→
Celestial Blizzard
```

```text
Singularity
+
Thunder Meteors
+
Celestial Burst evolved
→
Event Horizon
```

Las fusiones secretas NO deben aparecer inicialmente explicadas al jugador.

---

# EVENT HORIZON

Debe convertirse en una prueba de espectáculo visual.

Al activarse:

1. distorsionar ligeramente pantalla;
2. generar una singularidad central;
3. atraer enemigos;
4. lanzar rayos;
5. aumentar intensidad;
6. producir enorme explosión;
7. eliminar grandes grupos.

Optimizar para evitar caídas extremas de FPS.

---

# FASE 7 — ENEMIGOS

Implementar:

## Slime
lento.

## Bat
rápido.

## Spider
movimiento irregular.

## Thornling
ataque a distancia.

## Mushroom
explota.

## Corrupted Wolf
charge attack.

Cada enemigo debe exigir un comportamiento ligeramente diferente del jugador.

---

# SPAWN SYSTEM

Crear SpawnManager.

La densidad debe aumentar progresivamente.

Objetivo:

inicio:

pocos enemigos.

Final:

hordas enormes.

El juego debe intentar mantener buen rendimiento incluso con cientos de entidades.

Utilizar:

- object pooling cuando ayude;
- límites razonables;
- reciclaje de proyectiles;
- optimización de partículas.

---

# FASE 8 — ELITES Y BOSSES

Implementar:

## Brood Mother

Genera arañas.

## Hollow Guardian

Genera raíces.

---

## Rift Hound

Aproximadamente minuto 3.

Ataques:

- charge;
- short teleport;
- rift trails.

---

## Spore King

Aproximadamente minuto 6.

Ataques:

- poison clouds;
- minions;
- explosions.

---

# BOSS FINAL

Aproximadamente minuto 10:

# The Rootless King

Tres fases.

## Fase 1

- roots;
- projectiles;
- summons.

## Fase 2

Rompe máscara.

Mayor movilidad.

## Fase 3

Al 20% HP:

- fractura visual del escenario;
- bullet hell;
- patrones rápidos.

Mostrar boss HP bar.

---

# FASE 9 — WORLD

Crear:

# The Shattered Grove

Evolución temporal:

## 0–3 minutos

Bosque hermoso.

## 3–6

Pequeñas fracturas.

## 6–9

Corrupción.

## 9–10

Distorsión dimensional.

Cambiar gradualmente:

- iluminación;
- partículas;
- música hooks;
- decoración;
- ambiente.

No cambiar bruscamente toda la escena.

---

# FASE 10 — ENDLESS

Después de derrotar al boss:

mostrar:

```text
VICTORY

CLAIM REWARDS

ENTER THE RIFT
```

Entrar en Rift activa Endless.

Escalado inicial aproximado:

```text
10 min  x1
12 min  x1.5
14 min  x2.2
16 min  x3.5
18 min  x6
```

No limitar duración artificialmente.

---

# FASE 11 — COMPANIONS

Implementar tres:

## Ember

Fire offensive.

## Moss

Defense/support.

## Spark

Storm offensive.

Sistema:

- companion principal;
- sigue a Lumi;
- ataca automáticamente;
- pasiva;
- progreso;
- evolución preparada.

No desarrollar todavía árboles gigantes de companions.

---

# FASE 12 — SECRET EVENT

Implementar un primer evento raro.

Durante The Shattered Grove puede aparecer:

**Black Butterfly**

Probabilidad configurable.

Nunca hardcodear directamente 0.2% en múltiples sitios.

Si el jugador la sigue:

- aparece una grieta;
- acceso a zona especial;
- sin enemigos;
- música reducida/silencio;
- árbol muerto;
- UNKNOWN EGG.

No explicar su significado.

---

# FASE 13 — SAVE

Crear SaveManager.

Usar localStorage.

Guardar:

```text
saveVersion
accountXP
accountLevel
coins
gems
unlocks
masteries
companions
codex
statistics
settings
```

Preparar migraciones futuras.

---

# FASE 14 — CODEX

Crear:

# The Archive

Categorías:

- abilities;
- evolutions;
- fusions;
- companions;
- mutations;
- ascensions;
- enemies;
- bosses;
- anomalies.

Contenido secreto puede aparecer como:

```text
???
```

o no aparecer en absoluto.

---

# FASE 15 — DEBUG

Solo development.

Tecla:

F2.

Opciones:

- Add XP;
- Level Up;
- Add Coins;
- Spawn Elite;
- Spawn Miniboss;
- Spawn Boss;
- Give Ability;
- Max Ability;
- Trigger Evolution;
- Trigger Fusion;
- Trigger Event Horizon;
- Trigger Secret Event;
- Toggle God Mode;
- Set Game Time;
- Reset Save.

Esto es importante para probar builds rápidamente.

---

# PERFORMANCE

Objetivo:

60 FPS en dispositivos razonables.

Evitar:

- crear/destruir cientos de objetos por frame;
- partículas ilimitadas;
- miles de DOM elements;
- cálculos completos de nearest enemy innecesarios para todos los proyectiles;
- memory leaks.

Utilizar optimización y pooling cuando sea necesario.

---

# ANALYTICS MOCK

Crear interfaz:

AnalyticsService.

Registrar:

```text
run_started
run_finished
player_died
level_up
ability_selected
ability_maxed
evolution_selected
fusion_created
secret_fusion_created
boss_started
boss_defeated
endless_entered
companion_obtained
secret_event_found
```

Inicialmente solo logging local.

---

# SERVICES

Preparar interfaces:

```text
AdService
PurchaseService
AnalyticsService
```

Usar mocks.

NO integrar:

- AdMob;
- Billing;
- Supabase.

---

# MONETIZACIÓN FUTURA

La arquitectura debe permitir posteriormente:

- Gems;
- rewarded ads;
- cosmetics;
- Remove Ads;
- Battle Pass.

NO añadir sistemas pay-to-win.

NO vender:

- daño;
- fusiones;
- ascensiones;
- probabilidades especiales;
- contenido esencial.

---

# UI

Dirección:

- mobile game;
- fantasy;
- premium;
- adorable;
- clear;
- polished;
- large touch targets;
- rounded cards;
- smooth transitions.

No crear una interfaz que parezca dashboard SaaS.

---

# DIRECCIÓN VISUAL

Lumi:

adorable.

Mundo:

precioso inicialmente.

A medida que avanza:

extraño, corrupto y dimensional.

Bosses:

grandes e intimidantes.

Combate final:

espectacular pero legible.

---

# CRITERIO DE ÉXITO

La V0.1 debe permitir esta experiencia:

```text
INICIO

Star Bolt pequeño

↓

LEVEL UP

↓

nuevas habilidades

↓

evoluciones

↓

fusiones

↓

hordas grandes

↓

build absurda

↓

Rootless King

↓

VICTORY

↓

ENDLESS
```

Al terminar una buena run el jugador debe querer pulsar:

**PLAY AGAIN.**

---

# REGLA CRÍTICA

Si el gameplay principal todavía no es divertido:

NO implementar:

- tienda;
- backend;
- login;
- temporadas;
- Battle Pass;
- más mundos.

Itera primero sobre:

- movimiento;
- combate;
- pacing;
- enemigos;
- feedback;
- habilidades;
- fusiones.

---

# PRIMERA ITERACIÓN QUE DEBES HACER AHORA

Haz únicamente:

1. inspección del repositorio;
2. configuración de Phaser + TypeScript + Vite si hace falta;
3. GameScene;
4. Lumi;
5. movimiento;
6. joystick preparado para mobile;
7. Star Bolt;
8. Slime;
9. auto targeting;
10. HP;
11. daño;
12. XP;
13. Level Up con tres cartas;
14. dos habilidades adicionales;
15. HUD;
16. muerte/restart;
17. feedback básico;
18. localStorage mínimo.

Después:

```bash
npm install
npm run typecheck
npm run build
```

Corrige todos los errores.

Ejecuta el juego.

Comprueba que se pueda completar una sesión funcional.

Solo después empieza la siguiente fase.

---

# AL TERMINAR CADA ITERACIÓN

Indica:

## Implementado

Qué funciona realmente.

## Archivos principales

Qué archivos modificaste.

## Verificación

Comandos ejecutados.

## Problemas

Errores o limitaciones reales.

## Próxima fase

Qué debería implementarse después.

Nunca afirmes que una función está terminada si no la has ejecutado o verificado.