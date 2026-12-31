package com.mydisciples2.util;

public final class Constants {

    private Constants() {}

    public static final int FOG_OF_WAR_RADIUS = 8;

    // Размеры окна
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    // Размеры клеток
    public static final int MAP_TILE_SIZE = 32;
    public static final int BATTLE_CELL_WIDTH = 120;
    public static final int BATTLE_CELL_HEIGHT = 150;
    public static final int UNIT_ICON_SIZE = 64;
    public static final int MINI_ICON_SIZE = 40;
    public static final int STAT_ICON_SIZE = 20;
    public static final int ITEM_ICON_SIZE = 48;

    // Готическая палитра
    public static final String COLOR_BG = "#1a1410";
    public static final String COLOR_BG_LIGHT = "#2b2118";
    public static final String COLOR_GOLD = "#b8860b";
    public static final String COLOR_GOLD_LIGHT = "#d4af37";
    public static final String COLOR_BLOOD = "#8b0000";
    public static final String COLOR_TEXT = "#e8dcc0";
    public static final String COLOR_TEXT_DIM = "#8a7f6a";

    // Пути к изображениям (относительно /images/)
    public static final String IMG_MENU_BG = "menu_bg.png";
    public static final String IMG_MAP_BG = "map_bg.png";
    public static final String IMG_BATTLE_BG = "battle_bg.png";
    public static final String IMG_SQUAD_BG = "squad_bg.png";
    public static final String IMG_CORPSE = "corpse.png";
    public static final String IMG_CHEST = "chest.png";
    public static final String IMG_HERO_DOLL = "hero_doll.png";
    public static final String IMG_SLOT = "slot.png";
    public static final String IMG_POTION = "item_potion.png";

    // Кнопки
    public static final String IMG_BTN_NEW_GAME = "btn_new_game.png";
    public static final String IMG_BTN_EXIT = "btn_exit.png";
    public static final String IMG_BTN_SQUAD = "btn_squad.png";
    public static final String IMG_BTN_END_TURN = "btn_end_turn.png";
    public static final String IMG_BTN_MENU = "btn_menu.png";
    public static final String IMG_BTN_ATTACK = "btn_attack.png";
    public static final String IMG_BTN_DEFEND = "btn_defend.png";
    public static final String IMG_BTN_SKIP = "btn_skip.png";
    public static final String IMG_BTN_SPELL_HEAL = "btn_spell_heal.png";
    public static final String IMG_BTN_SPELL_ARMOR = "btn_spell_armor.png";
    public static final String IMG_BTN_SPELL_MOVE = "btn_spell_move.png";
    public static final String IMG_BTN_SPELL_DAMAGE = "btn_spell_damage.png";

    // Иконки статов
    public static final String IMG_STAT_HP = "stat_hp.png";
    public static final String IMG_STAT_DAMAGE = "stat_damage.png";
    public static final String IMG_STAT_ACCURACY = "stat_accuracy.png";
    public static final String IMG_STAT_INITIATIVE = "stat_initiative.png";
    public static final String IMG_STAT_ARMOR = "stat_armor.png";
    public static final String IMG_STAT_XP = "stat_xp.png";

    // Иконки юнитов (ключ = имя UnitType в нижнем регистре)
    public static final String UNIT_ICON_PREFIX = "unit_";
    public static final String UNIT_MINI_PREFIX = "mini_";
    public static final String ITEM_ICON_PREFIX = "item_";
}