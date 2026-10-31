package com.hamradio.aaos.vm

import com.hamradio.aaos.radio.protocol.HtStatus
import com.hamradio.aaos.radio.protocol.RadioSettings

/** Which A/B slot the radio has selected. */
object ActiveSlot {
    /**
     * The radio's selected slot, "A" or "B", or null when it can't be told.
     * HT status double_channel is benlink's ChannelType (0=off, 1=A, 2=B). After a TOGGLE_AB_CH the
     * radio updates it but keeps reporting channel A's id until the next transmit, so matching
     * [HtStatus.channelId] against the settings is only the fallback for dual watch off.
     */
    fun of(st: HtStatus, s: RadioSettings): String? = when (st.doubleChannel) {
        1 -> "A"
        2 -> "B"
        else -> slotOfChannel(st.channelId, s)
    }

    /** The slot holding [channelId], or null if neither does. */
    fun slotOfChannel(channelId: Int, s: RadioSettings): String? = when (channelId) {
        s.channelA -> "A"
        s.channelB -> "B"
        else -> null
    }
}
