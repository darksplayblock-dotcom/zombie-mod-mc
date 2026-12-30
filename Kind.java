package com.example.zombieapoc;

public enum Kind {
    //        id        масштаб  HP   урон скорость броня вес  вес+/день яйцо
    WALKER  ("walker",   1.0f,   20,   3,  .21,   0,   45,   0,   0x4A7A3A),
    RUNNER  ("runner",   0.95f,  14,   3,  .36,   0,   20,   1,   0xB8A23A),
    SPITTER ("spitter",  1.0f,   22,   3,  .24,   0,   10,   1,   0x7BD11F),
    EXPLODER("exploder", 1.1f,   18,   2,  .27,   0,    7,   1,   0xD1561F),
    BRUTE   ("brute",    1.5f,   80,   9,  .19,   8,    5,   1,   0x6B2E2E),
    SCREAMER("screamer", 1.05f,  26,   3,  .25,   0,    4,   1,   0x8A4FB0),
    BOSS    ("boss",     2.3f,  350,  15,  .26,  12,    0,   0,   0x1A0000);

    public final String id;
    public final float scale;
    public final int hp, damage, armor, weight, growth, color;
    public final double speed;

    Kind(String id, float scale, int hp, int damage, double speed, int armor, int weight, int growth, int color) {
        this.id = id; this.scale = scale; this.hp = hp; this.damage = damage; this.speed = speed;
        this.armor = armor; this.weight = weight; this.growth = growth; this.color = color;
    }
}
