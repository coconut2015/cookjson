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

import javax.json.JsonStructure;
import javax.json.JsonWriter;
import javax.json.stream.JsonGenerationException;
import javax.json.stream.JsonGenerator;

import org.junit.Test;
import org.junit.Assert;

/**
 * Only one root value can be written.
 *
 * @author	Heng Yuan
 */
public class SecondRootTest
{
	private static JsonStructure parse (String json)
	{
		CookJsonParser p = new TextJsonParser (new StringReader (json));
		p.next ();
		return (JsonStructure) p.getValue ();
	}

	@Test
	public void testSecondRoot ()
	{
		StringWriter[] outs = { new StringWriter (), new StringWriter () };
		JsonGenerator[] generators =
		{
			new TextJsonGenerator (outs[0]),
			new PrettyTextJsonGenerator (outs[1])
		};
		for (int i = 0; i < generators.length; ++i)
		{
			JsonGenerator g = generators[i];
			g.write (parse ("[1]"));
			try
			{
				g.write (parse ("[2]"));
				Assert.fail ();
			}
			catch (JsonGenerationException ex)
			{
			}
			g.close ();
			Assert.assertFalse (outs[i].toString ().contains ("2"));
		}
	}

	@Test
	public void testWriteTwice ()
	{
		StringWriter out = new StringWriter ();
		JsonWriter w = new CookJsonProvider ().createWriter (out);
		w.write (parse ("[1]"));
		try
		{
			w.write (parse ("[2]"));
			Assert.fail ();
		}
		catch (JsonGenerationException ex)
		{
		}
		w.close ();
		Assert.assertEquals ("[1]", out.toString ());
	}
}
