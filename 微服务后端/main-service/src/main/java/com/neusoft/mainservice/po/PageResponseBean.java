package com.neusoft.mainservice.po;

public class PageResponseBean<T> extends com.neusoft.mainservice.po.ResponseBean<T> {
	private long total;

	public long getTotal() {
		return total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	public PageResponseBean() {
		super();
		// TODO Auto-generated constructor stub
	}

	public PageResponseBean(Integer states, String msg) {
		super(states, msg);
		// TODO Auto-generated constructor stub
	}

	public PageResponseBean(T data) {
		super(data);
		// TODO Auto-generated constructor stub
	}
	
	

}
