package com.luizmarquesarruda.relogio20.ui.screens

/** Visual state for catalog entries; success is reserved for implemented routes. */
internal enum class FeatureStatusTone {
    AVAILABLE,
    PENDING,
    BLOCKED
}

internal object FeatureStatusPresentation {
    fun tone(available: Boolean, blocked: Boolean): FeatureStatusTone = when {
        blocked -> FeatureStatusTone.BLOCKED
        available -> FeatureStatusTone.AVAILABLE
        else -> FeatureStatusTone.PENDING
    }
}
