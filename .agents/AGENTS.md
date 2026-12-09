## Critical Architecture: Player-Controlled Political Characters

### 1. Core Concept

The plugin is built around abstract political characters controlled by players.

A player creates or controls a character using the plugin's character-creation system. These characters have limited lifespans, typically between 5 and 30 days, with the exact lifespan determined by the plugin's design and configuration.

Characters are the primary actors in the political simulation. They hold offices, exercise authority, make political decisions, appoint other characters, and participate in the governance of settlements and civilisations.

The player account and the political character are distinct entities.

The player provides the input and controls the character, but political authority belongs to the character and its current offices, roles, and permissions.

The character system is a foundational part of the project. It must be considered when designing settlement membership, permissions, role assignments, governance, succession, and persistence.

### 2. Characters and Players Must Be Separate Entities

The data model must distinguish between:

- **Player account:** The Minecraft player identity.
- **Political character:** The abstract character created through the plugin.
- **Character controller:** The player account currently authorised to control a character.
- **Settlement:** A persistent town or civilisation.
- **Political office:** A position defined by a settlement's governance system.
- **Role assignment:** The relationship between a character and a political role or office.

Do not use a Minecraft player UUID as the sole identity for political authority.

Political permissions must not be granted permanently to a player account merely because that player once controlled a character with those permissions.

The implementation must support the possibility that a player controls different characters over time, each with a different political identity and authority.

The exact rules for character ownership, multiple characters, concurrent control, and control transfer must follow the project's established character system. Do not invent these rules without inspecting the existing implementation.

### 3. Character Lifespan and Death

Characters have finite lifespans. The intended range is approximately 5–30 days.

The final rules for lifespan calculation, ageing, death, and any extensions remain configurable design decisions.

Character death must be represented as an explicit lifecycle transition, not as deletion of the associated player account or character record.

The implementation should support appropriate character states, such as active and deceased, with additional states if required by the existing design.

When a character dies:

- The character must cease exercising authority that depends on being alive.
- Roles and offices held by the character must be resolved according to the relevant succession and governance rules.
- Appointments and delegations originating from the character must be evaluated according to their defined lifecycle semantics.
- The character's historical actions should remain attributable to that character.
- The settlement and civilisation should persist unless separate rules explicitly determine otherwise.
- Ongoing activities involving the character must be handled according to their own lifecycle rules.

Do not automatically delete a character's historical record when they die.

Character lifespan should be handled by a dedicated lifecycle system rather than scattered checks throughout individual gameplay features.

### 4. Political Authority Must Follow the Character

The authorization system must resolve the acting character before evaluating political permissions.

Conceptually, an authorization request should identify:

- The player account initiating the action.
- The character being controlled.
- The requested action.
- The relevant settlement or civilisation.
- The target of the action, where applicable.
- The current role assignments and governance rules.

The authorization service must validate that the player is permitted to control the character and that the character is eligible to exercise the requested authority.

A character's political authority depends on its active roles, permissions, scope, applicable constitution, and current character state.

A player must not retain a deceased character's authority simply because the player account remains online.

Likewise, logging out or disconnecting should not automatically cause a character to lose political authority unless the character system explicitly defines such behaviour.

Keep character control, political authority, and Minecraft session state separate.

### 5. Political Roles Must Be Assigned to Characters

The role system should assign political roles to characters rather than directly to player accounts.

For example, a town might have the following roles:

- Mayor.
- Captain of the Guard.
- Judge.
- Treasurer.
- Minister.

The character holding the Mayor role exercises the authority associated with that role while the assignment remains valid.

The player controlling that character can perform authorised actions on the character's behalf.

When the character dies, the assignment must be resolved. The office might become vacant, pass to a successor, or be filled through an election or appointment, depending on the constitution.

The plugin must not silently transfer the dead character's permissions to another character controlled by the same player.

A successor is a distinct political actor and must acquire authority through the configured succession, appointment, or election process.

### 6. Succession and Government Continuity

Succession is a foundational requirement because characters have short lifespans while settlements and institutions are intended to persist.

The governance system should eventually support configurable mechanisms such as:

- An office becoming vacant upon the holder's death.
- An appointed successor.
- Succession rules defined by the constitution.
- Elections for vacant offices.
- Council appointments.
- Temporary acting office holders.
- Explicit procedures for resolving offices with no eligible successor.

These mechanisms should be implemented incrementally. Do not build every possible succession model before establishing the basic character lifecycle and vacancy-handling mechanism.

The system must define what happens when a character dies while holding multiple offices.

It must also define what happens when the last eligible office holder dies or when a constitution requires an authority that no living character can exercise.

A government should not become permanently unusable simply because its leader dies, unless that outcome is explicitly permitted by the governance rules.

### 7. Persistent Institutions and Character Mortality

The plugin distinguishes between persistent institutions and temporary office holders.

The following are generally persistent entities:

- Towns and civilisations.
- Settlement tiers and progression.
- Territory and infrastructure.
- Constitutions and governance rules.
- Historical records.
- Institutional policies and laws, where applicable.

The following are character-dependent:

- The ability to exercise a particular office.
- Personal political authority.
- Character-specific permissions and appointments.
- Personal relationships and other character attributes supported by the plugin.

Some entities may depend on both. For example, a treaty might be an institutional agreement negotiated by a particular character. The treaty's continued validity should be determined by treaty rules, not automatically by the negotiator's lifespan.

Similarly, a prison sentence should remain a valid institutional record even if the guard or judge who initiated or approved it dies, unless the relevant rules explicitly require further action.

Every feature must define whether its state belongs to the character, the office, the settlement, or a combination of these.

### 8. Permissions, Delegation, and Character Death

The existing capability and permission architecture remains applicable, but its actor model must use political characters.

Capabilities define what a settlement can do. Permissions define which characters may perform operations. Governance policies define the conditions under which those operations are allowed.

When a character dies, the authorization system must stop recognising authority that depends on that character's active status.

The plugin must also distinguish between:

- A permission granted directly to a character.
- A permission granted through a role.
- A permission granted through an office.
- An appointment made by a character.
- A policy belonging to the settlement.
- A delegation that is valid independently of its original creator.

Do not automatically revoke every action or policy a deceased character once established. Equally, do not automatically preserve every personal delegation they created.

Each relationship must have explicit lifecycle semantics.

For example, a judge's approval of a valid prison sentence may remain valid after the judge dies. The judge's ability to approve new sentences must not.

### 9. Character Lifecycle and Persistent Data

Character creation, control, ageing, death, succession, and historical records should be managed through explicit services or equivalent modules consistent with the existing architecture.

Character state must persist across server restarts.

The implementation should avoid using in-memory timers as the sole source of truth for character lifespan. Persist the relevant timestamps or equivalent lifecycle data so the system can correctly evaluate character age after a restart.

Character lifecycle transitions must be safe to process more than once. Repeated death handling, restart recovery, or concurrent events must not create duplicate successors or inconsistent role assignments.

The precise storage schema should be determined after inspecting the existing codebase and database technology.

### 10. Database Concurrency Architecture

The initial database backend is SQLite, using Write-Ahead Logging (WAL) to support concurrent readers alongside a writer.

The database layer must be designed around separate read and write execution paths.

**Read path**
- Use a small, managed pool of read-only database connections.
- Allow independent read operations to execute concurrently where appropriate.
- Keep read transactions short.
- Never allow reads to modify database state.

**Write path**
- Route all mutations through a centralized write coordinator.
- Serialize write transactions to respect SQLite's single-writer limitation.
- Use transactions for logically atomic multi-record operations.
- Define ordering and consistency guarantees for dependent operations.

**Shared requirements**
- Gameplay services must use a central database API rather than manage connections directly.
- Database operations must not block the Minecraft main server thread.
- Configure and verify WAL mode during initialization.
- Handle busy conditions, transaction failures, shutdown, and checkpointing explicitly.
- Define cache invalidation and read-after-write consistency rules.
- Keep database interfaces independent of the connection-pool implementation.
- Make pool size and relevant operational settings configurable where appropriate.
- Measure actual latency and contention before increasing complexity.

Do not assume WAL eliminates write contention or guarantees that every read observes the latest committed application state. Correctness and authorization consistency take priority over throughput.

Detailed connection management, transaction semantics, and consistency guarantees belong in `docs/architecture/database.md`.

### 11. Required Tests

Tests should include:

- A character's lifespan is calculated according to configured rules.
- Character lifecycle state persists across server restarts.
- A deceased character cannot exercise political permissions.
- A player cannot use another character's authority without valid control.
- Roles are assigned to characters rather than permanently to player accounts.
- Character death triggers the appropriate office-vacancy or succession process.
- A player controlling a new character does not inherit the old character's authority automatically.
- Persistent settlements survive the death of their leaders.
- Valid institutional records remain consistent when their creators die.
- Multiple offices held by one character are resolved correctly on death.
- Repeated lifecycle events do not duplicate succession or corrupt state.
- Permissions and scope boundaries remain enforced throughout succession.

### 12. Development Priority

The character lifecycle and political actor model must be established before implementing complex governance features.

Recommended priority:

1. Character identity, control, persistence, and lifecycle.
2. Settlement identity, membership, and progression.
3. Role assignments to characters.
4. Capability registry and character-aware authorization.
5. Character death and basic office-vacancy handling.
6. Configurable governance and succession mechanisms.
7. Prison system and other gameplay perks.
8. Advanced political and institutional mechanics.

Coding agents must inspect the existing project before deciding which parts of this sequence are already implemented.

### Guiding Principle

**Characters are temporary political actors; settlements and institutions can outlive them.**

The system must support regular changes in political leadership without losing institutional continuity or allowing political authority to persist through a deceased character's player account.