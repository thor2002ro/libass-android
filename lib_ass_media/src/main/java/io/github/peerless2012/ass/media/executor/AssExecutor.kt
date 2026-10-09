package io.github.peerless2012.ass.media.executor

import io.github.peerless2012.ass.AssFrame
import io.github.peerless2012.ass.AssRender
import io.github.peerless2012.ass.AssTexType
import io.github.peerless2012.ass.AssVideoColorSpace
import io.github.peerless2012.ass.media.AssPerformanceStatsCollector

/** Latest-frame-only executor for bitmap/texture ASS rendering. */
class AssExecutor internal constructor(
    frameRenderer: (Long, AssTexType, AssVideoColorSpace) -> AssFrame?,
    renderWaitTimeoutMs: Long,
    statsCollector: AssPerformanceStatsCollector? = null,
) {

    constructor(render: AssRender) :
        this(render::renderFrame, DEFAULT_RENDER_WAIT_TIMEOUT_MS)

    internal constructor(
        frameRenderer: (Long, AssTexType, AssVideoColorSpace) -> AssFrame?,
        statsCollector: AssPerformanceStatsCollector?
    ) : this(frameRenderer, DEFAULT_RENDER_WAIT_TIMEOUT_MS, statsCollector)

    private class FrameOptions(val type: AssTexType, val space: AssVideoColorSpace)

    private val delegate = CoalescingFrameExecutor(
        renderer = { presentationTimeUs: Long, options: FrameOptions ->
            frameRenderer(presentationTimeUs / 1_000L, options.type, options.space)
        },
        unchangedFrame = AssFrame(null, 0),
        renderWaitTimeoutMs = renderWaitTimeoutMs,
        threadName = "AssRender",
        onTimeout = { statsCollector?.recordExecutorTimeout() },
        onSuperseded = { statsCollector?.recordSupersededRequest() },
    )

    fun renderFrame(presentationTimeUs: Long, type: AssTexType, videoColorSpace: AssVideoColorSpace): AssFrame? =
        delegate.renderFrame(presentationTimeUs, FrameOptions(type, videoColorSpace))

    fun asyncRenderFrame(
        presentationTimeUs: Long,
        type: AssTexType,
        videoColorSpace: AssVideoColorSpace,
        callback: (AssFrame?) -> Unit,
    ) = delegate.asyncRenderFrame(presentationTimeUs, FrameOptions(type, videoColorSpace), callback)

    fun shutdown() = delegate.shutdown()

    private companion object {
        const val DEFAULT_RENDER_WAIT_TIMEOUT_MS = 8L
    }
}
