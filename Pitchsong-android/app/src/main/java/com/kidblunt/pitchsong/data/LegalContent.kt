package com.kidblunt.pitchsong.data

data class LegalSection(
    val heading: String,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList(),
)

/// Legal / info documents. Mirrors the iOS app (and the Blunt Entertainment website pages).
object LegalContent {
    const val updated = "November 23, 2026"

    val privacy: List<LegalSection> = listOf(
        LegalSection(
            heading = "Who we are",
            paragraphs = listOf(
                "Pitchsong is a music promotion app operated by Blunt Entertainment (“we”, “us”). This policy explains what the app does with your information. If you have questions, email bluntentertainment1@gmail.com."
            ),
        ),
        LegalSection(
            heading = "The short version",
            bullets = listOf(
                "No account, no sign-in and no ads.",
                "Anonymous usage statistics (Google Firebase Analytics) that you can switch off in Settings. No advertising and no tracking across other apps.",
                "We run no server for this app. The details you type into the order form stay on your device unless you choose to send them to us.",
                "We never sell your personal information.",
            ),
        ),
        LegalSection(
            heading = "Information you enter in the app",
            paragraphs = listOf(
                "In the order form you can enter your artist name, a song title, a link to your song and a genre. The app saves these in your device’s local storage so they appear in My Requests. They are not uploaded to us automatically. You can delete any request inside the app, and deleting the app removes everything it stored."
            ),
        ),
        LegalSection(
            heading = "Information you send us",
            paragraphs = listOf(
                "If you tap Send on WhatsApp, the app opens WhatsApp with a message that contains the details above and the package you chose. Nothing is sent until you press send in WhatsApp. WhatsApp is run by Meta and handles messages under its own terms and privacy policy. If you email us, your email provider handles the message in the same way."
            ),
        ),
        LegalSection(
            heading = "Usage statistics (analytics)",
            paragraphs = listOf(
                "The app uses Google Firebase Analytics to understand how the app is used, for example which screens and packages are popular, how many people send an order and which device model and app version they use. It records events such as choosing a package or tapping Send, plus a random app-instance identifier, your approximate region and basic device details (such as device model, operating system version and language). Google handles this data for us under its own terms and privacy policy.",
                "We do not record your artist name, song title, song link or anything you type into the order form in analytics. We do not use the advertising identifier (IDFA), we do not show ads, and we do not track you across other companies’ apps or websites.",
                "You can switch usage statistics off at any time in Settings > Share usage statistics.",
            ),
        ),
        LegalSection(
            heading = "Content loaded from the internet",
            paragraphs = listOf(
                "The Home screen shows an example screenshot hosted on an image service (postimg.cc). Like any web image, loading it lets that host see your IP address and basic device details. The app does not send any other data."
            ),
        ),
        LegalSection(
            heading = "Payments",
            paragraphs = listOf(
                "The app does not take payments and never asks for card or bank details. Prices and payment are agreed directly with us on WhatsApp, outside the app."
            ),
        ),
        LegalSection(
            heading = "How we use information you send us",
            paragraphs = listOf("We use the information you choose to send us to:"),
            bullets = listOf(
                "reply to you and agree prices and details;",
                "deliver the promotion you ordered, which includes sharing your song link and basic details with playlist curators, creators, music blogs and platforms;",
                "give support, keep business records and meet legal duties.",
            ),
        ),
        LegalSection(
            heading = "Sharing",
            paragraphs = listOf(
                "We share your song details only as needed to carry out the campaign you ordered, and with service providers such as WhatsApp, email and Google (analytics) as described above. We do not sell your personal information or share it for advertising."
            ),
        ),
        LegalSection(
            heading = "How long we keep it",
            paragraphs = listOf(
                "Messages and form submissions are kept for as long as needed to run your campaign, answer questions and keep business records, then deleted or anonymised. Information saved in the app stays on your device until you delete it."
            ),
        ),
        LegalSection(
            heading = "Your choices and rights",
            paragraphs = listOf(
                "You can ask us to access, correct or delete the information you sent us by emailing bluntentertainment1@gmail.com. Depending on where you live (for example under the Nigeria Data Protection Act 2023, the GDPR or California law) you may have extra rights, and we will respond as the law requires."
            ),
        ),
        LegalSection(
            heading = "Children",
            paragraphs = listOf(
                "Pitchsong is made for artists and is not directed at children under 13. We do not knowingly collect information from children. If you believe a child has sent us information, email us and we will delete it."
            ),
        ),
        LegalSection(
            heading = "Security",
            paragraphs = listOf(
                "We take reasonable steps to protect the information we receive. No method of storage or transmission is completely secure."
            ),
        ),
        LegalSection(
            heading = "Changes to this policy",
            paragraphs = listOf(
                "We may update this policy. The date at the top shows the latest version."
            ),
        ),
        LegalSection(
            heading = "Contact us",
            paragraphs = listOf("Questions or requests about privacy:"),
            bullets = listOf(
                "Company: Blunt Entertainment, Nigeria",
                "Email: bluntentertainment1@gmail.com",
                "WhatsApp: +234 708 793 4907",
                "Instagram: @bluntt_kidd",
            ),
        ),
    )

    val terms: List<LegalSection> = listOf(
        LegalSection(
            heading = "About these terms",
            paragraphs = listOf(
                "These terms cover your use of the Pitchsong app by Blunt Entertainment. By using the app you agree to these terms."
            ),
        ),
        LegalSection(
            heading = "What we do",
            paragraphs = listOf(
                "We offer music promotion packages: pitching songs to playlist curators, working with creators on TikTok and Instagram, and arranging features on music blogs and websites. The app is a way to choose a package and contact us."
            ),
        ),
        LegalSection(
            heading = "No guarantees",
            bullets = listOf(
                "Playlist curators, creators and blogs decide for themselves whether to add or feature a song. We cannot and do not guarantee placements, streams, followers or any other result.",
                "Numbers marked as estimates (for example “est. 10,000 streams”) are estimates only.",
                "We do not buy placements, pay curators to add songs, or sell fake streams, followers or views, and we will not accept orders that ask for them.",
            ),
        ),
        LegalSection(
            heading = "Ordering and payment",
            paragraphs = listOf(
                "Choosing a package in the app does not create a paid order. Prices, payment methods, timelines and any refund terms are agreed with us in writing on WhatsApp. Payment is made outside the app, directly to Blunt Entertainment. Google is not involved in those payments."
            ),
        ),
        LegalSection(
            heading = "Your music and content",
            paragraphs = listOf(
                "You confirm that you own or control the rights to the music you submit and that it does not infringe anyone else’s rights or break the law. You keep all rights to your music. You allow us to share your song link and basic details with curators, creators and websites as needed to deliver your campaign."
            ),
        ),
        LegalSection(
            heading = "Acceptable use",
            paragraphs = listOf("You agree not to:"),
            bullets = listOf(
                "submit unlawful, infringing, hateful or abusive content;",
                "ask us for fake streams, followers, views or paid placements;",
                "misuse the app or try to disrupt it.",
            ),
        ),
        LegalSection(
            heading = "Other companies",
            paragraphs = listOf(
                "Spotify, TikTok, Instagram, WhatsApp and Google are separate companies. Pitchsong is not affiliated with, endorsed by or sponsored by them. Their names are used only to describe the services our promotion relates to."
            ),
        ),
        LegalSection(
            heading = "Limits of liability",
            paragraphs = listOf(
                "To the extent the law allows, the app and our services are provided “as is”. We are not liable for indirect or consequential losses or for decisions made by third parties such as curators, creators and blogs. Nothing here limits rights you have by law that cannot be limited."
            ),
        ),
        LegalSection(
            heading = "Google",
            paragraphs = listOf(
                "These terms are between you and Blunt Entertainment, not Google. Google has no duty to provide support or maintenance for the app and is not responsible for claims about it."
            ),
        ),
        LegalSection(
            heading = "Changes and governing law",
            paragraphs = listOf(
                "We may update these terms. The date at the top shows the latest version. These terms are governed by the laws of the Federal Republic of Nigeria, without limiting any consumer rights you have where you live."
            ),
        ),
        LegalSection(
            heading = "Contact us",
            paragraphs = listOf("Questions about these terms:"),
            bullets = listOf(
                "Company: Blunt Entertainment, Nigeria",
                "Email: bluntentertainment1@gmail.com",
                "WhatsApp: +234 708 793 4907",
                "Instagram: @bluntt_kidd",
            ),
        ),
    )

    val about: List<LegalSection> = listOf(
        LegalSection(
            heading = "Who we are",
            paragraphs = listOf(
                "Pitchsong is the app from Blunt Entertainment, a music promotion and artist marketing company based in Nigeria and expanding to Africa and Europe. We help independent artists put their music in front of new listeners."
            ),
        ),
        LegalSection(
            heading = "What we offer",
            bullets = listOf(
                "Spotify playlist promotion: pitching your song to playlist curators.",
                "TikTok music marketing: creators using your sound.",
                "Instagram music campaigns: Reels and posts that use your sound.",
                "Blog and press campaigns: features on music and entertainment websites.",
                "Full combo packages that bring these together.",
            ),
        ),
        LegalSection(
            heading = "How we work",
            paragraphs = listOf(
                "You choose a package and message us on WhatsApp. We confirm the price and details with you, then run your campaign. Setup typically takes 24 to 72 hours after confirmation."
            ),
        ),
        LegalSection(
            heading = "Our approach",
            paragraphs = listOf(
                "We keep it honest. Curators, creators and blogs always make their own choice. We do not buy placements, and we do not sell fake streams, followers or views."
            ),
        ),
        LegalSection(
            heading = "Get in touch",
            bullets = listOf(
                "Company: Blunt Entertainment, Nigeria",
                "Email: bluntentertainment1@gmail.com",
                "WhatsApp: +234 708 793 4907",
                "Instagram: @bluntt_kidd",
            ),
        ),
    )

    val support: List<LegalSection> = listOf(
        LegalSection(
            heading = "Talk to us",
            paragraphs = listOf("We are happy to help with orders, pricing and anything about the app."),
            bullets = listOf(
                "Company: Blunt Entertainment, Nigeria",
                "Email: bluntentertainment1@gmail.com",
                "WhatsApp: +234 708 793 4907",
                "Instagram: @bluntt_kidd",
            ),
        ),
        LegalSection(
            heading = "Orders and pricing",
            paragraphs = listOf(
                "Message us on WhatsApp for prices, payment details and campaign timelines. Payment is arranged there, never inside the app."
            ),
        ),
        LegalSection(
            heading = "Support and privacy requests",
            paragraphs = listOf(
                "Email bluntentertainment1@gmail.com for app problems, data requests or anything else. If it is about an order, please include your artist name and song title."
            ),
        ),
    )
}
