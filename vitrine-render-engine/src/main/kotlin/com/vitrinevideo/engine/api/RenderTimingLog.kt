package com.vitrinevideo.engine.api

/**
 * Local, technical-only timing of a render (Motion Design Phase 0).
 *
 * This log measures named stages and boundary marks with a monotonic clock
 * ([System.nanoTime] by default). It records durations and instants only:
 * no merchant text, file path, price, phone number or any other commercial
 * data is ever stored. On failure only the exception's simple class name is
 * kept (never its message).
 *
 * The log is created by the engine only when
 * [EngineConfig.renderTimingEnabled] is true (false by default). When
 * disabled, the engine holds no instance and the previous behaviour is
 * strictly preserved.
 *
 * Not thread-safe by design: a render runs on a single pipeline thread.
 */
class RenderTimingLog internal constructor(private val clock: () -> Long) {

    constructor() : this(System::nanoTime)

    /** Immutable copy of the measurements taken so far. */
    data class TimingSnapshot(
        val stages: Map<String, Long>,
        val marks: Map<String, Long>,
        val errorStage: String? = null,
        val errorClass: String? = null
    ) {
        /** Duration in nanoseconds between two marks, or null if either mark is absent. */
        fun durationBetween(startMark: String, endMark: String): Long? {
            val start = marks[startMark] ?: return null
            val end = marks[endMark] ?: return null
            return end - start
        }
    }

    private val stages = LinkedHashMap<String, Long>()
    private val marks = LinkedHashMap<String, Long>()
    private var errorStage: String? = null
    private var errorClass: String? = null

    /** Records the current instant under [name] (monotonic clock units, nanoseconds). */
    fun mark(name: String) {
        marks[name] = clock()
    }

    /**
     * Runs [block], records its duration under [stage], and returns its result.
     * On failure the duration and the exception's simple class name are recorded,
     * then the exception is rethrown unchanged.
     */
    fun <T> measure(stage: String, block: () -> T): T {
        val start = clock()
        try {
            val result = block()
            stages[stage] = clock() - start
            return result
        } catch (t: Throwable) {
            stages[stage] = clock() - start
            errorStage = stage
            errorClass = t.javaClass.simpleName
            throw t
        }
    }

    /** Defensive copy of all measurements taken so far. */
    fun snapshot(): TimingSnapshot = TimingSnapshot(
        stages = LinkedHashMap(stages),
        marks = LinkedHashMap(marks),
        errorStage = errorStage,
        errorClass = errorClass
    )
}
