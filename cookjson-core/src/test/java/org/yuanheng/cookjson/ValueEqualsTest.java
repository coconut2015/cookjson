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
import java.math.BigDecimal;

import javax.json.JsonStructure;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.*;

/**
 * equals () and hashCode () of the values.
 *
 * @author	Heng Yuan
 */
public class ValueEqualsTest
{
	private static JsonStructure parse (String json)
	{
		CookJsonParser p = new TextJsonParser (new StringReader (json));
		p.next ();
		return (JsonStructure) p.getValue ();
	}

	@Test
	public void testEquals ()
	{
		String json = "{\"a\":[1,1.5,\"x\",true,null,{}]}";
		Assert.assertEquals (parse (json), parse (json));
		Assert.assertEquals (parse (json).hashCode (), parse (json).hashCode ());
		Assert.assertFalse (parse (json).equals (parse (json.replace ('x', 'y'))));
	}

	@Test
	public void testNumbers ()
	{
		Assert.assertEquals (new CookJsonInt (1), new CookJsonLong (1));
		Assert.assertEquals (new CookJsonInt (1).hashCode (), new CookJsonLong (1).hashCode ());
		Assert.assertFalse (new CookJsonInt (1).equals (new CookJsonInt (2)));
		Assert.assertFalse (new CookJsonInt (1).equals ("1"));
		Assert.assertEquals (new CookJsonDouble (0.1), new CookJsonBigDecimal (new BigDecimal ("0.1")));

		CookJsonDouble nan = new CookJsonDouble (Double.NaN);
		Assert.assertEquals (nan, new CookJsonDouble (Double.NaN));
		Assert.assertEquals (nan.hashCode (), new CookJsonDouble (Double.NaN).hashCode ());
		Assert.assertFalse (nan.equals (new CookJsonInt (1)));
		Assert.assertFalse (new CookJsonInt (1).equals (nan));
	}

	@Test
	public void testBinary ()
	{
		CookJsonBinary binary = new CookJsonBinary (new byte[]{ 1, 2, 3 });
		Assert.assertEquals (binary, new CookJsonBinary (new byte[]{ 1, 2, 3 }));
		Assert.assertFalse (binary.equals (new CookJsonString (binary.getString ())));
		Assert.assertFalse (new CookJsonString (binary.getString ()).equals (binary));
	}
}
