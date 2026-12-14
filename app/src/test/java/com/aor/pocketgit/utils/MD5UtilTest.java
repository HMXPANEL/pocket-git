package com.aor.pocketgit.utils;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MD5UtilTest {

    @Test
    public void md5HexKnownVectors() {
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", MD5Util.md5Hex(""));
        assertEquals("900150983cd24fb0d6963f7d28e17f72", MD5Util.md5Hex("abc"));
        assertEquals("9e107d9d372bb6826bd81d3542a419d6",
                MD5Util.md5Hex("The quick brown fox jumps over the lazy dog"));
    }

    @Test
    public void hexEmptyArray() {
        assertEquals("", MD5Util.hex(new byte[0]));
    }
}
