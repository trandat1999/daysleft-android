package com.datnuclear.daysleft.domain

object FreeTier {
    const val MAX_EVENTS = 2

    fun canCreateEvent(existingCount: Int, isPro: Boolean): Boolean = isPro || existingCount < MAX_EVENTS

    fun canUseTheme(isPremium: Boolean, isPro: Boolean): Boolean = isPro || !isPremium

    fun canUseLargeWidget(isPro: Boolean): Boolean = isPro
}
