# Tests

`./gradlew interopTest`: Bannerhost, Ancient Warfare and the bridge, as built by `tools/prepare.sh`, on a real dedicated server. The test mod in `src/check` looks into both mods. The bridge itself never does.

| First server | |
|---|---|
| A hired soldier can serve, a worker cannot | Eligibility |
| Nobody else can take him in | Rights |
| He is on the roster with his person, not with the number of his body | Identity |
| Packed up he keeps his place, is known to be packed, and comes back to it in a new body | Absence |
| A copied contract is somebody else | Copies |
| Sold by contract the service ends, the new owner takes him in himself | Ownership |
| Sold without a contract: within a second | Ownership |
| Fallen with a town hall he waits for a priest. Given up there, he leaves the roster | Death |
| Follow, go, and three formations with everybody in his place, the archer behind | Orders |
| Attack, another enemy at once, retreat, back into line when the enemy is gone | Orders |
| With "hold position" the swords do not run back to the enemy | Orders |
| Regroup, patrol, garrison | Duties |
| Worker and soldier of one owner are friends, a stranger's are neutral, in one `/team` friends, also with one player offline, and no longer without the team | Friend and foe |
| War between two players, another mod's alliance, and a team mod that fails | Friend and foe |
| Land that forbids fights between players: he does not even try. Elsewhere he strikes | Friend and foe |
| Monsters and animals as before | Friend and foe |
| A1: a holding archer who sees an enemy goes along when the place moves, and shoots from there | Repaired in Ancient Warfare |
| A2: in place nobody goes on looking for a way, three formations | Repaired in Ancient Warfare |
| A3: enemies 30 blocks from the post are left alone, one at 18 is fought, afterwards they come back. An order to attack has no limit | Repaired in Ancient Warfare |
| A4: packed is known at once | Repaired in Ancient Warfare |
| Baton, horn and "follow me" by hand, ten times to and fro in both directions | The last word counts |
| An old order taken back does not end the new one | Old messages |
| Hungry, and fed again | His own needs |
| A medic goes, but does not attack. A friend is no target | What he cannot do, with a reason |
| Ben cannot order Ann's man | Rights |
| Packed, sold, let go, fallen with and without a town hall, Ann in another world | The order goes with the body |
| Nothing of Bannerhost is written into his data | Independence |

| Second server, same world | |
|---|---|
| He is in his squad, and does what he was told before the restart | Saving |
| The one in the chest has kept his place, and comes out to his squad | Saving |

With a core mod that is too old: put the jars into `run-old/mods` and run `./gradlew -PcheckIn=run-old checkWorld runCheck_idle`. The server has to start.

GitHub runs the same with every push, see `.github/workflows/check.yml`.
