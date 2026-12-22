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

import javax.json.stream.JsonGenerationException;
import javax.json.stream.JsonGenerator;

import org.junit.Test;
import org.junit.Assert;

/**
 * The error message for a value written in the wrong context.
 *
 * @author	Heng Yuan
 */
public class GeneratorContextErrorTest
{
	private static void assertError (String message, JsonGenerator g)
	{
		try
		{
			g.write (2);
			Assert.fail ();
		}
		catch (JsonGenerationException ex)
		{
			Assert.assertEquals (message, ex.getMessage ());
		}
	}

	@Test
	public void testAfterRoot ()
	{
		JsonGenerator[] generators =
		{
			new TextJsonGenerator (new StringWriter ()),
			new PrettyTextJsonGenerator (new StringWriter ()),
			new BsonGenerator (new ByteArrayOutputStream ())
		};
		for (JsonGenerator g : generators)
		{
			g.writeStartArray ().writeEnd ();
			// nothing can be written after the root value.
			assertError (ErrorMessage.invalidContext, g);
		}
	}

	@Test
	public void testBinaryInObject ()
	{
		TextJsonGenerator g = new TextJsonGenerator (new StringWriter ());
		g.writeStartObject ();
		try
		{
			g.write (new byte[]{ 1 });
			Assert.fail ();
		}
		catch (JsonGenerationException ex)
		{
			Assert.assertEquals (ErrorMessage.notInArrayContext, ex.getMessage ());
		}
	}
}
