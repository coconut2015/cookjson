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

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.json.spi.JsonProvider;
import javax.json.stream.JsonParser;
import javax.json.stream.JsonParser.Event;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.CookJsonInt;
import org.yuanheng.cookjson.value.CookJsonObject;

/**
 * JsonStructureParser gives the names in the order of the object, which is the
 * order they were added or read.
 *
 * @author	Heng Yuan
 */
public class StructureParserOrderTest
{
	private final static String[] NAMES = { "zebra", "b", "10", "apple", "9", "a", "Zoo", "m" };

	/** the names in the outer object, each followed by the names in its value */
	private static List<String> getExpected ()
	{
		List<String> list = new ArrayList<String> ();
		for (String name : NAMES)
		{
			list.add (name);
			list.addAll (Arrays.asList (NAMES));
		}
		return list;
	}

	private static void check (JsonParser p)
	{
		List<String> list = new ArrayList<String> ();
		while (p.hasNext ())
		{
			if (p.next () == Event.KEY_NAME)
				list.add (p.getString ());
		}
		p.close ();
		Assert.assertEquals (getExpected (), list);
	}

	private static void check (JsonObject object)
	{
		check (new JsonStructureParser (object));
		check (new CookJsonProvider ().createParserFactory (new HashMap<String, Object> ()).createParser (object));
	}

	private static String getJson (boolean nested)
	{
		StringBuilder buf = new StringBuilder ();
		for (String name : NAMES)
		{
			buf.append (buf.length () == 0 ? '{' : ',');
			buf.append ('"').append (name).append ("\":").append (nested ? getJson (false) : "1");
		}
		return buf.append ('}').toString ();
	}

	/**
	 * The test is only useful if a HashMap has another order.
	 */
	@Test
	public void testNames ()
	{
		List<String> names = Arrays.asList (NAMES);
		Assert.assertFalse (names.equals (new ArrayList<String> (new HashSet<String> (names))));
	}

	@Test
	public void testReader ()
	{
		check (new CookJsonProvider ().createReader (new StringReader (getJson (true))).readObject ());
	}

	@Test
	public void testBuilder ()
	{
		JsonProvider provider = new CookJsonProvider ();
		JsonObjectBuilder builder = provider.createObjectBuilder ();
		for (String name : NAMES)
		{
			JsonObjectBuilder child = provider.createObjectBuilder ();
			for (String childName : NAMES)
				child.add (childName, 1);
			builder.add (name, child);
		}
		check (builder.build ());
	}

	@Test
	public void testCookJsonObject ()
	{
		CookJsonObject object = new CookJsonObject ();
		for (String name : NAMES)
		{
			CookJsonObject child = new CookJsonObject ();
			for (String childName : NAMES)
				child.put (childName, new CookJsonInt (1));
			object.put (name, child);
		}
		check (object);
	}

	@Test
	public void testGlassFish ()
	{
		JsonProvider provider = new org.glassfish.json.JsonProviderImpl ();
		check (provider.createReader (new StringReader (getJson (true))).readObject ());
	}
}
