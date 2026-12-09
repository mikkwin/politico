# Character subsystem

Use `/character` to open the character creation GUI. A player may have only one living character at a time. The initial character name is the Minecraft username; the player selects a backstory from `character.yml`.

`characters.minAge` and `characters.maxAge` represent **real-world lifespan in days**. Each new character receives a random lifespan inclusive of these bounds. `created_at` is persisted as a Unix timestamp, so server downtime counts toward a character's life. A scheduled check marks expired characters dead and retains their row for history. Death currently records `OLD_AGE`; warnings before death are intentionally not implemented yet.

Backstory item lore is followed by every line in `characters.backstoryWarning.lore`. Backstory display materials currently use sensible defaults by name; GUI layout and materials can be made configurable in a follow-up.
