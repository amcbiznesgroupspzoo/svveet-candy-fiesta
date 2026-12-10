package com.Caksata5.Xumfip.core.ui

import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.domain.model.CardId
import com.Caksata5.Xumfip.domain.model.MissionId

fun missionNameRes(id: MissionId): Int = when (id) {
    MissionId.SWEET_START -> R.string.mission_sweet_start_name
    MissionId.CHAIN_REACTION -> R.string.mission_chain_reaction_name
    MissionId.ORDER_UP -> R.string.mission_order_up_name
    MissionId.CLEAN_SWEEP -> R.string.mission_clean_sweep_name
    MissionId.PARTY_TRICK -> R.string.mission_party_trick_name
    MissionId.STREAK_MASTER -> R.string.mission_streak_master_name
}

fun missionGoalRes(id: MissionId): Int = when (id) {
    MissionId.SWEET_START -> R.string.mission_sweet_start_goal
    MissionId.CHAIN_REACTION -> R.string.mission_chain_reaction_goal
    MissionId.ORDER_UP -> R.string.mission_order_up_goal
    MissionId.CLEAN_SWEEP -> R.string.mission_clean_sweep_goal
    MissionId.PARTY_TRICK -> R.string.mission_party_trick_goal
    MissionId.STREAK_MASTER -> R.string.mission_streak_master_goal
}

fun cardNameRes(id: CardId): Int = when (id) {
    CardId.STRAWBERRY_DROP -> R.string.card_strawberry_drop_name
    CardId.LEMON_CHEW -> R.string.card_lemon_chew_name
    CardId.MINT_JELLY -> R.string.card_mint_jelly_name
    CardId.BLUEBERRY_GUM -> R.string.card_blueberry_gum_name
    CardId.ORCHID_LOLLY -> R.string.card_orchid_lolly_name
    CardId.DOUBLE_DROP -> R.string.card_double_drop_name
    CardId.STRIPED_CHEW -> R.string.card_striped_chew_name
    CardId.PINATA_STAR -> R.string.card_pinata_star_name
    CardId.CASCADE_CROWN -> R.string.card_cascade_crown_name
    CardId.FIESTA_RIBBON -> R.string.card_fiesta_ribbon_name
}

fun cardFlavourRes(id: CardId): Int = when (id) {
    CardId.STRAWBERRY_DROP -> R.string.card_strawberry_drop_flavour
    CardId.LEMON_CHEW -> R.string.card_lemon_chew_flavour
    CardId.MINT_JELLY -> R.string.card_mint_jelly_flavour
    CardId.BLUEBERRY_GUM -> R.string.card_blueberry_gum_flavour
    CardId.ORCHID_LOLLY -> R.string.card_orchid_lolly_flavour
    CardId.DOUBLE_DROP -> R.string.card_double_drop_flavour
    CardId.STRIPED_CHEW -> R.string.card_striped_chew_flavour
    CardId.PINATA_STAR -> R.string.card_pinata_star_flavour
    CardId.CASCADE_CROWN -> R.string.card_cascade_crown_flavour
    CardId.FIESTA_RIBBON -> R.string.card_fiesta_ribbon_flavour
}

fun cardGoalRes(id: CardId): Int = when (id) {
    CardId.STRAWBERRY_DROP -> R.string.card_strawberry_drop_goal
    CardId.LEMON_CHEW -> R.string.card_lemon_chew_goal
    CardId.MINT_JELLY -> R.string.card_mint_jelly_goal
    CardId.BLUEBERRY_GUM -> R.string.card_blueberry_gum_goal
    CardId.ORCHID_LOLLY -> R.string.card_orchid_lolly_goal
    CardId.DOUBLE_DROP -> R.string.card_double_drop_goal
    CardId.STRIPED_CHEW -> R.string.card_striped_chew_goal
    CardId.PINATA_STAR -> R.string.card_pinata_star_goal
    CardId.CASCADE_CROWN -> R.string.card_cascade_crown_goal
    CardId.FIESTA_RIBBON -> R.string.card_fiesta_ribbon_goal
}
