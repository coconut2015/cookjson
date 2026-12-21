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
}
