# Local chat subsystem

Local chat is character-based communication with recipient-specific acoustic clarity.

- `LocalChatManager` is the subsystem entry point and registers the Paper chat listener.
- `LocalChatService` resolves the sender's active character asynchronously, then performs recipient discovery, acoustic searches, and delivery on the server thread.
- `AcousticPathfinder` uses goal-directed A* for each distinct nearby receiver block position. Every traversable block has the same movement cost of one six-directional block step.
- `AcousticBlockRules` reads block materials only in already-loaded chunks; unloaded chunks are treated as acoustic obstructions so chat never loads chunks.
- `LocalChatSettings` parses an immutable settings snapshot from `local-chat.yml` and is refreshed by `/reload`.

Sound only propagates through block materials allowed by the configured block rules. It does not transmit through blocked solid blocks. It can travel around obstacles where a connected traversable route exists. Diagonal movement is not supported, so sound cannot cut diagonally through corners.

The shortest acoustic path distance determines the message's grayscale: nearby messages are lighter, while messages near the configured maximum path distance are darker. The message becomes inaudible when no traversable route exists within that maximum distance. Material identity does not change sound cost; every allowed block is acoustically equivalent.

The sender is always included in delivery. Potential receivers are first narrowed with a nearby-entity query, then checked individually. Results are cached per receiver block position within each message, so players sharing a block position require only one path search.
