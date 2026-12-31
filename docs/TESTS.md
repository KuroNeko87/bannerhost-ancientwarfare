# Tests

`./gradlew interopTest`: Bannerhost, Ancient Warfare and the bridge, as built by `tools/prepare.sh`, on a real dedicated server. The test mod in `src/check` looks into both mods. The bridge itself never does.

| First server | |
|---|---|
| A hired soldier can serve, a worker cannot | Eligibility |
| Nobody else can take him in | Rights |
| He is on the roster with his person, not with the number of his body | Identity |
| Packed up he keeps his place, and comes back to it in a new body | Absence |
| A copied contract is somebody else | Copies |
| Sold by contract the service ends, the new owner takes him in himself | Ownership |
| Sold without a contract: within a second | Ownership |
| Fallen he is not here, and not forgotten | Death |
| No order reaches him, and the player learns it | Limits of 0.1.0 |
| Nothing of Bannerhost is written into his data | Independence |

| Second server, same world | |
|---|---|
| He is in his squad | Saving |
| The one in the chest has kept his place, and comes out to his squad | Saving |

With a core mod that is too old: put the jars into `run-old/mods` and run `./gradlew -PcheckIn=run-old checkWorld runCheck_idle`. The server has to start.

GitHub runs the same with every push, see `.github/workflows/check.yml`.
