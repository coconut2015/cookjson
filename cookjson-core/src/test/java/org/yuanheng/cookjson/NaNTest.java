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

import javax.json.stream.JsonGenerator;

import org.junit.Test;
import org.junit.Assert;
import org.yuanheng.cookjson.value.CookJsonDouble;

/**
 * JSON has no representation for NaN and infinity.
 *
 * @author	Heng Yuan
 */
public class NaNTest
{
	@Test
	public void testNaN ()
	{
		double[] values = { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };
		for (double value : values)
		{
			JsonGenerator[] generators = { new TextJsonGenerator (new StringWriter ()), new PrettyTextJsonGenerator (new StringWriter ()) };
			for (JsonGenerator g : generators)
			{
				g.writeStartArray ();
				for (int i = 0; i < 2; ++i)
				{
					try
					{
						if (i == 0)
							g.write (value);
						else
							g.write (new CookJsonDouble (value));
						Assert.fail ();
					}
					catch (NumberFormatException ex)
					{
					}
				}
			}
		}
	}

	/**
	 * A rejected value leaves the output unchanged.
	 */
	@Test
	public void testOutputAfterNaN ()
	{
		for (int i = 0; i < 2; ++i)
		{
			StringWriter[] outs = { new StringWriter (), new StringWriter () };
			JsonGenerator[] generators = { new TextJsonGenerator (outs[0]), new PrettyTextJsonGenerator (outs[1]) };
			for (int j = 0; j < generators.length; ++j)
			{
				JsonGenerator g = generators[j];
				try
				{
					if (i == 0)
					{
						g.writeStartArray ();
						g.write (new CookJsonDouble (Double.NaN));
					}
					else
					{
						g.writeStartObject ();
						g.write ("a", new CookJsonDouble (Double.NaN));
					}
					Assert.fail ();
				}
				catch (NumberFormatException ex)
				{
				}
				if (i == 0)
					g.write (1);
				g.writeEnd ();
				g.close ();
				String str = outs[j].toString ().replaceAll ("\\s", "");
				Assert.assertEquals (i == 0 ? "[1]" : "{}", str);
			}
		}
	}
}
