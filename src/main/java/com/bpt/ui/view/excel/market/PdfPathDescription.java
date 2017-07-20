package com.bpt.ui.view.excel.market;

import java.math.BigDecimal;

import com.bpt.entity.PriceIndex;

public class PdfPathDescription {

	private PriceIndex priceIndex;

	// 路径末级节点后跳过的空格符
	private Integer spaceCount = 0;

	// 路径节点
	private String[] nodes;

	// 数值
	private BigDecimal value;

	public Integer getSpaceCount() {
		return spaceCount;
	}

	public void setSpaceCount(Integer spaceCount) {
		this.spaceCount = spaceCount;
	}

	public String[] getNodes() {
		return nodes;
	}

	public void setNodes(String[] nodes) {
		this.nodes = nodes;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public PriceIndex getPriceIndex() {
		return priceIndex;
	}

	public void setPriceIndex(PriceIndex priceIndex) {
		this.priceIndex = priceIndex;
	}

}
