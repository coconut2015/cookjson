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

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.CookJsonInt;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.ParseContext;

/**
 * A document parsed for JsonPath can be edited, including nested values.
 *
 * @author	Heng Yuan
 */
public class JsonPathMutableTest
{
	@Test
	public void testEdit () throws Exception
	{
		String json = "{\"a\":[1,2,3]}";
		ParseContext context = JsonPath.using (Configuration.builder ().jsonProvider (new JsonPathProvider ()).build ());
		Assert.assertEquals ("{\"a\":[1,5]}", context.parse (json).set ("$.a[1]", new CookJsonInt (5)).delete ("$.a[2]").jsonString ());
		Assert.assertEquals ("{\"a\":[1,5]}", context.parse (new ByteArrayInputStream (json.getBytes ("UTF-8")), "UTF-8").set ("$.a[1]", new CookJsonInt (5)).delete ("$.a[2]").jsonString ());
	}
}
