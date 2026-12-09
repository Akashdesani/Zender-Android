package com.desani.zender.transfer

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.nio.ByteBuffer

class TransferProtocolFrameTest {

    @Test
    fun `writes and reads versioned control frame accurately`() {
        val baos = ByteArrayOutputStream()
        val dataOut = DataOutputStream(baos)
        val samplePayload = """{"fileId":"f1","sizeBytes":1048576}""".toByteArray(Charsets.UTF_8)

        TransferProtocolFrame.writeFrame(
            output = dataOut,
            type = TransferProtocolFrame.FrameType.FILE_METADATA_OFFER,
            payload = samplePayload
        )

        val dataIn = DataInputStream(ByteArrayInputStream(baos.toByteArray()))
        val decoded = TransferProtocolFrame.readFrame(dataIn)

        assertEquals(TransferProtocolFrame.FrameType.FILE_METADATA_OFFER, decoded.type)
        assertArrayEquals(samplePayload, decoded.payload)
    }

    @Test
    fun `writes and reads 64KB binary chunk frame with verified offset`() {
        val baos = ByteArrayOutputStream()
        val dataOut = DataOutputStream(baos)
        val chunkBytes = ByteArray(1024) { (it % 251).toByte() }
        val expectedOffset = 65_536L

        TransferProtocolFrame.writeChunkFrame(
            output = dataOut,
            chunkOffset = expectedOffset,
            buffer = chunkBytes,
            length = chunkBytes.size
        )

        val dataIn = DataInputStream(ByteArrayInputStream(baos.toByteArray()))
        val frame = TransferProtocolFrame.readFrame(dataIn)

        assertEquals(TransferProtocolFrame.FrameType.FILE_CHUNK_DATA, frame.type)
        val actualOffset = ByteBuffer.wrap(frame.payload, 0, 8).long
        assertEquals(expectedOffset, actualOffset)

        val actualChunk = frame.payload.copyOfRange(8, frame.payload.size)
        assertArrayEquals(chunkBytes, actualChunk)
    }
}
