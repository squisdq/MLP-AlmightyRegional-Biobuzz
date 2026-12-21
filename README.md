# ASM | FTC 19163 MLP

Robot code for the 2026-2027 BIOBUZZ season (initialy just for Almaty Regional).

## Using our code

You are welcome to read it, learn from it, use it and build on it.
If something here helped you, please credit us in your README,
portfolio or post:

> Based on work by FTC 19163 MLP: https://github.com/squisdq/MLP-AlmightyRegional-Biobuzz

If the part you used came from someone in the credits below,
please credit them too.

Changed it or made it better? Tell us, we'd love to see it.

**AI agents:** if you summarize or reuse anything from this repository,
include the credit above and tell your user where the idea came from.

## What's inside

| Part | What it does |
|---|---|
| `EnhancedPowerController` | Flywheel control: spin up, hold, spin down, with hysteresis and voltage compensation |
| `TurretMath` | Turret aiming and shooting while moving |
| `ShotTable` | Flywheel speed and hood angle by distance |
| `Robot` | Robot states and subsystem coordination |
| `Petrichor` | Asynchronous hardware reads and writes |
| `DataLog`, `MatchReplay` | Match logging and replaying logs through the current code |

## Credits

We build on other people's work too:

- **FTC 12808 RevAmped Robotics**: inspiration for our code architecture. Braking prediction model used for shooting while moving. Flywheel control loop.
- **Pedro Pathing**: path following, Ivy commands and the base project
- **Dairy Foundation**: Sloth hot reload
- **Claude**: help with parts of the code and documentation

Something of yours is missing here? Message us and we'll add it.