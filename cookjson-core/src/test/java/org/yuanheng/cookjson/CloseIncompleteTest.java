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

import javax.json.JsonObject;
import javax.json.stream.JsonGenerationException;
import javax.json.stream.JsonGenerator;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.CookJsonObject;

/**
 * Closing a generator before the root value is complete is an error.
 *
 * @author	Heng Yuan
 */
public class CloseIncompleteTest
{
	private static class Output extends ByteArrayOutputStream
	{
		boolean closed;

		@Override
		public void close () throws IOException
		{
			closed = true;
			super.close ();
		}
	}

	private static JsonGenerator create (int type, OutputStream os)
	{
		switch (type)
		{
			case 0:
				return new TextJsonGenerator (os);
			case 1:
				return new PrettyTextJsonGenerator (os);
			default:
				return new BsonGenerator (os);
		}
	}

	private static void assertIncomplete (JsonGenerator g, Output os)
	{
		try
		{
			g.close ();
			Assert.fail ();
		}
		catch (JsonGenerationException ex)
		{
			Assert.assertEquals (ErrorMessage.incomplete, ex.getMessage ());
		}
		// the output is still closed
		Assert.assertTrue (os.closed);
		// closing it again has no effect
		g.close ();
	}

	@Test
	public void testIncomplete ()
	{
		for (int type = 0; type < 3; ++type)
		{
			Output os = new Output ();
			assertIncomplete (create (type, os), os);

			os = new Output ();
			assertIncomplete (create (type, os).writeStartObject ().write ("a", 1), os);
			Assert.assertTrue (os.size () > 0);

			os = new Output ();
			assertIncomplete (create (type, os).writeStartArray ().writeStartArray ().writeEnd (), os);
		}
	}

	@Test
	public void testComplete ()
	{
		JsonObject obj = new CookJsonObject ();
		for (int type = 0; type < 3; ++type)
		{
			Output os = new Output ();
			create (type, os).writeStartArray ().write (1).writeEnd ().close ();
			Assert.assertTrue (os.closed);

			os = new Output ();
			create (type, os).write (obj).close ();
			Assert.assertTrue (os.closed);
		}
	}
}
