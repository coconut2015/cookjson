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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.CookJsonInt;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;

/**
 * Editing a document using JsonPath.
 *
 * @author	Heng Yuan
 */
public class JsonPathEditTest
{
	private static DocumentContext parse (String json)
	{
		return JsonPath.using (Configuration.builder ().jsonProvider (new JsonPathProvider ()).build ()).parse (json);
	}

	private static void assertSet (String expected, Object value)
	{
		Assert.assertEquals ("{\"a\":" + expected + "}", parse ("{\"a\":0}").set ("$.a", value).jsonString ());
	}

	@Test
	public void testSet ()
	{
		assertSet ("5", 5);
		assertSet ("5", (short) 5);
		assertSet ("5", (byte) 5);
		assertSet ("9223372036854775807", Long.MAX_VALUE);
		assertSet ("1.5", 1.5);
		assertSet ("1.1", 1.1f);
		assertSet ("1.10", new BigDecimal ("1.10"));
		assertSet ("9223372036854775808", new BigInteger ("9223372036854775808"));
		assertSet ("\"x\"", "x");
		assertSet ("\"x\"", 'x');
		assertSet ("true", true);
		assertSet ("false", false);
		assertSet ("null", null);
		assertSet ("\"AQI=\"", new byte[]{ 1, 2 });
		assertSet ("[1,\"x\",[null]]", Arrays.asList (1, "x", Collections.singletonList (null)));
		assertSet ("{\"b\":[true]}", Collections.singletonMap ("b", Collections.singleton (true)));
		assertSet ("7", new CookJsonInt (7));
	}

	@Test
	public void testArray ()
	{
		Assert.assertEquals ("[1,\"x\",3]", parse ("[1,2,3]").set ("$[1]", "x").jsonString ());
		Assert.assertEquals ("{\"a\":[1,2]}", parse ("{\"a\":[1]}").add ("$.a", 2).jsonString ());
	}

	@Test
	public void testPut ()
	{
		Assert.assertEquals ("{\"a\":true}", parse ("{}").put ("$", "a", true).jsonString ());
	}

	@Test
	public void testDelete ()
	{
		Assert.assertEquals ("{\"a\":[1,3]}", parse ("{\"a\":[1,2,3],\"b\":1}").delete ("$.b").delete ("$.a[1]").jsonString ());
	}

	@Test
	public void testAllMatches ()
	{
		Assert.assertEquals ("{\"a\":[{\"b\":9},{\"b\":9}]}", parse ("{\"a\":[{\"b\":1},{\"b\":2}]}").set ("$..b", 9).jsonString ());
	}

	@Test
	public void testPathList ()
	{
		Configuration config = Configuration.builder ().jsonProvider (new JsonPathProvider ()).options (Option.AS_PATH_LIST).build ();
		Object paths = JsonPath.using (config).parse ("{\"a\":[1,2]}").read ("$.a[*]");
		Assert.assertEquals (Arrays.asList ("$['a'][0]", "$['a'][1]"), paths);
	}

	/**
	 * The result of reading a document can be put in a document, or be the
	 * document that is edited.
	 */
	@Test
	public void testResultArray ()
	{
		Object result = parse ("{\"a\":[1,2]}").read ("$.a[*]");
		Assert.assertEquals ("{\"b\":[1,2,\"x\"]}", parse ("{\"b\":null}").set ("$.b", result).add ("$.b", "x").jsonString ());
		Configuration config = Configuration.builder ().jsonProvider (new JsonPathProvider ()).build ();
		Assert.assertEquals ("[1,2,\"x\"]", JsonPath.using (config).parse (result).add ("$", "x").jsonString ());

		config = Configuration.builder ().jsonProvider (new JsonPathProvider ()).options (Option.AS_PATH_LIST).build ();
		Object paths = JsonPath.using (config).parse ("{\"a\":[1]}").read ("$.a[*]");
		Assert.assertEquals ("{\"p\":[\"$['a'][0]\"]}", parse ("{\"p\":null}").set ("$.p", paths).jsonString ());
	}

	@Test
	public void testUnsupported ()
	{
		DocumentContext doc = parse ("{\"a\":0}");
		try
		{
			doc.set ("$.a", new Date ());
			Assert.fail ();
		}
		catch (IllegalArgumentException ex)
		{
		}
		Assert.assertEquals ("{\"a\":0}", doc.jsonString ());
	}
}
