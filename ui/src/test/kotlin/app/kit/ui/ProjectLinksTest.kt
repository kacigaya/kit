package app.kit.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectLinksTest {
    @Test
    fun buildsTheReleaseIssuesAndPrivacyPagesFromTheRepository() {
        val links = ProjectLinks("https://github.com/kacigaya/itivio/", "1.0.1")
        assertEquals("https://github.com/kacigaya/itivio", links.source)
        assertEquals("https://github.com/kacigaya/itivio/releases/tag/v1.0.1", links.release)
        assertEquals("https://github.com/kacigaya/itivio/issues", links.issues)
        assertEquals("https://github.com/kacigaya/itivio/blob/main/PRIVACY.md", links.privacy)
    }
}
