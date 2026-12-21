package com.mochiv2.skill;

/** Danh sách 5 chiêu theo thứ tự Z, X, C, V, F. Dùng chung cho server và client (HUD đọc tên/hồi chiêu từ đây). */
public final class SkillRegistry {
    private SkillRegistry() {}

    //                              index, phím, hồi chiêu (tick), thời gian giữ tối đa (tick)
    private static final Skill[] SKILLS = {
            new MissileJabSkill(),          // Z - Missile Jab (hồi 6s, tụ lực tối đa ~1.2s)
            new PastryRiverSkill(),         // X - Pastry River (hồi 10s)
            new StubSkill(2, "C", 300, 0),   // Piercing Clothesline
            new StubSkill(3, "V", 400, 80),  // Dough Fist Fusillade: giữ tối đa ~4s
            new ScorchingDonutSkill()        // F - Scorching Donut (giữ để lăn tối đa 3.5s, hồi 5s)
    };

    public static Skill get(int index) {
        return SKILLS[index];
    }

    public static Skill[] all() {
        return SKILLS;
    }

    public static boolean isValid(int index) {
        return index >= 0 && index < SKILLS.length;
    }
}
