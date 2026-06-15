/**
 * IK 中文分词  版本 5.0.1
 * IK Analyzer release 5.0.1
 * 
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * 源代码由林良益(linliangyi2005@gmail.com)提供
 * 版权声明 2012，乌龙茶工作室
 * provided by Linliangyi and copyright 2012 by Oolong studio
 * 

 * 
 */
package org.wltea.analyzer.lucene;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.apache.lucene.analysis.Tokenizer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.tokenattributes.OffsetAttribute;
import org.apache.lucene.analysis.tokenattributes.TypeAttribute;
import org.wltea.analyzer.core.IKSegmenter;
import org.wltea.analyzer.core.Lexeme;

/**
 * IK分词器 Lucene Tokenizer适配器类
 */
public final class IKTokenizer extends Tokenizer {

    private boolean useFullWord = false;

    // IK分词器实现
    private IKSegmenter _IKImplement;

    // 词元文本属性
    private final CharTermAttribute termAtt;
    // 词元位移属性
    private final OffsetAttribute offsetAtt;
    // 词元分类属性（该属性分类参考org.wltea.analyzer.core.Lexeme中的分类常量）
    private final TypeAttribute typeAtt;
    // 记录最后一个词元的结束位置
    private int endPosition;
    
    private int fullSegmentOffsetBase = 0;
    
    private Set<Character> excludeCharSet = null;
    
    private StringBuilder fullSegmentCorpus = null;
    
    private List<Integer> fullSegmentIndexes = null;
    
    private static final Set<Integer> CN_CHAR_TYPE_SET = new HashSet<Integer>();
    
    private static final Set<Integer> NEED_FULL_SEGMENT_TYPE_SET = new HashSet<Integer>();
    
    static {
    	IKTokenizer.CN_CHAR_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_CNCHAR));
    	IKTokenizer.CN_CHAR_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_CNUM));
    	IKTokenizer.CN_CHAR_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_COUNT));
    	IKTokenizer.NEED_FULL_SEGMENT_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_CNWORD));
    	IKTokenizer.NEED_FULL_SEGMENT_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_CNUM));
    	IKTokenizer.NEED_FULL_SEGMENT_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_COUNT));
    	IKTokenizer.NEED_FULL_SEGMENT_TYPE_SET.add(Integer.valueOf(Lexeme.TYPE_CQUAN));
    }

    /**
     * Tokenizer适配器类构造函数
     * 
     * @param type
     */
    public IKTokenizer(IKAnalyzeTypes type) {
        offsetAtt = addAttribute(OffsetAttribute.class);
        termAtt = addAttribute(CharTermAttribute.class);
        typeAtt = addAttribute(TypeAttribute.class);
        if (IKAnalyzeTypes.IK_SMART == type) {
        	this.useFullWord = false;
			this._IKImplement = new IKSegmenter(super.input, true);
		} else {
	    	this.useFullWord = IKAnalyzeTypes.IK_FULL_WORD == type;
			this._IKImplement = new IKSegmenter(super.input, false);
		}
		if (this.useFullWord) {
			this.fullSegmentOffsetBase = 0;
			this.excludeCharSet = new HashSet<Character>();
			this.fullSegmentCorpus = new StringBuilder();
			this.fullSegmentIndexes = new LinkedList<Integer>();
		}
    }

    /*
     * (non-Javadoc)
     * 
     * @see org.apache.lucene.analysis.TokenStream#incrementToken()
     */
    @Override
    public boolean incrementToken() throws IOException {
        // 清除所有的词元属性
        clearAttributes();
        Lexeme nextLexeme = _IKImplement.next();
        if (nextLexeme != null) {
            // 将Lexeme转成Attributes
            // 设置词元文本
        	String term = nextLexeme.getLexemeText();
            termAtt.append(term);
            // 设置词元长度
            int length = nextLexeme.getLength();
            termAtt.setLength(length);
            // 记录分词的最后位置
            endPosition = nextLexeme.getEndPosition();
            // 设置词元位移
            int index = nextLexeme.getBeginPosition();
            offsetAtt.setOffset(index, this.endPosition);
            // 记录词元分类
            typeAtt.setType(nextLexeme.getLexemeTypeString());
            if (this.useFullWord) {
            	this.fullSegmentOffsetBase = this.endPosition;
				if (length == 1) {
					if (IKTokenizer.CN_CHAR_TYPE_SET.contains(Integer.valueOf(nextLexeme.getLexemeType()))) {
						Character currChar = Character.valueOf(term.charAt(0));
						if (!this.excludeCharSet.contains(currChar)) {
							this.excludeCharSet.add(currChar);
						}
					}
				} else if (length > 1) {
					if (IKTokenizer.NEED_FULL_SEGMENT_TYPE_SET.contains(Integer.valueOf(nextLexeme.getLexemeType()))) {
						int i = 0;
						while (i < length) {
							char currChar = term.charAt(i++);
							if (!this.excludeCharSet.contains(Character.valueOf(currChar))) {
								this.fullSegmentCorpus.append(currChar);
								this.fullSegmentIndexes.add(Integer.valueOf(index++));
							} else {
								++index;
							}
						}
					}
				}
			}
			// 返会true告知还有下个词元
            return true;
        } else if (this.useFullWord) {
        	int length = this.fullSegmentCorpus.length();
        	if (length > 0) {
        		Character currChar = Character.valueOf(this.fullSegmentCorpus.charAt(0));
        		this.fullSegmentCorpus.deleteCharAt(0);
        		int index = this.fullSegmentIndexes.remove(0).intValue();
        		while (this.excludeCharSet.contains(currChar) && --length > 0) {
        			currChar = Character.valueOf(this.fullSegmentCorpus.charAt(0));
            		this.fullSegmentCorpus.deleteCharAt(0);
            		index = this.fullSegmentIndexes.remove(0).intValue();
        		}
        		if (length > 0) {
        			this.termAtt.append(String.valueOf(currChar.charValue()));
                    // 设置词元长度
                    this.termAtt.setLength(1);
                    // 记录分词的最后位置
                    index = this.fullSegmentOffsetBase + index;
                    this.endPosition = index + 1;
                    // 设置词元位移
                    this.offsetAtt.setOffset(index, this.endPosition);
                    // 记录词元分类
                    this.typeAtt.setType("CN_CHAR");
        			this.excludeCharSet.add(currChar);
        			return true;
        		}
        	}
        	this.fullSegmentOffsetBase = 0;
        	if (this.excludeCharSet.size() > 0) {
        		this.excludeCharSet.clear();
        	}
        }
        // 返会false告知词元输出完毕
        return false;
    }

    /*
     * (non-Javadoc)
     * 
     * @see org.apache.lucene.analysis.Tokenizer#reset(java.io.Reader)
     */
    @Override
    public void reset() throws IOException {
        super.reset();
        _IKImplement.reset(input);
    }

    @Override
    public final void end() {
        // set final offset
        int finalOffset = correctOffset(this.endPosition);
        offsetAtt.setOffset(finalOffset, finalOffset);
    }
}
