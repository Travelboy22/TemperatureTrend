# Temperature Trend

A client-side add-on for [Cold Sweat](https://modrinth.com/mod/cold-sweat) on NeoForge 1.21.1.

Cold Sweat tells you how hot or cold you are. Temperature Trend tells you which way it is going.

- **Trend arrow.** The face in the middle of Cold Sweat's body temperature gauge (above the hotbar) becomes an
  arrow. An up arrow means you are warming up, a down arrow means you are cooling down, and a double arrow means
  it is happening fast. A flat bar means your temperature is steady. The tile keeps Cold Sweat's colours for each
  heat level, its bobbing when you are in danger and its fill animation, so you still see how hot or cold you are
  at a glance.
- **Readout on Shift.** Hold Shift and two numbers appear just above the gauge: your body temperature now, and
  where it is heading, as a body temperature in degrees, for example `38.3 -> 40.0°C`. Celsius or Fahrenheit
  follows Cold Sweat's own setting, the same one its thermometer uses. Warm values are orange, cold values blue,
  like Cold Sweat's own readout.

### What the degrees mean

Cold Sweat's body temperature is a score with no unit: 0 is normal, at 100 or -100 you start taking damage, and
it stops at 150 or -150. Temperature Trend turns it into a real body temperature by pinning Cold Sweat's damage
points to where a real body is in danger:

| Cold Sweat score | Celsius | Fahrenheit | |
|---|---|---|---|
| 150 | 41.5 | 106.7 | Cold Sweat's hottest |
| 100 | 40.0 | 104.0 | Heatstroke starts, Cold Sweat starts hurting |
| 0 | 37.0 | 98.6 | Normal |
| -100 | 35.0 | 95.0 | Hypothermia starts, Cold Sweat starts hurting |
| -150 | 34.0 | 93.2 | Cold Sweat's coldest |

It is a straight line on each side of normal. Set `readout.units` to `SCORE` to see Cold Sweat's plain score
instead.

No thermometer is needed for either: you can always feel your own body temperature. Cold Sweat's thermometer rule
still applies to its world temperature gauge.

The mod is client only. Servers don't need it, and clients with or without it can join any server.

## How the trend is worked out

Temperature Trend does not re-run Cold Sweat's temperature maths. Cold Sweat sends the player's temperature
values to the client every 5 ticks. Every client tick the mod reads the body temperature from Cold Sweat and keeps
the last few seconds of it. The speed is the change over that time.

- The arrow comes from the speed: steady below 0.15 points per second, a single arrow above that, and a double
  arrow from 3 points per second (all configurable). A new arrow has to hold for 6 ticks before it shows, so it
  doesn't flicker.
- The second number is the temperature 30 seconds ahead at the current speed (configurable), stopped where Cold
  Sweat itself would stop: at 150 or -150 while the air is too hot or too cold for you, or back at your normal
  temperature once you are recovering in comfortable air.

## Config

Client config: `config/temperaturetrend-client.toml`, also editable in game from the Mods list (Config button).

| Option | Default | Range | What it does |
|---|---|---|---|
| `arrow.showArrow` | `true` | | Draw the arrow instead of Cold Sweat's face. Off leaves Cold Sweat's face as it is. |
| `arrow.twoStrengths` | `true` | | Double arrow when the temperature changes fast. Off: always a single arrow. |
| `arrow.steadyBelow` | `0.15` | 0.0 to 50.0 | Below this speed (points per second) the temperature counts as steady. |
| `arrow.fastFrom` | `3.0` | 0.0 to 100.0 | From this speed (points per second) the double arrow shows. |
| `arrow.sampleTicks` | `20` | 5 to 200 | Ticks of history the speed is measured over. Longer is calmer but slower to react. |
| `readout.mode` | `SHIFT` | `SHIFT`, `ALWAYS`, `NEVER` | When the readout shows. |
| `readout.units` | `DEGREES` | `DEGREES`, `SCORE` | Body temperature in degrees (unit from Cold Sweat's setting), or Cold Sweat's plain score. |
| `readout.forecastSeconds` | `30` | 1 to 600 | How far ahead the second number looks. |
| `readout.offsetX` | `0` | -1000 to 1000 | Moves the readout sideways, in GUI pixels. |
| `readout.offsetY` | `0` | -1000 to 1000 | Moves the readout up or down, in GUI pixels (negative is up). |

The readout also follows Cold Sweat's own settings: its body icon position offset, and the higher spot the icon
moves to while the world temperature gauge is shown. In Cold Sweat's high contrast mode the arrow uses a high
contrast tile set.

## For modpack makers

- Everything is client side and set in the config above; ship a default `config/temperaturetrend-client.toml`
  to change it for your pack.
- There are no recipes, items, tags or data files, and so no KubeJS integration: the mod only changes the HUD.
- The arrow textures are `assets/temperaturetrend/textures/gui/body_trend.png` and `body_trend_hc.png`, 50 x 90
  sheets: nine rows of 10 x 10 tiles for Cold Sweat's nine heat levels (hottest at the top), and five columns
  (steady, up, fast up, down, fast down). A resource pack can replace them.
- The readout's separator is the lang key `temperaturetrend.readout.separator` (default ` -> `).

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 |
| Required | Cold Sweat 2.4.5 or newer |

Works with TerraFirmaCraft and TFC Cold Sweat; it only reads Cold Sweat's values, so anything that changes those
(TFC climate, clothing, insulation) is reflected automatically.

## Compatibility notes

- The arrow is swapped in with a small mixin on Cold Sweat's overlay class (it changes only the texture of the body
  gauge's icon). If a future Cold Sweat version draws the icon differently, turn `showArrow` off and the readout
  still works.
- The readout is its own HUD layer, drawn just above Cold Sweat's body gauge layer.

## Building from source

```
./gradlew build
```

Needs Java 21 (Gradle downloads it if missing). The jar lands in `build/libs`. `./gradlew runClient` starts a dev
client with Cold Sweat loaded. `tools/make-arrow-textures.ps1` redraws the arrow sheets.

## Branches

- `1.21.1`: NeoForge 1.21.1 (this branch).

## License

MIT, see `LICENSE`. Made by Travelboy22.
