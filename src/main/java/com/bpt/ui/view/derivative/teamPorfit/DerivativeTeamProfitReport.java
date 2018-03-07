package com.bpt.ui.view.derivative.teamPorfit;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.StandardChartTheme;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer3D;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.TextTitle;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.DerivativeTrustDetailService;
import com.bpt.service.DerivativeTrustService;
import com.bpt.service.ItemService;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.server.StreamResource.StreamSource;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DerivativeTeamProfitReport implements StreamSource {
	
	private Date tradeDate;
	private Date validTradeDate;
	private DerivativeAccount account;
	private List<Item> typeList;
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	@Autowired
	private DerivativePositionService derivativePositionService;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeStockBalanceService derivativeStockBalanceService;
	@Autowired
	private DerivativeStockBalanceDetailService derivativeStockBalanceDetailService;
	@Autowired
	private DerivativeFutureGroupBalanceService derivativeFutureGroupBalanceService;
	@Autowired
	private DerivativeTrustService derivativeTrustService;
	@Autowired
	private DerivativeTrustDetailService derivativeTrustDetailService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService comanyService;
	
	private final Logger logger = LoggerFactory.getLogger(DerivativeTeamProfitReport.class);
	
	public void initData(Date tradeDate) {
		this.tradeDate = tradeDate == null ? new Date() : tradeDate;
	}

	@Override
	public InputStream getStream() {

		ByteArrayOutputStream buffer = null;

		try {

			buffer = new ByteArrayOutputStream();

			Workbook workbook = new XSSFWorkbook();
			
			Sheet sheet = (Sheet) workbook.createSheet("DerivativeTrust");
			
			int rowNum = 0;
			rowNum = buildTrustGrid(sheet, rowNum);
			rowNum = buildFutureGrid(sheet, rowNum);
			rowNum = buildFuturePosTable(sheet, rowNum);
			rowNum = buildStockPosTable(sheet, rowNum);
			
			// 开始打水印
	        Drawing drawing = sheet.createDrawingPatriarch();
	        
			rowNum = leverageChart(workbook, drawing, rowNum);
			rowNum = unitPriceChart(workbook, drawing, rowNum);
			rowNum = profitChart(workbook, drawing, rowNum);
			rowNum = profitDetailChart(workbook, drawing, rowNum);
			
			workbook.write(buffer);
		} catch (Exception e) {
			e.printStackTrace();
			logger.warn(e.getMessage());
		}
		
		return new ByteArrayInputStream(buffer.toByteArray());
	}
	
	private int buildTrustGrid(Sheet sheet, int rowNum) {
		Row headRow = sheet.createRow(rowNum);
		rowNum ++;
		
		Cell headCell = headRow.createCell(0);
		headCell.setCellValue(StringConstants.Derivative_Trust);
		
		DerivativeBalance futureBalance = derivativeBalanceService.findLatestSetByAccount(2);
		
		account = futureBalance.getAccount();
		
		DerivativeTrust trust = derivativeTrustService.findByDerivativeAccount(futureBalance.getAccount());
		
		validTradeDate = 
				derivativeTrustDetailService.findValidDateByTradeDateAndTrust(tradeDate, trust.getId());
		
		DerivativeStockBalance stockBalance = 
				derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(validTradeDate, 2);
		
		DerivativeTrustDetail trustDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(validTradeDate, trust.getId());
		
		DerivativeTrustDetail leverageDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndLeverage(validTradeDate, trust.getId());

		BigDecimal totalMagFee = derivativeTrustDetailService.findSumManageFeeByTrust(trust.getId());
		BigDecimal totalTrustFee = derivativeTrustDetailService.findSumTrustFeeByTrust(trust.getId());
		BigDecimal totalOSFee = derivativeTrustDetailService.findSumOutsourcingFeeByTrust(trust.getId());
		
		Row row0 = sheet.createRow(rowNum);
		rowNum ++;
		Row row1 = sheet.createRow(rowNum);
		rowNum ++;
		Row row2 = sheet.createRow(rowNum);
		rowNum ++;
		Row row3 = sheet.createRow(rowNum);
		rowNum ++;
		Row row4 = sheet.createRow(rowNum);
		rowNum ++;
		
		Cell cell = row0.createCell(0);
		cell.setCellValue("期货占用保证金");
		cell = row0.createCell(1);
		String txt = NumberUtils.numberToMoneryString(futureBalance.getDepositAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row1.createCell(0);
		cell.setCellValue("期货损益");
		cell = row1.createCell(1);
		txt = NumberUtils.numberToMoneryString(futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount().setScale(2,BigDecimal.ROUND_HALF_UP)), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row2.createCell(0);
		cell.setCellValue("期货账户初始金额");
		cell = row2.createCell(1);
		txt = NumberUtils.numberToMoneryString(trust.getInitialFutureAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row3.createCell(0);
		cell.setCellValue("期货账户金额");
		cell = row3.createCell(1);
		txt = NumberUtils.numberToMoneryString(futureBalance.getBalanceAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row4.createCell(0);
		cell.setCellValue("期货账户初始金额");
		cell = row4.createCell(1);
		txt = NumberUtils.numberToMoneryString(trust.getInitialOtherAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row0.createCell(2);
		cell.setCellValue("账户资产");
		cell = row0.createCell(3);
		txt = NumberUtils.numberToMoneryString(stockBalance.getTotalAmount().setScale(2,BigDecimal.ROUND_HALF_UP), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row1.createCell(2);
		cell.setCellValue("股票损益");
		cell = row1.createCell(3);
		txt = NumberUtils.numberToMoneryString(stockBalance.getRealProfitAmount().add(stockBalance.getUnrealProfitAmount()).setScale(2,BigDecimal.ROUND_HALF_UP), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row2.createCell(2);
		cell.setCellValue("可用资金");
		cell = row2.createCell(3);
		txt = NumberUtils.numberToMoneryString(stockBalance.getCashAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row3.createCell(2);
		cell.setCellValue("股票市值");
		cell = row3.createCell(3);
		txt = NumberUtils.numberToMoneryString(stockBalance.getStockAmount(), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row4.createCell(2);
		cell.setCellValue("逆回购及利息收益");
		cell = row4.createCell(3);
		BigDecimal gc = trustDetail.getGcAmount();
		txt = NumberUtils.numberToMoneryString(gc.setScale(2,BigDecimal.ROUND_HALF_UP), true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row0.createCell(4);
		cell.setCellValue("托管账户余额");
		cell = row0.createCell(5);
		cell.setCellValue("-");
		
		cell = row1.createCell(4);
		cell.setCellValue("已扣管理费");
		cell = row1.createCell(5);
		txt = NumberUtils.numberToMoneryString(totalMagFee.setScale(2,BigDecimal.ROUND_HALF_UP),true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row2.createCell(4);
		cell.setCellValue("已扣外包服务费");
		cell = row2.createCell(5);
		txt = NumberUtils.numberToMoneryString(totalTrustFee.add(totalOSFee).setScale(2,BigDecimal.ROUND_HALF_UP),true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row3.createCell(4);
		cell = row3.createCell(5);
		
		cell = row4.createCell(4);
		cell = row4.createCell(5);
		
		cell = row0.createCell(6);
		cell.setCellValue("账户初始值");
		cell = row0.createCell(7);
		txt = NumberUtils.numberToMoneryString(trust.getInitialAmount(),true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row1.createCell(6);
		cell.setCellValue("总利润");
		cell = row1.createCell(7);
		BigDecimal netValue = new BigDecimal("0");
		netValue = futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()).add(stockBalance.getRealProfitAmount().add(stockBalance.getUnrealProfitAmount())).add(gc)
				.subtract(totalMagFee).subtract(totalTrustFee).subtract(totalOSFee);
		txt = NumberUtils.numberToMoneryString(netValue.setScale(2,BigDecimal.ROUND_HALF_UP),true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row2.createCell(6);
		cell.setCellValue("净值");
		cell = row2.createCell(7);
		txt = NumberUtils.numberToMoneryString(trustDetail.getTrustTotalAmount().divide(trust.getIntitalQuantity(),2,BigDecimal.ROUND_HALF_UP).setScale(2,BigDecimal.ROUND_HALF_UP),true);
		cell.setCellValue(formatTxt(txt));
		
		cell = row3.createCell(6);
		cell.setCellValue("保证金比率");
		cell = row3.createCell(7);
		txt = NumberUtils.numberToMoneryString(futureBalance.getDepositAmount().multiply(new BigDecimal("100")).divide(trustDetail.getTrustTotalAmount(),2,BigDecimal.ROUND_HALF_UP).setScale(2,BigDecimal.ROUND_HALF_UP),true)+"%";
		cell.setCellValue(formatTxt(txt));
		
		cell = row4.createCell(6);
		cell.setCellValue("杠杆率");
		cell = row4.createCell(7);
		txt = NumberUtils.numberToString(leverageDetail.getLeverage(), false , 4);
		cell.setCellValue(formatTxt(txt));
		
		sheet.createRow(rowNum);
		rowNum ++;
		
		return rowNum;
	}
	
	private int buildFutureGrid(Sheet sheet, int rowNum) {
		typeList = itemService.findByGroup(79);
		
		Row headRow = sheet.createRow(rowNum);
		rowNum ++;
		
		Cell headCell = headRow.createCell(0);
		headCell.setCellValue(StringConstants.Derivative_Trust_Future);
		
		Row row0 = sheet.createRow(rowNum);
		rowNum ++;
		
		Row row1 = sheet.createRow(rowNum);
		rowNum ++;
		Cell cell = row1.createCell(0);
		cell.setCellValue("昨日总利润");
		
		Row row2 = sheet.createRow(rowNum);
		rowNum ++;
		cell = row2.createCell(0);
		cell.setCellValue("当日利润");
		
		Row row3 = sheet.createRow(rowNum);
		rowNum ++;
		cell = row3.createCell(0);
		cell.setCellValue("总利润(YTD)");
		
		Row row4 = sheet.createRow(rowNum);
		rowNum ++;
		cell = row4.createCell(0);
		cell.setCellValue("费用(YTD)");
		
		Row row5 = sheet.createRow(rowNum);
		rowNum ++;
		cell = row5.createCell(0);
		cell.setCellValue("净利润(YTD)");
		
		int i = 1;
		for(Item type : typeList) {
			cell = row0.createCell(i);
			cell.setCellValue(type.getName());
			
			Cell cell1 = row1.createCell(i);
			Cell cell2 = row2.createCell(i);
			Cell cell3 = row3.createCell(i);
			Cell cell4 = row4.createCell(i);
			Cell cell5 = row5.createCell(i);
			
			DerivativeFutureGroupBalance balance = 
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, 2, type.getId());
			
			if(balance !=null){		
				account = balance.getAccount();
				
				String txt = NumberUtils.numberToMoneryString(balance.getTotalGrossProfit().subtract(balance.getTodayGrossProfit()).setScale(2,BigDecimal.ROUND_HALF_UP), true);
				cell1.setCellValue(formatTxt(txt));
				
				txt = NumberUtils.numberToMoneryString(balance.getTodayGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true);
				cell2.setCellValue(formatTxt(txt));
				
				txt = NumberUtils.numberToMoneryString(balance.getTotalGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true);
				cell3.setCellValue(formatTxt(txt));
				
				txt = NumberUtils.numberToMoneryString(balance.getTotalCost().setScale(2,BigDecimal.ROUND_HALF_UP), true);
				cell4.setCellValue(formatTxt(txt));
				
				txt = NumberUtils.numberToMoneryString(balance.getTotalNetProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true);
				cell5.setCellValue(formatTxt(txt));
			}
			
			i ++;
		}
		
		return rowNum;
	}
	
	private int buildFuturePosTable(Sheet sheet, int rowNum) {
		Map<Integer, Integer> lot = new HashMap<Integer, Integer>();
		Map<Integer, Integer> title = new HashMap<Integer, Integer>();
		
		for(Item type : typeList) {
			DerivativePosition elementData = 
					derivativePositionService.findByTradeDateAndAccountAndFutureType(validTradeDate, account, type.getId());
			
			if (elementData == null)
				continue;
			
			if (elementData.getLot() != null) {
				lot.put(type.getId(), elementData.getLot());
			}
			
			if (elementData.getLot() != null && elementData.getLot().intValue() != 0 
					&& elementData.getProduct() != null && elementData.getProduct().getLotVolume() != 0) {
				Integer qty = new BigDecimal(elementData.getLot()).multiply(new BigDecimal(elementData.getProduct().getLotVolume())).intValue();
				
				title.put(type.getId(), qty);
			}
		}
		
		Row headRow = sheet.createRow(rowNum);
		rowNum ++;
		
		Cell headCell = headRow.createCell(0);
		headCell.setCellValue("净持仓(干吨)");
		
		int i = 1;
		for(Item type : typeList) {
			headCell = headRow.createCell(i);
			Integer data = title.containsKey(type.getId()) ? title.get(type.getId()) : null;
			String txt = data == null ? "-" : (data.intValue() < 0 ? "("+ Math.abs(data) +")" : data.toString());
			headCell.setCellValue(formatTxt(txt));
			
			i ++;
		}
		
		int j = 0;
		List<String> monthList = derivativePositionService.getMonthList(tradeDate);
		for (; j < monthList.size(); j ++) {
			Row row = sheet.createRow(rowNum + j);
			Cell cell = row.createCell(0);
			String txt = monthList.get(j);
			cell.setCellValue(txt);
			
			i = 1;
			for(Item type : typeList) {
				txt = txt.replace("年", "").replace("月", "");
				DerivativeProduct product = derivativeProductService.findByDateAndFutureGroup(txt.substring(2), type.getId());
				
				BigDecimal qty  = null;
				if (lot.get(type.getId()) != null 
						&& product != null && product.getLotVolume() != 0) {
					qty = new BigDecimal(lot.get(type.getId())).multiply(new BigDecimal(product.getLotVolume()));
				}
				
				cell = row.createCell(i);
				if (qty == null) {
					cell.setCellValue("-");
				} else {
					txt = qty.toString();
					cell.setCellValue(formatTxt(txt));
				}
				
				i ++;
			}
		}
		
		rowNum += j;
		
		sheet.createRow(rowNum);
		rowNum ++;
		
		return rowNum;
	}

	private int buildStockPosTable(Sheet sheet, int rowNum) {
		Row headRow = sheet.createRow(rowNum);
		rowNum ++;
		
		Cell headCell = headRow.createCell(0);
		headCell.setCellValue("股票信息");

		headRow = sheet.createRow(rowNum);
		rowNum ++;
		
		headCell = headRow.createCell(0);
		headCell.setCellValue("证券代码");
		headCell = headRow.createCell(1);
		headCell.setCellValue("证券名称");
		headCell = headRow.createCell(2);
		headCell.setCellValue("当前持仓");
		headCell = headRow.createCell(3);
		headCell.setCellValue("盈亏");
		headCell = headRow.createCell(4);
		headCell.setCellValue("盈亏比例(%)");
		headCell = headRow.createCell(5);
		headCell.setCellValue("市值");
		headCell = headRow.createCell(6);
		headCell.setCellValue("成本价");
		headCell = headRow.createCell(7);
		headCell.setCellValue("市场价");
		headCell = headRow.createCell(8);
		headCell.setCellValue("交易市场");
		
		List<DerivativeStockBalanceDetail> list = 
				derivativeStockBalanceDetailService.findByTradeDateAndAccount(validTradeDate, account);
		
		for (DerivativeStockBalanceDetail detail : list) {
			Row row = sheet.createRow(rowNum);
			rowNum ++;
			
			Cell cell = row.createCell(0);
			cell.setCellValue(detail.getProduct().getProductCode());
			
			cell = row.createCell(1);
			cell.setCellValue(detail.getProduct().getProductName());
			
			cell = row.createCell(2);
			String txt = detail.getLot().toString();
			cell.setCellValue(formatTxt(txt));
			
			cell = row.createCell(3);
			txt = detail.getProfitAmount().toString();
			cell.setCellValue(formatTxt(txt));
			
			cell = row.createCell(4);
			txt = detail.getProfitPercent().toString();
			cell.setCellValue(formatTxt(txt));
			
			cell = row.createCell(5);
			txt = detail.getMarketAmount().toString();
			cell.setCellValue(formatTxt(txt));
			
			cell = row.createCell(6);
			Company exchange = comanyService.findById(detail.getProduct().getExchangeId());
			txt = exchange == null ? "" : exchange.getCompanyNameCn(); 
			cell.setCellValue(txt);
			
			cell = row.createCell(7);
			txt = detail.getCostPrice().toString();
			cell.setCellValue(formatTxt(txt));
			
			cell = row.createCell(8);
			txt = detail.getMarketPrice().toString();
			cell.setCellValue(formatTxt(txt));
		}

		sheet.createRow(rowNum);
		rowNum ++;
		
		return rowNum;
	}
	
	private String formatTxt(String txt) {
		if (StringUtils.isTrimEmpty(txt))
			return "-";
		
		String sPattern = "^-(\\d+,)*\\d+(\\.\\d*)?$";
		
		if (Pattern.matches(sPattern, txt)) {
			return "(" + txt.substring(1) + ")";
		}
		
		return txt;
	}
	
	@SuppressWarnings("deprecation")
	private int leverageChart(Workbook workbook, Drawing drawing, int rowNum) {
		SimpleDateFormat sdf = new java.text.SimpleDateFormat();
		
		TimeSeries timeSeries = new TimeSeries("杠杆率", Day.class);
		
		DerivativeTrust trust = derivativeTrustService.findById(1);
		List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
		for (DerivativeTrustDetail trustDetail : trustDetailList) {
			if (trustDetail.getTradeDate() == null)
				continue;
			
			sdf.applyPattern("dd");
			int dd = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("MM");
			int mm = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("yyyy");
			int yyyy = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));

			if (trustDetail.getLeverage() != null) {
				BigDecimal leverage = trustDetail.getLeverage().setScale(3, BigDecimal.ROUND_HALF_UP);
				
				timeSeries.addOrUpdate(new Day(dd, mm, yyyy), leverage);
			}
		}
		
		TimeSeriesCollection dataset = new TimeSeriesCollection();
		dataset.addSeries(timeSeries);
		
		return drawingChart("杠杆率", "Leverage rate", dataset, workbook, drawing, rowNum);
	}
	
	@SuppressWarnings("deprecation")
	private int unitPriceChart(Workbook workbook, Drawing drawing, int rowNum) {
		SimpleDateFormat sdf = new java.text.SimpleDateFormat();
		
		TimeSeries timeSeries = new TimeSeries("净值", Day.class); 
		
		DerivativeTrust trust = derivativeTrustService.findById(1);
		List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        for(DerivativeTrustDetail trustDetail:trustDetailList){
        	if (trustDetail.getTradeDate() == null)
				continue;
        	
        	sdf.applyPattern("dd");
			int dd = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("MM");
			int mm = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("yyyy");
			int yyyy = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			
        	if (trustDetail.getTrustTotalAmount() != null 
        			&& trustDetail.getDerivativeTrust() != null && trustDetail.getDerivativeTrust().getIntitalQuantity() != null) {
        		BigDecimal divide = trustDetail.getTrustTotalAmount().divide(trustDetail.getDerivativeTrust().getIntitalQuantity(), 3, BigDecimal.ROUND_HALF_UP);
            	
            	timeSeries.addOrUpdate(new Day(dd, mm, yyyy), divide);  
        	}
        }
        
        TimeSeriesCollection dataset = new TimeSeriesCollection();
		dataset.addSeries(timeSeries);
		
		return drawingChart("净值", "Unit Price", dataset, workbook, drawing, rowNum);
	}

	@SuppressWarnings("deprecation")
	private int profitChart(Workbook workbook, Drawing drawing, int rowNum) {
		SimpleDateFormat sdf = new java.text.SimpleDateFormat();
		
		TimeSeries timeSeries = new TimeSeries("净利润(YTD)", Day.class); 
		
		DerivativeTrust trust = derivativeTrustService.findById(1);
		List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        for(DerivativeTrustDetail trustDetail:trustDetailList) {
        	if (trustDetail.getTradeDate() == null)
				continue;
        	
        	sdf.applyPattern("dd");
			int dd = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("MM");
			int mm = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			sdf.applyPattern("yyyy");
			int yyyy = NumberUtils.parseInt(sdf.format(trustDetail.getTradeDate()));
			
        	if (trustDetail.getTrustTotalAmount() != null 
        			&& trustDetail.getDerivativeTrust()!= null && trustDetail.getDerivativeTrust().getInitialAmount() != null) {
        		BigDecimal subtract = trustDetail.getTrustTotalAmount().subtract(trustDetail.getDerivativeTrust().getInitialAmount()).divide(new BigDecimal("10000"), 4, BigDecimal.ROUND_HALF_UP);
            	
            	timeSeries.addOrUpdate(new Day(dd, mm, yyyy), subtract);
        	}
        }
        
        TimeSeriesCollection dataset = new TimeSeriesCollection();
		dataset.addSeries(timeSeries);
		
		return drawingChart("净利润(YTD)", "万元", dataset, workbook, drawing, rowNum);
	}
	
	private int drawingChart(String title, String valueAxisLabel, TimeSeriesCollection dataset, 
			Workbook workbook, Drawing drawing, int rowNum) {
		// 增加汉字支持  
        StandardChartTheme standardChartTheme = new StandardChartTheme("CN");	//创建主题样式            
        standardChartTheme.setExtraLargeFont(new Font("宋体",Font.BOLD,20));		//设置标题字体        
        standardChartTheme.setRegularFont(new Font("SimSun",Font.PLAIN,15));    //设置图例的字体      
        standardChartTheme.setLargeFont(new Font("SimSun",Font.PLAIN,15));      //设置轴向的字体    
        ChartFactory.setChartTheme(standardChartTheme); 						//应用主题样式 

		JFreeChart chart = 
				ChartFactory.createTimeSeriesChart(title, "", valueAxisLabel, dataset, true, false, false);

		// 设置主标题
		chart.setTitle(new TextTitle(title, new Font("宋体", Font.ITALIC, 15)));
		chart.setAntiAlias(true);
		//解决图表底部中文乱码问题  
		chart.getLegend().setItemFont(new Font("宋体", Font.PLAIN, 12));  
		
		// 改变图表的背景颜色  
		chart.setBackgroundPaint(Color.white);  
		
		// 生成图形
		XYPlot plot = (XYPlot) chart.getPlot();
		
		DateAxis axis = (DateAxis) plot.getDomainAxis();
        axis.setDateFormatOverride(new SimpleDateFormat("MMM yyyy", Locale.ENGLISH)); 

        plot.setBackgroundPaint(Color.WHITE);			// 设置绘图区背景色
        plot.setRangeGridlinePaint(Color.WHITE);		// 设置水平方向背景线颜色
        plot.setRangeGridlinesVisible(true);			// 设置是否显示水平方向背景线,默认值为true
        plot.setDomainGridlinePaint(Color.WHITE);		// 设置垂直方向背景线颜色
        plot.setDomainGridlinesVisible(true);			// 设置是否显示垂直方向背景线,默认值为false
        plot.setRangeGridlinesVisible(true);			// y轴  //数据轴网格是否可见
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);	// 设置网格横线颜色
        
        // 数据渲染部分 主要是对折线做操作
        XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer ) plot.getRenderer();
        renderer.setSeriesPaint(0, Color.BLUE);    //设置折线的颜色

		File file = new File(title + System.currentTimeMillis() + ".png");// 保存文件到web容器中

		try {
			ChartUtilities.saveChartAsPNG(file, chart, 600, 450);
		} catch (IOException e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}

		// 显示图片
		ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
		try {
			BufferedImage bufferImg = ImageIO.read(file);
			ImageIO.write(bufferImg, "png", byteArrayOut);
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			 if (file.exists()) {
			 file.delete();
			 }
		}

		if (byteArrayOut.size() > 0) {
			ClientAnchor anchor = drawing.createAnchor(0, 0, Short.MAX_VALUE, Integer.MAX_VALUE, 0, rowNum, 9, (rowNum + 25));
            
            Picture pic = drawing.createPicture(anchor, workbook.addPicture(byteArrayOut.toByteArray(), Workbook.PICTURE_TYPE_PNG));
            pic.resize();
		}

		return rowNum + 25 + 1;
	}
	
	private int profitDetailChart(Workbook workbook, Drawing drawing, int rowNum) {
		DefaultCategoryDataset dataset = new DefaultCategoryDataset();
		
		DerivativeTrust trust = derivativeTrustService.findById(1);
		
	    DerivativeTrustDetail trustDetail = 
	    		derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(tradeDate, trust.getId());
	    DerivativeStockBalance stockBalance = 
	    		derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(tradeDate, 2);
	    DerivativeBalance futureBalance = 
	    		derivativeBalanceService.findOneByTradeDateAndAccountAndBalanceAmount(tradeDate, 2);
	    
	    BigDecimal subtract = new BigDecimal(0);
	    if (futureBalance.getBalanceAmount() != null 
	    		&& trust.getInitialFutureAmount() != null)
	    	subtract = futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()).divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
	    dataset.addValue(subtract, "损益结构", "期货");
	    
	    BigDecimal add = new BigDecimal(0);
	    if (stockBalance.getRealProfitAmount() != null 
	    		&& stockBalance.getUnrealProfitAmount() != null)
	    	add = stockBalance.getRealProfitAmount().add(stockBalance.getUnrealProfitAmount()).divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
	    dataset.addValue(add, "损益结构", "股票");
	    
	    BigDecimal divide = new BigDecimal(0);
	    if (trustDetail.getGcAmount() != null 
	    		&& stockBalance.getUnrealProfitAmount() != null)
	    	divide = trustDetail.getGcAmount().divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
	    dataset.addValue(divide, "损益结构", "逆回购");
        
        JFreeChart chart = ChartFactory.createBarChart("损益结构", trust.getTrustName(), "万元", dataset, PlotOrientation.VERTICAL, true, false, false);
        
	     // 设置主标题
		chart.setTitle(new TextTitle("损益结构", new Font("宋体", Font.ITALIC, 15)));
		chart.setAntiAlias(true);
		
		// 改变图表的背景颜色  
		chart.setBackgroundPaint(Color.white);
		
		//解决图表底部中文乱码问题  
		chart.getLegend().setItemFont(new Font("宋体", Font.PLAIN, 12));
		
		CategoryPlot categoryplot = (CategoryPlot) chart.getPlot();
		categoryplot.setRangeGridlinesVisible(true);			// 设置横虚线可见
		categoryplot.setRangeGridlinePaint(Color.LIGHT_GRAY);	// 虚线色彩
		
		BarRenderer3D renderer = new BarRenderer3D();
		renderer.setBaseOutlinePaint(Color.BLUE);				// 设置柱的边框颜色
		renderer.setSeriesPaint(0, Color.BLUE);					// 设置柱的颜色
		
		categoryplot.setRenderer(renderer);
		categoryplot.setForegroundAlpha(0.7f);					// 设置柱的透明度 
        
        File file = new File("损益结构" + System.currentTimeMillis() + ".png");//保存文件到web容器中  
        
        try {  
        	ChartUtilities.saveChartAsPNG(file, chart, 600, 450);  
        } catch (IOException e) {  
            e.printStackTrace();  
            logger.error(e.getMessage());  
        }  
          
        // 显示图片
        ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream(); 
		try {
			BufferedImage bufferImg = ImageIO.read(file);
			ImageIO.write(bufferImg, "png", byteArrayOut); 
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (file.exists()) {
				file.delete();
			}
		}
        
		if (byteArrayOut.size() > 0) {
			ClientAnchor anchor = drawing.createAnchor(0, 0, Short.MAX_VALUE, Integer.MAX_VALUE, 0, rowNum, 9, (rowNum + 25));
            
            Picture pic = drawing.createPicture(anchor, workbook.addPicture(byteArrayOut.toByteArray(), Workbook.PICTURE_TYPE_PNG));
            pic.resize();
		}
          
		return rowNum + 25 + 1;
	}
}
