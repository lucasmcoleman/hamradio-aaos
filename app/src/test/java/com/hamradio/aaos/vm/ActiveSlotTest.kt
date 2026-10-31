package com.hamradio.aaos.vm

import com.hamradio.aaos.radio.protocol.HtStatus
import com.hamradio.aaos.radio.protocol.RadioSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActiveSlotTest {

    private fun hex(s: String) = s.split(' ').map { it.toInt(16).toByte() }.toByteArray()

    // A on channel 0, B on channel 1 (settings byte 0 = 0x01, as in the 10-31 truck log).
    private val settings = RadioSettings(channelA = 0, channelB = 1)

    @Test
    fun `status after tapping B reads B even though channelId is still A's`() {
        // GET_HT_STATUS body from Lucas's truck log after TOGGLE_AB_CH to B: 88 03 00 00.
        val st = HtStatus.decode(hex("88 03 00 00"))!!
        assertEquals(0, st.channelId)
        assertEquals("B", ActiveSlot.of(st, settings))
    }

    @Test
    fun `double_channel 1 is A`() {
        val st = HtStatus.decode(hex("84 13 00 00"))!!   // channelId 1 (B's), side A
        assertEquals("A", ActiveSlot.of(st, settings))
    }

    @Test
    fun `dual watch off falls back to the current channel`() {
        assertEquals("B", ActiveSlot.of(HtStatus.decode(hex("80 13 00 00"))!!, settings))
        assertEquals("A", ActiveSlot.of(HtStatus.decode(hex("80 03 00 00"))!!, settings))
        assertNull(ActiveSlot.of(HtStatus.decode(hex("80 53 00 00"))!!, settings))
    }
}
