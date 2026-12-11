/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * docs/UI_CONTRACT.md §4: iOS has no system back button inside a ComposeUIViewController, so the
 * app must provide the interactive leading-edge gesture itself.
 */
package com.thawdezin.itpec

import com.thawdezin.itpec.core.platform.usesEdgeSwipeBack
import kotlin.test.Test
import kotlin.test.assertTrue

class PlatformCapabilitiesTest {

    @Test
    fun `ios needs the app-provided swipe back`() {
        assertTrue(usesEdgeSwipeBack)
    }
}
