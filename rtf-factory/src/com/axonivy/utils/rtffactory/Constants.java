package com.axonivy.utils.rtffactory;

public class Constants {
	public static final String SLASH = "/";
	public static final String DOT = ".";
	public static final String CONTENT_TYPE = "Content-Type";
	public static final String CONTENT_DISPOSITION = "Content-Disposition";
	public static final String ATTACHMENT_AND_FILENAME = "attachment; filename=";
	public static final String TXT_AND_RTF_TYPE = "txt/rtf";
	public enum ConfigKey {
		FILE("file", "File", "Template file (.rtf) to expand, use ExportFromCms.export(...) to generate the template from CMS"),
		RESULT("result", "Result", "Variable that receives the expanded document text");

		private final String key;
		private final String label;
		private final String description;

		ConfigKey(String key, String label, String description) {
			this.key = key;
			this.label = label;
			this.description = description;
		}

		public String getKey() {
			return key;
		}

		public String getLabel() {
			return label;
		}

		public String getDescription() {
			return description;
		}
	}
}
