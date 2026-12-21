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
 * The error for a misspelled literal.
 *
 * @author	Heng Yuan
 */
public class LiteralErrorTest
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

	private static void assertInvalid (String json, String message)
	{
		for (CookJsonParser p : getParsers (json))
		{
			try
			{
				while (p.hasNext ())
					p.next ();
			}
			catch (JsonParsingException ex)
			{
				Assert.assertEquals (message, ex.getMessage ());
				continue;
			}
			Assert.fail (json + " should be invalid for " + p.getClass ());
		}
	}

	@Test
	public void testLiteralError ()
	{
		assertInvalid ("[trux      ]", "Parsing error at line 1, column 5, offset 4: expecting 'e'");
		// not enough characters for the fast path
		assertInvalid ("[trux", "Parsing error at line 1, column 5, offset 4: expecting 'e'");
	}
}
