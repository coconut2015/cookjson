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
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.json.*;
import javax.json.spi.JsonProvider;
import javax.json.stream.JsonGenerator;

import org.glassfish.json.JsonProviderImpl;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.yuanheng.cookjson.BsonGenerator;
import org.yuanheng.cookjson.CookJsonProvider;
import org.yuanheng.cookjson.JsonStructureParser;

/**
 * This test compares the performance of reading, walking through, building and
 * writing JsonValue's.
 *
 * @author	Heng Yuan
 */
@OutputTimeUnit (TimeUnit.MICROSECONDS)
@State (value = Scope.Benchmark)
@Fork (value = 3)
@Warmup (iterations = 5)
@BenchmarkMode (Mode.AverageTime)
@Measurement (iterations = 10)
public class JsonValueBenchmark
{
	private final static int BUILD_COUNT = 1000;

	private final JsonProvider m_cookJson = new CookJsonProvider ();
	private final JsonProvider m_glassFish = new JsonProviderImpl ();

	private byte[] m_bytes;

	/**
	 * The values are in their own states, so that a benchmark only has the values
	 * it needs in memory, and only runs the code of one provider.
	 */
	@State (value = Scope.Benchmark)
	public static class CookJsonValue
	{
		JsonStructure value;

		@Setup
		public void setup (JsonValueBenchmark benchmark)
		{
			value = read (benchmark.m_cookJson, benchmark.m_bytes);
		}
	}

	@State (value = Scope.Benchmark)
	public static class GlassFishValue
	{
		JsonStructure value;

		@Setup
		public void setup (JsonValueBenchmark benchmark)
		{
			value = read (benchmark.m_glassFish, benchmark.m_bytes);
		}
	}

	@Setup
	public void setup () throws IOException
	{
		File file = new File ("../tests/data/large.json".replace ('/', File.separatorChar));
		m_bytes = new byte[(int) file.length ()];
		DataInputStream is = new DataInputStream (new FileInputStream (file));
		is.readFully (m_bytes);
		is.close ();
	}

	private static JsonStructure read (JsonProvider provider, byte[] bytes)
	{
		JsonReader reader = provider.createReader (new ByteArrayInputStream (bytes));
		JsonStructure value = reader.read ();
		reader.close ();
		return value;
	}

	private void iterate (JsonValue value, Blackhole bh)
	{
		switch (value.getValueType ())
		{
			case ARRAY:
				for (JsonValue v : (JsonArray) value)
					iterate (v, bh);
				break;
			case OBJECT:
				for (Map.Entry<String, JsonValue> entry : ((JsonObject) value).entrySet ())
				{
					bh.consume (entry.getKey ());
					iterate (entry.getValue (), bh);
				}
				break;
			default:
				bh.consume (value);
				break;
		}
	}

	private void get (JsonStructure value, Blackhole bh)
	{
		JsonArray array = (JsonArray) value;
		int size = array.size ();
		for (int i = 0; i < size; ++i)
		{
			JsonObject object = array.getJsonObject (i);
			bh.consume (object.getBoolean ("true"));
			bh.consume (object.getInt ("int"));
			bh.consume (object.getJsonNumber ("long").longValue ());
			bh.consume (object.getJsonNumber ("double").doubleValue ());
			bh.consume (object.isNull ("null"));
		}
	}

	private JsonArray build (JsonProvider provider)
	{
		JsonArrayBuilder array = provider.createArrayBuilder ();
		for (int i = 0; i < BUILD_COUNT; ++i)
		{
			array.add (provider.createObjectBuilder ()
				.addNull ("null")
				.add ("true", true)
				.add ("int", i)
				.add ("double", i + 0.5)
				.add ("string", "The quick brown fox")
				.add ("array", provider.createArrayBuilder ().add (1).add (2).add (3)));
		}
		return array.build ();
	}

	private String write (JsonProvider provider, JsonStructure value)
	{
		StringWriter out = new StringWriter ();
		JsonWriter writer = provider.createWriter (out);
		writer.write (value);
		writer.close ();
		return out.toString ();
	}

	@Benchmark
	public JsonStructure testReadCookJson ()
	{
		return read (m_cookJson, m_bytes);
	}

	@Benchmark
	public JsonStructure testReadGlassFish ()
	{
		return read (m_glassFish, m_bytes);
	}

	@Benchmark
	public void testIterateCookJson (CookJsonValue state, Blackhole bh)
	{
		iterate (state.value, bh);
	}

	@Benchmark
	public void testIterateGlassFish (GlassFishValue state, Blackhole bh)
	{
		iterate (state.value, bh);
	}

	@Benchmark
	public void testGetCookJson (CookJsonValue state, Blackhole bh)
	{
		get (state.value, bh);
	}

	@Benchmark
	public void testGetGlassFish (GlassFishValue state, Blackhole bh)
	{
		get (state.value, bh);
	}

	@Benchmark
	public JsonArray testBuildCookJson ()
	{
		return build (m_cookJson);
	}

	@Benchmark
	public JsonArray testBuildGlassFish ()
	{
		return build (m_glassFish);
	}

	@Benchmark
	public String testWriteCookJson (CookJsonValue state)
	{
		return write (m_cookJson, state.value);
	}

	@Benchmark
	public String testWriteGlassFish (GlassFishValue state)
	{
		return write (m_glassFish, state.value);
	}

	@Benchmark
	public byte[] testWriteBsonCookJson (CookJsonValue state)
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream ();
		JsonGenerator g = new BsonGenerator (out);
		g.write (state.value);
		g.close ();
		return out.toByteArray ();
	}

	@Benchmark
	public void testStructureParserCookJson (CookJsonValue state, Blackhole bh)
	{
		JsonStructureParser p = new JsonStructureParser (state.value);
		while (p.hasNext ())
			bh.consume (p.next ());
		p.close ();
	}
}
