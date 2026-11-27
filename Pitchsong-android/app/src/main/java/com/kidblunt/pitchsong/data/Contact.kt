package com.kidblunt.pitchsong.data

import android.net.Uri

/// Contact details taken from the Blunt Entertainment website.
object Contact {

    /// Number the website uses for package orders (international format, no "+").
    const val WHATSAPP_NUMBER = "2347087934907"
    const val WHATSAPP_DISPLAY = "+234 708 793 4907"

    /// General "contact us" link from the website home page.
    const val WHATSAPP_GENERAL_LINK = "https://wa.me/message/I5ASBQKJQKJCF1"

    const val EMAIL = "bluntentertainment1@gmail.com"
    const val INSTAGRAM_HANDLE = "@bluntt_kidd"
    const val INSTAGRAM_URL = "https://instagram.com/bluntt_kidd"

    /// Builds a wa.me link with a prefilled, percent-encoded message.
    fun whatsappUri(message: String): Uri =
        Uri.parse("https://wa.me/$WHATSAPP_NUMBER?text=${Uri.encode(message)}")

    /// Quick question about a package (same wording as the website).
    fun packageInquiry(pkg: PromoPackage): String {
        val features = pkg.features.joinToString("\n") { "- $it" }
        return "Hi! I'm interested in the ${pkg.name}.\n\n" +
            "Features:\n$features\n\n" +
            "Could you please provide more information about pricing and how to get started?"
    }

    /// Full order including the artist's song details.
    fun order(
        artist: String,
        song: String,
        link: String,
        genre: String,
        pkg: PromoPackage,
    ): String {
        val features = pkg.features.joinToString("\n") { "- $it" }
        return "Hi Blunt Entertainment! I'd like to order a promotion through the Pitchsong app.\n\n" +
            "Package: ${pkg.name} (${pkg.category.chipTitle})\n" +
            "$features\n\n" +
            "Artist: $artist\n" +
            "Song: $song\n" +
            "Link: $link\n" +
            "Genre: $genre\n\n" +
            "Please send the price and how to pay so we can get started."
    }
}
