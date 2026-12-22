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

import javax.json.JsonStructure;

import org.apache.commons.codec.binary.Hex;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * BsonFixLength with nested arrays and objects.
 *
 * @author	Heng Yuan
 */
public class BsonFixLengthNestedTest
{
	@Rule
	public TemporaryFolder testFolder = new TemporaryFolder ();

	private static JsonStructure parse (String json)
	{
		CookJsonParser p = new TextJsonParser (new StringReader (json));
		p.next ();
		return (JsonStructure) p.getValue ();
	}

	private static byte[] toBson (JsonStructure value)
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.write (value);
		g.close ();
		return os.toByteArray ();
	}

	private String fixLength (String json) throws IOException
	{
		File file = testFolder.newFile ();
		FileOutputStream os = new FileOutputStream (file);
		os.write (toBson (parse (json)));
		os.close ();
		BsonFixLength.fix (file);

		byte[] content = new byte[(int) file.length ()];
		DataInputStream is = new DataInputStream (new FileInputStream (file));
		is.readFully (content);
		is.close ();
		return Hex.encodeHexString (content);
	}

	@Test
	public void testFixLengthNested () throws IOException
	{
		Assert.assertEquals ("1c0000000461001400000003" + "30000c0000001062000100000000" + "0000",
							 fixLength ("{\"a\":[{\"b\":1}]}"));
		Assert.assertEquals ("20000000046100180000000430001000000004300005000000000a3100000000",
							 fixLength ("{\"a\":[[[],null]]}"));
		// this failed with EmptyStackException
		Assert.assertEquals ("33000000046100140000000430000c000000103000010000000000046200140000000430000c00000010300001000000000000",
							 fixLength ("{\"a\":[[1]],\"b\":[[1]]}"));
	}
}
