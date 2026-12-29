package com.maxrave.simpmusic.viewModel

/**
 * What a right-swipe on a song row does (Marek's setting, Settings > Playback):
 * - [AUTO]: as before — a radio/mix or Endless queue has no end to append to, so the
 *   song plays next; any other queue gets it appended.
 * - [LAST]: whatever the swipe or the song menu last actually did; before anything was
 *   ever used, [AUTO].
 * - [ALWAYS_ADD]: always append to the end of the known queue, radio included.
 * - [ALWAYS_NEXT]: always insert right after the playing song.
 */
enum class SwipeQueueSetting {
    AUTO,
    LAST,
    ALWAYS_ADD,
    ALWAYS_NEXT,
    ;

    companion object {
        fun parse(raw: String?): SwipeQueueSetting =
            when (raw) {
                "last" -> LAST
                "always_add" -> ALWAYS_ADD
                "always_next" -> ALWAYS_NEXT
                else -> AUTO
            }
    }

    fun stored(): String =
        when (this) {
            AUTO -> "auto"
            LAST -> "last"
            ALWAYS_ADD -> "always_add"
            ALWAYS_NEXT -> "always_next"
        }
}

enum class SwipeQueueAction {
    ADD_TO_QUEUE,
    PLAY_NEXT,
    ;

    companion object {
        fun parse(raw: String?): SwipeQueueAction? =
            when (raw) {
                "add" -> ADD_TO_QUEUE
                "next" -> PLAY_NEXT
                else -> null
            }
    }

    fun stored(): String =
        when (this) {
            ADD_TO_QUEUE -> "add"
            PLAY_NEXT -> "next"
        }
}

/**
 * The action a swipe performs — and the icon it shows. [blocked] is the radio/Endless
 * add-to-queue block; [last] is the last action actually performed, if any.
 */
fun swipeQueueAction(
    setting: SwipeQueueSetting,
    blocked: Boolean,
    last: SwipeQueueAction?,
): SwipeQueueAction =
    when (setting) {
        SwipeQueueSetting.AUTO ->
            if (blocked) SwipeQueueAction.PLAY_NEXT else SwipeQueueAction.ADD_TO_QUEUE
        SwipeQueueSetting.LAST ->
            last ?: swipeQueueAction(SwipeQueueSetting.AUTO, blocked, null)
        SwipeQueueSetting.ALWAYS_ADD -> SwipeQueueAction.ADD_TO_QUEUE
        SwipeQueueSetting.ALWAYS_NEXT -> SwipeQueueAction.PLAY_NEXT
    }
