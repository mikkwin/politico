package me.user.politico.playerHealth.model;

import org.bukkit.Material;

import java.util.Objects;

public record WeaponDefinition(Material material, float damage, HealthDamageModifier modifier) {
    public WeaponDefinition(Material material, float damage, HealthDamageModifier modifier) {
        this.material = Objects.requireNonNull(material);
        this.damage = damage;
        this.modifier = Objects.requireNonNull(modifier);
    }
}
