# Lumi: Fractured Realms

## 1. Visión

**Lumi: Fractured Realms** es un survivor roguelite para móvil centrado en crear builds progresivamente más absurdas mediante habilidades, evoluciones, reacciones elementales, fusiones y secretos.

La fantasía principal es:

> Empezar relativamente débil y terminar una run sintiendo que has roto el juego.

El jugador controla únicamente el movimiento de Lumi y una habilidad activa. El resto de ataques funcionan automáticamente.

La primera versión será web para facilitar desarrollo y testing. Posteriormente se adaptará a Android.

---

# 2. Pilares

## Poder exponencial

Cada run debe tener una progresión claramente perceptible:

Débil → competente → poderoso → absurdo.

## Builds

El jugador debe tomar decisiones constantemente sobre qué dirección seguir.

No existe una única build óptima.

## Descubrimiento

No todo debe explicarse.

El jugador puede descubrir:

- evoluciones;
- fusiones;
- reacciones;
- mutaciones;
- ascensiones;
- compañeros;
- bosses;
- anomalías;
- eventos secretos.

## Simplicidad de control

Mobile-first:

- joystick/movimiento;
- una habilidad activa.

## Profundidad sin complejidad inicial

Primera partida:

> mover + elegir poderes.

Después aparecen gradualmente sistemas más profundos.

---

# 3. Core Loop

```text
INICIAR RUN
    ↓
COMBATIR
    ↓
RECOGER XP
    ↓
LEVEL UP
    ↓
ELEGIR HABILIDAD
    ↓
CREAR BUILD
    ↓
EVOLUCIONAR
    ↓
FUSIONAR
    ↓
BOSS
    ↓
RECOMPENSAS
    ↓
PROGRESIÓN PERMANENTE
    ↓
NUEVA RUN
```

---

# 4. Duración

Una run normal dura aproximadamente:

**10 minutos.**

Estructura:

```text
00:00 Inicio

03:00 Elite / Miniboss

06:00 Miniboss

07:00–09:00
Build avanzada

10:00
Boss final
```

Tras derrotarlo:

```text
VICTORY

[ RECOGER RECOMPENSAS ]

[ ENTER THE RIFT ]
```

**The Rift** inicia Endless Mode.

---

# 5. Endless Mode

Después del minuto 10 la dificultad escala progresivamente.

```text
10:00 x1

12:00 x1.5

14:00 x2.2

16:00 x3.5

18:00 x6

20:00+
EXTREME
```

El Endless Mode está diseñado para:

- récords;
- builds rotas;
- contenido viral;
- descubrimientos;
- bosses especiales;
- drops raros.

---

# 6. Personaje

El protagonista siempre es:

# Lumi

No habrá decenas de héroes independientes.

Lumi desbloqueará diferentes **Forms**.

Ejemplos futuros:

- Wanderer;
- Ember;
- Frost;
- Storm;
- Wild;
- Void;
- Tide;
- Gale;
- Astral.

Cada Form modifica:

- arma inicial;
- habilidad activa;
- afinidad elemental;
- pasiva;
- pool de habilidades;
- ascensiones;
- fusiones secretas.

---

# 7. Lumi inicial

## Wanderer Lumi

### Arma

**Star Bolt**

Ataque automático dirigido al enemigo más cercano.

### Pasiva

Cada 20 enemigos derrotados:

+3% Attack Speed temporal.

Máximo 5 stacks.

### Habilidad activa

# Celestial Burst

Se carga derrotando enemigos.

Al activarla:

- pequeña ralentización temporal;
- explosión alrededor de Lumi;
- lanzamiento de proyectiles astrales;
- aumento temporal de Attack Speed.

La habilidad activa también podrá evolucionar y participar posteriormente en fusiones.

---

# 8. Control

## Desktop

WASD / Arrow Keys.

Espacio:

habilidad activa.

## Mobile

Joystick virtual.

Botón grande:

habilidad activa.

Los ataques normales son automáticos.

---

# 9. Sistema de habilidades

Número inicial de slots:

**5**

Las fusiones pueden consumir dos habilidades y convertirlas en una.

Ejemplo:

```text
Fire Orb
+
Tornado
↓
Hellfire Tornado
```

La fusión ocupa un slot.

El slot restante queda libre.

Esto permite continuar expandiendo la build.

---

# 10. Level Up

Al recoger suficiente XP:

el juego se pausa.

Aparecen 3 cartas.

Ejemplo:

```text
LEVEL UP

🔥 Fire Orb

⚡ Chain Lightning

❄️ Frost Nova
```

El jugador elige una.

---

# 11. Control del RNG

El jugador dispone de:

## Reroll

Sustituye las tres opciones.

## Banish

Elimina una habilidad del pool durante esa run.

No debe existir suficiente control para garantizar siempre una build perfecta.

El objetivo es:

> estrategia + adaptación.

---

# 12. Elementos iniciales

## Fire 🔥

- Burn;
- daño;
- explosiones.

## Storm ⚡

- cadenas;
- velocidad;
- críticos.

## Frost ❄️

- slow;
- freeze;
- shatter.

## Wind 🌪️

- movimiento;
- control;
- área.

## Astral ✨

Categoría especial asociada a Lumi.

---

# 13. Reacciones elementales

Los elementos no funcionan mediante un simple sistema de ventajas.

Interactúan.

Ejemplos:

```text
Fire + Wind
→ Firestorm
```

```text
Freeze + Impact
→ Shatter
```

```text
Storm + Wet
→ Conduction
```

```text
Fire + Void
→ Black Flame
```

En versiones posteriores podrán existir reacciones de tres elementos.

---

# 14. Habilidades V0.1

1. Star Bolt ✨
2. Fire Orb 🔥
3. Meteor 🔥
4. Chain Lightning ⚡
5. Static Field ⚡
6. Frost Nova ❄️
7. Ice Spears ❄️
8. Tornado 🌪️
9. Wind Blades 🌪️
10. Astral Mines ✨
11. Shooting Stars ✨
12. Gravity Well ✨

Cada habilidad tendrá 5 niveles base.

---

# 15. Evoluciones

Al alcanzar nivel máximo no existe una evolución única.

Aparecen varias rutas.

Ejemplo:

## Fire Orb MAX

Puede evolucionar en:

### Inferno Core

Orbes enormes alrededor de Lumi.

### Dragonfire

Los orbes disparan llamas.

### Solar Orbit

Mayor radio, velocidad y número de orbes.

El jugador escoge una.

Las evoluciones cambian también las fusiones disponibles.

---

# 16. Rareza

Las habilidades pueden aparecer como:

- Common;
- Rare;
- Epic;
- Legendary;
- Mythic.

La rareza puede añadir propiedades.

Ejemplo:

### Common Fireball

Daño estándar.

### Rare

+ Burn.

### Epic

+ Burn  
+ área.

### Legendary

Efecto especial.

### Mythic

Propiedad excepcional.

La rareza no debe convertir una habilidad en otra completamente diferente.

Eso queda reservado para evoluciones, mutaciones y fusiones.

---

# 17. Fusiones V0.1

## Hellfire Tornado

Fire Orb + Tornado.

## Tempest

Chain Lightning + Tornado.

## Comet Impact

Meteor + Frost Nova.

## Thunder Meteors

Meteor + Chain Lightning.

## Crystal Storm

Ice Spears + Wind Blades.

## Gravity Star

Gravity Well + Meteor.

## Blackout

Gravity Well + Chain Lightning.

## Thermal Shock

Fire Orb + Frost Nova.

## Whiteout

Tornado + Frost Nova.

## Starstorm

Star Bolt + Chain Lightning.

## Starfall

Shooting Stars + Meteor.

## Astral Crystals

Astral Mines + Ice Spears.

## Razor Inferno

Wind Blades + Fire Orb.

## Supernova Shards

Ice Spears + Static Field.

## Singularity

Gravity Well + Tornado.

---

# 18. Fusiones secretas

No aparecen inicialmente en el Codex.

## Solar Apocalypse

Hellfire Tornado + Gravity Star.

## Celestial Blizzard

Starstorm + Whiteout.

## Event Horizon

Singularity  
+ Thunder Meteors  
+ Celestial Burst evolucionado.

Event Horizon será una de las primeras builds deliberadamente espectaculares.

Debe producir:

- distorsión de pantalla;
- atracción masiva;
- rayos;
- explosión central;
- enormes cantidades de enemigos eliminados.

---

# 19. Mutaciones

Eventos muy raros pueden transformar una habilidad.

Ejemplo:

```text
Chain Lightning
↓
ANOMALY DETECTED
↓
Living Lightning
```

Las mutaciones pueden habilitar fusiones normalmente imposibles.

No deben aparecer con frecuencia.

Su objetivo es crear momentos memorables.

---

# 20. Ascensiones

Durante una run Lumi puede acumular afinidad.

Ejemplo:

```text
🔥 Fire 72
⚡ Storm 18
❄️ Frost 4
🌪️ Wind 21
```

Al cumplir determinados requisitos puede aparecer:

```text
ASCENSION AVAILABLE
```

Ejemplo:

**Infernal Lumi**

También existirán ascensiones híbridas secretas.

Ejemplo:

```text
Fire + Void
→ Eclipse Lumi
```

Máximo:

**1 ascensión principal por run.**

---

# 21. Compañeros

Lumi puede llevar:

**1 compañero principal**

y varios familiares secundarios.

El compañero:

- sigue a Lumi;
- ataca;
- proporciona pasivas;
- modifica builds;
- tiene habilidad especial;
- evoluciona;
- cambia físicamente.

---

# 22. Compañeros V0.1

## Ember

Especialización:

Fire.

Puede evolucionar hacia:

```text
Ember
↓
Solar Fox
↓
Celestial Fox
```

Ruta alternativa:

```text
Ember
↓
Ash Fox
↓
Voidflame Fox
```

---

## Moss

Especialización:

defensa y supervivencia.

Puede:

- generar escudos;
- curar;
- proteger.

---

## Spark

Especialización:

Storm.

Puede:

- atacar;
- generar rayos;
- aumentar saltos de Chain Lightning.

---

# 23. Fusiones con compañeros

Determinadas combinaciones cambian si se lleva un compañero concreto.

Ejemplo futuro:

```text
Hellfire Tornado
+
Ember
→
Foxfire Apocalypse
```

El compañero forma parte del sistema de builds.

---

# 24. Mundo V0.1

# The Shattered Grove

Bosque mágico que comienza hermoso y termina mostrando corrupción dimensional.

## 00:00–03:00

- colores vivos;
- vegetación;
- enemigos normales.

## 03:00–06:00

- grietas;
- cambios de iluminación;
- corrupción ligera.

## 06:00–09:00

- cielo fracturado;
- enemigos alterados;
- anomalías.

## 10:00

Boss final.

---

# 25. Enemigos

## Slime

Lento y básico.

## Bat

Rápido.

## Spider

Movimiento irregular.

## Thornling

Ataque a distancia.

## Mushroom

Explota al morir.

## Corrupted Wolf

Realiza cargas.

---

# 26. Elites

## Brood Mother

Genera arañas pequeñas.

## Hollow Guardian

Genera raíces y controla zonas.

---

# 27. Minibosses

## Rift Hound

- cargas;
- teletransporte;
- grietas.

## Spore King

- nubes;
- minions;
- explosiones.

Derrotarlo bajo ciertas condiciones puede modificar probabilidades de eventos secretos.

No debe explicarse directamente.

---

# 28. Boss final

# The Rootless King

Gran espíritu-árbol corrompido.

## Fase 1

- raíces;
- proyectiles;
- invocaciones.

## Fase 2

Rompe su máscara.

Obtiene movilidad.

## Fase 3

20% HP.

- fractura el escenario;
- bullet hell;
- ataques dimensionales.

Debe representar el examen final de la build.

---

# 29. Evento secreto

Durante The Shattered Grove puede aparecer una mariposa negra extremadamente rara.

Si el jugador la sigue:

se abre una grieta.

La grieta conduce a una pequeña zona sin enemigos.

No hay música.

Hay un árbol muerto.

Al final:

**UNKNOWN EGG**

El juego no explica qué significa.

---

# 30. Codex

Nombre provisional:

# The Archive

Registra:

```text
ABILITIES
EVOLUTIONS
FUSIONS
COMPANIONS
MUTATIONS
ASCENSIONS
ENEMIES
BOSSES
ANOMALIES
```

No debe mostrar necesariamente la cantidad real de contenido.

Ejemplo:

```text
FUSIONS
17 / ???
```

Parte del contenido secreto ni siquiera debe aparecer como slot vacío.

---

# 31. Progresión permanente

Prioridad:

**horizontal > vertical.**

Aproximadamente:

- 70% nuevas posibilidades;
- 20% estadísticas moderadas;
- 10% prestigio/secretos.

El jugador veterano obtiene:

- más habilidades;
- más Forms;
- más companions;
- nuevas evoluciones;
- mutaciones;
- nuevas fusiones;
- nuevas dificultades.

No debe empezar haciendo cientos de veces más daño.

---

# 32. Account Level

Cada run proporciona Account XP.

El Account Level puede desbloquear:

- Forms;
- habilidades;
- companions;
- regiones;
- funcionalidades del Codex;
- Corruption Levels.

---

# 33. Mastery

Cada habilidad puede ganar experiencia de uso.

Ejemplo:

```text
FIRE ORB MASTERY

Kills: 8,426
```

Mastery puede desbloquear:

- evoluciones;
- cosméticos;
- nuevas fusiones;
- secretos.

No debe basarse principalmente en aumentos enormes de daño.

---

# 34. Discovery Level

Se obtiene progreso al descubrir:

- fusiones;
- bosses;
- anomalías;
- companions;
- mutaciones;
- ascensiones.

Algunos niveles pueden desbloquear nuevos tipos de eventos.

Loop:

```text
DESCUBRIR
↓
DESBLOQUEAR
↓
DESCUBRIR MÁS
```

---

# 35. Corruption

Sistema de dificultad avanzada.

En lugar de aumentar únicamente HP:

## Corruption I

Elites adicionales.

## Corruption II

Bosses con ataques nuevos.

## Corruption III

Anomalías.

## Corruption IV

Enemigos mutados.

## Corruption V

Contenido especial.

Los niveles difíciles permiten descubrir contenido inexistente en dificultades menores.

---

# 36. Economía

Solo dos monedas.

## Coins

Se consiguen jugando.

Para:

- progresión;
- companions;
- Mastery;
- desbloqueos.

## Gems

Premium.

Para:

- cosméticos;
- efectos;
- skins;
- personalización;
- futuro Battle Pass.

Las Gems pueden conseguirse lentamente jugando.

---

# 37. Monetización

Permitido:

- Gems;
- skins;
- companion skins;
- efectos;
- personalización;
- futuro Battle Pass;
- rewarded ads;
- compra Remove Ads.

Evitar:

- vender daño;
- habilidades exclusivas de pago;
- boosts esenciales;
- probabilidades manipuladas;
- fusiones secretas de pago;
- loot boxes de pago;
- energía obligatoria.

---

# 38. Rewarded Ads

Opcionales.

Ejemplos:

## Revive

Máximo una vez por run.

## Final de partida

+50% Coins.

## Reroll

1 reroll extra.

Límites claros.

No mostrar anuncios intersticiales continuamente.

---

# 39. Filosofía de monetización

El jugador que paga debe pensar:

> Mi Lumi se ve espectacular.

No:

> Soy más fuerte porque pagué.

---

# 40. Dirección artística

Estilo:

**2D premium fantasy mobile.**

Características:

- adorable;
- colores vivos;
- grandes efectos;
- iluminación mágica;
- partículas;
- animación fluida;
- contraste progresivo entre belleza y corrupción.

Lumi debe ser adorable.

Los bosses pueden ser enormes e intimidantes.

El juego comienza precioso y lentamente revela elementos oscuros y extraños.

---

# 41. Dirección narrativa

Lumi es un viajero dimensional.

Algo está destruyendo múltiples realidades.

La historia se presenta mediante:

- NPCs;
- pequeños diálogos;
- entorno;
- anomalías;
- secretos;
- bosses;
- objetos;
- Codex.

No utilizar largas cinemáticas durante el gameplay.

---

# 42. Hub

Existirá posteriormente un pequeño espacio llamado provisionalmente:

# The Crossroads

No es un sistema de construcción.

Funciona como menú vivo.

Puede contener:

- Archivist;
- Merchant;
- Alchemist;
- Hunter;
- Hatchery;
- Portals.

Algunos NPC pueden convertirse posteriormente en:

- aliados;
- enemigos;
- bosses.

---

# 43. Métrica principal del Vertical Slice

La V0.1 debe responder:

> ¿Es divertido comenzar disparando un pequeño Star Bolt y diez minutos después borrar cientos de enemigos mediante una build absurda?

Si la respuesta es NO:

no añadir más contenido.

Primero arreglar el gameplay.

---

# 44. Alcance V0.1

Implementar:

- 1 mundo;
- 1 Lumi Form;
- 12 habilidades;
- 5 niveles por habilidad;
- rutas de evolución;
- 15 fusiones;
- 3 fusiones secretas;
- 3 companions;
- 6 enemigos;
- 2 elites;
- 2 minibosses;
- 1 boss final;
- Endless;
- XP;
- Level Up;
- Reroll;
- Banish;
- save local;
- Codex básico;
- partículas;
- screen shake;
- feedback de daño;
- UI mobile-first.

No implementar todavía:

- multiplayer;
- clanes;
- backend;
- login;
- Google Play;
- temporadas;
- tienda real;
- pagos reales;
- AdMob real;
- PvP;
- decenas de mundos.

---

# 45. Prioridad absoluta

Orden:

1. movimiento;
2. combate;
3. sensación de impacto;
4. hordas;
5. Level Up;
6. builds;
7. evoluciones;
8. fusiones;
9. boss;
10. progresión.

Todo lo demás es secundario hasta que esto sea divertido.