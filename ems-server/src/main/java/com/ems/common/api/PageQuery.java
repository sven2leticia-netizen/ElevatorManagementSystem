package com.ems.common.api;

public record PageQuery(int pageNo, int pageSize) {

	private static final int DEFAULT_PAGE_NO = 1;
	private static final int DEFAULT_PAGE_SIZE = 10;
	private static final int MAX_PAGE_SIZE = 100;

	public static PageQuery of(Integer pageNo, Integer pageSize) {
		int safePageNo = pageNo == null || pageNo < 1 ? DEFAULT_PAGE_NO : pageNo;
		int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
		return new PageQuery(safePageNo, safePageSize);
	}

	public int offset() {
		return (pageNo - 1) * pageSize;
	}
}
