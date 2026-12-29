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

import java.math.BigInteger;

/**
 * The algorithm and code used here are from
 * 	Jaffer, Aubrey. "Easy Accurate Reading and Writing of Floating-Point
 * 	Numbers." arXiv preprint arXiv:1310.8121 (2013).
 *  (<a href="https://arxiv.org/pdf/1310.8121.pdf">PDF</a>)
 * <p>
 * And here is the license given from him:
 * <pre>
 * Copyright (c) Aubrey Jaffer 2014
 * Permission to copy this software, to modify it, to redistribute it,
 * to distribute modified versions, and to use it for any purpose is
 * granted, subject to the following restrictions and understandings.
 * 
 * 1.  Any copy made of this software must include this copyright notice
 * in full.
 *
 * 2.  I have made no warranty or representation that the operation of
 * this software will be error-free, and I am under no obligation to
 * provide any services, by way of maintenance, update, or otherwise.
 *
 * 3.  In conjunction with products arising from the use of this
 * material, there shall be no use of my name in any advertising,
 * promotional, or sales literature without prior written consent in
 * each case.
 * </pre>
 * <p>
 * I made minor modifications to fit my need.
 *
 * @author	Heng Yuan
 */
public class DoubleUtils
{
	private final static BigInteger[] bp5a = new BigInteger[326];

	private static final long lp5[] =
	{ 1L, 5L, 25L, 125L, 625L, 3125L, 15625L, 78125L, 390625L, 1953125L,
	  9765625L, 48828125L, 244140625L, 1220703125L, 6103515625L, 30517578125L,
	  152587890625L, 762939453125L, 3814697265625L, 19073486328125L,
	  95367431640625L, 476837158203125L, 2384185791015625L, 11920928955078125L,
	  59604644775390625L, 298023223876953125L, 1490116119384765625L,
	  7450580596923828125L };

	private final static BigInteger bp5 (int p)
	{
		BigInteger[] pa = bp5a;
		if (pa[p] != null)
			return pa[p];
		else if (p < lp5.length)
		{
			BigInteger v = BigInteger.valueOf (lp5[p]);
			pa[p] = v;
			return v;
		}
		else
		{
			// use divide-n-conquer strategy to compute the number
			int a = p >> 1;
			int b = p - a; // b has 50% chance being the same as a
			BigInteger v = bp5 (a).multiply (bp5 (b));
			pa[p] = v;
			return v;
		}
	}

	private final static double llog2 = Math.log10 (2);

	/**
	 * This function converts a double representation to a string format.
	 *
	 * @param	f
	 *			A double value.
	 * @return	A string representation of the double value f.
	 */
	public static String toString (double f)
	{
		long lbits = Double.doubleToLongBits (f);
		if (f != f)
			return "NaN";
		if (f + f == f)
			return (f == 0.0) ? "0" : ((f > 0) ? "Infinity" : "-Infinity");
		StringBuilder str = new StringBuilder (24);
		if (f < 0)
			str.append ('-');
		int ue2 = (int) (lbits >>> 52 & 0x7ff);
		int e2 = ue2 - 1023 - 52 + (ue2 == 0 ? 1 : 0);
		int point = (int) Math.ceil (e2 * llog2);
		long lmant = (lbits & ((1L << 52) - 1)) + (ue2 == 0 ? 0L : 1L << 52);
		// f is (lmant * ulp / den) * 10^point, where ulp / den is the distance
		// to the next double.
		BigInteger ulp;
		BigInteger den;
		if (e2 > 0)
		{
			ulp = BigInteger.ONE.shiftLeft (e2 - point);
			den = bp5 (point);
		}
		else
		{
			ulp = bp5 (-point);
			den = BigInteger.ONE.shiftLeft (point - e2);
		}
		BigInteger num = ulp.multiply (BigInteger.valueOf (lmant));
		boolean even = (lmant & 1L) == 0L;
		// The double below a power of 2 is only half as far away.
		boolean powerOfTwo = lmant == 1L << 52 && ue2 > 1;
		long lquo;
		for (;;)
		{
			BigInteger[] quorem = num.divideAndRemainder (den);
			lquo = quorem[0].longValue ();
			// Round to the nearest, and get twice the rounding error.
			BigInteger error = quorem[1].shiftLeft (1);
			int cmp = error.compareTo (den);
			if (cmp > 0 || (cmp == 0 && (lquo & 1L) != 0L))
			{
				++lquo;
				error = den.shiftLeft (1).subtract (error);
			}
			else if (powerOfTwo)
				error = error.shiftLeft (1);
			// The digits are read back as f if the error is less than half of
			// the distance to the next double.  A tie goes to the even one.
			cmp = error.compareTo (ulp);
			if (cmp < 0 || (cmp == 0 && even))
				break;
			// Add a digit.  Powers of 2 can need more than one.
			--point;
			if (e2 > 0)
			{
				num = num.shiftLeft (1);
				ulp = ulp.shiftLeft (1);
				den = bp5 (point);
			}
			else
			{
				num = num.multiply (BigInteger.TEN);
				ulp = ulp.multiply (BigInteger.TEN);
			}
		}
		String sman = Long.toString (lquo);
		int len = sman.length (), lent = len;
		while (sman.charAt (lent - 1) == '0')
		{
			lent--;
		}
		int exp = point + len - 1;

		if (exp >= 0 && exp < len)
		{
			// length string is longer than exp
			// so the period is in the middle of sman
			++exp; // exp is now the period location
			str.append (sman, 0, exp);
			if (lent > exp)
			{
				str.append ('.');
				str.append (sman, exp, lent);
			}
		}
		else if (exp < 0 && exp > -5)
		{
			str.append ("0.");
			str.append ("0000".substring (0, -exp - 1));
			str.append (sman, 0, lent);
		}
		else
		{
			// scientific notation

			str.append (sman, 0, 1);
			if (lent > 1)
			{
				str.append ('.');
				str.append (sman, 1, lent);
			}
			if (exp != 0)
			{
				str.append ('e');
				str.append (exp);
			}
		}
		return str.toString ();
	}
}
