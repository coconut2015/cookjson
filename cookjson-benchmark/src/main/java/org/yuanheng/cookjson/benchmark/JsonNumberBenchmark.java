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
package org.yuanheng.cookjson.benchmark;

import java.io.*;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import javax.json.spi.JsonProvider;
import javax.json.stream.JsonParser;
import javax.json.stream.JsonParser.Event;

import org.glassfish.json.JsonProviderImpl;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.yuanheng.cookjson.CookJsonProvider;
import org.yuanheng.cookjson.value.CookJsonDouble;

/**
 * This test compares the performance of getting numbers from the parsers, and
 * measures the conversions of double values.
 *
 * @author	Heng Yuan
 */
@OutputTimeUnit (TimeUnit.MICROSECONDS)
@State (value = Scope.Benchmark)
@Fork (value = 3)
@Warmup (iterations = 5)
@BenchmarkMode (Mode.AverageTime)
@Measurement (iterations = 10)
public class JsonNumberBenchmark
{
	private final static int DOUBLE_COUNT = 1000;

	private final JsonProvider m_cookJson = new CookJsonProvider ();
	private final JsonProvider m_glassFish = new JsonProviderImpl ();

	private byte[] m_bytes;
	private double[] m_doubles;

	@Setup
	public void setup () throws IOException
	{
		File file = new File ("../tests/data/number.json".replace ('/', File.separatorChar));
		m_bytes = new byte[(int) file.length ()];
		DataInputStream is = new DataInputStream (new FileInputStream (file));
		is.readFully (m_bytes);
		is.close ();

		m_doubles = new double[DOUBLE_COUNT];
		for (int i = 0; i < DOUBLE_COUNT; ++i)
			m_doubles[i] = i * 1.37 + 0.001;
	}

	private void getInt (JsonProvider provider, Blackhole bh)
	{
		JsonParser p = provider.createParser (new ByteArrayInputStream (m_bytes));
		while (p.hasNext ())
		{
			if (p.next () == Event.VALUE_NUMBER)
				bh.consume (p.getInt ());
		}
		p.close ();
	}

	private void getBigDecimal (JsonProvider provider, Blackhole bh)
	{
		JsonParser p = provider.createParser (new ByteArrayInputStream (m_bytes));
		while (p.hasNext ())
		{
			if (p.next () == Event.VALUE_NUMBER)
				bh.consume (p.getBigDecimal ());
		}
		p.close ();
	}

	@Benchmark
	public void testGetIntCookJson (Blackhole bh)
	{
		getInt (m_cookJson, bh);
	}

	@Benchmark
	public void testGetIntGlassFish (Blackhole bh)
	{
		getInt (m_glassFish, bh);
	}

	@Benchmark
	public void testGetBigDecimalCookJson (Blackhole bh)
	{
		getBigDecimal (m_cookJson, bh);
	}

	@Benchmark
	public void testGetBigDecimalGlassFish (Blackhole bh)
	{
		getBigDecimal (m_glassFish, bh);
	}

	@Benchmark
	public void testDoubleToBigDecimal (Blackhole bh)
	{
		for (double d : m_doubles)
		{
			BigDecimal decimal = new CookJsonDouble (d).bigDecimalValue ();
			bh.consume (decimal);
		}
	}

	@Benchmark
	public void testDoubleToString (Blackhole bh)
	{
		for (double d : m_doubles)
			bh.consume (new CookJsonDouble (d).toString ());
	}
}
