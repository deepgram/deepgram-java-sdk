package com.deepgram;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Regression test for the WAV pacing helper in the SageMaker live streaming example. The example lives in the default
 * package, so the method is reached by reflection; the test skips itself when the examples are not on the classpath
 * (for example under Maven).
 */
class SageMakerWavPacingTest {
    private static final int CHUNK = 8192;
    private static Method pacing;

    @BeforeAll
    static void locate() throws Exception {
        try {
            pacing = Class.forName("LiveStreamingSageMaker")
                    .getDeclaredMethod("wavChunkSleepMicros", byte[].class, int.class);
            pacing.setAccessible(true);
        } catch (ClassNotFoundException e) {
            Assumptions.abort("examples/sagemaker/LiveStreamingSageMaker is not on the test classpath");
        }
    }

    private static long sleepMicros(byte[] wav) throws Throwable {
        try {
            return (long) pacing.invoke(null, wav, CHUNK);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static byte[] chunk(String tag, byte[] payload) {
        ByteBuffer b = ByteBuffer.allocate(8 + payload.length + (payload.length & 1)).order(ByteOrder.LITTLE_ENDIAN);
        b.put(tag.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        b.putInt(payload.length);
        b.put(payload);
        return b.array();
    }

    private static byte[] fmt(int sampleRate, int blockAlign) {
        ByteBuffer b = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 1).putShort((short) 1).putInt(sampleRate).putInt(sampleRate * blockAlign);
        b.putShort((short) blockAlign).putShort((short) (blockAlign * 8));
        return chunk("fmt ", b.array());
    }

    private static byte[] wav(byte[]... chunks) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write("WAVE".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        for (byte[] c : chunks) {
            body.write(c);
        }
        ByteBuffer header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        header.put("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt(body.size());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(header.array());
        out.write(body.toByteArray());
        return out.toByteArray();
    }

    private static final byte[] DATA = chunk("data", new byte[32000]);

    @Test
    void controlWavPacesAtRealTime() throws Throwable {
        // 8192 bytes of 16 kHz, 16-bit mono is 4096 frames, i.e. 256 ms.
        assertThat(sleepMicros(wav(fmt(16000, 2), DATA))).isEqualTo(256_000L);
        assertThat(sleepMicros(wav(fmt(8000, 2), DATA))).isEqualTo(512_000L);
    }

    @Test
    void metadataChunkBeforeFmtDoesNotChangePacing() throws Throwable {
        byte[] even = chunk("JUNK", new byte[28]);
        byte[] odd = chunk("JUNK", new byte[27]);
        byte[] nonZero = chunk("JUNK", filled(28, (byte) 1));

        assertThat(sleepMicros(wav(even, fmt(16000, 2), DATA))).isEqualTo(256_000L);
        assertThat(sleepMicros(wav(odd, fmt(16000, 2), DATA))).isEqualTo(256_000L);
        assertThat(sleepMicros(wav(nonZero, fmt(16000, 2), DATA))).isEqualTo(256_000L);
    }

    @Test
    void invalidFilesFailWithAnIOException() throws Exception {
        assertThatThrownBy(() -> sleepMicros("not a wav file at all".getBytes()))
                .isInstanceOf(IOException.class)
                .hasMessage("Expected a RIFF/WAVE file");
        assertThatThrownBy(() -> sleepMicros(wav(DATA)))
                .isInstanceOf(IOException.class)
                .hasMessage("Missing WAV format chunk");
        assertThatThrownBy(() -> sleepMicros(wav(fmt(0, 2), DATA)))
                .isInstanceOf(IOException.class)
                .hasMessage("Invalid WAV sample rate or block alignment");
        byte[] truncated = wav(chunk("JUNK", new byte[28]), fmt(16000, 2), DATA);
        assertThatThrownBy(() -> sleepMicros(java.util.Arrays.copyOf(truncated, 30)))
                .isInstanceOf(IOException.class)
                .hasMessage("Truncated WAV chunk");
    }

    private static byte[] filled(int length, byte value) {
        byte[] b = new byte[length];
        java.util.Arrays.fill(b, value);
        return b;
    }
}
