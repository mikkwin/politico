# UIUX.md — Player Interface and Experience Guidelines

## 1. Core Philosophy

The primary UI/UX principle of this Minecraft civilisation plugin is:

**Deliver the information the player needs as easily, naturally, and efficiently as possible.**

Every interaction should minimise unnecessary effort, confusion, and friction.

The interface should make complex political and administrative systems feel intuitive within Minecraft. Players should be able to create settlements, manage governments, assign roles, make decisions, and understand their options without needing to memorise commands or consult external documentation.

The plugin should favour immersive, contextual interactions over abstract menus and command-heavy workflows.

### Core principles

- **Information first:** Give players the information they need to make a decision at the point where they need it.
- **Minimal friction:** Reduce unnecessary clicks, menus, repeated navigation, and manual input.
- **Immersion:** Prefer interactions that feel like natural parts of the Minecraft world.
- **Clarity:** Players should understand what an interaction does before committing to it.
- **Context:** Present information and actions relevant to the player's current situation.
- **Consistency:** Similar actions should behave similarly across different gameplay systems.
- **Configurability:** Server administrators should be able to customise interface layouts, item positions, labels, and other supported presentation options.
- **Accessibility:** Important information must not depend exclusively on colour, item appearance, or unexplained symbols.
- **Error prevention:** Prevent invalid actions where possible and explain why an action cannot be completed.

When choosing between two designs, prefer the one that communicates the necessary information and allows the player to complete the task with the least reasonable effort.

## 2. The Four Interaction Methods

The plugin uses four primary interaction methods:

1. Interactable materials in the game world.
2. Interactable books in the game world.
3. Inventory GUIs.
4. Commands.

These methods have different strengths and should be used intentionally.

The default preference is to use the most immersive interaction method that can adequately communicate the required information and support the task.

Do not choose an interaction method solely because it is easier to implement.

### Method 1: Interactable World Materials

**Primary purpose: immersive, contextual interactions in the game world.**

Examples include:

- Interacting with a town hall.
- Opening a prison interface through a designated block.
- Accessing a treasury through an appropriate in-world object.
- Interacting with a notice board to view local information.
- Using a designated block to access settlement services.

World interactions offer strong immersion but limited space for information and visual design.

Use them for actions that are simple, contextual, and easy to understand.

Preferred interaction flow:

1. The player approaches a relevant object.
2. The player interacts with it.
3. The plugin opens the relevant interface or performs the action.
4. The player receives immediate feedback.

Do not force players to interact with world materials when doing so provides no meaningful gameplay benefit.

If an interaction requires extensive information, multiple options, or a complex decision, the world object should act as an entry point to a more suitable interface.

The exact block types, interaction rules, and available actions should be configurable where appropriate.

### Method 2: Interactable Books

**Primary purpose: immersive information and lightweight, repeated management.**

Books are suitable for interactions that benefit from written information and contextual explanations while remaining integrated into the Minecraft world.

Examples include:

- Editing settlement roles.
- Reviewing role permissions.
- Incrementing or decrementing simple values.
- Navigating a list of options.
- Reviewing settlement laws.
- Managing straightforward administrative settings.
- Viewing explanations of available actions and their consequences.

Books should provide more information than a simple world interaction without forcing the player into a complex inventory-based workflow.

#### Book interaction rules

- Use books for understandable, relatively lightweight interaction flows.
- Present information in a logical order.
- Use clear action labels and concise explanations.
- Prefer clicking options, selecting values, and incrementing or decrementing values over manually entering text.
- Provide clear navigation, including a way to return to the previous view where appropriate.
- Make important consequences visible before the player commits to a change.
- Avoid forcing players to navigate excessively long books for routine tasks.

Books are **not** intended for complex text input.

For example, editing a role's name, toggling permissions, or changing a numeric setting can work well in a book interface.

Writing a constitution with extensive custom text, entering a long description, or composing a complex policy should use a more appropriate input method if such functionality is supported.

When the player needs to enter arbitrary text, do not force them to simulate text editing through repeated clicks or cumbersome book navigation.

### Method 3: Inventory GUIs

**Primary purpose: structured, visually organised interfaces for consequential decisions and complex overviews.**

Inventory GUIs have lower immersion but offer more control over layout, visual grouping, navigation, and the presentation of multiple options.

They should primarily be used for significant decisions where the player benefits from seeing several relevant options or consequences together.

Examples include:

- Creating a settlement.
- Choosing a settlement's initial configuration.
- Selecting between major political arrangements.
- Making a significant civilisation-level decision.
- Reviewing and confirming a complex operation.
- Performing a one-time setup involving multiple choices.

Inventory GUIs may also be appropriate for other tasks when the amount of information or interaction complexity justifies their use.

Do not use an inventory GUI simply because it is the easiest interface to implement.

#### Inventory GUI rules

- Present related information together.
- Use consistent visual groupings.
- Make available actions and their consequences clear.
- Distinguish actionable items from informational items.
- Provide clear navigation and exit options.
- Avoid unnecessary menu depth.
- Preserve the player's selections when moving between steps, where appropriate.
- Give clear feedback when an action succeeds, fails, or requires additional information.
- Make irreversible or consequential actions require deliberate confirmation where appropriate.

Inventory GUIs should not become generic containers filled with unexplained icons.

Every interactive item should have a clear purpose, understandable label, and appropriate explanation.

#### Written input through signs

When an inventory GUI requires written input, such as entering a town name, the inventory must temporarily close and a sign interface must be opened for text entry.

The intended flow is:

1. The player selects an input field in the inventory GUI.
2. The inventory closes temporarily.
3. The plugin opens the sign-based input interface.
4. The player enters the requested text.
5. The plugin validates the input.
6. The player returns to the previous interface with the entered value populated.

The exact technical implementation must follow the server platform's supported APIs and input mechanisms.

The interface should preserve the player's progress when input is cancelled or rejected.

If the input is invalid, explain the problem and let the player correct it without unnecessarily restarting the entire workflow.

Sign input is for text entry, not for replacing the entire interface with a sequence of sign screens.

#### Configurable inventory layouts

All inventory GUI item positions must be configurable.

Where supported, administrators should also be able to configure:

- GUI titles.
- Inventory sizes.
- Item materials.
- Display names.
- Lore and descriptions.
- Navigation items.
- Decorative items.
- Action-to-item mappings.
- Slot positions.
- Enabled or disabled interface elements.

The underlying action and permission logic must remain separate from the visual layout.

Changing an item's material or slot must not change what permission it grants or bypass the authorization system.

Validate configured slot positions, duplicate assignments, invalid materials, and missing action references. Report invalid layouts clearly.

Provide sensible defaults so administrators can use the plugin without manually configuring every interface.

### Method 4: Commands

**Primary purpose: fallback interaction when other methods are unsuitable.**

Commands have low immersion and limited ability to communicate complex information.

They should be used only when the other interaction methods cannot reasonably support the task.

Examples of potentially appropriate uses include:

- Administrative maintenance.
- Debugging and diagnostics.
- Recovery from a broken interface.
- Automation or integrations that require command entry.
- Exceptional operations that cannot be represented effectively through the other interfaces.

Do not make ordinary players memorise commands to perform routine settlement management.

A command may be useful as a shortcut or optional alternative, but it should not be the only route to a normal gameplay action when a suitable immersive interface is available.

Commands must follow the same permission checks as all other interaction methods.

Do not create a command-only bypass for sensitive actions.

## 3. Choosing the Right Interaction Method

When implementing a new feature, agents must decide which interaction method best fits the task.

Use the following decision process:

1. Can the action be completed naturally through a simple interaction with a relevant world object?
2. If not, can the task be communicated and completed clearly through an interactive book?
3. If not, does the task benefit from a structured inventory GUI, especially for a significant decision or multi-option overview?
4. Use commands only if the other methods cannot reasonably meet the requirements.

This is a decision framework, not an absolute rule that every feature must use the first available option.

The amount of information, input complexity, frequency of use, consequences, and context of the action all matter.

| Task | Preferred method | Reason |
|---|---|---|
| Access a town service | World interaction | Contextual and immersive |
| Read a short settlement notice | World interaction or book | Depends on the amount of information |
| Edit role permissions | Book | Repeated selection and lightweight management |
| Adjust a numeric setting | Book | Incremental changes are convenient |
| Create a town with several options | Inventory GUI | Structured setup and comparison |
| Enter a town name | Sign input launched from the relevant GUI | Suitable text entry without abandoning the workflow |
| Make a major constitutional decision | Inventory GUI or book, depending on complexity | The interface must communicate consequences clearly |
| Perform administrative diagnostics | Command | Appropriate for exceptional or technical operations |

Agents should document the reason when a feature uses an interaction method that differs from the default preference.

## 4. Information Architecture

The player should not have to understand the plugin's internal architecture to use its features.

Present information according to the player's current task.

For example, a player managing a town should be able to find relevant information about its members, government, tier, and unlocked features without needing to know which internal service or configuration file controls them.

### Contextual information

- Show the relevant settlement and current context.
- Present available actions near the information needed to understand them.
- Explain unavailable actions when the reason is useful to the player.
- Avoid displaying irrelevant administrative details during ordinary gameplay.
- Use consistent terminology for the same concepts across all interfaces.
- Explain unfamiliar mechanics when they first become relevant.

### Progressive disclosure

Do not show every possible option at once.

Present the information required for the current decision, and reveal additional details when the player needs them.

For example, a player creating a role may initially see the role's name and purpose, then access its permissions in a dedicated management view.

However, progressive disclosure must not hide important consequences, permissions, costs, or restrictions that the player needs to make an informed decision.

### Feedback

Every meaningful interaction should have a clear outcome.

Examples include:

- Confirmation that a role was created.
- An explanation that a player lacks the authority to appoint a Judge.
- An indication that a settlement has unlocked a new tier.
- Feedback that a town name is invalid.
- An explanation that a requested action requires an unavailable capability.

Feedback should be concise and relevant. Avoid flooding players with repeated messages for minor interface updates.

## 5. Role and Permission Management UI

Role management is a central feature of the plugin and should receive particular attention.

Players must be able to create roles, edit their names, manage permission assignments, and appoint role holders through suitable interfaces.

The interface should clearly distinguish:

- Role creation and editing.
- Permission selection.
- Role assignment.
- Appointment authority.
- Permissions that are unavailable because the settlement has not unlocked the required capability.
- Actions the current player is not authorised to perform.

Do not present every permission as equally available if the current player cannot grant it.

Where appropriate, show unavailable options with an explanation rather than silently hiding important functionality.

For example, a player attempting to grant `prison.extend_sentence` should understand if the capability is locked or if the player lacks authority to delegate it.

The UI must reflect the authorization system, but the UI itself is never the security boundary. Every operation must be validated on the server.

### Role editing through books

Books should be suitable for lightweight role editing and permission toggling.

Prefer clear action labels and manageable groups of permissions over large, unstructured lists.

If role configuration grows too complex for a book to communicate effectively, use an inventory GUI or another suitable flow rather than forcing all functionality into the book.

## 6. Configuration and Customisation

The plugin should give administrators meaningful control over presentation without requiring them to modify Java code.

Configuration should cover supported aspects of the UI, including inventory layouts, item positions, materials, titles, descriptions, and interaction mappings.

Keep presentation configuration separate from gameplay logic.

For example:

- A GUI layout determines where a prison-related item appears.
- The item's configured action determines which supported operation it invokes.
- The authorization service determines whether the player may perform that operation.
- The prison system determines whether the operation is valid in the current state.

These responsibilities must remain separate.

### Configuration quality

- Provide sensible default layouts.
- Use stable identifiers for actions and interface elements.
- Validate references and layout constraints.
- Avoid making administrators configure every cosmetic detail before an interface works.
- Support future layout changes without coupling them to permission logic.
- Fail clearly when a configuration is invalid.
- Never let presentation settings grant authority or bypass gameplay restrictions.

Not every aspect of every interaction needs to be configurable. Prioritise configuration that gives server administrators meaningful control without creating unnecessary maintenance complexity.

## 7. Navigation and Interaction Consistency

The plugin should use predictable navigation patterns across its different interfaces.

Players should be able to understand:

- Where they are.
- What they can do.
- How to return to the previous view, when applicable.
- How to cancel an operation.
- Whether a change has been saved.
- What happens next.

Avoid unnecessary navigation depth and repeated confirmation screens.

Use confirmations for consequential actions, not for every minor setting change.

If a player moves from an inventory GUI into sign-based text input, the plugin should preserve the relevant context and restore the appropriate interface after the input is processed.

When an interface closes unexpectedly, the plugin should handle the interruption gracefully and avoid leaving the player's operation in an ambiguous state.

## 8. Error Handling and Edge Cases

The interface must account for failures and interruptions as part of its normal design.

Examples include:

- The player lacks permission.
- The relevant capability is locked.
- A settlement changes tier while its interface is open.
- A role is deleted while being edited.
- A player leaves a settlement during an operation.
- Sign input is cancelled.
- A name fails validation.
- A configured item or action is invalid.
- A gameplay operation fails after the player confirms it.

The plugin should validate the current state when the action is committed, not assume that information displayed when the interface opened is still valid.

Where possible, preserve user input and selections after recoverable failures.

Never report that an operation succeeded before the server confirms that it succeeded.

Avoid exposing internal stack traces or implementation details to ordinary players.

## 9. Technical and Security Requirements

UI code must not contain the authoritative implementation of gameplay permissions or business rules.

All interactions must call the appropriate service layer and rely on server-side validation.

The plugin must not assume that a player is authorised merely because:

- An item is displayed in their inventory GUI.
- A book contains a clickable option.
- A world object is interactable.
- A command is hidden from them.
- An interface was opened while they had permission.

The relevant operation must be checked when executed.

Inventory interactions must also be validated to prevent unintended item movement, duplication, or exploitation of custom GUI items.

Use the APIs and interaction mechanisms supported by the project's actual Minecraft server platform. Do not assume a specific platform or version without checking the codebase.

## 10. Implementation Workflow for Agents

When implementing a feature:

1. Identify the player's goal and the information needed to complete it.
2. Choose the most suitable interaction method using this document.
3. Design the interaction flow before implementing the interface.
4. Identify the required actions, input fields, validation rules, and failure states.
5. Reuse existing interface and service abstractions where appropriate.
6. Keep presentation, navigation, gameplay logic, and authorization separate.
7. Ensure supported visual elements and inventory positions are configurable.
8. Test successful interactions, cancellation, invalid input, and permission failures.
9. Verify that the interface remains consistent with the actual gameplay state.
10. Document any new configuration fields and user-facing behaviour.

Agents should inspect existing code and project conventions before introducing new abstractions.

Do not create an entirely new UI framework for a single feature if existing components can support it cleanly.

Do not choose commands as a shortcut around the intended interface design.

If a feature cannot reasonably use the preferred interaction method, explain the limitation and choose the next most appropriate method.

## 11. Definition of Done for UI Features

A UI feature is not complete merely because its buttons or interactions work.

Before considering it finished, verify that:

- The interaction method suits the task.
- The player can understand what to do without external documentation.
- Important information is available at the point of decision.
- The flow avoids unnecessary steps.
- Inputs are validated and recoverable errors are handled.
- Navigation and cancellation behave predictably.
- The server revalidates permissions and gameplay state.
- Configurable presentation elements use the project's established configuration conventions.
- Invalid configuration fails clearly.
- The feature has been tested under relevant success and failure conditions.

## 12. Guiding Principle

**The player should experience a coherent Minecraft world, not a collection of plugin menus.**

Use world interactions for contextual immersion, books for readable information and lightweight management, inventory GUIs for structured decisions, and commands only when the other methods are unsuitable.

Every interface should minimise effort, communicate clearly, preserve context, and make the intended action obvious.

When in doubt, optimise for the player's understanding and ease of use rather than the developer's implementation convenience.