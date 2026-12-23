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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;

import javax.json.JsonStructure;
import javax.json.stream.JsonParser.Event;

import org.junit.Assert;
import org.junit.Test;

/**
 * Getting an array or object moves every parser to the end of it.
 *
 * @author	Heng Yuan
 */
public class StructureParserSkipTest
{
	private final static String JSON = "{\"a\":[1,[2]],\"b\":{\"c\":{}},\"d\":[],\"e\":4}";

	/**
	 * Get the events and values, using getValue () for everything in the root.
	 */
	private static String getEvents (CookJsonParser p)
	{
		StringBuilder buf = new StringBuilder ();
		buf.append (p.next ());
		while (p.hasNext ())
		{
			Event e = p.next ();
			buf.append (' ').append (e);
			if (e == Event.START_ARRAY || e == Event.START_OBJECT)
				buf.append ('=').append (p.getValue ()).append (' ').append (p.getEvent ());
		}
		return buf.toString ();
	}

	private static JsonStructure getStructure ()
	{
		return new CookJsonProvider ().createReader (new StringReader (JSON)).read ();
	}

	@Test
	public void testSkip ()
	{
		String expected = getEvents (new TextJsonParser (new StringReader (JSON)));
		Assert.assertEquals ("START_OBJECT KEY_NAME START_ARRAY=[1, [2]] END_ARRAY " +
							 "KEY_NAME START_OBJECT={\"c\": {}} END_OBJECT " +
							 "KEY_NAME START_ARRAY=[] END_ARRAY KEY_NAME VALUE_NUMBER END_OBJECT", expected);
		Assert.assertEquals (expected, getEvents (new JsonStructureParser (getStructure ())));

		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.write (getStructure ()).close ();
		Assert.assertEquals (expected, getEvents (new BsonParser (new ByteArrayInputStream (os.toByteArray ()))));
	}

	@Test
	public void testRoot ()
	{
		JsonStructure s = getStructure ();
		JsonStructureParser p = new JsonStructureParser (s);
		p.next ();
		Assert.assertSame (s, p.getValue ());
		Assert.assertEquals (Event.END_OBJECT, p.getEvent ());
		Assert.assertFalse (p.hasNext ());
		try
		{
			p.getValue ();
			Assert.fail ();
		}
		catch (IllegalStateException ex)
		{
		}
	}
}
