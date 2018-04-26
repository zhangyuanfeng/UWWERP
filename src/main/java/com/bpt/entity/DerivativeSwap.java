package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@SuppressWarnings("serial")
@Entity
@Table(name = "derivative_swap")
public class DerivativeSwap{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "team_id")
	private Integer teamId;
	
	@Column(name = "swap_type")
	private String swapType;
	
	@Column(name = "swap_contract")
	private String swapContract;
	
	@Column(name = "strategic")
	private String strategic;
	
	@Column(name = "open_date")
	private Date openDate;
	
	@Column(name = "close_date")
	private Date closeDate;
	
	@Column(name = "open_broker")
	private String openBroker;
	
	@Column(name = "close_broker")
	private String closeBroker;
	
	@Column(name = "open_tradecode")
	private String openTradecode;
	
	@Column(name = "lose_tradecode")
	private String closeTradecode;
	
	@Column(name = "open_price")
	private BigDecimal openPrice;
	
	@Column(name = "open_qty")
	private Integer openQty;
	
	@Column(name = "open_commisson")
	private BigDecimal openCommisson;
	
	@Column(name = "current_price")
	private BigDecimal currentPrice;
	
	
}
