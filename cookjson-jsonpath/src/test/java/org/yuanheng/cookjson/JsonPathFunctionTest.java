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

import java.util.List;

import javax.json.JsonArray;
import javax.json.JsonNumber;
import javax.json.JsonString;
import javax.json.JsonValue;

import org.junit.Assert;
import org.junit.Test;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;

/**
 * JsonPath needs the Java values of numbers for its functions and filters,
 * while the results are still JsonValue.
 *
 * @author	Heng Yuan
 */
public class JsonPathFunctionTest
{
	private final static String JSON = "{\"n\":[1,2.5,3],\"s\":[\"a\",\"$b\"],\"m\":[true,null,3000000000,7],\"o\":[{\"k\":1,\"t\":\"x\"},{\"k\":2,\"t\":\"y\"}]}";

	private static DocumentContext parse (Option... options)
	{
		return JsonPath.using (Configuration.builder ().jsonProvider (new JsonPathProvider ()).options (options).build ()).parse (JSON);
	}

	private static void assertFunction (double expected, String path)
	{
		Number number = parse ().read (path);
		Assert.assertEquals (path, expected, number.doubleValue (), 1e-12);
	}

	@Test
	public void testFunctions ()
	{
		assertFunction (6.5, "$.n.sum()");
		assertFunction (6.5 / 3, "$.n.avg()");
		assertFunction (1, "$.n.min()");
		assertFunction (3, "$.n.max()");
		Integer length = parse ().read ("$.n.length()");
		Assert.assertEquals (3, length.intValue ());
		assertFunction (3000000007.0, "$.m.sum()");
	}

	@Test
	public void testFilters ()
	{
		Assert.assertEquals ("[{\"k\": 2, \"t\": \"y\"}]", parse ().read ("$.o[?(@.k > 1)]").toString ());
		Assert.assertEquals ("[{\"k\": 1, \"t\": \"x\"}]", parse ().read ("$.o[?(@.t == 'x')]").toString ());
	}

	/**
	 * The values found by a filter are the ones in the document.
	 */
	@Test
	public void testFilterResultTypes ()
	{
		JsonArray numbers = parse ().read ("$.n[?(@ > 1)]");
		Assert.assertEquals ("[2.5, 3]", numbers.toString ());
		Assert.assertEquals (3, numbers.getInt (1));
		JsonArray strings = parse ().read ("$.s[?(@ == '$b')]");
		Assert.assertEquals (1, strings.size ());
		Assert.assertEquals ("$b", strings.getString (0));
	}

	/**
	 * Reading a path still gives JsonValue.
	 */
	@Test
	public void testResultTypes ()
	{
		Object value = parse ().read ("$.n[0]");
		Assert.assertTrue (value instanceof JsonNumber);
		value = parse ().read ("$.s[0]");
		Assert.assertTrue (value instanceof JsonString);
		value = parse ().read ("$.m[1]");
		Assert.assertSame (JsonValue.NULL, value);
		JsonArray array = parse ().read ("$.m[*]");
		Assert.assertEquals ("[true, null, 3000000000, 7]", array.toString ());
		Assert.assertEquals (7, array.getInt (3));
	}

	@Test
	public void testPathList ()
	{
		List<String> paths = parse (Option.AS_PATH_LIST).read ("$.o[*].k");
		String path = paths.get (1);
		Assert.assertEquals ("$['o'][1]['k']", path);
	}
}
