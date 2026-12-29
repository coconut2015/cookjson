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

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author	Heng Yuan
 */
public class DoubleUtilsTest
{
	@Test
	public void test ()
	{
		Assert.assertEquals (Double.toString (Double.NaN), DoubleUtils.toString (Double.NaN));
		Assert.assertEquals (Double.toString (Double.POSITIVE_INFINITY), DoubleUtils.toString (Double.POSITIVE_INFINITY));
		Assert.assertEquals (Double.toString (Double.NEGATIVE_INFINITY), DoubleUtils.toString (Double.NEGATIVE_INFINITY));
		Assert.assertEquals ("0", DoubleUtils.toString (0.0));
		Assert.assertEquals ("1", DoubleUtils.toString (1.0));
		Assert.assertEquals ("12", DoubleUtils.toString (12.0));
		Assert.assertEquals ("1234", DoubleUtils.toString (1234.0));
		Assert.assertEquals ("1234.1234", DoubleUtils.toString (1234.1234));
		Assert.assertEquals ("0.1234", DoubleUtils.toString (0.1234));
		Assert.assertEquals ("0.01234", DoubleUtils.toString (0.01234));
		Assert.assertEquals ("0.001234", DoubleUtils.toString (0.001234));
		Assert.assertEquals ("0.0001234", DoubleUtils.toString (0.0001234));
		Assert.assertEquals ("1.234e-5", DoubleUtils.toString (0.00001234));
		Assert.assertEquals ("1.1234", DoubleUtils.toString (1.1234));
		Assert.assertEquals ("5e-100", DoubleUtils.toString (5e-100));
		Assert.assertEquals ("5e100", DoubleUtils.toString (5e100));
		Assert.assertEquals ("12345678980123456", DoubleUtils.toString (12345678980123456L));
		Assert.assertEquals ("1.2345678980123456e17", DoubleUtils.toString (123456789801234567L));
		Assert.assertEquals ("-1", DoubleUtils.toString (-1.0));
		Assert.assertEquals ("-12", DoubleUtils.toString (-12.0));
		Assert.assertEquals ("-1234", DoubleUtils.toString (-1234.0));
		Assert.assertEquals ("-1234.1234", DoubleUtils.toString (-1234.1234));
		Assert.assertEquals ("-0.1234", DoubleUtils.toString (-0.1234));
		Assert.assertEquals ("-0.01234", DoubleUtils.toString (-0.01234));
		Assert.assertEquals ("-0.001234", DoubleUtils.toString (-0.001234));
		Assert.assertEquals ("-0.0001234", DoubleUtils.toString (-0.0001234));
		Assert.assertEquals ("-1.1234", DoubleUtils.toString (-1.1234));
		Assert.assertEquals ("-5e-100", DoubleUtils.toString (-5e-100));
		Assert.assertEquals ("-5e100", DoubleUtils.toString (-5e100));
		Assert.assertEquals ("-12345678980123456", DoubleUtils.toString (-12345678980123456L));
		Assert.assertEquals ("-1.2345678980123456e17", DoubleUtils.toString (-123456789801234567L));
		Assert.assertEquals (Integer.toString (Integer.MIN_VALUE), DoubleUtils.toString (Integer.MIN_VALUE));
		Assert.assertEquals (Integer.toString (Integer.MAX_VALUE), DoubleUtils.toString (Integer.MAX_VALUE));
		Assert.assertEquals ("1.7976931348623157e308", DoubleUtils.toString (Double.MAX_VALUE));
		Assert.assertEquals ("2.2250738585072014e-308", DoubleUtils.toString (Double.MIN_NORMAL));
		Assert.assertEquals ("-1.7976931348623157e308", DoubleUtils.toString (-Double.MAX_VALUE));
		Assert.assertEquals ("-2.2250738585072014e-308", DoubleUtils.toString (-Double.MIN_NORMAL));
		// it should be noted that 5e-324 is the same as 4.9e-324 in binary
		// representation
		Assert.assertEquals ("5e-324", DoubleUtils.toString (Double.MIN_VALUE));
	}

	/**
	 * Some powers of 2 need two more digits than the first estimate.
	 */
	@Test
	public void testPowersOfTwo ()
	{
		Assert.assertEquals ("5.9604644775390625e-8", DoubleUtils.toString (Math.scalb (1.0, -24)));
		Assert.assertEquals ("6.1897001964269014e26", DoubleUtils.toString (Math.scalb (1.0, 89)));
		Assert.assertEquals ("-5.9604644775390625e-8", DoubleUtils.toString (-Math.scalb (1.0, -24)));
	}

	/**
	 * Subnormal numbers have fewer bits, and must be rounded to them once.
	 */
	@Test
	public void testSubnormal ()
	{
		Assert.assertEquals ("1.1125369292536007e-308", DoubleUtils.toString (Math.scalb (1.0, -1023)));
		Assert.assertEquals ("1.5463105755125994e-308", DoubleUtils.toString (1.5463105755125994e-308));
		Assert.assertEquals ("-1.5463105755125994e-308", DoubleUtils.toString (-1.5463105755125994e-308));
	}

	/**
	 * Values where the digits, or the distance to the next double, are exactly
	 * half way.
	 */
	@Test
	public void testRounding ()
	{
		// the shorter digits are half way to the next double, and are read
		// back as the even one
		Assert.assertEquals ("3.689348814741888e19", DoubleUtils.toString (3.689348814741888e19));
		Assert.assertEquals ("1.844674407385216e19", DoubleUtils.toString (1.844674407385216e19));
		// this one is odd, so it needs all the digits
		Assert.assertEquals ("3.6893488147418878e19", DoubleUtils.toString (3.6893488147418878e19));
		// the last digit is half way, and is rounded to the even one
		Assert.assertEquals ("1.7881393432617188e-7", DoubleUtils.toString (1.7881393432617188e-7));
		Assert.assertEquals ("2.9802322387695312e-8", DoubleUtils.toString (2.9802322387695312e-8));
		// powers of 2 where the digits are rounded up
		Assert.assertEquals ("1.188182228934475e-212", DoubleUtils.toString (Math.scalb (1.0, -704)));
		Assert.assertEquals ("1.262177448353619e-29", DoubleUtils.toString (Math.scalb (1.0, -96)));
	}

	private static void assertRoundTrip (double value)
	{
		String str = DoubleUtils.toString (value);
		Assert.assertEquals (str, value, Double.parseDouble (str), 0);
	}

	/**
	 * The string of a double is parsed back to the same double.
	 */
	@Test
	public void testRoundTrip ()
	{
		// all the powers of 2, and the values next to them
		for (long e = 0; e < 2047; ++e)
		{
			long bits = e << 52;
			assertRoundTrip (Double.longBitsToDouble (bits));
			assertRoundTrip (Double.longBitsToDouble (bits + 1));
			if (bits > 0)
				assertRoundTrip (Double.longBitsToDouble (bits - 1));
		}
		Random random = new Random (1);
		for (int i = 0; i < 100000; ++i)
		{
			// subnormal values
			assertRoundTrip (Double.longBitsToDouble (random.nextLong () >>> 12));
			double value = Double.longBitsToDouble (random.nextLong ());
			if (!Double.isNaN (value) && !Double.isInfinite (value))
				assertRoundTrip (value);
		}
	}
}
