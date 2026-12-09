package me.user.politico.playerHealth.business;

import me.user.politico.playerHealth.model.HealthArmorModifier;
import me.user.politico.playerHealth.model.HealthDamageModifier;
import me.user.politico.playerHealth.model.WeaponDefinition;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.*;

public class DamageCalculator {
    private final List<WeaponDefinition> weaponList;
    private final Map<String, Map<String, Float>> damageModifiers;
    private final String[] prefixes = {"WOODEN", "IRON", "GOLD", "DIAMOND", "COPPER", "NETHERITE"};
    private final String[] prefixType = {"SWORD", "AXE", "PICKAXE", "SHOVEL", "HOE", "SPEAR"};
    // Amplifier is placed at class level to have easy access to it.
    private final double AMPLIFIER = 3;

    public DamageCalculator(FileConfiguration damageConfig) {
        weaponList = new ArrayList<>();
        damageModifiers = new HashMap<>();
        loadDamageTypes(damageConfig);
        mapModifiers(damageConfig);
    }

    public double amplifyExplosionDamage(double initDamage) {
        return initDamage * AMPLIFIER;
    }

    public double calculateDamage(Player player, EntityDamageEvent event) {
        Entity entity = event.getDamageSource().getCausingEntity();
        DamageCause cause = event.getCause();
        return switch (cause) {
            case ENTITY_ATTACK, PROJECTILE, ENTITY_SWEEP_ATTACK -> calculatePlayerDamage(entity, player);
            case FALL, DROWNING, FIRE, FIRE_TICK, LAVA -> calculateEnvironmentalDamage(event, player);
            default -> 0;
        };
    }

    private double calculateEnvironmentalDamage(EntityDamageEvent event, Player player) {
        DamageCause cause = event.getCause();
        double fallDistance = player.getFallDistance();
        double safeDistance = 4;

        return switch (cause) {
            case FALL -> {
                if (fallDistance <= safeDistance) {
                    yield 0;
                } else if (fallDistance <= 10) {
                    yield (fallDistance - safeDistance)*6.5;
                } else {
                    yield (fallDistance - safeDistance)*10;
                }
            }
            case FIRE_TICK -> 10;
            case FIRE -> 10;
            case LAVA -> 60;
            case DROWNING -> 2;
            default -> 0;
        };
    }

    public double calculatePlayerDamage(Entity source, Player player) {
        if (!(source instanceof Player playerSource)) {
            throw new RuntimeException("Source must be a player.");
        }
        ItemStack sourceWeapon = playerSource.getInventory().getItemInMainHand();

        if (sourceWeapon == null) {
            throw new NullPointerException("Source weapon is null.");
        }

        if (sourceWeapon.isEmpty()) {
            return 1;
        }

        if (!(compareWeapon(sourceWeapon))) {
            return 0;
        }

        WeaponDefinition item = getWeaponDefinition(sourceWeapon.getType());

        PlayerInventory inventory = player.getInventory();
        ItemStack helmet = inventory.getHelmet();
        ItemStack chestplate = inventory.getChestplate();
        ItemStack leggings = inventory.getLeggings();
        ItemStack boots = inventory.getBoots();

        HealthArmorModifier helmetArmorType = getArmorType(helmet.getType());
        HealthArmorModifier chestplateArmorType = getArmorType(chestplate.getType());
        HealthArmorModifier leggingsArmorType = getArmorType(leggings.getType());
        HealthArmorModifier bootsArmorType = getArmorType(boots.getType());

        if (item == null) {
            throw new NullPointerException("Item is null.");
        }

        float helmetModifier = damageModifiers.get(item.modifier().toString()).get(helmetArmorType.toString());
        float chestModifier = damageModifiers.get(item.modifier().toString()).get(chestplateArmorType.toString());
        float leggingsModifier = damageModifiers.get(item.modifier().toString()).get(leggingsArmorType.toString());
        float bootsModifier = damageModifiers.get(item.modifier().toString()).get(bootsArmorType.toString());

        float avgModifier = (helmetModifier+chestModifier+leggingsModifier+bootsModifier)/4;

        return avgModifier * item.damage();
    }

    private HealthArmorModifier getArmorType(Material material) {
        String materialName = material.name();
        String prefix = materialName.split("_")[0];

        return switch (prefix.toLowerCase()) {
            case "wooden", "leather", "gold" -> HealthArmorModifier.LIGHT;
            case "iron", "copper" -> HealthArmorModifier.MEDIUM;
            case "chainmail", "netherite", "diamond" -> HealthArmorModifier.HARD;
            default -> HealthArmorModifier.NONE;
        };
    }

    private WeaponDefinition getWeaponDefinition (Material weapon) {
        for (WeaponDefinition item : weaponList) {
            if (item.material().equals(weapon)) {
                return item;
            }
        }
        return null;
    }

    private boolean compareWeapon(ItemStack sourceWeapon) {
        for (WeaponDefinition item : weaponList) {
            return item.material().equals(sourceWeapon.getType());
        }

        return false;
    }

    private void mapModifiers(FileConfiguration damageConfig) {
        List<Map<?,?>> list = damageConfig.getMapList("damageModifiers");

        for (Map<?,?> map : list) {
            Object type = map.get("type");
            Object modifiers = map.get("modifiers");

            if (!(type instanceof String typeString)) {
                throw new RuntimeException("Missing type for damage modifiers");
            }

            if (!(modifiers instanceof List<?> modifierList)) {
                throw new RuntimeException("Missing type modifier damage modifiers");
            }

            damageModifiers.put(typeString, new HashMap<>());

            for (Object modifier : modifierList) {
                if (!(modifier instanceof Map<?,?> modifierMap)) {
                    throw new RuntimeException("Missing map for damage modifiers");
                }

                Object armorRaw = modifierMap.get("armor");
                Object modifierRaw = modifierMap.get("modifier");

                if (!(armorRaw instanceof String armorString)
                        || !(modifierRaw instanceof Number damageModifier)) {
                    throw new RuntimeException("Missing armor for damage modifiers");
                }

                damageModifiers.get(typeString).put(armorString, damageModifier.floatValue());
            }
        }
    }

    private void loadDamageTypes(FileConfiguration damageConfig) throws IllegalArgumentException {
        List<Map<?, ?>> damageTypeList = damageConfig.getMapList("damageTypes");
        if (damageTypeList.isEmpty()) {
            ConfigurationSection damageTypesSection = damageConfig.getConfigurationSection("damageTypes");
            if (damageTypesSection == null) {
                throw new IllegalArgumentException("Missing 'damageTypes' key");
            }
            damageTypeList = damageTypesSection.getMapList("damageTypes");
        }

        if (damageTypeList.isEmpty()) {
            throw new IllegalArgumentException("Missing 'damageTypes' key");
        }

        for (Map<?,?> map : damageTypeList) {
            Object typeRaw = map.get("type");
            Object damageRaw = map.get("damage");
            Object modifierRaw = map.get("modifier");

            if (!(typeRaw instanceof String type)
                    || !(damageRaw instanceof Number damageNumber)
                    || !(modifierRaw instanceof String modifierString)) {
                throw new IllegalArgumentException("Missing key in damageTypes in damage.yml");
            }
            HealthDamageModifier modifier = HealthDamageModifier.valueOf(modifierString);
            float damage = damageNumber.floatValue();

            if (Arrays.stream(prefixType).anyMatch(type::equalsIgnoreCase)) {
                for (String prefix : prefixes) {
                    WeaponDefinition definition = mapWeapon(type, prefix, damage, modifier);
                    if (definition != null) {
                        weaponList.add(definition);
                    }
                }
            } else {
                WeaponDefinition definition = mapWeapon(type, damage, modifier);
                if (definition != null) {
                    weaponList.add(definition);
                }
            }
        }
    }

    private WeaponDefinition mapWeapon(String materialString, String prefix, float damage, HealthDamageModifier modifier) {
        String material = prefix + "_" + materialString;
        return mapWeapon(material.toUpperCase(), damage, modifier);
    }

    private WeaponDefinition mapWeapon(String materialString, float damage, HealthDamageModifier modifier) {
        Material material = Material.getMaterial(materialString);
        if (material == null) {
            return null;
        }
        return new WeaponDefinition(material, damage, modifier);
    }
}
