package com.example.order.dto;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.Getter;

@Getter
public class PagedResponse<T> {

	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;
	private boolean first;
	private boolean last;
	private boolean hasNext;
	private boolean hasPrevious;

	public static <T> PagedResponse<T> from(Page<T> pageResult) {
		PagedResponse<T> response = new PagedResponse<>();
		response.content       = pageResult.getContent();
		response.page          = pageResult.getNumber();
		response.size          = pageResult.getSize();
		response.totalElements = pageResult.getTotalElements();
		response.totalPages    = pageResult.getTotalPages();
		response.first         = pageResult.isFirst();
		response.last          = pageResult.isLast();
		response.hasNext       = pageResult.hasNext();
		response.hasPrevious   = pageResult.hasPrevious();
		return response;
	}
}
