package com.mydisciples2.model.map;

public enum TileType {
    START,      // стартовая клетка отряда героя
    ROAD,       // основная дорога (зигзаг)
    DEAD_END,   // ответвление-тупичок (враг + сундук)
    BOSS,       // клетка босса в конце
    FOREST,     // непроходимый лес (декор)
    MOUNTAIN    // непроходимая гора (декор)
}