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
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

import javax.json.JsonException;

import org.junit.Assert;
import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.sun.management.UnixOperatingSystemMXBean;

/**
 * BsonFixLength with a file that is not valid BSON.
 *
 * @author	Heng Yuan
 */
public class BsonFixLengthInvalidTest
{
	@Rule
	public TemporaryFolder testFolder = new TemporaryFolder ();

	/**
	 * The file is closed when it cannot be parsed.
	 */
	@Test
	public void testFileClosed () throws IOException
	{
		OperatingSystemMXBean bean = ManagementFactory.getOperatingSystemMXBean ();
		Assume.assumeTrue (bean instanceof UnixOperatingSystemMXBean);
		UnixOperatingSystemMXBean os = (UnixOperatingSystemMXBean) bean;

		// the value of "a" is cut short.
		File file = testFolder.newFile ();
		FileOutputStream out = new FileOutputStream (file);
		out.write (new byte[]{ 0, 0, 0, 0, 0x10, 'a', 0, 1 });
		out.close ();

		// the first call opens other files, such as jars.
		fixFails (file);
		long before = os.getOpenFileDescriptorCount ();
		for (int i = 0; i < 100; ++i)
			fixFails (file);
		long opened = os.getOpenFileDescriptorCount () - before;
		Assert.assertTrue (opened + " files left open", opened < 50);
	}

	private static void fixFails (File file) throws IOException
	{
		try
		{
			BsonFixLength.fix (file);
		}
		catch (JsonException ex)
		{
			return;
		}
		Assert.fail ();
	}
}
