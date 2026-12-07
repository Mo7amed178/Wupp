package com.wa.beastclient.ui.components

import com.wa.beastclient.data.db.MessageEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaAlbumTest {

    private fun photo(
        id: String,
        ts: Long,
        album: String = "",
        type: String = "IMAGE",
        sender: String = "a@s.whatsapp.net",
        caption: String = "",
        fromMe: Boolean = false
    ) = MessageEntity(
        id = id,
        chatJid = "g@g.us",
        senderJid = sender,
        timestamp = ts,
        body = caption,
        msgType = type,
        isFromMe = fromMe,
        albumParentId = album
    )

    /** The chat list is newest first, so reverse a list written oldest first. */
    private fun runAt(index: Int, oldestFirst: List<MessageEntity>): MediaAlbum.Run? {
        val rows = oldestFirst.reversed()
        return MediaAlbum.runAt(index, rows.size, { rows.getOrNull(it) })
    }

    @Test
    fun fourLinkedItemsMakeOneAlbumWithPhotosAndVideosMixed() {
        val items = listOf(
            photo("1", 0, "A"),
            photo("2", 5_000, "A", type = "VIDEO"),
            photo("3", 6_000, "A"),
            photo("4", 7_000, "A")
        )
        for (row in 0..3) {
            val run = runAt(row, items)!!
            assertEquals(0, run.newestIndex)
            assertEquals(3, run.oldestIndex)
            assertEquals(listOf("1", "2", "3", "4"), run.items.map { it.id })
        }
    }

    @Test
    fun twoOrThreeStaySeparate() {
        val items = listOf(photo("1", 0, "A"), photo("2", 1, "A"), photo("3", 2, "A"))
        assertNull(runAt(0, items))
    }

    @Test
    fun withoutALinkTheyGroupWhenSentWithinAMinute() {
        val close = (0 until 5).map { photo("$it", it * 20_000L) }
        assertEquals(5, runAt(2, close)!!.items.size)

        val apart = (0 until 5).map { photo("$it", it * 120_000L) }
        assertNull(runAt(2, apart))
    }

    @Test
    fun aCaptionOtherSenderOrOtherAlbumBreaksTheRun() {
        val items = listOf(
            photo("1", 0, "A"),
            photo("2", 1, "A"),
            photo("3", 2, "B"),
            photo("4", 3, "B"),
            photo("5", 4, "B"),
            photo("6", 5, "B", caption = "look"),
            photo("7", 6, "B", sender = "b@s.whatsapp.net")
        )
        // Rows newest first: 7=0, 6=1, 5=2, 4=3, 3=4, 2=5, 1=6
        assertNull(runAt(6, items)) // album A has only 2
        assertNull(runAt(3, items)) // album B has 3 plain items: 3, 4, 5
        assertNull(runAt(1, items)) // the captioned photo stands alone
    }

    @Test
    fun aRowThatIsNotLoadedEndsTheRun() {
        val rows = (0 until 6).map { photo("$it", 10L - it, "A") }
        val run = MediaAlbum.runAt(0, rows.size, { if (it >= 4) null else rows[it] })!!
        assertEquals(4, run.items.size)
    }

    @Test
    fun hiddenRowsInsideAnAlbumAreSkipped() {
        val hidden = MessageEntity(id = "h", chatJid = "g@g.us", senderJid = "", timestamp = 3, body = "", msgType = "UNKNOWN")
        val rows = listOf(photo("4", 4, "A"), hidden, photo("3", 2, "A"), photo("2", 1, "A"), photo("1", 0, "A"))
        val run = MediaAlbum.runAt(2, rows.size, { rows.getOrNull(it) }, skip = { it.msgType == "UNKNOWN" })!!
        assertEquals(listOf("1", "2", "3", "4"), run.items.map { it.id })
        assertEquals(0, run.newestIndex)
    }

    @Test
    fun plusCountIsWhatTheGridDoesNotShow() {
        assertEquals(0, MediaAlbum.hiddenCount(4))
        assertEquals(3, MediaAlbum.hiddenCount(7))
    }
}
