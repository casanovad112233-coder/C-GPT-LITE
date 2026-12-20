package com.cgptlite.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackendConnectionStoreTest {
    @Test
    fun acceptsHttpsBackendUrlAndNormalizesTrailingSlash() {
        assertEquals(
            "https://api.example.test",
            BackendConnectionStore.validateBaseUrl("  https://api.example.test/  ")
        )
    }

    @Test
    fun rejectsCleartextBackendUrl() {
        assertThrows(IllegalArgumentException::class.java) {
            BackendConnectionStore.validateBaseUrl("http://api.example.test")
        }
    }

    @Test
    fun rejectsCredentialsAndQueryParametersInBackendUrl() {
        assertThrows(IllegalArgumentException::class.java) {
            BackendConnectionStore.validateBaseUrl("https://user:pass@api.example.test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackendConnectionStore.validateBaseUrl("https://api.example.test?token=secret")
        }
    }
}
