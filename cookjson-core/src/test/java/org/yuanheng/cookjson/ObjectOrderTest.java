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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.json.*;

import org.junit.Assert;
import org.junit.Test;

/**
 * The names of an object are in the order they were added.
 *
 * @author	Heng Yuan
 */
public class ObjectOrderTest
{
	private final static List<String> NAMES = Arrays.asList ("zebra", "apple", "mango", "id", "name");
	private final static String JSON = "{\"zebra\":0,\"apple\":1,\"mango\":2,\"id\":3,\"name\":4}";

	private static void assertOrder (JsonObject obj)
	{
		Assert.assertEquals (NAMES, new ArrayList<String> (obj.keySet ()));
	}

	@Test
	public void testBuilder ()
	{
		JsonObjectBuilder builder = new CookJsonProvider ().createObjectBuilder ();
		for (int i = 0; i < NAMES.size (); ++i)
			builder.add (NAMES.get (i), i);
		JsonObject obj = builder.build ();
		assertOrder (obj);

		StringWriter out = new StringWriter ();
		JsonWriter writer = new CookJsonProvider ().createWriter (out);
		writer.writeObject (obj);
		writer.close ();
		Assert.assertEquals (JSON, out.toString ());
	}

	@Test
	public void testReader ()
	{
		assertOrder (new CookJsonProvider ().createReader (new StringReader (JSON)).readObject ());
	}

	@Test
	public void testBson ()
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.writeStartObject ();
		for (int i = 0; i < NAMES.size (); ++i)
			g.write (NAMES.get (i), i);
		g.writeEnd ();
		g.close ();

		BsonParser p = new BsonParser (new ByteArrayInputStream (os.toByteArray ()));
		p.next ();
		assertOrder ((JsonObject) p.getValue ());
	}
}
