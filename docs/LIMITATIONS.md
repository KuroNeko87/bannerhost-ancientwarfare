# What does not work

State of 0.1.0.

| | Why | When |
|---|---|---|
| **Orders of any kind**: follow, guard, go, attack, retreat, flank, patrol, garrison | Ancient Warfare has no public place for orders from other mods. The player reads "Cannot do that". The baton works as always | With 0.2.0, see the [request](REQUEST_TO_ANCIENT_WARFARE.md) |
| A place in formations | The same | 0.2.0 |
| "Packed" or "Fallen" on the army screen | Ancient Warfare does not say publicly what became of somebody. The screen says "Not here", which is true, and his place is kept | When it does |
| Somebody dead for good leaves the list by himself | The same. "Let go" on the army screen removes him | The same |
| Workers, priests, couriers, traders, bards | They are no soldiers, and stay with Ancient Warfare | Not planned |
| NPCs of factions | They belong to nobody who could take them in | Not planned |
| Factions of Ancient Warfare as friends or enemies of Bannerhost's soldiers | Bannerhost asks for this through its API, the bridge does not answer yet | 0.3.0 |
| Morale, ranks, promotion, equipment by Bannerhost | His level and equipment are Ancient Warfare's | Not planned |
| Vehicles and siege machines | They do not exist in the port yet | Open |

## Known consequences

- With `count_towards_limit` off, as Bannerhost delivers it, hired soldiers do not count towards its limit of soldiers.
- If the server crashes between two saves, Ancient Warfare can take somebody out of a contract as a new person. His old place stays empty until you let it go, and he has to be taken in again. His skills and belongings are not touched.
