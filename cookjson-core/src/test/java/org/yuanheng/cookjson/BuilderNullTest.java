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

import javax.json.*;

import org.junit.Assert;
import org.junit.Test;

/**
 * Builders do not accept null names and values.
 *
 * @author	Heng Yuan
 */
public class BuilderNullTest
{
	@Test
	public void testArray ()
	{
		CookJsonProvider provider = new CookJsonProvider ();
		JsonArrayBuilder b = provider.createArrayBuilder ();
		for (int i = 0; i < 6; ++i)
		{
			try
			{
				switch (i)
				{
					case 0: b.add ((JsonValue) null); break;
					case 1: b.add ((String) null); break;
					case 2: b.add ((BigDecimal) null); break;
					case 3: b.add ((BigInteger) null); break;
					case 4: b.add ((JsonObjectBuilder) null); break;
					case 5: b.add ((JsonArrayBuilder) null); break;
				}
				Assert.fail ("array " + i);
			}
			catch (NullPointerException ex)
			{
			}
		}
		// nothing was added, and the JSON null still can be.
		Assert.assertEquals ("[null, null]", b.addNull ().add (JsonValue.NULL).build ().toString ());
	}

	@Test
	public void testObjectValue ()
	{
		JsonObjectBuilder b = new CookJsonProvider ().createObjectBuilder ();
		for (int i = 0; i < 6; ++i)
		{
			try
			{
				switch (i)
				{
					case 0: b.add ("a", (JsonValue) null); break;
					case 1: b.add ("a", (String) null); break;
					case 2: b.add ("a", (BigDecimal) null); break;
					case 3: b.add ("a", (BigInteger) null); break;
					case 4: b.add ("a", (JsonObjectBuilder) null); break;
					case 5: b.add ("a", (JsonArrayBuilder) null); break;
				}
				Assert.fail ("object " + i);
			}
			catch (NullPointerException ex)
			{
			}
		}
		Assert.assertEquals ("{\"b\": null}", b.addNull ("b").build ().toString ());
	}

	@Test
	public void testObjectName ()
	{
		CookJsonProvider provider = new CookJsonProvider ();
		JsonObjectBuilder b = provider.createObjectBuilder ();
		JsonArrayBuilder array = provider.createArrayBuilder ().add (1);
		JsonObjectBuilder object = provider.createObjectBuilder ().add ("a", 1);
		for (int i = 0; i < 11; ++i)
		{
			try
			{
				switch (i)
				{
					case 0: b.add (null, JsonValue.TRUE); break;
					case 1: b.add (null, "a"); break;
					case 2: b.add (null, BigDecimal.ONE); break;
					case 3: b.add (null, BigInteger.ONE); break;
					case 4: b.add (null, 1); break;
					case 5: b.add (null, 1L); break;
					case 6: b.add (null, 1.0); break;
					case 7: b.add (null, true); break;
					case 8: b.addNull (null); break;
					case 9: b.add (null, object); break;
					case 10: b.add (null, array); break;
				}
				Assert.fail ("name " + i);
			}
			catch (NullPointerException ex)
			{
			}
		}
		Assert.assertEquals (0, b.build ().size ());
		// the builders that could not be added are not emptied.
		Assert.assertEquals (1, array.build ().size ());
		Assert.assertEquals (1, object.build ().size ());
	}
}
