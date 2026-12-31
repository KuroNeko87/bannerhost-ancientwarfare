# What does not work

State of 0.2.0.

| | Why | When |
|---|---|---|
| Covering a retreat | Archers of Ancient Warfare go with the others. Only Bannerhost's own cover them | Not planned |
| Workers, priests, couriers, traders, bards | They are no soldiers, and stay with Ancient Warfare | Not planned |
| NPCs of factions | They belong to nobody who could take them in | Not planned |
| Factions of Ancient Warfare as friends or enemies of Bannerhost's soldiers | Bannerhost asks for this through its API, the bridge does not answer yet | 0.3.0 |
| Morale, ranks, promotion, equipment by Bannerhost | His level and equipment are Ancient Warfare's | Not planned |
| Vehicles and siege machines | They do not exist in the port yet | Open |

## Known consequences

- Whoever is packed up or falls comes back to his squad without an order and waits for the next one. After a restart, or when his place was only not loaded, he goes on with the one he had.
- Guards and followers leave enemies alone who are more than 24 blocks from their post or leader (`outside_task_range` in Ancient Warfare's settings, `chase_distance` for Bannerhost's own). After a retreat they still turn on an enemy who is nearer than that. "Hold position" prevents it.
- Soldiers of Ancient Warfare eat. Without food they have the order but do not move, unless `combat_npcs_require_food` is off there.
- "Packed", "Fallen" and "dead for good" are looked up when you open the army screen.
- With `count_towards_limit` off, as Bannerhost delivers it, hired soldiers do not count towards its limit of soldiers.
- If the server crashes between two saves, Ancient Warfare can take somebody out of a contract as a new person. His old place stays empty until you let it go, and he has to be taken in again. His skills and belongings are not touched.
