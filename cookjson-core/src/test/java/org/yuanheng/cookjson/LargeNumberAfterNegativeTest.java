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
import java.math.BigDecimal;

import org.junit.Test;
import org.junit.Assert;

/**
 * getInt () and getLong () of a number after a negative number.
 *
 * @author	Heng Yuan
 */
public class LargeNumberAfterNegativeTest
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

	@Test
	public void testLargeNumberAfterNegative ()
	{
		for (CookJsonParser p : getParsers ("[-1,9999999999,9999999999999999999,-999999999]"))
		{
			p.next ();
			p.next ();
			Assert.assertEquals (-1, p.getInt ());
			p.next ();
			Assert.assertEquals ((int) 9999999999L, p.getInt ());
			p.next ();
			Assert.assertEquals (new BigDecimal ("9999999999999999999").longValue (), p.getLong ());
			p.next ();
			Assert.assertEquals (-999999999, p.getInt ());
		}
	}

	/**
	 * The int and long limits, the values just past them, and the values at
	 * the length limits of the fast path.
	 */
	private static final String[] LIMITS =
	{
		"2147483647", "-2147483648", "2147483648", "-2147483649",
		"999999999", "-999999999", "1000000000", "-1000000000",
		"9223372036854775807", "-9223372036854775808", "9223372036854775808", "-9223372036854775809",
		"999999999999999999", "-999999999999999999", "1000000000000000000", "-1000000000000000000",
		// the length limits for negative numbers
		"-99999999", "-100000000", "-99999999999999999", "-100000000000000000",
		"0", "-0"
	};

	/**
	 * Each limit value alone, after a negative number and after a positive
	 * number, with buffers small enough for the slow path and large enough
	 * for the fast path.  The JSON-P javadoc defines getInt () and
	 * getLong () as BigDecimal.intValue () and longValue (), so the values
	 * past the limits are truncated.
	 */
	@Test
	public void testLimits ()
	{
		String[] prefixes = { "", "-1,", "1," };
		for (String value : LIMITS)
		{
			BigDecimal expected = new BigDecimal (value);
			for (String prefix : prefixes)
			{
				String json = "[" + prefix + value + "]";
				for (int size = 2; size <= 41; ++size)
				{
					CookJsonParser[] parsers =
					{
						new TextJsonParser (new StringReader (json), size),
						new UTF8TextJsonParser (new ByteArrayInputStream (json.getBytes (BOM.utf8)), size)
					};
					for (CookJsonParser p : parsers)
					{
						String message = json + " " + p.getClass ().getSimpleName () + " " + size;
						p.next ();
						if (prefix.length () > 0)
							p.next ();
						p.next ();
						Assert.assertEquals (message, expected.intValue (), p.getInt ());
						Assert.assertEquals (message, expected.longValue (), p.getLong ());
					}
				}
			}
		}
	}
}
