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

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import junitx.framework.FileAssert;

/**
 * @author	Heng Yuan
 */
public class ConvertJsonTest
{
	@Rule
	public TemporaryFolder testFolder = new TemporaryFolder ();

	@Test
	public void testHelp () throws Exception
	{
		ConvertJson.main (new String[]{ "-h" });
	}

	@Test
	public void testJson () throws IOException
	{
		// test Json input / output with pretty option

		File srcFile;
		File dstFile;

		srcFile = new File ("../tests/data/complex1_pretty.json".replace ('/', File.separatorChar));
		dstFile = testFolder.newFile ("complex1_pretty.json");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath (), "-p" });
		FileAssert.assertBinaryEquals (srcFile, dstFile);
	}

	@Test
	public void testBsonComplex () throws Exception
	{
		// test Bson input / output

		File srcFile;
		File dstFile;

		srcFile = new File ("../tests/data/complex1.bson".replace ('/', File.separatorChar));
		dstFile = testFolder.newFile ("complex1.bson");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath () });
		FileAssert.assertBinaryEquals (srcFile, dstFile);
	}

	@Test
	public void testBsonNumber () throws Exception
	{
		// test Bson input / output

		File srcFile;
		File expectFile;
		File dstFile;

		srcFile = new File ("../tests/data/number3.json".replace ('/', File.separatorChar));
		expectFile = new File ("../tests/data/number3.bson".replace ('/', File.separatorChar));
		dstFile = testFolder.newFile ("number3.bson");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath (), "-d" });
		FileAssert.assertBinaryEquals (expectFile, dstFile);
	}

	@Test
	public void testRootAsArray () throws Exception
	{
		// test Bson input with rootAsArray option

		File srcFile;
		File dstFile;
		File dstFile2;

		srcFile = new File ("../tests/data/data1.bson".replace ('/', File.separatorChar));
		dstFile = testFolder.newFile ("testroot_1.json");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath (), "-a" });

		srcFile = new File ("../tests/data/data3.json".replace ('/', File.separatorChar));
		dstFile2 = testFolder.newFile ("testroot_2.json");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile2.getPath () });
		FileAssert.assertBinaryEquals (dstFile, dstFile2);
	}

	@Test
	public void testHexadecimal () throws Exception
	{
		// test Bson input with rootAsArray option

		File srcFile;
		File expectFile;
		File dstFile;

		srcFile = new File ("../tests/data/binary.bson".replace ('/', File.separatorChar));
		dstFile = testFolder.newFile ("testbinary.json");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath (), "-a", "-x" });

		expectFile = new File ("../tests/data/binary2.json".replace ('/', File.separatorChar));
		FileAssert.assertBinaryEquals (expectFile, dstFile);
	}

	@Test
	public void testNoFix () throws Exception
	{
		File srcFile = new File ("../tests/data/complex1.json".replace ('/', File.separatorChar));
		File dstFile = testFolder.newFile ("nofix.bson");
		ConvertJson.main (new String[]{ "-f", srcFile.getPath (), "-t", dstFile.getPath (), "-n" });

		// the length of the root document is not set
		FileInputStream is = new FileInputStream (dstFile);
		byte[] length = new byte[4];
		Assert.assertEquals (4, is.read (length));
		is.close ();
		Assert.assertArrayEquals (new byte[4], length);
	}

	private static byte[] read (File file) throws IOException
	{
		byte[] content = new byte[(int) file.length ()];
		DataInputStream is = new DataInputStream (new FileInputStream (file));
		is.readFully (content);
		is.close ();
		return content;
	}

	private File write (String name, byte[] content) throws IOException
	{
		File file = testFolder.newFile (name);
		FileOutputStream os = new FileOutputStream (file);
		os.write (content);
		os.close ();
		return file;
	}

	/**
	 * The source and the target can be the same file.
	 */
	@Test
	public void testSameFile () throws Exception
	{
		byte[] expected = read (new File ("../tests/data/complex1_pretty.json".replace ('/', File.separatorChar)));
		File file = write ("same.json", read (new File ("../tests/data/complex1.json".replace ('/', File.separatorChar))));
		ConvertJson.main (new String[]{ "-f", file.getPath (), "-t", file.getPath (), "-p" });
		Assert.assertArrayEquals (expected, read (file));

		// a different path to the same file
		String path = new File (testFolder.getRoot (), "." + File.separator + "same.json").getPath ();
		ConvertJson.main (new String[]{ "-f", file.getPath (), "-t", path, "-p" });
		Assert.assertArrayEquals (expected, read (file));

		expected = read (new File ("../tests/data/complex1.bson".replace ('/', File.separatorChar)));
		file = write ("same.bson", expected);
		ConvertJson.main (new String[]{ "-f", file.getPath (), "-t", file.getPath () });
		Assert.assertArrayEquals (expected, read (file));
	}

	/**
	 * A source that cannot be converted is left as is.
	 */
	@Test
	public void testSameFileInvalid () throws Exception
	{
		byte[] content = "{\"a\":1,\"b\":]}".getBytes ("UTF-8");
		File file = write ("invalid.json", content);

		// the error exits, so run it in another process.
		String java = System.getProperty ("java.home") + File.separator + "bin" + File.separator + "java";
		ProcessBuilder builder = new ProcessBuilder (java, "-cp", System.getProperty ("java.class.path"),
													 "org.yuanheng.cookjson.ConvertJson",
													 "-f", file.getPath (), "-t", file.getPath (), "-p");
		builder.redirectErrorStream (true);
		Process process = builder.start ();
		StringBuilder output = new StringBuilder ();
		BufferedReader reader = new BufferedReader (new InputStreamReader (process.getInputStream ()));
		String line;
		while ((line = reader.readLine ()) != null)
			output.append (line).append ('\n');
		Assert.assertEquals (output.toString (), 1, process.waitFor ());
		Assert.assertTrue (output.toString (), output.toString ().contains ("unexpected character ']'"));
		Assert.assertArrayEquals (content, read (file));
	}
}
