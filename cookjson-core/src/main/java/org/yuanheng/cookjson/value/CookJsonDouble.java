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
import java.math.BigInteger;

import javax.json.JsonNumber;

import org.yuanheng.cookjson.DoubleUtils;

/**
 * @author	Heng Yuan
 */
public class CookJsonDouble implements JsonNumber
{
	/** up to 2^53, casting a double to long is the same as BigDecimal.longValue () */
	private final static double MAX_EXACT_LONG = 9007199254740992.0;

	/** numbers with up to this many digits are different doubles, except for subnormals */
	private final static int MAX_UNIQUE_DIGITS = 15;

	private final double m_value;
	private BigDecimal m_decimal;

	public CookJsonDouble (double value)
	{
		m_value = value;
	}

	@Override
	public ValueType getValueType ()
	{
		return ValueType.NUMBER;
	}

	@Override
	public boolean isIntegral ()
	{
		return false;
	}

	@Override
	public int intValue ()
	{
		// casting gives Integer.MAX_VALUE / MIN_VALUE if it is out of range,
		// rather than what BigDecimal.intValue () does.
		if (Math.abs (m_value) > Integer.MAX_VALUE && isFinite ())
			return bigDecimalValue ().intValue ();
		return (int) m_value;
	}

	@Override
	public int intValueExact ()
	{
		return bigDecimalValue ().intValueExact ();
	}

	@Override
	public long longValue ()
	{
		// see intValue ()
		if (Math.abs (m_value) > MAX_EXACT_LONG && isFinite ())
			return bigDecimalValue ().longValue ();
		return (long) m_value;
	}

	@Override
	public long longValueExact ()
	{
		return bigDecimalValue ().longValueExact ();
	}

	@Override
	public BigInteger bigIntegerValue ()
	{
		return bigDecimalValue ().toBigInteger ();
	}

	@Override
	public BigInteger bigIntegerValueExact ()
	{
		return bigDecimalValue ().toBigIntegerExact ();
	}

	@Override
	public double doubleValue ()
	{
		return m_value;
	}

	@Override
	public BigDecimal bigDecimalValue ()
	{
		if (m_decimal == null)
		{
			BigDecimal decimal = BigDecimal.valueOf (m_value);
			// Double.toString (), which valueOf uses, does not always give the
			// shortest number, such as 9.999999999999999E22 for 1e23.  Use
			// the number in toString () if they are different.  They cannot be
			// different if there are only a few digits.
			if (decimal.precision () > MAX_UNIQUE_DIGITS || Math.abs (m_value) < Double.MIN_NORMAL)
			{
				BigDecimal text = new BigDecimal (toString ());
				if (decimal.compareTo (text) != 0)
					decimal = text;
			}
			m_decimal = decimal;
		}
		return m_decimal;
	}

	private boolean isFinite ()
	{
		return !Double.isNaN (m_value) && !Double.isInfinite (m_value);
	}

	/**
	 * Compare two numbers as specified by {@link JsonNumber#equals(Object)}.
	 * NaN and infinity, which have no BigDecimal value, are only equal to
	 * themselves.
	 */
	static boolean equals (JsonNumber number, Object obj)
	{
		if (number == obj)
			return true;
		if (!(obj instanceof JsonNumber))
			return false;
		JsonNumber other = (JsonNumber) obj;
		if ((number instanceof CookJsonDouble && !((CookJsonDouble) number).isFinite ()) ||
			(other instanceof CookJsonDouble && !((CookJsonDouble) other).isFinite ()))
			return Double.compare (number.doubleValue (), other.doubleValue ()) == 0 &&
				   number.getClass () == other.getClass ();
		return number.bigDecimalValue ().equals (other.bigDecimalValue ());
	}

	@Override
	public boolean equals (Object obj)
	{
		return equals (this, obj);
	}

	@Override
	public int hashCode ()
	{
		if (!isFinite ())
			return Double.valueOf (m_value).hashCode ();
		return bigDecimalValue ().hashCode ();
	}

	@Override
	public String toString ()
	{
		return DoubleUtils.toString (m_value);
	}
}
