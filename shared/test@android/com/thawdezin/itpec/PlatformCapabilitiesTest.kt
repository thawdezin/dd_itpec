/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * docs/UI_CONTRACT.md §4: Android already has a system back affordance, so the app must not add a
 * competing swipe gesture that would fight the predictive-back animation.
 */
package com.thawdezin.itpec

import com.thawdezin.itpec.core.platform.usesEdgeSwipeBack
import kotlin.test.Test
import kotlin.test.assertFalse

class PlatformCapabilitiesTest {

    @Test
    fun `android does not need the app-provided swipe back`() {
        assertFalse(usesEdgeSwipeBack)
    }
}
