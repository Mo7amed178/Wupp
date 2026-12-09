package com.wa.beastclient.ui.components

import com.wa.beastclient.ui.components.OutboundAlbumSlot.Kind.IMAGE
import com.wa.beastclient.ui.components.OutboundAlbumSlot.Kind.VIDEO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OutboundAlbumSlotTest {

    @Test
    fun twoPhotosGoOutAsOneAlbumOpenedByTheFirst() {
        val slots = OutboundAlbumSlot.plan(listOf(IMAGE, IMAGE), enabled = true, newId = { "ALB" })
        assertEquals(OutboundAlbumSlot("ALB", imageCount = 2, videoCount = 0), slots[0])
        assertEquals(OutboundAlbumSlot("ALB"), slots[1])
    }

    @Test
    fun countsPhotosAndVideosAndLeavesOutAFile() {
        val slots = OutboundAlbumSlot.plan(listOf(null, VIDEO, IMAGE, IMAGE), enabled = true, newId = { "ALB" })
        assertNull(slots[0])
        assertEquals(OutboundAlbumSlot("ALB", imageCount = 2, videoCount = 1), slots[1])
        assertEquals(OutboundAlbumSlot("ALB"), slots[2])
        assertEquals(OutboundAlbumSlot("ALB"), slots[3])
    }

    @Test
    fun noAlbumForOneItemAReplyOrViewOnce() {
        var ids = 0
        val newId = { ids++; "ALB" }
        assertEquals(listOf(null), OutboundAlbumSlot.plan(listOf(IMAGE), enabled = true, newId = newId))
        assertEquals(listOf(null, null), OutboundAlbumSlot.plan(listOf(IMAGE, null), enabled = true, newId = newId))
        assertEquals(listOf(null, null), OutboundAlbumSlot.plan(listOf(IMAGE, IMAGE), enabled = false, newId = newId))
        assertEquals(0, ids)
    }
}
