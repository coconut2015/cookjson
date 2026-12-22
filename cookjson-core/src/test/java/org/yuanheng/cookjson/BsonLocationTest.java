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

import org.apache.commons.codec.binary.Hex;
import org.junit.Assert;
import org.junit.Test;

/**
 * The location of a BsonParser exception does not change afterwards.
 *
 * @author	Heng Yuan
 */
public class BsonLocationTest
{
	private static BsonParser getParser (String hex) throws Exception
	{
		return new BsonParser (new ByteArrayInputStream (Hex.decodeHex (hex.toCharArray ())));
	}

	/**
	 * Check that the location of the exception does not change when the
	 * parser moves on.
	 */
	private static void assertFixed (BsonParser p, JsonParsingException ex, long offset)
	{
		Assert.assertEquals (offset, ex.getLocation ().getStreamOffset ());
		Assert.assertEquals (-1, ex.getLocation ().getLineNumber ());
		Assert.assertEquals (-1, ex.getLocation ().getColumnNumber ());
		// move the parser on to the next field.
		for (int i = 0; i < 3 && p.getLocation ().getStreamOffset () == offset; ++i)
		{
			try
			{
				p.next ();
			}
			catch (RuntimeException e)
			{
			}
		}
		Assert.assertTrue (p.getLocation ().getStreamOffset () != offset);
		Assert.assertEquals (offset, ex.getLocation ().getStreamOffset ());
		Assert.assertEquals (-1, ex.getLocation ().getLineNumber ());
		Assert.assertEquals (-1, ex.getLocation ().getColumnNumber ());
	}

	@Test
	public void testExceptionLocation () throws Exception
	{
		// a string whose size is past the end of the input
		BsonParser p = getParser ("00000000026100ff00000061");
		p.next ();
		p.next ();
		try
		{
			p.next ();
			Assert.fail ();
		}
		catch (JsonParsingException ex)
		{
			assertFixed (p, ex, 4);
		}
	}

	@Test
	public void testUnknownFieldLocation () throws Exception
	{
		// an array with a field of the deprecated type 0x06, then its end
		BsonParser p = getParser ("0000000006300000");
		p.setRootAsArray (true);
		p.next ();
		try
		{
			p.next ();
			Assert.fail ();
		}
		catch (JsonParsingException ex)
		{
			assertFixed (p, ex, 4);
		}
	}

	@Test
	public void testCloseLocation () throws Exception
	{
		// an input that cannot be closed
		InputStream is = new ByteArrayInputStream (Hex.decodeHex ("0000000010610001000000106200020000000000".toCharArray ()))
		{
			@Override
			public void close () throws IOException
			{
				throw new IOException ("close");
			}
		};
		BsonParser p = new BsonParser (is);
		p.next ();
		p.next ();
		long offset = p.getLocation ().getStreamOffset ();
		try
		{
			p.close ();
			Assert.fail ();
		}
		catch (JsonParsingException ex)
		{
			assertFixed (p, ex, offset);
		}
	}
}
