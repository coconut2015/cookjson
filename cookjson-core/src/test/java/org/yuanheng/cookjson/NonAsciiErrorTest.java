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
 * The error for a non-ASCII byte where it is not allowed.
 *
 * @author	Heng Yuan
 */
public class NonAsciiErrorTest
{
	@Test
	public void testNonAsciiError ()
	{
		CookJsonParser p = new UTF8TextJsonParser (new ByteArrayInputStream ("[\u00e9]".getBytes (BOM.utf8)));
		p.next ();
		try
		{
			p.next ();
			Assert.fail ();
		}
		catch (JsonParsingException ex)
		{
			Assert.assertEquals ("Parsing error at line 1, column 2, offset 1: unexpected character '\\u00c3'", ex.getMessage ());
		}
	}
}
