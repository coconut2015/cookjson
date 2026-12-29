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
package org.yuanheng.cookjson.value;

import java.math.BigDecimal;
import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

/**
 * The text and the BigDecimal of a double are the same number.
 *
 * @author	Heng Yuan
 */
public class DoubleDecimalTest
{
	private static void assertSame (double value)
	{
		CookJsonDouble number = new CookJsonDouble (value);
		String text = number.toString ();
		Assert.assertEquals (text, 0, new BigDecimal (text).compareTo (number.bigDecimalValue ()));
		Assert.assertEquals (text, value, number.bigDecimalValue ().doubleValue (), 0);
	}

	@Test
	public void testValues ()
	{
		double[] values = { 0, 1, 100, 0.1, 1e23, 2e23, 1e16, 9223372036854774784.0, Double.MIN_VALUE, Double.MIN_NORMAL, Double.MAX_VALUE };
		for (double value : values)
		{
			assertSame (value);
			assertSame (-value);
		}
		Random random = new Random (1);
		for (int i = 0; i < 20000; ++i)
		{
			double value = Double.longBitsToDouble (random.nextLong ());
			if (!Double.isNaN (value) && !Double.isInfinite (value))
				assertSame (value);
		}
	}

	/**
	 * Numbers with 1 to 17 digits, including subnormals, and powers of 2.
	 */
	@Test
	public void testDigits ()
	{
		Random random = new Random (2);
		for (int digits = 1; digits <= 17; ++digits)
		{
			for (int i = 0; i < 1000; ++i)
			{
				StringBuilder buf = new StringBuilder ();
				buf.append (1 + random.nextInt (9));
				for (int j = 1; j < digits; ++j)
					buf.append (random.nextInt (10));
				buf.append ('e').append (random.nextInt (615) - 323 - digits);
				double value = Double.parseDouble (buf.toString ());
				if (!Double.isInfinite (value))
					assertSame (value);
			}
		}
		for (int i = Double.MIN_EXPONENT - 52; i <= Double.MAX_EXPONENT; ++i)
			assertSame (Math.scalb (1.0, i));
	}

	@Test
	public void testBigInteger ()
	{
		Assert.assertEquals ("100000000000000000000000", new CookJsonDouble (1e23).bigIntegerValueExact ().toString ());
	}

	/**
	 * The scale is still the one from BigDecimal.valueOf (double), since it
	 * matters for equals ().
	 */
	@Test
	public void testScale ()
	{
		Assert.assertEquals (new BigDecimal ("1.0"), new CookJsonDouble (1).bigDecimalValue ());
		Assert.assertFalse (new CookJsonDouble (1).equals (new CookJsonInt (1)));
	}
}
