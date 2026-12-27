package app.cleanlink.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkCleanerTest {

    private val cleaner = LinkCleaner()

    private fun assertCleans(dirty: String, expected: String) {
        val result = cleaner.clean(dirty)
        assertEquals("cleaning $dirty", expected, result.cleaned)
        // Cleaning must be idempotent.
        assertEquals("re-cleaning $expected", expected, cleaner.clean(result.cleaned).cleaned)
    }

    private fun assertUnchanged(url: String) = assertCleans(url, url)

    // ---- Platforms -------------------------------------------------------------------------

    @Test fun x() {
        assertCleans(
            "https://x.com/NASA/status/1834567890123456789?s=46&t=AbCdEfGhIjKlMnOp",
            "https://x.com/NASA/status/1834567890123456789",
        )
        assertCleans(
            "https://twitter.com/NASA/status/1?ref_src=twsrc%5Etfw%7Ctwcamp%5Etweetembed&s=20",
            "https://twitter.com/NASA/status/1",
        )
        assertCleans("https://mobile.twitter.com/a/status/1?s=19", "https://mobile.twitter.com/a/status/1")
        assertCleans(
            "https://x.com/paolino/status/2117667400485048364?a=UFSpH1v-fiW6xy_mCpg",
            "https://x.com/paolino/status/2117667400485048364",
        )
        assertUnchanged("https://x.com/search?q=android&f=live")
    }

    @Test fun spotify() {
        assertCleans(
            "https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=1a2b3c4d5e6f4a7b&context=spotify%3Aplaylist%3A37i9dQZF1DXcBWIGoYBM5M",
            "https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT",
        )
        assertCleans(
            "https://open.spotify.com/album/1A2GTWGtFfWp7KSQTwWOyo?si=xyz&highlight=spotify:track:abc",
            "https://open.spotify.com/album/1A2GTWGtFfWp7KSQTwWOyo?highlight=spotify:track:abc",
        )
    }

    @Test fun instagram() {
        assertCleans(
            "https://www.instagram.com/reel/C9AbCdEfGhI/?igsh=MWQ1ZGUxMzBkMA==",
            "https://www.instagram.com/reel/C9AbCdEfGhI/",
        )
        assertCleans(
            "https://www.instagram.com/p/C9AbCdEfGhI/?utm_source=ig_web_copy_link&igshid=MzRlODBiNWFlZA==&img_index=3",
            "https://www.instagram.com/p/C9AbCdEfGhI/?img_index=3",
        )
    }

    @Test fun threads() {
        assertCleans(
            "https://www.threads.net/@zuck/post/C9AbC?xmt=AQGzabc&slof=1",
            "https://www.threads.net/@zuck/post/C9AbC",
        )
    }

    @Test fun snapchat() {
        assertCleans(
            "https://www.snapchat.com/spotlight/W7_EDlXWTBiXAEEniNoMPwAAYZnZqY29udGVu?share_id=QjdCRDk3&locale=en-US&sid=abc123",
            "https://www.snapchat.com/spotlight/W7_EDlXWTBiXAEEniNoMPwAAYZnZqY29udGVu",
        )
        assertCleans(
            "https://www.snapchat.com/add/someone?share_id=abc&locale=ar-SA",
            "https://www.snapchat.com/add/someone",
        )
    }

    @Test fun tiktok() {
        assertCleans(
            "https://www.tiktok.com/@user/video/7391234567890123456?is_from_webapp=1&sender_device=pc&web_id=7391234567890123457&_r=1&_t=8oAbCdEf",
            "https://www.tiktok.com/@user/video/7391234567890123456",
        )
        assertUnchanged("https://www.tiktok.com/search?q=cats")
    }

    @Test fun youtube() {
        assertCleans(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ&si=AbCdEfGh123&t=42&feature=shared",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=42",
        )
        assertCleans("https://youtu.be/dQw4w9WgXcQ?si=AbCdEfGh123", "https://youtu.be/dQw4w9WgXcQ")
        assertCleans(
            "https://youtube.com/shorts/AbCdEfGhIjK?si=xyz&feature=share",
            "https://youtube.com/shorts/AbCdEfGhIjK",
        )
        assertUnchanged("https://www.youtube.com/playlist?list=PL1234567890")
    }

    @Test fun temu() {
        assertCleans(
            "https://www.temu.com/wireless-earbuds-g-601099527781234.html?_oak_mp_inf=ELK5x&top_gallery_url=https%3A%2F%2Fimg.kwcdn.com%2Fa.jpg&spec_gallery_id=123&refer_page_sn=10032&refer_source=0&freesia_scene=2&_oak_freesia_scene=2&_x_sessn_id=fopx2s1k&refer_page_name=home&refer_page_id=10005_1700_xyz",
            "https://www.temu.com/wireless-earbuds-g-601099527781234.html",
        )
        assertCleans(
            "https://www.temu.com/goods.html?goods_id=601099527781234&_bg_fs=1&_p_rfs=1&_x_ads_channel=share",
            "https://www.temu.com/goods.html?goods_id=601099527781234",
        )
        // Real "Copy link" share from the Temu app (Saudi store). See docs/tracking-parameters.md.
        assertCleans(
            "https://www.temu.com/sa-en/goods.html?_bg_fs=1&goods_id=601100218100590&share_img=https%3A%2F%2Fimg.kwcdn.com%2Fproduct%2Fopen%2F0189276f3ee74de4a50705d3663a4a85-goods.jpeg&top_gallery_url=https%3A%2F%2Fimg.kwcdn.com%2Fproduct%2Fopen%2F0189276f3ee74de4a50705d3663a4a85-goods.jpeg&refer_share_id=6089wl9yqx4chjd3db8qmudhe7nv60gp&refer_share_channel=copy_link&_oak_page_source=417&_oak_region=174&locale_override=174~en~SAR",
            "https://www.temu.com/sa-en/goods.html?goods_id=601100218100590",
        )
    }

    @Test fun amazon() {
        assertCleans(
            "https://www.amazon.com/Echo-Dot-5th-Gen/dp/B09B8V1LZ3/ref=sr_1_3?crid=2X3ABC&keywords=echo+dot&qid=1700000000&sprefix=echo%2Caps%2C200&sr=8-3&th=1",
            "https://www.amazon.com/Echo-Dot-5th-Gen/dp/B09B8V1LZ3?th=1",
        )
        assertCleans(
            "https://www.amazon.co.uk/dp/B09B8V1LZ3/?tag=someaffiliate-21&linkCode=ll1&ref_=as_li_ss_tl",
            "https://www.amazon.co.uk/dp/B09B8V1LZ3/",
        )
        assertCleans(
            "https://www.amazon.sa/-/en/dp/B0ABCDE123?pd_rd_w=abc&pf_rd_p=def&pd_rd_r=ghi&psc=1",
            "https://www.amazon.sa/-/en/dp/B0ABCDE123?psc=1",
        )
    }

    @Test fun facebook() {
        assertCleans(
            "https://www.facebook.com/watch/?v=123456789&mibextid=abc123&rdid=XyZ",
            "https://www.facebook.com/watch/?v=123456789",
        )
        assertCleans(
            "https://www.facebook.com/photo/?fbid=1&set=a.2&__cft__[0]=AZW&__tn__=EH-R",
            "https://www.facebook.com/photo/?fbid=1&set=a.2",
        )
    }

    @Test fun linkedinRedditPinterest() {
        assertCleans(
            "https://www.linkedin.com/posts/someone_activity-7212345678901234567-AbCd?utm_source=share&utm_medium=member_android&rcm=ACoAAA",
            "https://www.linkedin.com/posts/someone_activity-7212345678901234567-AbCd",
        )
        assertCleans(
            "https://www.reddit.com/r/androiddev/comments/1abcde/some_title/?share_id=AbC123&utm_content=1&utm_medium=android_app&utm_name=androidcss&utm_source=share&utm_term=1",
            "https://www.reddit.com/r/androiddev/comments/1abcde/some_title/",
        )
        assertCleans(
            "https://www.pinterest.com/pin/123456789/?invite_code=abc&sender=987&sfo=1",
            "https://www.pinterest.com/pin/123456789/",
        )
    }

    @Test fun aliexpressAndShein() {
        assertCleans(
            "https://www.aliexpress.com/item/1005006123456789.html?spm=a2g0o.home.0.0.650c&gps-id=pcJustForYou&scm=1007.13562&scm_id=1007.13562&scm-url=1007&pvid=abc&_t=gps-id",
            "https://www.aliexpress.com/item/1005006123456789.html",
        )
        assertCleans(
            "https://aliexpress.com/item/1005011924447121.html?spreadCode=TCs3RGhHOWVTTjdib3BNN3BJUTdFOTFqMlM3NEJwNS9Qcm8xWGZmODdjTWpmdlBzNkVmWTlBPT0&platform=AE",
            "https://aliexpress.com/item/1005011924447121.html",
        )
        assertCleans(
            "https://aliexpress.com/item/1005007038245470.html?channel=nnGlobal&sourceType=570",
            "https://aliexpress.com/item/1005007038245470.html",
        )
        assertCleans(
            "https://ar.shein.com/Dress-p-12345678.html?src_identifier=on%3DIMAGE&src_module=ad&src_tab_page_id=page_home&mallCode=1&scici=abc",
            "https://ar.shein.com/Dress-p-12345678.html",
        )
    }

    @Test fun trendyol() {
        // Real share from the Trendyol app (Saudi store).
        assertCleans(
            "https://www.trendyol.sa/redtag/men-grey-5-pocket-straight-fit-denim-jeans-p-1157982162?boutiqueId=61&merchantId=1184610&adjust_t=25l4ri4o_25q1bx32&adjust_tracker_limit=999999999&adjust_creative=all&utm_campaign=1157982162&timestamp=1793787818&link_contentid=1157982162&adjust_campaign=product_free_2026114_SA&utm_term=208888978&utm_source=share&adjust_adgroup=all&utm_medium=product_free&link_userID=208888978",
            "https://www.trendyol.sa/redtag/men-grey-5-pocket-straight-fit-denim-jeans-p-1157982162",
        )
        assertCleans(
            "https://www.trendyol.com/sr?q=jeans&qt=jeans&st=jeans&os=1&adjust_t=abc&link_userID=1",
            "https://www.trendyol.com/sr?q=jeans&qt=jeans&st=jeans&os=1",
        )
        assertTrue(cleaner.isShortLink("https://ty.gl/abc123"))

        // The same product shared as an Adjust tracker link (adj.st): unwrap, then clean.
        val adjust = cleaner.clean(
            "https://p8zh.adj.st/25l4ri4o_25q1bx32?adjust_t=25l4ri4o_25q1bx32&Page=Product&CampaignId=61&BoutiqueId=61&ContentId=1157982162&MerchantId=1184610&PdpSource=seller_store&FilterOverPriceListings=false&Channel=International&Culture=en-SA-35&adjust_adgroup=all&adjust_campaign=product_free_2026114_SA&link_userID=208888978&adjust_creative=all&timestamp=1793788420&link_contentid=1157982162&adjust_deeplink=ty%3A%2F%2F%3FPage%3DProduct%26CampaignId%3D61%26BoutiqueId%3D61%26ContentId%3D1157982162%26MerchantId%3D1184610%26PdpSource%3Dseller_store%26FilterOverPriceListings%3Dfalse%26Channel%3DInternational%26Culture%3Den-SA-35%26adjust_t%3D25l4ri4o_25q1bx32%26adjust_tracker_limit%3D999999999%26adjust_adgroup%3Dall%26adjust_campaign%3Dproduct_free_2026114_SA%26utm_source%3Dshare%26utm_medium%3Dproduct_free%26link_userID%3D208888978%26adjust_creative%3Dall%26utm_term%3D208888978%26utm_campaign%3D1157982162%26timestamp%3D1793788420%26link_contentid%3D1157982162&adjust_redirect=https%3A%2F%2Fwww.trendyol.sa%2FREDTAG%2FMen-Grey-5-Pocket-Straight-Fit-Denim-Jeans-p-1157982162%3FboutiqueId%3D61%26merchantId%3D1184610%26adjust_t%3D25l4ri4o_25q1bx32%26adjust_tracker_limit%3D999999999%26adjust_campaign%3Dproduct_free_2026114_SA%26utm_source%3Dshare%26utm_medium%3Dproduct_free%26link_userID%3D208888978%26adjust_creative%3Dall%26utm_term%3D208888978%26utm_campaign%3D1157982162%26timestamp%3D1793788420%26link_contentid%3D1157982162%26adjust_adgroup%3Dall",
        )
        assertEquals(
            "https://www.trendyol.sa/REDTAG/Men-Grey-5-Pocket-Straight-Fit-Denim-Jeans-p-1157982162",
            adjust.cleaned,
        )
        assertTrue(adjust.unwrapped)
    }

    @Test fun trendyolProductPageDropsSellerAndBoutiqueIds() {
        assertCleans(
            "https://www.trendyol.sa/N-zone/Modern-Side-Table-with-Elegant-Design-and-Luxurious-Material-p-917780677?boutiqueId=61&merchantId=1107385",
            "https://www.trendyol.sa/N-zone/Modern-Side-Table-with-Elegant-Design-and-Luxurious-Material-p-917780677",
        )
        // Same with the parameters in another order / case, and a trailing slash.
        assertCleans(
            "https://www.trendyol.com/brand/some-product-p-123/?MerchantId=9&boutiqueId=61&color=red",
            "https://www.trendyol.com/brand/some-product-p-123/?color=red",
        )
        // Not a product page: these can be real filters, so they stay.
        assertUnchanged("https://www.trendyol.sa/sr?q=table&boutiqueId=61&merchantId=1107385")
    }

    @Test fun trendyolThroughRedirects() {
        val adjust = "https://p8zh.adj.st/25l4ri4o_25q1bx32?adjust_t=25l4ri4o_25q1bx32&Page=Product&CampaignId=61&BoutiqueId=61&ContentId=1157982162&MerchantId=1184610&PdpSource=seller_store&FilterOverPriceListings=false&Channel=International&Culture=en-SA-35&adjust_adgroup=all&adjust_campaign=product_free_2026114_SA&link_userID=208888978&adjust_creative=all&timestamp=1793788420&link_contentid=1157982162&adjust_deeplink=ty%3A%2F%2F%3FPage%3DProduct%26CampaignId%3D61%26BoutiqueId%3D61%26ContentId%3D1157982162%26MerchantId%3D1184610%26PdpSource%3Dseller_store%26FilterOverPriceListings%3Dfalse%26Channel%3DInternational%26Culture%3Den-SA-35%26adjust_t%3D25l4ri4o_25q1bx32%26adjust_tracker_limit%3D999999999%26adjust_adgroup%3Dall%26adjust_campaign%3Dproduct_free_2026114_SA%26utm_source%3Dshare%26utm_medium%3Dproduct_free%26link_userID%3D208888978%26adjust_creative%3Dall%26utm_term%3D208888978%26utm_campaign%3D1157982162%26timestamp%3D1793788420%26link_contentid%3D1157982162&adjust_redirect=https%3A%2F%2Fwww.trendyol.sa%2FREDTAG%2FMen-Grey-5-Pocket-Straight-Fit-Denim-Jeans-p-1157982162%3FboutiqueId%3D61%26merchantId%3D1184610%26adjust_t%3D25l4ri4o_25q1bx32%26adjust_tracker_limit%3D999999999%26adjust_campaign%3Dproduct_free_2026114_SA%26utm_source%3Dshare%26utm_medium%3Dproduct_free%26link_userID%3D208888978%26adjust_creative%3Dall%26utm_term%3D208888978%26utm_campaign%3D1157982162%26timestamp%3D1793788420%26link_contentid%3D1157982162%26adjust_adgroup%3Dall"
        val product = "https://www.trendyol.sa/REDTAG/Men-Grey-5-Pocket-Straight-Fit-Denim-Jeans-p-1157982162"

        fun cleanerFor(hops: Map<String, String>) = LinkCleaner(resolver = RedirectResolver { hops[it] })

        // ty.gl short link -> Adjust tracker link -> product page.
        val oneHop = cleanerFor(mapOf("https://ty.gl/abc123" to adjust))
            .clean("https://ty.gl/abc123", expandShortLinks = true)
        assertEquals(product, oneHop.cleaned)
        assertTrue(oneHop.expanded)
        assertTrue(oneHop.unwrapped)
        assertFalse(oneHop.unexpandedShortLink)

        // Two short-link hops before the Adjust link.
        val twoHops = cleanerFor(mapOf("https://ty.gl/a" to "https://ty.gl/b", "https://ty.gl/b" to adjust))
            .clean("https://ty.gl/a", expandShortLinks = true)
        assertEquals(product, twoHops.cleaned)

        // ty.gl straight to a tagged product or search page.
        assertEquals(
            "https://www.trendyol.com/sr?q=jeans",
            cleanerFor(mapOf("https://ty.gl/s" to "https://www.trendyol.com/sr?q=jeans&adjust_t=x&link_userID=1&utm_source=share&timestamp=1"))
                .clean("https://ty.gl/s", expandShortLinks = true).cleaned,
        )

        // Adjust link pasted directly (no network needed).
        assertEquals(product, cleaner.clean(adjust).cleaned)

        // Inside a share message, with text before and after the link.
        assertEquals(
            "Look at these jeans! $product \uD83D\uDE0D",
            cleanerFor(mapOf("https://ty.gl/abc123" to adjust))
                .cleanText("Look at these jeans! https://ty.gl/abc123 \uD83D\uDE0D", expandShortLinks = true).cleanedText,
        )

        // Expansion off, or the network failing: the short link is left alone and flagged.
        val off = cleanerFor(mapOf("https://ty.gl/abc123" to adjust)).clean("https://ty.gl/abc123")
        assertEquals("https://ty.gl/abc123", off.cleaned)
        assertTrue(off.unexpandedShortLink)
        val dead = cleanerFor(emptyMap()).clean("https://ty.gl/abc123", expandShortLinks = true)
        assertEquals("https://ty.gl/abc123", dead.cleaned)
        assertTrue(dead.unexpandedShortLink)

        // A redirect loop between two short links must end.
        cleanerFor(mapOf("https://ty.gl/x" to "https://ty.gl/y", "https://ty.gl/y" to "https://ty.gl/x"))
            .clean("https://ty.gl/x", expandShortLinks = true)
    }

    // ---- Redirect wrappers -----------------------------------------------------------------

    @Test fun unwrapsFacebookRedirect() {
        val r = cleaner.clean(
            "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Farticle%3Futm_source%3Dfacebook%26id%3D7%26fbclid%3DIwAR0abc&h=AT0abc",
        )
        assertEquals("https://example.com/article?id=7", r.cleaned)
        assertTrue(r.unwrapped)
    }

    @Test fun unwrapsOtherRedirects() {
        assertCleans(
            "https://www.google.com/url?q=https://example.org/page&sa=D&source=editors&ust=1700&usg=AOvVaw",
            "https://example.org/page",
        )
        assertCleans(
            "https://l.instagram.com/?u=https%3A%2F%2Fshop.example.com%2Fp%3Fid%3D3%26utm_source%3Dig&e=AT1",
            "https://shop.example.com/p?id=3",
        )
        assertCleans(
            "https://www.youtube.com/redirect?event=video_description&redir_token=QUFF&q=https%3A%2F%2Fexample.com%2F",
            "https://example.com/",
        )
    }

    @Test fun malformedRedirectDoesNotCrash() {
        val url = "https://l.facebook.com/l.php?u=%zz%E0&h=1"
        assertEquals(url, cleaner.clean(url).cleaned)
    }

    // ---- Generic behaviour -----------------------------------------------------------------

    @Test fun globalTrackersOnAnySite() {
        assertCleans(
            "https://shop.example.com/p?q=a%20b&utm_source=newsletter&page=2&fbclid=IwAR0&gclid=Cj0",
            "https://shop.example.com/p?q=a%20b&page=2",
        )
    }

    @Test fun keepsFragment() {
        assertCleans("https://example.com/a?utm_source=x#section-2", "https://example.com/a#section-2")
    }

    @Test fun leavesCleanAndFunctionalLinksAlone() {
        assertUnchanged("https://github.com/square/okhttp/blob/master/README.md?ref=main")
        assertUnchanged("https://en.wikipedia.org/wiki/URL")
        assertUnchanged("https://example.com/search?q=kotlin&page=3")
        assertUnchanged("https://maps.google.com/?q=24.7136,46.6753")
    }

    @Test fun ignoresNonHttpText() {
        assertEquals("mailto:a@b.com", cleaner.clean("mailto:a@b.com").cleaned)
        assertEquals("not a url", cleaner.clean("not a url").cleaned)
        assertFalse(cleaner.clean("https://example.com/").changed)
    }

    @Test fun reportsRemovedParams() {
        val r = cleaner.clean("https://open.spotify.com/track/1?si=abc&utm_source=copy-link")
        assertEquals(listOf("si", "utm_source"), r.removed)
        val a = cleaner.clean("https://www.amazon.de/dp/B0/ref=cm_sw_r_cp?tag=x")
        assertEquals(listOf("/ref=cm_sw_r_cp", "tag"), a.removed)
    }

    // ---- Text ------------------------------------------------------------------------------

    @Test fun cleansLinksInsideText() {
        val r = cleaner.cleanText(
            "Check this out! https://x.com/a/status/1?s=46&t=abc 🔥 and (https://example.com/x?utm_source=a).",
        )
        assertEquals(
            "Check this out! https://x.com/a/status/1 🔥 and (https://example.com/x).",
            r.cleanedText,
        )
        assertEquals(2, r.links.size)
    }

    @Test fun textWithoutLinksIsUnchanged() {
        val r = cleaner.cleanText("hello world")
        assertFalse(r.hasLinks)
        assertFalse(r.changed)
    }

    // ---- Short links -----------------------------------------------------------------------

    @Test fun detectsShortLinks() {
        listOf(
            "https://t.co/AbCdEf1234",
            "https://temu.to/k/abc123",
            "https://share.temu.com/AbC",
            "https://vm.tiktok.com/ZMabc123/",
            "https://www.tiktok.com/t/ZTabc123/",
            "https://spotify.link/AbCdEf",
            "https://t.snapchat.com/AbCd",
            "https://www.snapchat.com/t/AbCd",
            "https://amzn.to/3abcd",
            "https://a.co/d/abc",
            "https://www.reddit.com/r/androiddev/s/AbCdEf",
            "https://www.facebook.com/share/r/AbCd/",
            "https://www.instagram.com/share/AbCd",
            "https://pin.it/abc",
            "https://bit.ly/abc",
        ).forEach { assertTrue(it, cleaner.isShortLink(it)) }

        assertFalse(cleaner.isShortLink("https://www.snapchat.com/add/someone"))
        assertFalse(cleaner.isShortLink("https://x.com/a/status/1"))
    }

    @Test fun expandsShortLinksThenCleans() {
        val hops = mapOf(
            "https://t.co/abc" to "https://x.com/a/status/1?s=20&t=xyz",
            "https://temu.to/k/abc" to "https://share.temu.com/xyz?_x_share=1",
            "https://share.temu.com/xyz?_x_share=1" to "https://www.temu.com/item-g-601.html?_x_sessn_id=1&refer_page_name=share",
            "https://bit.ly/x" to "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2F%3Ffbclid%3D1",
        )
        val expanding = LinkCleaner(resolver = RedirectResolver { hops[it] })

        val tco = expanding.clean("https://t.co/abc", expandShortLinks = true)
        assertEquals("https://x.com/a/status/1", tco.cleaned)
        assertTrue(tco.expanded)

        assertEquals(
            "https://www.temu.com/item-g-601.html",
            expanding.clean("https://temu.to/k/abc", expandShortLinks = true).cleaned,
        )
        assertEquals(
            "https://example.com/",
            expanding.clean("https://bit.ly/x", expandShortLinks = true).cleaned,
        )
    }

    @Test fun sheinShareCode() {
        // Offline / expansion off: the short link stays, but its share code is dropped.
        assertCleans(
            "https://onelink.shein.com/59/675y9f5gzvvo?shc=2_RsQbUYtk2rS",
            "https://onelink.shein.com/59/675y9f5gzvvo",
        )
        // Expansion on: the redirect is followed and the product page is cleaned.
        val expanding = LinkCleaner(
            resolver = RedirectResolver {
                if (it.startsWith("https://onelink.shein.com/")) {
                    "https://ar.shein.com/Dress-p-12345678.html?shc=2_RsQbUYtk2rS&url_from=share&src_module=share"
                } else {
                    null
                }
            },
        )
        val r = expanding.clean("https://onelink.shein.com/59/675y9f5gzvvo?shc=2_RsQbUYtk2rS", expandShortLinks = true)
        assertEquals("https://ar.shein.com/Dress-p-12345678.html", r.cleaned)
        assertTrue(r.expanded)
    }

    @Test fun shortLinkLeftAloneWhenExpansionOffOrFails() {
        val failing = LinkCleaner(resolver = RedirectResolver { null })
        val r = failing.clean("https://t.co/abc", expandShortLinks = true)
        assertEquals("https://t.co/abc", r.cleaned)
        assertTrue(r.unexpandedShortLink)

        val off = LinkCleaner(resolver = RedirectResolver { error("must not be called") })
        assertEquals("https://t.co/abc", off.clean("https://t.co/abc", expandShortLinks = false).cleaned)
    }

    @Test fun redirectLoopsTerminate() {
        val loop = LinkCleaner(resolver = RedirectResolver { if (it.endsWith("a")) "https://bit.ly/b" else "https://bit.ly/a" })
        // Must return instead of spinning forever.
        loop.clean("https://bit.ly/a", expandShortLinks = true)
    }

    // ---- Google Ads click links (/aclk) -----------------------------------------------------------

    private val aclkNoDestination =
        "https://www.google.com/aclk?sa=L&ai=DChsSEwj9k9D71_-XAxUpsYMHHb_BMCYYACICCAEQHhoCZWY&co=1&gclid=Cj0KCQiAwdDXBhDuARIsAFdLukl0Swm6&sph=" +
            "&cid=CAASywLkaJKGwLdp7sYRADQsW2RuU9Xp9TVnCN2pPFrB7_q547R&cce=1&sig=AOD64_14BfLveHKLpCqv8bqb-Ctc3wPQDw&ctype=70&q=" +
            "&ved=2ahUKEwic5sn71_-XAxW48bsIHWXEMNsQwg8oAHoECAwQGw&adurl="

    @Test fun googleAdsLinkWithUnencodedDestinationTakesEverythingAfterAdurl() {
        val shop = "https://shop.example.com/p/7?color=red&gad_source=1&gad_campaignid=2233&gclid=ABC&utm_source=google"
        assertEquals(
            "https://shop.example.com/p/7?color=red",
            cleaner.clean("https://www.google.com/aclk?sa=L&ai=X&co=1&gclid=ABC&sig=Z&adurl=$shop").cleaned,
        )
        assertEquals(
            "https://shop.example.com/p/7?id=9",
            cleaner.clean("https://www.googleadservices.com/pagead/aclk?sa=L&adurl=https://shop.example.com/p/7?id=9&gclid=Q").cleaned,
        )
    }

    @Test fun googleAdsLinkWithEncodedDestination() {
        assertEquals(
            "https://shop.example.com/p/7?id=9",
            cleaner.clean("https://www.google.com.sa/aclk?sa=L&ai=X&sig=Z&adurl=https%3A%2F%2Fshop.example.com%2Fp%2F7%3Fid%3D9%26gclid%3DABC%26gad_source%3D5").cleaned,
        )
    }

    @Test fun googleAdsLinkWithoutDestinationIsFollowedWhenAllowed() {
        assertTrue(cleaner.isShortLink(aclkNoDestination))
        val landing = "https://shop.example.com/product?id=7&gclid=ABC&gad_source=5&gad_campaignid=123&utm_source=google&srsltid=xyz"
        val viaGoogle = LinkCleaner(resolver = RedirectResolver { if (it.startsWith("https://www.google.com/aclk")) landing else null })
        val r = viaGoogle.clean(aclkNoDestination, expandShortLinks = true)
        assertEquals("https://shop.example.com/product?id=7", r.cleaned)
        assertTrue(r.expanded)
        // Two hops, through googleadservices first.
        val twoHops = LinkCleaner(
            resolver = RedirectResolver {
                when {
                    it.startsWith("https://www.google.com/aclk") -> "https://www.googleadservices.com/pagead/aclk?sa=L&ai=1&sig=2"
                    it.startsWith("https://www.googleadservices.com/pagead/aclk") -> landing
                    else -> null
                }
            },
        )
        assertEquals("https://shop.example.com/product?id=7", twoHops.clean(aclkNoDestination, expandShortLinks = true).cleaned)
    }

    @Test fun googleAdsLinkWithoutDestinationIsOnlyLightlyCleanedWhenNotFollowed() {
        val r = cleaner.clean(aclkNoDestination)
        assertTrue(r.unexpandedShortLink)
        assertEquals(listOf("sa", "gclid", "ved"), r.removed)
        // What the ad server needs to find the advertiser stays, so the link is not silently broken.
        assertTrue("ai=" in r.cleaned && "cid=" in r.cleaned && "sig=" in r.cleaned)
    }

    @Test fun otherGoogleLinksAreUnaffected() {
        assertCleans("https://www.google.com/search?q=cats&sxsrf=ABC&ved=0ahUKEw&ei=xyz", "https://www.google.com/search?q=cats")
        assertCleans("https://www.google.com/url?q=https://example.org/page&sa=D&usg=AOvVaw", "https://example.org/page")
        assertCleans("https://example.com/p?id=3&gad_source=1&gad_campaignid=9&srsltid=AfmBO", "https://example.com/p?id=3")
        assertTrue(!cleaner.isShortLink("https://www.google.com/search?q=aclk"))
    }

    // ---- X: a fresh random two-letter parameter on every shared link --------------------------------

    @Test fun xPostLinksLoseTheRandomShareParameter() {
        val post = "https://x.com/0xSWYAM/status/2136821455740666066"
        assertCleans("$post?Yg=iiU6oTNIjSGvLIl4IaA", post)
        assertCleans("$post?SJ=FcDnrdsGEdQuVjEL1hY", post)
        assertCleans("$post?Ob=2qLMv4Zf4JFZsD2wWRQ", post)
        assertCleans("$post?s=20&t=abc&Zz=1234&ref_src=twsrc%5Etfw", post)
        assertCleans("https://twitter.com/user/status/123/photo/1?xx=AAAA", "https://twitter.com/user/status/123/photo/1")
        assertCleans("https://x.com/i/web/status/123?Ab=CDE", "https://x.com/i/web/status/123")
        assertCleans("https://fixupx.com/user/status/123?Qq=ZZ", "https://fixupx.com/user/status/123")
    }

    @Test fun xOtherPagesKeepTheirRealParametersButLoseTwoLetterOnes() {
        assertCleans("https://x.com/search?q=kotlin&src=typed_query&f=live", "https://x.com/search?q=kotlin&f=live")
        assertCleans("https://x.com/search?q=kotlin&Kj=abcDEF12345", "https://x.com/search?q=kotlin")
        assertCleans("https://x.com/0xSWYAM?Yg=iiU6oTNIjSGvLIl4IaA&s=21", "https://x.com/0xSWYAM")
        assertCleans("https://x.com/i/lists/123?lang=ar", "https://x.com/i/lists/123?lang=ar")
    }

    @Test fun twoLetterRuleIsLimitedToX() {
        assertCleans("https://example.com/page?id=7&hl=en", "https://example.com/page?id=7&hl=en")
        assertCleans("https://example.com/status/123?Yg=1", "https://example.com/status/123?Yg=1")
    }

    @Test fun paramPatternQuestionMarkMatchesOneCharacter() {
        val p = ParamPattern("??")
        assertTrue(p.matches("Yg"))
        assertTrue(!p.matches("a"))
        assertTrue(!p.matches("abc"))
        assertTrue(ParamPattern("pf_rd_*").matches("pf_rd_p"))
    }

    @Test fun xProfilesLoseEveryParameterButXPagesKeepTheirs() {
        assertCleans("https://x.com/0xSWYAM?s=21&t=abc&lang=en", "https://x.com/0xSWYAM")
        assertCleans("https://x.com/0xSWYAM/media?lang=en&Yg=ABC", "https://x.com/0xSWYAM/media")
        assertCleans("https://x.com/search?q=kotlin&src=typed_query&f=live", "https://x.com/search?q=kotlin&f=live")
        assertCleans("https://x.com/hashtag/kotlin?src=hashtag_click&f=live", "https://x.com/hashtag/kotlin?f=live")
        assertCleans("https://x.com/intent/follow?screen_name=abc&Yg=1", "https://x.com/intent/follow?screen_name=abc")
        assertCleans("https://x.com/i/lists/123?s=20", "https://x.com/i/lists/123")
    }

    @Test fun instagramContentLinksKeepOnlyTheSlideNumber() {
        val ig = "https://www.instagram.com"
        assertCleans("$ig/p/DAbCdEf/?igsh=MXx&utm_source=ig_web_copy_link&hl=en", "$ig/p/DAbCdEf/")
        assertCleans("$ig/p/DAbCdEf/?img_index=3&igsh=MXx", "$ig/p/DAbCdEf/?img_index=3")
        assertCleans("$ig/reel/CxYz123/?igsh=abc&hl=ar", "$ig/reel/CxYz123/")
        assertCleans("$ig/someuser/reel/CxYz123/?igsh=abc", "$ig/someuser/reel/CxYz123/")
        assertCleans("$ig/stories/someuser/3412?igsh=abc&utm_source=qr", "$ig/stories/someuser/3412")
        assertCleans("$ig/share/reel/BAbc123/?igsh=abc", "$ig/share/reel/BAbc123/")
        assertCleans("$ig/some.user_1/?igsh=abc&hl=en", "$ig/some.user_1/")
        assertCleans("$ig/some.user_1/reels/?igsh=abc", "$ig/some.user_1/reels/")
    }

    @Test fun instagramOtherPagesStillKeepTheirLanguageAndParameters() {
        val ig = "https://www.instagram.com"
        assertCleans("$ig/explore/search/?q=cats&igsh=abc&hl=en", "$ig/explore/search/?hl=en")
        assertCleans("$ig/accounts/login/?next=%2Fp%2Fabc%2F&hl=en", "$ig/accounts/login/?hl=en")
    }
}
