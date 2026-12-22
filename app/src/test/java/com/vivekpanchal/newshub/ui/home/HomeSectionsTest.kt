package com.vivekpanchal.newshub.ui.home

import com.vivekpanchal.newshub.domain.model.Article
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSectionsTest {

    private val now = Instant.parse("2026-08-07T12:00:00Z")

    private fun article(id: Int, publishedAt: String = "2026-08-06T12:00:00Z", image: String? = "img$id") = Article(
        headline = "Story $id",
        publishedAt = publishedAt,
        imageUrl = image,
        authorName = null,
        description = null,
        newsSource = null,
        newsUrl = "https://example.com/$id",
    )

    @Test
    fun `every story lands in exactly one section`() {
        val articles = (1..20).map { article(it) }
        val sections = deriveHomeSections(articles, now)

        val shown = sections.lead + sections.trending + sections.feed
        assertEquals(articles.toSet(), shown.toSet())
        assertEquals(articles.size, shown.size)
    }

    @Test
    fun `just-published stories lead even without an image`() {
        val fresh = article(9, publishedAt = "2026-08-07T11:50:00Z", image = null)
        val sections = deriveHomeSections((1..8).map { article(it) } + fresh, now)

        assertEquals(fresh, sections.lead.first())
    }

    @Test
    fun `lead prefers stories with images over earlier ones without`() {
        val bare = (1..5).map { article(it, image = null) }
        val illustrated = (6..10).map { article(it) }

        assertEquals(illustrated, deriveHomeSections(bare + illustrated, now).lead)
    }

    @Test
    fun `short responses fill the lead and leave the rest empty`() {
        val sections = deriveHomeSections(listOf(article(1, image = null)), now)

        assertEquals(1, sections.lead.size)
        assertTrue(sections.trending.isEmpty() && sections.feed.isEmpty())
    }
}
