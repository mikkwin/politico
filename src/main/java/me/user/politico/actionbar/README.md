# Action-bar HUD subsystem

The action-bar system lets subsystems register independently owned HUD components. `ActionBarManager` is the public entry point; `HudComposer` lays components into bounded regions; `HudRenderer` periodically sends the combined Adventure component to online players.

## Registering a component

```java
plugin.getPluginContainer().actionBarManager().register(
    new HudComponentBuilder("health", HudPosition.LEFT)
        .priority(100)
        .overflow(OverflowPolicy.TRUNCATE)
        .renderer(player -> Component.text("♥ 85 / 100"))
        .build()
);
```

Register each component once and let its renderer return the latest display for a player. Use stable IDs; registering an existing ID replaces that component. Call `unregister(id)` when a component is no longer needed.

## Layout and metrics

`HudLayoutConfig.defaults()` is a starter layout with logical pixel regions. It is not a universal Minecraft screen-width guarantee: actual presentation must be tested with the resource pack, supported client versions, and GUI scales.

`DefaultFontMetricsProvider` includes approximate fallback metrics so the system can be developed before the resource pack exists. Exact alignment requires registering glyph metrics matching the shipped font. `GlyphMetrics` separates cursor advance from visual bounds, so custom glyphs with negative advances or overhanging artwork can be represented. For exact 1–3 pixel positioning, register corresponding spacer glyphs and define those glyphs in the resource pack too. Until then, padding uses safe four-pixel vanilla spaces and can be off by a few pixels.

The first implementation measures the plain text extracted from Adventure components. Rich per-character styles, font changes inside one component, and grapheme-cluster-aware overflow need additional font-aware handling before relying on pixel-perfect placement. Keep HUD content short and prefer ordinary single-line components until the target resource pack is finalized.

## Threading

Component renderers run during the scheduled server-thread render pass and must be quick and non-blocking. Do not query SQLite or wait on a future from a renderer. Load state asynchronously elsewhere, then expose an in-memory snapshot for the HUD to render.
