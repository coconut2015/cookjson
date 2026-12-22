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
import java.io.StringReader;
import java.io.StringWriter;
import java.util.*;

import javax.json.stream.JsonGenerator;
import javax.json.stream.JsonParser;

import org.junit.Assert;
import org.junit.Test;

/**
 * getConfigInUse () only has the properties used by the factory.
 *
 * @author	Heng Yuan
 */
public class ConfigInUseTest
{
	private static HashMap<String, Object> getConfig (String format)
	{
		HashMap<String, Object> config = new HashMap<String, Object> ();
		config.put (CookJsonProvider.FORMAT, format);
		config.put (CookJsonProvider.COMMENT, true);
		config.put (CookJsonProvider.BINARY_FORMAT, CookJsonProvider.BINARY_FORMAT_HEX);
		config.put (CookJsonProvider.USE_DOUBLE, true);
		config.put (CookJsonProvider.ROOT_AS_ARRAY, true);
		config.put (JsonGenerator.PRETTY_PRINTING, true);
		config.put ("bogus", 1);
		return config;
	}

	private static void assertConfig (Map<String, ?> config, Map<String, ?> inUse, String... names)
	{
		Assert.assertEquals (new HashSet<String> (Arrays.asList (names)), inUse.keySet ());
		for (String name : names)
			Assert.assertEquals (config.get (name), inUse.get (name));
		try
		{
			inUse.clear ();
			Assert.fail ();
		}
		catch (UnsupportedOperationException ex)
		{
		}
	}

	@Test
	public void testJson ()
	{
		CookJsonProvider p = new CookJsonProvider ();
		HashMap<String, Object> config = getConfig (CookJsonProvider.FORMAT_JSON);
		String[] parser = { CookJsonProvider.FORMAT, CookJsonProvider.COMMENT };
		String[] generator = { CookJsonProvider.FORMAT, CookJsonProvider.BINARY_FORMAT, JsonGenerator.PRETTY_PRINTING };
		assertConfig (config, p.createParserFactory (config).getConfigInUse (), parser);
		assertConfig (config, p.createReaderFactory (config).getConfigInUse (), parser);
		assertConfig (config, p.createGeneratorFactory (config).getConfigInUse (), generator);
		assertConfig (config, p.createWriterFactory (config).getConfigInUse (), generator);
	}

	@Test
	public void testBson ()
	{
		CookJsonProvider p = new CookJsonProvider ();
		HashMap<String, Object> config = getConfig (CookJsonProvider.FORMAT_BSON);
		String[] parser = { CookJsonProvider.FORMAT, CookJsonProvider.ROOT_AS_ARRAY, CookJsonProvider.BINARY_FORMAT };
		String[] generator = { CookJsonProvider.FORMAT, CookJsonProvider.USE_DOUBLE };
		assertConfig (config, p.createParserFactory (config).getConfigInUse (), parser);
		assertConfig (config, p.createReaderFactory (config).getConfigInUse (), parser);
		assertConfig (config, p.createGeneratorFactory (config).getConfigInUse (), generator);
		assertConfig (config, p.createWriterFactory (config).getConfigInUse (), generator);
	}

	@Test
	public void testBuilder ()
	{
		Assert.assertTrue (new CookJsonProvider ().createBuilderFactory (getConfig (CookJsonProvider.FORMAT_JSON)).getConfigInUse ().isEmpty ());
	}

	/**
	 * The properties are still used.
	 */
	@Test
	public void testUsed ()
	{
		CookJsonProvider provider = new CookJsonProvider ();
		HashMap<String, Object> config = getConfig (CookJsonProvider.FORMAT_JSON);
		JsonParser p = provider.createParserFactory (config).createParser (new StringReader ("/* comment */[]"));
		Assert.assertEquals (JsonParser.Event.START_ARRAY, p.next ());

		StringWriter out = new StringWriter ();
		CookJsonGenerator g = (CookJsonGenerator) provider.createGeneratorFactory (config).createGenerator (out);
		g.writeStartArray ();
		g.write (new byte[]{ 10 });
		g.writeEnd ();
		g.close ();
		Assert.assertEquals ("[\n\t\"0a\"\n]", out.toString ());

		config = getConfig (CookJsonProvider.FORMAT_BSON);
		p = provider.createParserFactory (config).createParser (new ByteArrayInputStream (new byte[]{ 5, 0, 0, 0, 0 }));
		Assert.assertEquals (JsonParser.Event.START_ARRAY, p.next ());
	}
}
