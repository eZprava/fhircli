package dev.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.instance.model.api.IBaseResource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class FhirRdfCli {
	public static void main(String[] args) throws Exception {
		var inPath=(String)null;
		var outPath=(String)null;
		var from=(String)null;
		var to=(String)null;
		var fhir=(String)"r4";
		var pretty=false;

		for(int i=0;i<args.length;i++) {
			var a=args[i];
			if(a.equals("-i")||a.equals("--in"))  {
				if(i+1>=args.length)  {
					System.err.println("missing value for -i");
					System.exit(2);
				}
				inPath=args[++i];
			} else if(a.equals("-o")||a.equals("--out"))  {
				if(i+1>=args.length)  {
					System.err.println("missing value for -o");
					System.exit(2);
				}
				outPath=args[++i];
			} else if(a.equals("-from"))  {
				if(i+1>=args.length)  {
					System.err.println("missing value for -from");
					System.exit(2);
				}
				from=args[++i];
			} else if(a.equals("-to"))  {
				if(i+1>=args.length)  {
					System.err.println("missing value for -to");
					System.exit(2);
				}
				to=args[++i];
			} else if(a.equals("-fhir"))  {
				if(i+1>=args.length)  {
					System.err.println("missing value for -fhir");
					System.exit(2);
				}
				fhir=args[++i];
			} else if(a.equals("-pretty"))  {
				pretty=true;
			} else if(a.equals("-h")||a.equals("--help"))  {
				usage();
				System.exit(0);
			} else {
				System.err.println("unknown arg: "+a);
				usage();
				System.exit(2);
			}
		}

		if(inPath==null)  {
			System.err.println("missing -i");
			usage();
			System.exit(2);
		}
		if(outPath==null) outPath="-";
		if(from==null) from=detectFormatFromName(inPath);
		if(to==null)  {
			if(from.equals("rdf")) to="json";
			else to="rdf";
		}

		var ctx=contextFor(fhir);
		var in=reader(inPath);
		var out=writer(outPath);

		try  {
			IBaseResource r=parse(ctx, from, in);
			var outParser=encodeParser(ctx, to, pretty);
			var s=outParser.encodeResourceToString(r);
			out.write(s);
			out.write(System.lineSeparator());
		} finally  {
			in.close();
			out.flush();
			if(out!=new OutputStreamWriter(System.out)) out.close();
		}
	}

	static void usage() {
		System.err.println("FHIR XML/JSON⇄RDF converter (HAPI)");
		System.err.println("usage: java -jar fhir-rdf-cli.jar -i <in> [-o <out>] [-from xml|json|rdf] [-to rdf|json|xml] [-fhir r4|r5] [-pretty]");
		System.err.println("when -from/-to omitted, detect from extension; default conversion is *→rdf, rdf→json; use - for stdin/stdout");
	}

	static Reader reader(String path) throws Exception {
		if(path.equals("-"))  {
			return new InputStreamReader(System.in, StandardCharsets.UTF_8);
		}
		return new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);
	}

	static Writer writer(String path) throws Exception {
		if(path.equals("-"))  {
			return new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
		}
		return new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8);
	}

	static String detectFormatFromName(String name) {
		var n=name.toLowerCase(Locale.ROOT);
		if(n.endsWith(".xml")) return "xml";
		if(n.endsWith(".json")) return "json";
		if(n.endsWith(".ttl")||n.endsWith(".n3")||n.endsWith(".nt")) return "rdf";
		return "xml";
	}

	static FhirContext contextFor(String fhir) {
		var v=fhir.toLowerCase(Locale.ROOT);
		if(v.equals("r5")) return FhirContext.forR5();
		return FhirContext.forR4();
	}

	static IBaseResource parse(FhirContext ctx, String from, Reader in) {
		var f=from.toLowerCase(Locale.ROOT);
		if(f.equals("xml"))  {
			var p=ctx.newXmlParser();
			return p.parseResource(in);
		}
		if(f.equals("json"))  {
			var p=ctx.newJsonParser();
			return p.parseResource(in);
		}
		if(f.equals("rdf"))  {
			var p=ctx.newRDFParser();
			return p.parseResource(in);
		}
		throw new IllegalArgumentException("unknown -from: "+from);
	}

	static IParser encodeParser(FhirContext ctx, String to, boolean pretty) {
		var t=to.toLowerCase(Locale.ROOT);
		IParser p;
		if(t.equals("xml")) p=ctx.newXmlParser();
		else if(t.equals("json")) p=ctx.newJsonParser();
		else if(t.equals("rdf")) p=ctx.newRDFParser();
		else throw new IllegalArgumentException("unknown -to: "+to);
		p.setPrettyPrint(pretty);
		return p;
	}
}
