package io.github.peerless2012.ass.media

data class AssHandlerConfig @JvmOverloads constructor(
    val glyphSize: Int = 10_000,
    val cacheSize: Int = 128,

    /**
     * Maximum number of pixels (`width * height`) used for subtitle rasterization.
     *
     * A value of `0` renders at the full target size. `1920 * 1080` is a useful
     * balanced setting for 4K playback; leave this at `0` for maximum sharpness.
     * EFFECTS_ATLAS always renders at the video frame size.
     */
    val maxRenderPixels: Int = 0,

    /**
     * Makes subtitles static as they are read, like dropAllAnimations in the Jellyfin web client: clears
     * the event Effect field and blanks karaoke, \move, \fad, \fade and \t tags. The target tags of a \t stay
     * as static tags and moving events sit at their default position. Timing, text, styles, \pos and
     * drawings are kept.
     */
    val dropAllAnimations: Boolean = false,

    /** Optional stats collector owned by the app. */
    val performanceStatsCollector: AssPerformanceStatsCollector? = null,

    /**
     * Maximum ASS animation update rate, driven by presentation timestamps.
     *
     * - `60` keeps karaoke, transforms, and moving signs smooth.
     * - `30` is a balanced battery-saving option.
     * - `0` disables throttling.
     */
    val maxSubtitleFps: Float = 60f,

    /** Number of libass workers used to render simultaneous subtitle events. */
    val renderThreads: Int = 2,

    /**
     * Maximum width or height of an alpha-atlas page.
     *
     * `0` uses the device's `GL_MAX_TEXTURE_SIZE`. A smaller value reduces peak
     * upload size at the cost of additional atlas pages and draw calls.
     */
    val maxAtlasTextureSize: Int = 0,

    /**
     * Maximum cumulative embedded font bytes accepted for one media item.
     *
     * A single font larger than this is rejected too.
     */
    val maxEmbeddedFontBytes: Long = DEFAULT_MAX_EMBEDDED_FONT_BYTES,
) {
    init {
        require(maxEmbeddedFontBytes >= 0) { "maxEmbeddedFontBytes must not be negative" }
        require(renderThreads > 0) { "renderThreads must be positive" }
    }

    companion object {
        const val DEFAULT_MAX_EMBEDDED_FONT_BYTES = 32L * 1024 * 1024
    }
}
