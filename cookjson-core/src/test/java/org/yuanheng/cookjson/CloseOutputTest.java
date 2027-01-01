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

import org.junit.Assert;
import org.junit.Test;

/**
 * Closing a generator closes the output, even if the last write fails.
 *
 * @author	Heng Yuan
 */
public class CloseOutputTest
{
	private static class FullOutputStream extends OutputStream
	{
		int closed;

		@Override
		public void write (int b) throws IOException
		{
			throw new IOException ("disk full");
		}

		@Override
		public void close () throws IOException
		{
			++closed;
			throw new IOException ("close failed");
		}
	}

	private static class FullWriter extends Writer
	{
		int closed;

		@Override
		public void write (char[] buf, int offset, int length) throws IOException
		{
			throw new IOException ("disk full");
		}

		@Override
		public void flush ()
		{
		}

		@Override
		public void close () throws IOException
		{
			++closed;
			throw new IOException ("close failed");
		}
	}

	private static void closeFails (JsonGenerator g, int length)
	{
		g.writeStartArray ().write (new String (new char[length]).replace ('\0', 'a')).writeEnd ();
		try
		{
			g.close ();
			Assert.fail ();
		}
		catch (JsonGenerationException ex)
		{
			// the first error is reported.
			Assert.assertEquals ("disk full", ex.getMessage ());
		}
		// closing it again has no effect.
		g.close ();
	}

	@Test
	public void testCloseOutput ()
	{
		for (int length : new int[]{ 1, 100, 8000 })
		{
			FullOutputStream os = new FullOutputStream ();
			closeFails (new TextJsonGenerator (os), length);
			Assert.assertEquals (1, os.closed);

			os = new FullOutputStream ();
			closeFails (new PrettyTextJsonGenerator (os), length);
			Assert.assertEquals (1, os.closed);

			os = new FullOutputStream ();
			closeFails (new BsonGenerator (os), length);
			Assert.assertEquals (1, os.closed);

			FullWriter out = new FullWriter ();
			closeFails (new TextJsonGenerator (out), length);
			Assert.assertEquals (1, out.closed);
		}
	}
}
