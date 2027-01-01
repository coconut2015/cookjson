/*
 * Copyright 2016 Heng Yuan
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *   http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.yuanheng.cookjson;

import java.io.*;

import javax.json.stream.JsonParsingException;

import org.junit.Test;
import org.junit.Assert;

/**
 * The error for a non-ASCII character where it is not allowed.
 *
 * @author	Heng Yuan
 */
public class NonAsciiErrorTest
{
	private static String getError (CookJsonParser p)
	{
		try
		{
			while (p.hasNext ())
				p.next ();
		}
		catch (JsonParsingException ex)
		{
			return ex.getMessage ();
		}
		Assert.fail ();
		return null;
	}

	private static String getError (byte[] json, int bufferSize)
	{
		return getError (new UTF8TextJsonParser (new ByteArrayInputStream (json), bufferSize));
	}

	private static String getError (String json)
	{
		return getError (json.getBytes (BOM.utf8), 8193);
	}

	private static String error (String charStr)
	{
		return "Parsing error at line 1, column 2, offset 1: unexpected " + charStr;
	}

	/**
	 * The whole character is shown, as TextJsonParser does.
	 */
	@Test
	public void testNonAsciiError ()
	{
		String[] inputs = { "[\u00e9]", "[\u4e2d]", "[\u00e9\u00e9]" };
		String[] expected = { "character '\\u00e9'", "character '\\u4e2d'", "character '\\u00e9'" };
		for (int i = 0; i < inputs.length; ++i)
		{
			Assert.assertEquals (error (expected[i]), getError (inputs[i]));
			Assert.assertEquals (getError (new TextJsonParser (new StringReader (inputs[i]))), getError (inputs[i]));
		}
		// the smallest and largest characters of each length
		String[] edges = { "\u0080", "\u07ff", "\u0800", "\uffff", "\ud800\udc00", "\udbff\udfff" };
		for (String edge : edges)
		{
			StringBuilder expectedStr = new StringBuilder ();
			for (int i = 0; i < edge.length (); ++i)
				expectedStr.append (String.format ("\\u%04x", (int) edge.charAt (i)));
			Assert.assertEquals (error ("character '" + expectedStr + "'"), getError ("[" + edge + "]"));
		}
		// TextJsonParser only shows the high surrogate.
		Assert.assertEquals (error ("character '\\ud83d\\ude00'"), getError ("[\ud83d\ude00]"));
	}

	/**
	 * The character can be split between two reads of the input.
	 */
	@Test
	public void testAcrossBuffers ()
	{
		byte[] json = "[\ud83d\ude00]".getBytes (BOM.utf8);
		for (int size = 2; size < 10; ++size)
			Assert.assertEquals (error ("character '\\ud83d\\ude00'"), getError (json, size));
	}

	/**
	 * Bytes that are not valid UTF-8 are shown as bytes.
	 */
	@Test
	public void testInvalidUTF8 ()
	{
		byte[][] inputs =
		{
			{ '[', (byte) 0xff, ']' },					// never in UTF-8
			{ '[', (byte) 0x80, ']' },					// continuation byte
			{ '[', (byte) 0xe4, (byte) 0xb8, ']' },		// cut short
			{ '[', (byte) 0xe4 },						// cut short by the end of input
			{ '[', (byte) 0xc0, (byte) 0x80, ']' },		// overlong encoding
			{ '[', (byte) 0xed, (byte) 0xa0, (byte) 0x80, ']' },	// surrogate
			{ '[', (byte) 0xe0, (byte) 0x80, (byte) 0x80, ']' },	// overlong encoding
			{ '[', (byte) 0xf0, (byte) 0x80, (byte) 0x80, (byte) 0x80, ']' },	// overlong encoding
			{ '[', (byte) 0xf4, (byte) 0x90, (byte) 0x80, (byte) 0x80, ']' },	// above U+10FFFF
			{ '[', (byte) 0xf8, (byte) 0x88, (byte) 0x80, (byte) 0x80, (byte) 0x80, ']' },	// 5 bytes
			{ '[', (byte) 0xe4, (byte) 0xc0, (byte) 0x80, ']' }	// not a continuation byte
		};
		String[] expected = { "ff", "80", "e4", "e4", "c0", "ed", "e0", "f0", "f4", "f8", "e4" };
		for (int i = 0; i < inputs.length; ++i)
		{
			for (int size = 2; size < 10; ++size)
				Assert.assertEquals (error ("byte 0x" + expected[i]), getError (inputs[i], size));
		}
	}

	/**
	 * Both parsers give the same error wherever the character is.
	 */
	@Test
	public void testPositions ()
	{
		String[] inputs =
		{
			"\u4e2d", "[\u4e2d]", "[1\u4e2d]", "[1,\u4e2d]", "[1 \u4e2d]", "[true\u4e2d]",
			"{\u4e2d}", "{\"a\"\u4e2d}", "{\"a\":\u4e2d}", "{\"a\":1\u4e2d}", "{\"a\":1,\u4e2d}",
			"[\"abc\",\n  \u4e2d]", "[123456789\u4e2d]", "[-1.5e3\u4e2d]"
		};
		for (String json : inputs)
		{
			String expected = getError (new TextJsonParser (new StringReader (json)));
			byte[] bytes = json.getBytes (BOM.utf8);
			for (int size = 2; size < 20; ++size)
				Assert.assertEquals (json + " " + size, expected, getError (bytes, size));
			Assert.assertEquals (json, expected, getError (json));
		}
	}

	private static String escapeError (String error)
	{
		return "Parsing error at line 1, column 4, offset 3: " + error;
	}

	/**
	 * The whole character is shown when it follows a backslash.
	 */
	@Test
	public void testEscape ()
	{
		String[] inputs = { "\u00e9", "\u4e2d", "\uffff", "s" };
		for (String str : inputs)
		{
			String json = "[\"\\" + str + "\"]";
			String expected = escapeError ("unknown escape sequence '\\" + str + "'");
			for (int size = 2; size < 10; ++size)
				Assert.assertEquals (expected, getError (json.getBytes (BOM.utf8), size));
			Assert.assertEquals (expected, getError (new TextJsonParser (new StringReader (json))));
		}
		// TextJsonParser only shows the high surrogate.
		for (int size = 2; size < 10; ++size)
			Assert.assertEquals (escapeError ("unknown escape sequence '\\\ud83d\ude00'"),
								 getError ("[\"\\\ud83d\ude00\"]".getBytes (BOM.utf8), size));
	}

	/**
	 * Bytes that are not valid UTF-8 are shown as bytes.
	 */
	@Test
	public void testEscapeInvalidUTF8 ()
	{
		byte[][] inputs =
		{
			{ '[', '"', '\\', (byte) 0xff, '"', ']' },					// never in UTF-8
			{ '[', '"', '\\', (byte) 0xe4, (byte) 0xb8, '"', ']' },	// cut short
			{ '[', '"', '\\', (byte) 0xe4 }							// cut short by the end of input
		};
		String[] expected = { "ff", "e4", "e4" };
		for (int i = 0; i < inputs.length; ++i)
		{
			for (int size = 2; size < 10; ++size)
				Assert.assertEquals (escapeError ("unexpected byte 0x" + expected[i]), getError (inputs[i], size));
		}
	}
}
