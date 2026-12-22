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
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.CookJsonDouble;

/**
 * Reading a double as int / long is the same as BigDecimal intValue () / longValue ().
 *
 * @author	Heng Yuan
 */
public class DoubleToIntTest
{
	private static BsonParser getParser (double value)
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.writeStartArray ().write (value).writeEnd ().close ();
		BsonParser p = new BsonParser (new ByteArrayInputStream (os.toByteArray ()));
		p.setRootAsArray (true);
		p.next ();
		p.next ();
		return p;
	}

	private static void assertValue (double value)
	{
		BsonParser p = getParser (value);
		BigDecimal decimal = new BigDecimal (p.getString ());
		Assert.assertEquals (p.getString (), decimal.intValue (), p.getInt ());
		Assert.assertEquals (p.getString (), decimal.longValue (), p.getLong ());

		CookJsonDouble number = new CookJsonDouble (value);
		decimal = number.bigDecimalValue ();
		Assert.assertEquals (number.toString (), decimal.intValue (), number.intValue ());
		Assert.assertEquals (number.toString (), decimal.longValue (), number.longValue ());
	}

	@Test
	public void testDouble ()
	{
		double[] values =
		{
			0, 0.5, 0.99999999999999989, 1, 1.5, 3e9, 1e10, 1e19, 1e23, 1e100, Double.MAX_VALUE, Double.MIN_VALUE,
			Integer.MAX_VALUE, Integer.MAX_VALUE + 0.5, Integer.MAX_VALUE + 1.0,
			Integer.MAX_VALUE + 1.5, Integer.MAX_VALUE + 2.0,
			4503599627370495.5, 9007199254740991.0, 9007199254740992.0, 9007199254740994.0,
			Long.MAX_VALUE, 9223372036854774784.0, 9223372036854777856.0
		};
		for (double value : values)
		{
			assertValue (value);
			assertValue (-value);
		}
	}

	@Test
	public void testKnownValues ()
	{
		Assert.assertEquals (-1294967296, getParser (3e9).getInt ());
		Assert.assertEquals (-8446744073709551616L, getParser (1e19).getLong ());
		Assert.assertEquals (-1294967296, new CookJsonDouble (3e9).intValue ());
		Assert.assertEquals (-8446744073709551616L, new CookJsonDouble (1e19).longValue ());
	}

	/**
	 * There is no BigDecimal for these, so they are still cast.
	 */
	@Test
	public void testNotFinite ()
	{
		for (double value : new double[]{ Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY })
		{
			Assert.assertEquals ((int) value, getParser (value).getInt ());
			Assert.assertEquals ((long) value, getParser (value).getLong ());
			Assert.assertEquals ((int) value, new CookJsonDouble (value).intValue ());
			Assert.assertEquals ((long) value, new CookJsonDouble (value).longValue ());
		}
	}
}
