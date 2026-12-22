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

import javax.json.JsonStructure;

import org.junit.Assert;
import org.junit.Test;

/**
 * CookJsonObject.toString () gives JSON text.
 *
 * @author	Heng Yuan
 */
public class ObjectToStringTest
{
	private static JsonStructure parse (String json)
	{
		CookJsonParser p = new TextJsonParser (new StringReader (json));
		p.next ();
		return (JsonStructure) p.getValue ();
	}

	@Test
	public void testToString ()
	{
		Assert.assertEquals ("{\"a\": \"x\"}", parse ("{\"a\":\"x\"}").toString ());
		Assert.assertEquals ("[{\"a\\\"\": [\"x\", {\"b\": null}]}]", parse ("[{\"a\\\"\":[\"x\",{\"b\":null}]}]").toString ());

		// the text can be parsed back.
		String str = parse ("{\"a\\\"\":[\"x\",{\"b\":null}],\"c\":1}").toString ();
		Assert.assertEquals (str, parse (str).toString ());
	}
}
