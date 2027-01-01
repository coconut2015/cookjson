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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;

import javax.json.spi.JsonProvider;
import javax.json.stream.JsonGenerator;
import javax.json.stream.JsonGeneratorFactory;
import javax.json.stream.JsonParser;
import javax.json.stream.JsonParserFactory;

import org.apache.commons.cli.*;

/**
 * An extremely simple utility that dumps converts between different JSON files
 * formats.
 *
 * @author	Heng Yuan
 */
public class ConvertJson
{
	private static void usage (Options options)
	{
		PrintWriter pw = new PrintWriter (System.out);
		HelpFormatter formatter = new HelpFormatter ();
		formatter.printHelp (pw, 78, "convertjson [options]", null, options, 2, HelpFormatter.DEFAULT_DESC_PAD, null);
		pw.flush ();
	}

	/**
	 * Check if two paths can be the same file.  Comparing the paths does not
	 * find hard links.  However, the same file always has the same length
	 * and time.
	 *
	 * @param	src
	 *			the source file.
	 * @param	dst
	 *			the target file.
	 * @return	false if the files are known to be different.  true otherwise.
	 */
	private static boolean canBeSameFile (File src, File dst)
	{
		return dst.isFile () &&
			   src.length () == dst.length () &&
			   src.lastModified () == dst.lastModified ();
	}

	/**
	 * Create a temporary file that only the current user can read, since it
	 * holds the content of the source.
	 *
	 * @return	the temporary file.
	 * @throws	IOException
	 *			in case of I/O error.
	 */
	private static File createTempFile () throws IOException
	{
		File file = File.createTempFile ("convertjson", null);
		file.setReadable (false, false);
		file.setReadable (true, true);
		return file;
	}

	private static void copy (File src, File dst) throws IOException
	{
		FileInputStream is = new FileInputStream (src);
		try
		{
			FileOutputStream os = new FileOutputStream (dst);
			try
			{
				byte[] buffer = new byte[8192];
				int size;
				while ((size = is.read (buffer)) > 0)
					os.write (buffer, 0, size);
			}
			finally
			{
				os.close ();
			}
		}
		finally
		{
			is.close ();
		}
	}

	public static void main (String[] args)
	{
		Options options = new Options ();

		options.addOption ("h", "help", false, "print this message.");

		Option option;
		option = new Option ("f", "from", true, "from file");
		option.setArgName ("file");
		options.addOption (option);
		option = new Option ("t", "to", true, "to file");
		option.setArgName ("file");
		options.addOption (option);
		// source options
		options.addOption ("a", "array", false, "treat BSON root document as array.");
		// target options
		// -- JSON specific
		options.addOption ("p", "pretty", false, "pretty output for JSON format.");
		options.addOption ("x", "hex", false, "use hexadecimal instead of base64 to represent binary data.");
		// -- BSON specific
		options.addOption ("d", "double", false, "use double for BSON to store BigDecimal / BigInteger.");
		options.addOption ("n", "nofix", false, "disable fixing of BSON lengths.");

		if (args.length == 0)
		{
			usage (options);
			System.exit (1);
		}

		String src = null;
		String dst = null;
		boolean pretty = false;
		boolean useDouble = false;
		boolean rootAsArray = false;
		boolean fixBson = true;
		boolean hexadecimal = false;

		CommandLine cmdLine = null;
		try
		{
			cmdLine = new DefaultParser ().parse (options, args);
		}
		catch (ParseException ex)
		{
			System.out.println (ex.getMessage ());
			System.exit (1);
		}

		for (Option opt : cmdLine.getOptions ())
		{
			switch (opt.getOpt ().charAt (0))
			{
				case 'h':
					usage (options);
					return;
				case 'f':
					src = opt.getValue ();
					break;
				case 't':
					dst = opt.getValue ();
					break;
				case 'a':
					rootAsArray = true;
					break;
				case 'd':
					useDouble = true;
					break;
				case 'n':
					fixBson = false;
					break;
				case 'p':
					pretty = true;
					break;
				case 'x':
					hexadecimal = true;
					break;
			}
		}

		if (src == null)
		{
			System.out.println ("missing source file.");
			System.exit (1);
		}

		if (dst == null)
		{
			System.out.println ("missing target file.");
			System.exit (1);
		}

		boolean srcBson = false;
		boolean dstBson = false;

		if (src.endsWith (".bson"))
			srcBson = true;
		if (dst.endsWith (".bson"))
			dstBson = true;

		try
		{
			JsonProvider provider = JsonProvider.provider ();

			HashMap<String, Object> bsonConfig = new HashMap<String, Object> ();
			bsonConfig.put (CookJsonProvider.FORMAT, CookJsonProvider.FORMAT_BSON);
			if (useDouble)
			{
				bsonConfig.put (CookJsonProvider.USE_DOUBLE, Boolean.TRUE);
			}
			if (rootAsArray)
			{
				bsonConfig.put (CookJsonProvider.ROOT_AS_ARRAY, Boolean.TRUE);
			}
			if (hexadecimal)
			{
				bsonConfig.put (CookJsonProvider.BINARY_FORMAT, CookJsonProvider.BINARY_FORMAT_HEX);
			}

			HashMap<String, Object> textConfig = new HashMap<String, Object> ();
			if (pretty)
			{
				textConfig.put (JsonGenerator.PRETTY_PRINTING, Boolean.TRUE);
			}
			if (hexadecimal)
			{
				textConfig.put (CookJsonProvider.BINARY_FORMAT, CookJsonProvider.BINARY_FORMAT_HEX);
			}

			FileInputStream is = new FileInputStream (src);
			JsonParser p;
			if (srcBson)
			{
				JsonParserFactory f = provider.createParserFactory (bsonConfig);
				p = f.createParser (is);
			}
			else
			{
				JsonParserFactory f = provider.createParserFactory (textConfig);
				p = f.createParser (is);
			}
	
			// Opening the target empties it.  So if it can be the source,
			// it is not touched until the conversion is done.
			File dstFile = new File (dst);
			File tmpFile = canBeSameFile (new File (src), dstFile) ? createTempFile () : null;
			File outFile = tmpFile == null ? dstFile : tmpFile;
			boolean keepTmpFile = false;
			try
			{
				FileOutputStream os = new FileOutputStream (outFile);
				try
				{
					JsonGenerator g;
					if (dstBson)
					{
						JsonGeneratorFactory f = provider.createGeneratorFactory (bsonConfig);
						g = f.createGenerator (os);
					}
					else
					{
						JsonGeneratorFactory f = provider.createGeneratorFactory (textConfig);
						g = f.createGenerator (os);
					}
					Utils.convert (p, g);
					g.close ();
					p.close ();
				}
				finally
				{
					os.close ();
				}

				if (dstBson && fixBson)
					BsonFixLength.fix (outFile);

				if (tmpFile != null)
				{
					try
					{
						copy (tmpFile, dstFile);
					}
					catch (IOException ex)
					{
						// this can be the only complete copy left.
						keepTmpFile = true;
						throw new IOException (ex.getMessage () + "\nThe output was saved in " + tmpFile.getPath ());
					}
				}
			}
			finally
			{
				if (tmpFile != null && !keepTmpFile)
					tmpFile.delete ();
			}
		}
		catch (IllegalStateException ex)
		{
			System.out.println ("State error.");
			assert Debug.debug (ex);
			System.exit (1);
		}
		catch (Exception ex)
		{
			System.out.println (ex.getMessage ());
			assert Debug.debug (ex);
			System.exit (1);
		}
	}
}
