import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.wltea.analyzer.lucene.IKAnalyzeTypes;
import org.wltea.analyzer.lucene.IKAnalyzer;

import java.io.IOException;
import java.io.StringReader;

public class Test {

	public static void main(String[] args) {
		try {
			Analyzer tokenizer = new IKAnalyzer(IKAnalyzeTypes.IK_MAX_WORD);
			TokenStream tokenStream = tokenizer.tokenStream("", new StringReader("南京市长江大桥"));
			tokenizer.close();
			tokenizer = null;
			CharTermAttribute token = tokenStream.addAttribute(CharTermAttribute.class);
			tokenStream.reset();
			while (tokenStream.incrementToken()) {
				System.out.println(token.toString());
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
