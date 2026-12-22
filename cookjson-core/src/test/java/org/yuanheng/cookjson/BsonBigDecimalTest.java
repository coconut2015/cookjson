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

/**
 * BsonParser.getBigDecimal () is the same as new BigDecimal (getString ()).
 *
 * @author	Heng Yuan
 */
public class BsonBigDecimalTest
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

	private static void assertValue (String expected, double value)
	{
		BsonParser p = getParser (value);
		Assert.assertEquals (new BigDecimal (expected), p.getBigDecimal ());
		Assert.assertEquals (new BigDecimal (p.getString ()), p.getBigDecimal ());
	}

	@Test
	public void testDouble ()
	{
		assertValue ("0.1", 0.1);
		assertValue ("-1.1", -1.1);
		assertValue ("0.5", 0.5);
		for (double value : new double[]{ 0, 1, 1e100, 1e-100, Double.MAX_VALUE, Double.MIN_VALUE, 1.0 / 3 })
		{
			BsonParser p = getParser (value);
			Assert.assertEquals (new BigDecimal (p.getString ()), p.getBigDecimal ());
			Assert.assertEquals (value, p.getBigDecimal ().doubleValue (), 0);
		}
	}
}
