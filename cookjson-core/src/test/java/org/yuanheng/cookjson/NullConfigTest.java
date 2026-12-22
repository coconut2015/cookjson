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

import javax.json.*;
import javax.json.stream.*;

import org.junit.Assert;
import org.junit.Test;

/**
 * A null factory configuration is the same as an empty one.
 *
 * @author	Heng Yuan
 */
public class NullConfigTest
{
	private final CookJsonProvider m_provider = new CookJsonProvider ();

	@Test
	public void testParser ()
	{
		JsonParserFactory f = m_provider.createParserFactory (null);
		Assert.assertEquals (JsonParser.Event.START_ARRAY, f.createParser (new StringReader ("[]")).next ());
		Assert.assertTrue (f.getConfigInUse ().isEmpty ());
	}

	@Test
	public void testReader ()
	{
		JsonReaderFactory f = m_provider.createReaderFactory (null);
		Assert.assertEquals (0, f.createReader (new StringReader ("[]")).readArray ().size ());
		Assert.assertTrue (f.getConfigInUse ().isEmpty ());
	}

	@Test
	public void testGenerator ()
	{
		JsonGeneratorFactory f = m_provider.createGeneratorFactory (null);
		StringWriter out = new StringWriter ();
		f.createGenerator (out).writeStartArray ().writeEnd ().close ();
		Assert.assertEquals ("[]", out.toString ());
		Assert.assertTrue (f.getConfigInUse ().isEmpty ());
	}

	@Test
	public void testWriter ()
	{
		JsonWriterFactory f = m_provider.createWriterFactory (null);
		StringWriter out = new StringWriter ();
		JsonWriter writer = f.createWriter (out);
		writer.writeArray (m_provider.createArrayBuilder ().build ());
		writer.close ();
		Assert.assertEquals ("[]", out.toString ());
		Assert.assertTrue (f.getConfigInUse ().isEmpty ());
	}

	@Test
	public void testBuilder ()
	{
		JsonBuilderFactory f = m_provider.createBuilderFactory (null);
		Assert.assertEquals (0, f.createArrayBuilder ().build ().size ());
		Assert.assertTrue (f.getConfigInUse ().isEmpty ());
	}
}
