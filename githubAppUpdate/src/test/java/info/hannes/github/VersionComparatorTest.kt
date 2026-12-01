package info.hannes.github

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {
    @Test
    fun comparesNumericComponents() {
        assertTrue(isVersionNewer("v1.10", "v1.9"))
        assertFalse(isVersionNewer("v1.9", "v1.10"))
    }

    @Test
    fun treatsMissingComponentsAsZero() {
        assertFalse(isVersionNewer("1.2", "v1.2.0"))
        assertFalse(isVersionNewer("v1.2.0", "1.2"))
    }

    @Test
    fun releaseIsNewerThanPrerelease() {
        assertTrue(isVersionNewer("v1.2.0", "v1.2.0-rc.1"))
        assertFalse(isVersionNewer("v1.2.0-beta.2", "v1.2.0"))
    }

    @Test
    fun comparesAlphaAndBetaPrereleases() {
        assertTrue(isVersionNewer("v1.2.0-beta1", "v1.2.0-alpha1"))
        assertFalse(isVersionNewer("v1.2.0-alpha1", "v1.2.0-beta1"))
        assertTrue(isVersionNewer("v1.2.0", "v1.2.0-beta1"))
        assertFalse(isVersionNewer("v1.2.0-alpha1", "v1.2.0"))
    }
}
