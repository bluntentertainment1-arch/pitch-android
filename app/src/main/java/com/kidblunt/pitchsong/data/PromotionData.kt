package com.kidblunt.pitchsong.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.kidblunt.pitchsong.ui.theme.Blue
import com.kidblunt.pitchsong.ui.theme.Magenta
import com.kidblunt.pitchsong.ui.theme.Orange
import com.kidblunt.pitchsong.ui.theme.Violet

// All packages below are copied from the Blunt Entertainment website (PromotionPage.tsx).
// Prices are NOT shown in the app: they are agreed with the team on WhatsApp.

enum class PromoCategory(val rawValue: String) {
    SPOTIFY("spotify"),
    TIKTOK("tiktok"),
    INSTAGRAM("instagram"),
    BLOG("blog"),
    COMBO("combo");

    /** Short label used on chips. */
    val chipTitle: String
        get() = when (this) {
            SPOTIFY -> "Spotify"
            TIKTOK -> "TikTok"
            INSTAGRAM -> "Instagram"
            BLOG -> "Blogs & Press"
            COMBO -> "Combos"
        }

    /** Title on the home tiles. */
    val tileTitle: String
        get() = when (this) {
            SPOTIFY -> "Spotify Playlist Promotion"
            TIKTOK -> "TikTok Music Marketing"
            INSTAGRAM -> "Instagram Music Campaign"
            BLOG -> "Press Release Campaigns"
            COMBO -> "Full Promotion Combos"
        }

    /** Title on the packages page. */
    val pageTitle: String
        get() = when (this) {
            SPOTIFY -> "Spotify Playlist Promotion"
            TIKTOK -> "TikTok Sound Use Promotion"
            INSTAGRAM -> "Instagram Sound Use Promotion"
            BLOG -> "Music Blog/Website Promotion"
            COMBO -> "FULL Music Promotion Packages (multiple platforms)"
        }

    val blurb: String
        get() = when (this) {
            SPOTIFY -> "Pitch your song to playlist curators and reach new listeners."
            TIKTOK -> "Promote your track through creators who use your sound."
            INSTAGRAM -> "Promote your music on Instagram Reels and posts."
            BLOG -> "Get your music in front of music blogs and websites."
            COMBO -> "Promotion across several platforms in one package."
        }

    val icon: ImageVector
        get() = when (this) {
            SPOTIFY -> Icons.Filled.QueueMusic
            TIKTOK -> Icons.Filled.SmartDisplay
            INSTAGRAM -> Icons.Filled.CameraAlt
            BLOG -> Icons.AutoMirrored.Filled.Article
            COMBO -> Icons.Filled.LocalFireDepartment
        }

    /** Brand gradient used for the home tiles. */
    val gradientColors: List<Color>
        get() = when (this) {
            SPOTIFY -> listOf(Color(0xFF1DB954), Color(0xFF16A34A))
            TIKTOK -> listOf(Magenta, Color(0xFFDB2777))
            INSTAGRAM -> listOf(Violet, Magenta)
            BLOG -> listOf(Blue, Color(0xFF2563EB))
            COMBO -> listOf(Orange, Color(0xFFDC2626))
        }
}

data class PromoPackage(
    val category: PromoCategory,
    val slug: String,
    val name: String,
    val features: List<String>,
    val badge: String? = null,
) {
    val id: String get() = "${category.rawValue}-$slug"

    /** First feature is the headline (e.g. "30 Videos", "10 Playlists"). */
    val headline: String get() = features.firstOrNull() ?: name
    val details: List<String> get() = features.drop(1)
}

object PromotionCatalog {

    private fun p(
        category: PromoCategory,
        slug: String,
        name: String,
        features: List<String>,
        badge: String? = null,
    ) = PromoPackage(category, slug, name, features, badge)

    val all: List<PromoPackage> = listOf(
        // ---------- Spotify (7) ----------
        p(PromoCategory.SPOTIFY, "starter", "STARTER PACKAGE",
            listOf("10 Playlists", "Est. 3,000 streams", "Perfect start for new releases")),
        p(PromoCategory.SPOTIFY, "standard", "STANDARD PACKAGE",
            listOf("15 Playlists", "Est. 4,000 streams", "A solid step up in exposure")),
        p(PromoCategory.SPOTIFY, "premium", "PREMIUM PACKAGE",
            listOf("20 Playlists", "Est. 6,000 streams", "Wider playlist exposure")),
        p(PromoCategory.SPOTIFY, "professional", "PROFESSIONAL PACKAGE",
            listOf("22 Playlists", "Est. 10,000 streams", "Focused promotion for growing artists"),
            badge = "RECOMMENDED"),
        p(PromoCategory.SPOTIFY, "exposure", "EXPOSURE PACKAGE",
            listOf("24 Playlists", "Est. 20,000 streams", "More reach and audience engagement"),
            badge = "POPULAR"),
        p(PromoCategory.SPOTIFY, "superstar", "ADVANCED PACKAGE",
            listOf("25 Playlists", "Est. 50,000 streams", "Large-scale playlist promotion")),
        p(PromoCategory.SPOTIFY, "alist", "ULTIMATE PACKAGE",
            listOf("30 Playlists", "Est. 100,000 streams", "Our biggest playlist campaign"),
            badge = "TOP TIER"),

        // ---------- TikTok (6) ----------
        p(PromoCategory.TIKTOK, "starter", "TIKTOK STARTER PACKAGE",
            listOf("30 Videos", "Independent TikTok creators", "Organic promotion")),
        p(PromoCategory.TIKTOK, "standard", "TIKTOK STANDARD PACKAGE",
            listOf("50 Videos", "Independent TikTok creators", "Organic promotion")),
        p(PromoCategory.TIKTOK, "professional", "TIKTOK PROFESSIONAL PACKAGE",
            listOf("100 Videos", "Independent TikTok creators", "Organic promotion"),
            badge = "POPULAR"),
        p(PromoCategory.TIKTOK, "trending", "TIKTOK RISING PACKAGE",
            listOf("250 Videos", "Independent TikTok creators", "Organic promotion")),
        p(PromoCategory.TIKTOK, "discovery", "TIKTOK DISCOVERY PACKAGE",
            listOf("500 Videos", "Independent TikTok creators", "Organic promotion")),
        p(PromoCategory.TIKTOK, "breakout", "TIKTOK BREAKOUT PACKAGE",
            listOf("1000 Videos", "Independent TikTok creators", "Organic promotion")),

        // ---------- Instagram (4) ----------
        p(PromoCategory.INSTAGRAM, "starter", "INSTAGRAM STARTER",
            listOf("50 sound uses", "Independent Instagram creators", "Reels & Posts")),
        p(PromoCategory.INSTAGRAM, "standard", "INSTAGRAM STANDARD",
            listOf("100 sound uses", "Independent Instagram creators", "Reels & Posts"),
            badge = "POPULAR"),
        p(PromoCategory.INSTAGRAM, "professional", "INSTAGRAM PROFESSIONAL",
            listOf("200 sound uses", "Independent Instagram creators", "Reels & Posts")),
        p(PromoCategory.INSTAGRAM, "viral", "INSTAGRAM BOOST",
            listOf("500 sound uses", "Independent Instagram creators", "Reels & Posts")),

        // ---------- Blogs (6) ----------
        p(PromoCategory.BLOG, "starter", "3 BLOG POSTS",
            listOf("3 Blog posts", "Music/Entertainment websites", "Helps your online visibility")),
        p(PromoCategory.BLOG, "standard", "6 BLOG POSTS",
            listOf("6 Blog posts", "Music/Entertainment websites", "Helps your online visibility"),
            badge = "POPULAR"),
        p(PromoCategory.BLOG, "professional", "10 BLOG POSTS",
            listOf("10 Blog posts", "Music/Entertainment websites", "Helps your online visibility")),
        p(PromoCategory.BLOG, "premium", "15 BLOG POSTS",
            listOf("15 Blog posts", "Music/Entertainment websites", "Helps your online visibility")),
        p(PromoCategory.BLOG, "elite", "20 BLOG POSTS",
            listOf("20 Blog posts", "Music/Entertainment websites", "Helps your online visibility")),
        p(PromoCategory.BLOG, "ultimate", "25 BLOG POSTS",
            listOf("25 Blog posts", "Music/Entertainment websites", "Helps your online visibility")),

        // ---------- Combos (6) ----------
        p(PromoCategory.COMBO, "starter", "STARTER COMBO",
            listOf("30 TikTok videos", "50 Instagram uses", "10 Spotify playlists (est. 3k streams)", "3 blog posts")),
        p(PromoCategory.COMBO, "growth", "GROWTH COMBO",
            listOf("50 TikTok videos", "100 Instagram uses", "22 Spotify playlists (est. 10k streams)", "6 blog posts"),
            badge = "POPULAR"),
        p(PromoCategory.COMBO, "pro", "PRO COMBO",
            listOf("100 TikTok videos", "200 Instagram uses", "24 Spotify playlists (est. 20k streams)", "10 blog posts")),
        p(PromoCategory.COMBO, "viral", "MOMENTUM COMBO",
            listOf("200 TikTok videos", "300 Instagram uses", "25 Spotify playlists (est. 30k streams)", "10 blog posts")),
        p(PromoCategory.COMBO, "elite", "ELITE COMBO",
            listOf("500 TikTok videos", "500 Instagram uses", "25 Spotify playlists (est. 50k streams)", "15 blog posts")),
        p(PromoCategory.COMBO, "gatekeepers", "CURATOR COMBO",
            listOf("1000 TikTok videos", "500 Instagram uses", "30 Spotify playlists (est. 100k streams)", "25 blog posts")),
    )

    fun packagesFor(category: PromoCategory): List<PromoPackage> = all.filter { it.category == category }

    fun packageById(id: String): PromoPackage? = all.firstOrNull { it.id == id }
}

object Genres {
    val all = listOf(
        "Afrobeats", "Afropop", "Amapiano", "Hip-Hop", "R&B", "Pop",
        "Dancehall", "Gospel", "Highlife", "Rock", "Electronic", "Other",
    )
}

object Legal {
    const val short =
        "Pitchsong is an independent promotion service by Blunt Entertainment. Results vary. Estimates are not promises, and no placement, stream count or follower growth is guaranteed. Playlist curators, creators and blogs always make their own decision to feature a song. We do not buy placements or sell fake streams. Not affiliated with, endorsed by, or sponsored by Spotify, TikTok, Instagram, WhatsApp or Google."
}
