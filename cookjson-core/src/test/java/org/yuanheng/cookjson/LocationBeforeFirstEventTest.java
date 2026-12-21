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

import org.junit.Test;
import org.junit.Assert;

/**
 * getLocation () before the first event.
 *
 * @author	Heng Yuan
 */
public class LocationBeforeFirstEventTest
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
	public void testBeforeFirstEvent ()
	{
		for (CookJsonParser p : getParsers ("[]"))
		{
			Assert.assertEquals (0, p.getLocation ().getStreamOffset ());
		}
	}
}
