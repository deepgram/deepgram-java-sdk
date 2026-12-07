package com.deepgram;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Regression test for the {@code WavFile} helper used by the Speak streaming examples. The examples live in the default
 * package, so the class is reached by reflection; the test skips itself when the examples are not on the classpath
 * (for example under Maven).
 */
class WavFileExampleTest {
    private static Class<?> wavFile;

    @BeforeAll
    static void locate() {
        try {
            wavFile = Class.forName("WavFile");
        } catch (ClassNotFoundException e) {
            Assumptions.abort("examples/speak/WavFile is not on the test classpath");
        }
    }

    private static Path write(Path file, int sampleRate, byte[]... chunks) throws Exception {
        Constructor<?> ctor = wavFile.getDeclaredConstructor(String.class, int.class);
        ctor.setAccessible(true);
        Method write = wavFile.getDeclaredMethod("write", byte[].class);
        write.setAccessible(true);
        Method close = wavFile.getDeclaredMethod("close");
        close.setAccessible(true);
        Object w = ctor.newInstance(file.toString(), sampleRate);
        for (byte[] c : chunks) {
            write.invoke(w, (Object) c);
        }
        close.invoke(w);
        return file;
    }

    private static byte[] pcm(int length, int seed) {
        byte[] b = new byte[length];
        for (int i = 0; i < length; i++) {
            b[i] = (byte) (i * 7 + seed);
        }
        return b;
    }

    @Test
    void outputDecodesAsLinear16MonoWavAtRequestedRate(@TempDir Path dir) throws Exception {
        for (int rate : new int[] {16000, 24000}) {
            byte[] a = pcm(640, 1);
            byte[] b = pcm(642, 2);
            File out = write(dir.resolve("out-" + rate + ".wav"), rate, a, b).toFile();

            assertThat(AudioSystem.getAudioFileFormat(out).getType()).isEqualTo(AudioFileFormat.Type.WAVE);
            try (AudioInputStream in = AudioSystem.getAudioInputStream(out)) {
                AudioFormat f = in.getFormat();
                assertThat(f.getEncoding()).isEqualTo(AudioFormat.Encoding.PCM_SIGNED);
                assertThat(f.getChannels()).isEqualTo(1);
                assertThat(f.getSampleSizeInBits()).isEqualTo(16);
                assertThat(f.isBigEndian()).isFalse();
                assertThat(f.getSampleRate()).isEqualTo((float) rate);
                byte[] expected = new byte[a.length + b.length];
                System.arraycopy(a, 0, expected, 0, a.length);
                System.arraycopy(b, 0, expected, a.length, b.length);
                assertThat(in.readAllBytes()).isEqualTo(expected);
            }
        }
    }

    @Test
    void closingWithoutAudioLeavesNoFile(@TempDir Path dir) throws Exception {
        Path out = write(dir.resolve("empty.wav"), 16000);
        assertThat(Files.exists(out)).isFalse();
    }
}
