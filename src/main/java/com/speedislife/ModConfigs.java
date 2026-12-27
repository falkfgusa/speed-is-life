package com.speedislife;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * COMMON (config/speedislife-common.toml) - игровой баланс, действуют значения СЕРВЕРА.
 * CLIENT (config/speedislife-client.toml) - внешний вид и клавиши конкретного игрока.
 */
public final class ModConfigs {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.IntValue PRESET_1, PRESET_2, PRESET_3, PRESET_4;
    public static final ForgeConfigSpec.IntValue DEFAULT_PRESET;
    public static final ForgeConfigSpec.DoubleValue BASE_DURATION, COOL_PER_SECOND, OVERHEAT_COOL_MULT;
    public static final ForgeConfigSpec.IntValue DEBUFF_SECONDS, SLOWNESS_LEVEL, FATIGUE_LEVEL;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_ITEM, OWN_PROJECTILES_FAST;

    public static final ForgeConfigSpec.IntValue HUD_X, HUD_Y;
    public static final ForgeConfigSpec.IntValue FILTER_ALPHA;
    public static final ForgeConfigSpec.ConfigValue<String> KEY_TOGGLE, KEY_CYCLE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("presets");
        b.comment("Насколько замедляется мир, в процентах");
        PRESET_1 = b.defineInRange("preset1", 90, 1, 99);
        PRESET_2 = b.defineInRange("preset2", 75, 1, 99);
        PRESET_3 = b.defineInRange("preset3", 50, 1, 99);
        PRESET_4 = b.defineInRange("preset4", 30, 1, 99);
        b.comment("Пресет нового игрока (1-4)");
        DEFAULT_PRESET = b.defineInRange("defaultPreset", 3, 1, 4);
        b.pop().push("heat");
        b.comment("Секунд работы до перегрева при замедлении 50%.",
                "Нагрев пропорционален силе замедления: при 90% греется в 1.8 раза быстрее.");
        BASE_DURATION = b.defineInRange("baseDurationSeconds", 15.0, 1.0, 3600.0);
        b.comment("Остывание, % шкалы в секунду");
        COOL_PER_SECOND = b.defineInRange("coolPercentPerSecond", 6.0, 0.1, 100.0);
        b.comment("Множитель остывания после критического перегрева");
        OVERHEAT_COOL_MULT = b.defineInRange("overheatCoolMultiplier", 0.5, 0.05, 5.0);
        b.pop().push("penalty");
        DEBUFF_SECONDS = b.defineInRange("debuffSeconds", 15, 0, 600);
        SLOWNESS_LEVEL = b.defineInRange("slownessLevel", 2, 1, 5);
        FATIGUE_LEVEL = b.defineInRange("miningFatigueLevel", 2, 1, 5);
        b.pop().push("general");
        REQUIRE_ITEM = b.define("requireImplantItem", true);
        b.comment("true - снаряды активного игрока летят с обычной скоростью");
        OWN_PROJECTILES_FAST = b.define("ownProjectilesFullSpeed", false);
        b.pop();
        COMMON_SPEC = b.build();

        ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
        c.push("hud");
        HUD_X = c.defineInRange("x", 10, 0, 10000);
        c.comment("Отступ от нижнего края экрана");
        HUD_Y = c.defineInRange("yFromBottom", 40, 0, 10000);
        c.comment("Плотность цветной рамки (0 - выключить)");
        FILTER_ALPHA = c.defineInRange("filterAlpha", 90, 0, 255);
        c.pop().push("keys");
        c.comment("Пусто = клавиша из меню 'Управление' (по умолчанию V и B).",
                "Иначе, например, key.keyboard.r - перезапишет клавишу при каждом запуске.");
        KEY_TOGGLE = c.define("toggle", "");
        KEY_CYCLE = c.define("cyclePreset", "");
        c.pop();
        CLIENT_SPEC = c.build();
    }

    /** Процент замедления для пресета 0..3. */
    public static int percent(int index) {
        return switch (index) {
            case 0 -> PRESET_1.get();
            case 1 -> PRESET_2.get();
            case 2 -> PRESET_3.get();
            default -> PRESET_4.get();
        };
    }
}
