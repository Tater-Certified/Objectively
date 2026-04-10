package com.github.tatercertified.objectively;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Objectives {
    public static ObjectiveCriteria MAX_HEALTH = ObjectiveCriteria.registerCustom("max_health", true, ObjectiveCriteria.RenderType.HEARTS);

    public static boolean notHaveObjective(ScoreHolder player, Scoreboard scoreboard, Objective objective) {
        return scoreboard.getPlayerScoreInfo(player, objective) == null;
    }

    public static void init(){}
}
