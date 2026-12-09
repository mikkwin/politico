package me.user.politico.actionbar.listener;

import me.user.politico.actionbar.business.HudRenderer;
import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.event.CharacterHealthChangeEvent;

public class CharacterDamageListener {
    private final HudRenderer hudRenderer;

    public CharacterDamageListener(EventDispatcher events, HudRenderer renderer) {
        this.hudRenderer = renderer;

        events.subscribe(
                CharacterHealthChangeEvent.class,
                this::onCharacterHealthChange
        );
    }

    public void onCharacterHealthChange(CharacterHealthChangeEvent event) {
        hudRenderer.refresh(event.player());
    }

}
