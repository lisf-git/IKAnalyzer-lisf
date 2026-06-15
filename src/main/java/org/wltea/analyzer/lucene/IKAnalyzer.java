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
 */
package org.wltea.analyzer.lucene;

import java.util.HashMap;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.Tokenizer;

/**
 * IK分词器，Lucene Analyzer接口实现
 */
public final class IKAnalyzer extends Analyzer {

	public static final Map<String, IKAnalyzeTypes> IK_ANALYZE_TYPE_MAP = new HashMap<String, IKAnalyzeTypes>();
	
	static {
		int i = 0;
		IKAnalyzeTypes[] ikAnalyzeTypes = IKAnalyzeTypes.values();
		int size = ikAnalyzeTypes.length;
		while (i < size) {
			IKAnalyzeTypes ikAnalyzeType = ikAnalyzeTypes[i++];
			IKAnalyzer.IK_ANALYZE_TYPE_MAP.put(ikAnalyzeType.getName().trim().toLowerCase(), ikAnalyzeType);
		}
	}

    private IKAnalyzeTypes type = null;

    public IKAnalyzeTypes getType() {
        return type;
    }

    public void setType(IKAnalyzeTypes type) {
        this.type = type;
    }

    /**
     * IK分词器Lucene Analyzer接口实现类
     * 
     * 默认细粒度切分算法
     */
    public IKAnalyzer() {
        this(IKAnalyzeTypes.IK_MAX_WORD);
    }

    /**
     * IK分词器Lucene Analyzer接口实现类
     * 
     * @param type 当为true时，分词器进行智能切分
     */
    public IKAnalyzer(IKAnalyzeTypes type) {
        super();
        this.type = type;
    }

    /**
     * 重载Analyzer接口，构造分词组件
     */
    @Override
    protected TokenStreamComponents createComponents(String fieldName) {
        Tokenizer _IKTokenizer = new IKTokenizer(this.getType());
        return new TokenStreamComponents(_IKTokenizer);
    }
}
