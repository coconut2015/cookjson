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

import org.junit.Assert;
import org.junit.Test;

/**
 * Unicode escape sequences in strings.
 *
 * @author	Heng Yuan
 */
public class UnicodeEscapeTest
{
	/** Create both text parsers for the same input. */
	private static CookJsonParser[] getParsers (String json)
	{
		return new CookJsonParser[]
		{
			new TextJsonParser (new StringReader (json)),
			new UTF8TextJsonParser (new ByteArrayInputStream (json.getBytes (BOM.utf8)))
		};
	}

	private static String parseString (CookJsonParser p)
	{
		p.next ();
		p.next ();
		return p.getString ();
	}

	@Test
	public void testUnicodeEscape ()
	{
		for (CookJsonParser p : getParsers ("[\"a\\u0041\\u00e9\\u4e2d\\ud83d\\ude00z\"]"))
			Assert.assertEquals ("aA\u00e9\u4e2d\ud83d\ude00z", parseString (p));
	}

	@Test
	public void testUnicodeEscapeAcrossBuffers ()
	{
		byte[] json = "[\"abc\\ud83d\\ude00\\u4e2d\"]".getBytes (BOM.utf8);
		for (int size = 2; size < 30; ++size)
			Assert.assertEquals ("abc\ud83d\ude00\u4e2d", parseString (new UTF8TextJsonParser (new ByteArrayInputStream (json), size)));
	}

	@Test
	public void testUnpairedSurrogate ()
	{
		// UTF-8 cannot represent them, so they become replacement characters.
		String[] json = { "[\"\\ud83dx\\ude00\"]", "[\"\\ude00x\\ud83d\"]" };
		for (int i = 0; i < json.length; ++i)
			Assert.assertEquals ("\ufffdx\ufffd", parseString (getParsers (json[i])[1]));
	}
}
