/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * StudyStore — the repository boundary for learner state (ROADMAP W1-02).
 *
 * Rules it owns:
 *   - one document, one writer: every mutation goes through [update] under a mutex,
 *   - writes are debounced, because a drill writes on every answer and a file write per answer
 *     would make the UI janky for no benefit,
 *   - `schemaVersion` is checked on load; an unknown *newer* version is refused rather than
 *     silently downgraded (a newer file may mean fields this build would drop),
 *   - the answer log is bounded (see [StudyState.MAX_ANSWERS]),
 *   - nothing is logged, ever. Failures surface as [StudySnapshot.problem].
 */
package com.thawdezin.itpec.core.storage

import com.thawdezin.itpec.core.model.StudyState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/** What the app knows about persisted state right now. */
sealed interface StudySnapshot {
    data object Loading : StudySnapshot

    data class Ready(val state: StudyState) : StudySnapshot

    /**
     * State could not be read. The app stays usable with an in-memory [StudyState] so the learner is
     * never blocked; [reason] tells the UI whether to mention it.
     */
    data class Degraded(val state: StudyState, val reason: Reason) : StudySnapshot

    enum class Reason { Corrupt, Unwritable, UnsupportedVersion }
}

interface StudyStore {
    val snapshot: StateFlow<StudySnapshot>

    /** Current state, loaded or in-memory. Never throws. */
    fun current(): StudyState

    /** Reads the document once. Safe to call repeatedly; only the first call touches storage. */
    suspend fun load()

    /**
     * Applies [transform] to the current state and schedules a debounced write.
     *
     * The transform runs under the mutex, so two concurrent answers cannot lose an update.
     */
    suspend fun update(transform: (StudyState) -> StudyState)

    /** Forces a write now. Called when the app leaves the foreground. */
    suspend fun flush()
}

class DefaultStudyStore(
    private val store: KeyValueStore,
    private val scope: CoroutineScope,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    },
    private val writeDelayMillis: Long = DEFAULT_WRITE_DELAY,
) : StudyStore {

    private val mutex = Mutex()
    private val _snapshot = MutableStateFlow<StudySnapshot>(StudySnapshot.Loading)
    override val snapshot: StateFlow<StudySnapshot> = _snapshot.asStateFlow()

    private var loaded = false
    private var pendingWrite: Job? = null
    private var inMemory = StudyState()

    override fun current(): StudyState = when (val snapshot = _snapshot.value) {
        is StudySnapshot.Ready -> snapshot.state
        is StudySnapshot.Degraded -> snapshot.state
        StudySnapshot.Loading -> inMemory
    }

    override suspend fun load() = mutex.withLock {
        if (loaded) return@withLock
        loaded = true

        when (val result = store.read(NAME) { text -> json.decodeFromString(StudyState.serializer(), text) }) {
            is ReadResult.Found -> {
                val state = result.value
                if (state.schemaVersion > StudyState.SCHEMA_VERSION) {
                    // A newer build wrote this file. Keep displaying it (this build understands the
                    // common fields) but say so rather than overwriting fields we would lose.
                    inMemory = state
                    _snapshot.value = StudySnapshot.Degraded(
                        state = state,
                        reason = StudySnapshot.Reason.UnsupportedVersion,
                    )
                } else {
                    inMemory = migrate(state)
                    _snapshot.value = StudySnapshot.Ready(inMemory)
                }
            }

            ReadResult.Missing -> {
                inMemory = StudyState()
                _snapshot.value = StudySnapshot.Ready(inMemory)
            }

            ReadResult.Corrupt -> {
                inMemory = StudyState()
                _snapshot.value = StudySnapshot.Degraded(
                    state = inMemory,
                    reason = StudySnapshot.Reason.Corrupt,
                )
            }
        }
    }

    override suspend fun update(transform: (StudyState) -> StudyState) = mutex.withLock {
        val next = transform(current()).bounded()
        inMemory = next
        _snapshot.value = when (val current = _snapshot.value) {
            is StudySnapshot.Degraded -> current.copy(state = next)
            else -> StudySnapshot.Ready(next)
        }
        scheduleWrite()
    }

    override suspend fun flush() = mutex.withLock { writeNow() }

    /** Debounced: a burst of answers codes one write, [writeDelayMillis] after the last one. */
    private fun scheduleWrite() {
        pendingWrite?.cancel()
        pendingWrite = scope.launch {
            delay(writeDelayMillis)
            mutex.withLock { writeNow() }
        }
    }

    private fun writeNow() {
        // A degraded UnsupportedVersion snapshot must not overwrite a newer file with older fields.
        val reason = (_snapshot.value as? StudySnapshot.Degraded)?.reason
        if (reason == StudySnapshot.Reason.UnsupportedVersion) return

        val text = json.encodeToString(StudyState.serializer(), current())
        if (!store.write(NAME, text)) {
            _snapshot.value = StudySnapshot.Degraded(
                state = current(),
                reason = StudySnapshot.Reason.Unwritable,
            )
        } else if (_snapshot.value is StudySnapshot.Degraded) {
            _snapshot.value = StudySnapshot.Ready(current())
        }
    }

    /**
     * Forward migration only. v1 is the first schema, so there is nothing to convert yet; the hook
     * exists so that a future version has one obvious place to convert instead of ad-hoc defaults.
     */
    private fun migrate(state: StudyState): StudyState = when (state.schemaVersion) {
        StudyState.SCHEMA_VERSION -> state
        // Older files: decode already applied defaults, so stamping the version is the migration.
        else -> state.copy(schemaVersion = StudyState.SCHEMA_VERSION)
    }

    private companion object {
        const val NAME = "study_state.json"
        const val DEFAULT_WRITE_DELAY = 400L
    }
}
