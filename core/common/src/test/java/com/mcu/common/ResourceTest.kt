package com.mcu.common

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ResourceTest {

    @Test
    fun `Success resource contains data and no message`() {
        // Given
        val data = "test data"

        // When
        val resource = Resource.Success(data)

        // Then
        assertEquals(data, resource.data)
        assertNull(resource.message)
    }

    @Test
    fun `Error resource contains message and optional data`() {
        // Given
        val message = "error message"
        val data = "fallback data"

        // When
        val resourceWithData = Resource.Error(message, data)
        val resourceWithoutData = Resource.Error<String>(message)

        // Then
        assertEquals(message, resourceWithData.message)
        assertEquals(data, resourceWithData.data)
        assertEquals(message, resourceWithoutData.message)
        assertNull(resourceWithoutData.data)
    }

    @Test
    fun `Loading resource contains optional data and no message`() {
        // Given
        val data = "loading data"

        // When
        val resourceWithData = Resource.Loading(data)
        val resourceWithoutData = Resource.Loading<String>()

        // Then
        assertEquals(data, resourceWithData.data)
        assertNull(resourceWithData.message)
        assertNull(resourceWithoutData.data)
        assertNull(resourceWithoutData.message)
    }
}