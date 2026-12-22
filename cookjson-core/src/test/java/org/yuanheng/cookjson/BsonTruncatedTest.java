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

import javax.json.stream.JsonParsingException;

import org.junit.Assert;
import org.junit.Test;

/**
 * BSON data that ends too early is a parsing error, wherever it ends.
 *
 * @author	Heng Yuan
 */
public class BsonTruncatedTest
{
	private static void parse (byte[] bytes, int length)
	{
		BsonParser p = new BsonParser (new ByteArrayInputStream (bytes, 0, length));
		while (p.hasNext ())
			p.next ();
	}

	@Test
	public void testTruncated ()
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.writeStartObject ();
		g.write ("int", 1).write ("long", 1L).write ("double", 1.5).write ("boolean", true).writeNull ("null");
		g.write ("string", "hello");
		g.write ("binary", new byte[]{ 1, 2, 3 });
		g.writeStartArray ("array").write (1).writeEnd ();
		g.writeEnd ().close ();
		byte[] bytes = os.toByteArray ();

		parse (bytes, bytes.length);
		for (int i = 0; i < bytes.length; ++i)
		{
			try
			{
				parse (bytes, i);
				Assert.fail ("no error at " + i);
			}
			catch (RuntimeException ex)
			{
				Assert.assertEquals ("length " + i, JsonParsingException.class, ex.getClass ());
				Assert.assertTrue (ex.getMessage (), ex.getMessage ().contains ("unexpected eof"));
				long offset = ((JsonParsingException) ex).getLocation ().getStreamOffset ();
				Assert.assertTrue ("offset " + offset, offset >= 0 && offset <= i);
			}
		}
	}
}
