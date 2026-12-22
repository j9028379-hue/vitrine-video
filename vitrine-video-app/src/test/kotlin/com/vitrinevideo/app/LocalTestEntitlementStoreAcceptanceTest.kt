package com.vitrinevideo.app

import com.vitrinevideo.app.flow.LocalTestEntitlementStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class LocalTestEntitlementStoreAcceptanceTest {
    @Test
    fun firstAcceptedOutputDebitsBeforeDeliveryAndReplayIsFreeByVideoId() {
        val dir = Files.createTempDirectory("vitrine-accepted-output").toFile()
        val store = LocalTestEntitlementStore(dir.resolve("state.properties"))
        val videoId = "accepted-video-0001"

        assertEquals("accepted", store.acceptOutput("save-operation-0001", videoId).status)
        assertEquals(2, store.snapshot().creditsRemaining)
        // A failed delivery callback cannot refund or debit a second time after acceptance.
        assertTrue(store.finishOperation("save-operation-0001", success = false))
        assertEquals(2, store.snapshot().creditsRemaining)
        assertEquals("accepted", store.acceptOutput("share-operation-0001", videoId).status)
        assertEquals(2, store.snapshot().creditsRemaining)
    }
}
