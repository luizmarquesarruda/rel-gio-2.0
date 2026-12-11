package com.luizmarquesarruda.relogio20

/**
 * Visual meaning of a feature's implementation state in the feature catalog.
 * Only a feature with an implemented route may use the success tone.
 */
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
