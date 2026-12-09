package com.wa.beastclient.ui.components

/**
 * Where one photo or video sits in an album being sent (#622). Every item carries the album's
 * id; only the first also carries the counts, and sends the album message before itself.
 */
data class OutboundAlbumSlot(
    val parentId: String,
    val imageCount: Int = 0,
    val videoCount: Int = 0
) {
    enum class Kind { IMAGE, VIDEO }

    companion object {
        /** WhatsApp makes an album from two photos or videos sent together. */
        const val MIN_ITEMS = 2

        /**
         * The album slot of each item, or null for an item that goes out on its own. [kinds] is
         * null for an item that can't join (a document, a GIF). Fewer than [MIN_ITEMS] that can
         * join, or [enabled] false, means no album at all.
         */
        fun plan(kinds: List<Kind?>, enabled: Boolean, newId: () -> String): List<OutboundAlbumSlot?> {
            val joining = kinds.count { it != null }
            if (!enabled || joining < MIN_ITEMS) return kinds.map { null }
            val parentId = newId()
            val first = kinds.indexOfFirst { it != null }
            return kinds.mapIndexed { i, kind ->
                when {
                    kind == null -> null
                    i == first -> OutboundAlbumSlot(
                        parentId = parentId,
                        imageCount = kinds.count { it == Kind.IMAGE },
                        videoCount = kinds.count { it == Kind.VIDEO }
                    )
                    else -> OutboundAlbumSlot(parentId)
                }
            }
        }
    }
}
