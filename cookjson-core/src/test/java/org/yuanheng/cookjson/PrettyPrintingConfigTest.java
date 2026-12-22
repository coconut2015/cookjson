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

import java.io.StringWriter;
import java.util.HashMap;

import javax.json.stream.JsonGenerator;

import org.junit.Assert;
import org.junit.Test;

/**
 * The value of JsonGenerator.PRETTY_PRINTING can be anything.
 *
 * @author	Heng Yuan
 */
public class PrettyPrintingConfigTest
{
	private final static String COMPACT = "{\"a\":1}";

	private static String generate (HashMap<String, Object> config)
	{
		StringWriter out = new StringWriter ();
		JsonGenerator g = new CookJsonProvider ().createGeneratorFactory (config).createGenerator (out);
		g.writeStartObject ().write ("a", 1).writeEnd ().close ();
		return out.toString ();
	}

	private static String generate (Object value)
	{
		HashMap<String, Object> config = new HashMap<String, Object> ();
		config.put (JsonGenerator.PRETTY_PRINTING, value);
		return generate (config);
	}

	@Test
	public void testPretty ()
	{
		String pretty = generate (Boolean.TRUE);
		Assert.assertTrue (pretty.contains ("\n"));
		for (Object value : new Object[]{ "true", "TRUE", "yes", "", 1, new Object () })
			Assert.assertEquals (value.toString (), pretty, generate (value));
	}

	@Test
	public void testNotPretty ()
	{
		Assert.assertEquals (COMPACT, generate (new HashMap<String, Object> ()));
		Assert.assertEquals (COMPACT, generate (Boolean.FALSE));
		Assert.assertEquals (COMPACT, generate ("false"));
		Assert.assertEquals (COMPACT, generate ("FALSE"));
		Assert.assertEquals (COMPACT, generate ((Object) null));
	}
}
