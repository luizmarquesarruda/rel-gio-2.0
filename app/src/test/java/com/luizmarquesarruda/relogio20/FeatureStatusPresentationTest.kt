package com.luizmarquesarruda.relogio20

import org.junit.Assert.assertEquals
import org.junit.Test

class FeatureStatusPresentationTest {
    @Test
    fun availableFeaturesUseSuccessTone() {
        assertEquals(
            FeatureStatusTone.AVAILABLE,
            FeatureStatusPresentation.tone(available = true, blocked = false)
        )
    }

    @Test
    fun unimplementedOrUnvalidatedFeaturesNeverUseSuccessTone() {
        assertEquals(
            FeatureStatusTone.PENDING,
            FeatureStatusPresentation.tone(available = false, blocked = false)
        )
    }

    @Test
    fun blockedFeaturesUseWarningTone() {
        assertEquals(
            FeatureStatusTone.BLOCKED,
            FeatureStatusPresentation.tone(available = false, blocked = true)
        )
    }

    @Test
    fun blockedStateTakesPrecedenceOverAvailableFlag() {
        assertEquals(
            FeatureStatusTone.BLOCKED,
            FeatureStatusPresentation.tone(available = true, blocked = true)
        )
    }
}
