package org.wltea.analyzer.lucene;

public enum IKAnalyzeTypes {

	IK_SMART("ik_smart"), IK_MAX_WORD("ik_max_word"), IK_FULL_WORD("ik_full_word");

	private String name = null;

	private IKAnalyzeTypes(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}
}