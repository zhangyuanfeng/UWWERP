package com.bpt.ui.view.physical.Contract.Invoice.template;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.EnglishNumberUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class ApproveFile {

	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private BillLadingService blService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractCostDetailService contractCostDetailService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;

	public Map<String, Object> getConfig(ContractInvoice invoice) {

		// 将信息转换称Map
		Map<String, Object> map = new HashMap<>();

		SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		// 主项
		Map<String, Object> main = new HashMap<>();
		map.put("main", main);

		if (invoice.getCounterpartyId() != null) {
			Company counterparty = invoice.getCounterpartyId();
			main.put("${counterpartyName}", StringUtils.ObjectToString(counterparty.getCompanyName()).toUpperCase());
			main.put("${counterpartyAddress}", StringUtils.ObjectToString(counterparty.getCompanyAddress()).toUpperCase());
		}

		
		if(invoice.getInvoiceRef().startsWith("S")) {
			main.put("${invoiceRef}", StringUtils.ObjectToString(invoice.getInvoiceRef()).replaceAll("-F0", "-F").replaceAll("-PA0", "-PA").replaceAll("-P0","-P").replaceAll("S/", ""));
		}else {
			main.put("${invoiceRef}", invoice.getSupplierInvoiceNumber());
		}
		
		if (invoice.getCreateTime() != null)
			main.put("${invoiceDate}", sdf.format(invoice.getCreateTime()));

		Set<String> quantityPeriod = new HashSet<String>();
		quantityPeriod.add(StringConstants.Contract_Value);
		quantityPeriod.add(StringConstants.ALL_ACTUAL);
		quantityPeriod.add(StringConstants.ALL_LOAD);
		quantityPeriod.add(StringConstants.ALL_DISPORT_CIQ);
		quantityPeriod.add(StringConstants.ALL_DISPORT_SGS);

		// BL
		List<Map<String, String>> blTmpList = new ArrayList<>();
		map.put("blList", blTmpList);

		Contractresource contractresource = new Contractresource();
		String parameterName = null;
		List<String> componentNameList = new ArrayList<String>();
		List<ContractCost> contractCostList = new ArrayList<ContractCost>();
		StringBuffer blRef = new StringBuffer();
		Ladingbill BL = new Ladingbill();
		List<Ladingbill> blList = new Vector();
		Port port;

		BigDecimal quantityDryLP = new BigDecimal("0");
		BigDecimal quantityLP = new BigDecimal("0");
		BigDecimal quantityDryCIQ = new BigDecimal("0");
		BigDecimal quantityCIQ = new BigDecimal("0");
		BigDecimal quantityDryStt = new BigDecimal("0");
		
		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		
		PriceIndex priceDeclareMT = new PriceIndex();
		priceDeclareMT.setId(16);

		PriceIndex priceIndexWater = priceComponentService.findByComponentCode("Moisture");
		
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(invoice);
		System.out.println("detailList.size:"+detailList.size());
		if (detailList==null|| detailList.size() == 0) {
			Map<String, String> tmp = new HashMap<String, String>();
			blTmpList.add(tmp);

			tmp.put("${blRef}", "There is no Cost for this resource.");
			tmp.put("subiterator_name", "contract");
		} else {
			Set<Integer> blSet = new HashSet<>();
			
			for (ContractInvoiceDetail detail : detailList) {
				if (detail.getContractCost() == null)
					continue;

				ContractCost contractCost = detail.getContractCost();
				contractCostList.add(contractCost);
				contractCost.setPayedAmount(detail.getAmount());

				if (contractresource.getId() == null && contractCost.getContractresource() != null){
					contractresource = contractCost.getContractresource();
				}
				
				// 重复数据
				// if (!StringUtils.isTrimEmpty(contractCost.getQuantityPeriodName())) {
				// componentNameList.add(contractCost.getQuantityPeriodName());
				// }

				// 获取parameter period，用于计算重量的时候取水份。
				if (parameterName == null && contractCost.getParameterPeriodName() != null) {
					parameterName = contractCost.getParameterPeriodName();
				}

				if(contractCost.getParameterPeriodName()==null || contractCost.getQuantityPeriodName()== null){
					continue;
				}
				
				//按照ParameterPeriodName取BL 指标
					String parameterPeriodName = contractCost.getParameterPeriodName();
					StringTokenizer st = new StringTokenizer(parameterPeriodName, "|");
					Vector<String> elements = new Vector<>();
					while (st.hasMoreElements()) {
						elements.addElement(st.nextToken().trim());
					}
					if (elements.size() >= 2) {
						String blRefNo = (String) elements.get(0);
						List<Ladingbill> BLs = blResourceMappingService.findBLByContractResourceAndBLRef(contractresource, blRefNo);
						if(BLs.size()>0){
							BL = BLs.get(0);
						}
					}
	
					//按照QuantityPeriodName取BL重量数据
					String quantityComponent = contractCost.getQuantityPeriodName();
					
					List<String> quantityPeriodList = new ArrayList<>();
					List<String> quantityPeriods = new ArrayList<>();
					List<String> quantitySttPeriods = new ArrayList<>();
					quantityPeriodList.addAll(resourceComponentService.buildComponentList(contractresource));
					quantityPeriodList.addAll(resourceComponentService.buildDeclearComponentList(contractresource));

					if (quantityComponent.equals(StringConstants.ALL_LOAD)
							|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
							|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
							|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
						blList.addAll(blResourceMappingService.findBLByResource(contractresource));
						for(Ladingbill bl:blList){
							blRef.append(bl.getBlRef());
							componentNameList.add(bl.getBlRef());
							quantityLP = quantityLP.add(bl.getWeight());
							ResourceComponent lpDry = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexDMT, null);
							if(lpDry!=null&&lpDry.getValue()!=null){
								quantityDryLP = quantityDryLP.add(lpDry.getValue());
							}
						}
							String ciqseparator = StringConstants.ALL_DISPORT_CIQ_SEPARATOR;
							String sttseparator = StringConstants.ALL_ACTUAL_SEPARATOR;
							for (String quantityPeriodIndex : quantityPeriodList) {
								if (quantityPeriodIndex.contains(ciqseparator)) {
									quantityPeriods.add(quantityPeriodIndex);
								}else if (quantityPeriodIndex.contains(sttseparator)) {
									quantitySttPeriods.add(quantityPeriodIndex);
								}
							}
							
							for(String quantityPeriodIndex:quantityPeriods){
									
								ResourceComponent ciqDry = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, quantityPeriodIndex, priceIndexDMT);
								if(ciqDry!=null&&ciqDry.getValue()!=null){
									quantityDryCIQ = quantityDryCIQ.add(ciqDry.getValue());
								}
								ResourceComponent ciqWMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, quantityPeriodIndex, priceIndex);
								if(ciqWMT!=null&&ciqWMT.getValue()!=null){
									quantityCIQ = quantityCIQ.add(ciqWMT.getValue());
								}
							}
							
							for(String quantityPeriodIndex:quantitySttPeriods){
								ResourceComponent sttDry = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, quantityPeriodIndex, priceIndexDMT);
								if(sttDry!=null&&sttDry.getValue()!=null){
									quantityDryStt = quantityDryStt.add(sttDry.getValue());
								}
							}
					} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
						String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
						String sttseparator = "|Actual Results|" + quantityComponent.replace("All Disport ", "");
						for (String tempQuantityPeriod : quantityPeriodList) {
							// 取所有提单
							if (tempQuantityPeriod.contains(separator)) {
								componentNameList.add(tempQuantityPeriod);
								ResourceComponent ciqWMT  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod,priceIndex);
								ResourceComponent ciqDry  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod,priceIndexDMT);
								if(ciqWMT!=null){
									Ladingbill bl;
									if(ciqWMT.getBl()!=null){
										if(!blList.contains(ciqWMT.getBl())){
											bl = ciqWMT.getBl();
											blList.add(bl);
											DisportDeclaration dd = ciqWMT.getDisportDeclaration();
											
											blRef.append(bl.getBlRef());
											//取得提单装港水分
											ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexWater, null);
											BigDecimal lpWater = new BigDecimal(0);
											if(LPWater!=null&&LPWater.getValue()!=null){
												lpWater = LPWater.getValue();
											}
											//根据宣港重量计算单港的装港重量
											quantityLP = quantityLP.add(dd.getQuantity());
											quantityDryLP = quantityDryLP.add(dd.getQuantity().multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
										}
									}
								}
								if(ciqDry!=null&&ciqDry.getValue()!=null){
									quantityDryCIQ = quantityDryCIQ.add(ciqDry.getValue());
								}
								if(ciqWMT!=null&&ciqWMT.getValue()!=null){
									quantityCIQ = quantityCIQ.add(ciqWMT.getValue());
								}
							}else if(tempQuantityPeriod.contains(sttseparator)){
								ResourceComponent sttDry = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod, priceIndexDMT);
								if(sttDry!=null&&sttDry.getValue()!=null){
									quantityDryStt = quantityDryStt.add(sttDry.getValue());
								}
							}
						}

					} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
						String separator = "|Disport|" + quantityComponent.replace("All Declare ", "");
						String sttseparator = "|Actual Results|" + quantityComponent.replace("All Declare ", "");
						for (String tempQuantityPeriod : quantityPeriodList) {
							// 取所有提单
							if (tempQuantityPeriod.contains(separator)) {
								componentNameList.add(tempQuantityPeriod);
								ResourceComponent ciqWMT  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod,priceIndex);
								ResourceComponent ciqDry  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod,priceIndexDMT);
								if(ciqWMT!=null){
									Ladingbill bl;
									if(ciqWMT.getBl()!=null){
										if(!blList.contains(ciqWMT.getBl())){
											bl = ciqWMT.getBl();
											blList.add(bl);
											DisportDeclaration dd = ciqWMT.getDisportDeclaration();
											blRef.append(bl.getBlRef());
											BLDDMapping ddMap = blDDMappingService.findByBlAndDisportDeclaration(bl, dd);
											if(ddMap!=null){
												//取得提单装港水分
												ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexWater, null);
												BigDecimal lpWater = new BigDecimal(0);
												if(LPWater!=null&&LPWater.getValue()!=null){
													lpWater = LPWater.getValue();
												}
												//根据宣港重量计算单港的装港重量
												quantityLP = quantityLP.add(ddMap.getAmount());
												quantityDryLP = quantityDryLP.add(ddMap.getAmount().multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
											}
										}
									}
								}
								if(ciqDry!=null&&ciqDry.getValue()!=null){
									quantityDryCIQ = quantityDryCIQ.add(ciqDry.getValue());
								}
								if(ciqWMT!=null&&ciqWMT.getValue()!=null){
									quantityCIQ = quantityCIQ.add(ciqWMT.getValue());
								}
							}else if(tempQuantityPeriod.contains(sttseparator)){
								ResourceComponent sttDry = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, tempQuantityPeriod, priceIndexDMT);
								if(sttDry!=null&&sttDry.getValue()!=null){
									quantityDryStt = quantityDryStt.add(sttDry.getValue());
								}
							}
						}
					} else {
						componentNameList.add(quantityComponent);
						String componentName = quantityComponent.replaceAll("Actual Results", "Disport").replaceAll("Load", "Disport").replaceAll("Declare", "Disport");
						ResourceComponent ciqWMT  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, componentName,priceIndex);
						ResourceComponent ciqDry  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, componentName,priceIndexDMT);
						ResourceComponent delcareWMT  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, quantityComponent,priceIndex);
						if(delcareWMT!=null){
							Ladingbill bl;
							if(delcareWMT.getBl()!=null){
								if(!blList.contains(delcareWMT.getBl())){
									bl = delcareWMT.getBl();
									blList.add(bl);
									blRef.append(bl.getBlRef());
									if(ciqWMT!=null){
										DisportDeclaration dd = ciqWMT.getDisportDeclaration();
										BLDDMapping ddMap = blDDMappingService.findByBlAndDisportDeclaration(bl, dd);
										if(ddMap!=null){
											//取得提单装港水分
											ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexWater, null);
											BigDecimal lpWater = new BigDecimal(0);
											if(LPWater!=null&&LPWater.getValue()!=null){
												lpWater = LPWater.getValue();
											}
											//根据宣港重量计算单港的装港重量
											quantityLP = quantityLP.add(ddMap.getAmount());
											quantityDryLP = quantityDryLP.add(ddMap.getAmount().multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
										}else {
											//取得提单装港水分
											ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexWater, null);
											BigDecimal lpWater = new BigDecimal(0);
											if(LPWater!=null&&LPWater.getValue()!=null){
												lpWater = LPWater.getValue();
											}
											quantityLP = quantityLP.add(delcareWMT.getValue());
											quantityDryLP = quantityDryLP.add(delcareWMT.getValue().multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
										}
									}else {
										//取得提单装港水分
										ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, bl, null, priceIndexWater, null);
										BigDecimal lpWater = new BigDecimal(0);
										if(LPWater!=null&&LPWater.getValue()!=null){
											lpWater = LPWater.getValue();
										}
										quantityLP = quantityLP.add(delcareWMT.getValue());
										quantityDryLP = quantityDryLP.add(delcareWMT.getValue().multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
									}
								}
							}
						}else {
							if(quantityComponent.contains("Declare")) {
								blList.add(BL);
								blRef.append(BL.getBlRef());
								
								List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(BL);
								
								BigDecimal wmt = new BigDecimal("0");
								
								for (BLDDMapping bLDDMapping : bLDDMappings) {
									if (quantityComponent.contains(BL.getBlRef())
											&& quantityComponent.contains(bLDDMapping.getDisportDeclaration().getPort().getName())) {
										wmt = bLDDMapping.getAmount();
										break;
									}
								}
								
								//取得提单装港水分
								ResourceComponent LPWater = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(contractresource, BL, null, priceIndexWater, null);
								BigDecimal lpWater = new BigDecimal(0);
								if(LPWater!=null&&LPWater.getValue()!=null){
									lpWater = LPWater.getValue();
								}
								
								quantityLP = quantityLP.add(wmt);
								quantityDryLP = quantityDryLP.add(wmt.multiply(new BigDecimal(100).subtract(lpWater)).divide(new BigDecimal(100),3,BigDecimal.ROUND_HALF_UP));
							}
						}
						
						if(ciqDry!=null&&ciqDry.getValue()!=null){
							quantityDryCIQ = quantityDryCIQ.add(ciqDry.getValue());
						}
						if(ciqWMT!=null&&ciqWMT.getValue()!=null){
							quantityCIQ = quantityCIQ.add(ciqWMT.getValue());
						}
						String sttComponent = quantityComponent.replaceAll("Disport", "Actual Results").replaceAll("Load", "Actual Results").replaceAll("Declare", "Actual Results");
						ResourceComponent sttDry  = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractresource, sttComponent,priceIndexDMT);
						if(sttDry!=null&&sttDry.getValue()!=null){
							quantityDryStt = quantityDryStt.add(sttDry.getValue());
						}
					}		
			}

			if (BL.getId() == null) {
				blRef.append("This is the contract invoice.");

				Map<String, String> tmp = new HashMap<String, String>();
				blTmpList.add(tmp);

				tmp.put("${blRef}", "This is the contract invoice.");
				tmp.put("subiterator_name", "contract");
			}else{
				Map<String, String> tmp = new HashMap<String, String>();
				blTmpList.add(tmp);
				tmp.put("${blRef}", BL.getBlRef());
				tmp.put("subiterator_name", BL.getBlRef().replaceAll("[^a-zA-Z0-9]", "_"));
			}
		}

		// 设置船信息
		main.put("${vesselName}", StringUtils.ObjectToString(contractresource.getShipName()).toUpperCase());

		if (contractresource.getCounterpartyResource() != null) {
			main.put("${contractRef}",
					StringUtils.ObjectToString(contractresource.getCounterpartyResource().getResourceRef()));
		}else {
			main.put("${contractRef}", StringUtils.ObjectToString(contractresource.getContract().getContractId()));
		}

		if (invoice.getLc() != null){
			main.put("${lcRef}", StringUtils.ObjectToString(invoice.getLc().getLcReference()));
			main.put("${lc}", "Letter of Credit Number:");
		}
		
		if (invoice.getPaymentDueDate() != null) {
			SimpleDateFormat d = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
			main.put("${paymentDueDate}", d.format(invoice.getPaymentDueDate()).toUpperCase());
		}

		main.put("${blRef}", blRef.toString());

		if (BL.getIssueDate() != null) {
			SimpleDateFormat d = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
			main.put("${blDate}", d.format(BL.getIssueDate()).toUpperCase());
		}
		

		if (BL.getDischargePort() != null)
			main.put("${dischargePort}", StringUtils.ObjectToString(BL.getDischargePort().getName()).toUpperCase());

		Commodity commodity = new Commodity();
		if (contractresource.getCommodityId() != null)
			commodity = commodityService.findById(contractresource.getCommodityId());

		main.put("${commodityName}", StringUtils.ObjectToString(commodity.getName()));

		if (commodity.getCountry() != null)
			main.put("${origin}", StringUtils.ObjectToString(commodity.getCountry().getName()));
		
		if (BL.getLoadingPort() != null) {
			main.put("${loadingPort}", StringUtils.ObjectToString(BL.getLoadingPort().getName()).toUpperCase());
			if(BL.getLoadingPort().getCountry()!=null)
				main.put("${origin}", StringUtils.ObjectToString(BL.getLoadingPort().getCountry().getName()).toUpperCase());
		}
		
		System.out.println("BL:"+BL.getBlRef());
		
		if(parameterName==null) {
			parameterName = "Contract Value";
		}

		// Chemical Analysis
		setParameterList(ItemConstants.ITEM_COMMODITY_COMPONENT, contractresource, map, main, "blList",BL,parameterName);

		// Physical Analysis
		setParameterList(ItemConstants.ITEM_PHYSICAL_COMPONENT, contractresource, map, main, "blList",BL,parameterName);

		// Quantity Analysis
		//setParameterList(ItemConstants.ITEM_QUANTITY_COMPONENT,contractresource, map, main, "blList",BL,componentNameList);
			
		DecimalFormat decimalFormatQty =  new DecimalFormat("#,##0.000");
		
		if (contractresource.getPriceUint() != null)
			main.put("${RUOM}", "Per " + StringUtils.ObjectToString(contractresource.getPriceUint().getName()));
		else
			main.put("${RUOM}", "");
		
		if(contractresource.getPriceUint() != null&&contractresource.getPriceUint().getId().intValue()==ItemEnum.getInstance().QUANTITY_TYPE_DMT.getId()) {
			main.put("${dryMetricTon}","Dry Metric Ton");
			main.put("${DMT}","DMT");
			main.put("${quantityDryLP}", decimalFormatQty.format(quantityDryLP.setScale(3,BigDecimal.ROUND_HALF_UP)));
		}else {
			main.put("${dryMetricTon}","");
			main.put("${DMT}","");
			main.put("${quantityDryLP}", "");
		}
		main.put("${quantityDryCIQ}", decimalFormatQty.format(quantityDryCIQ.setScale(3,BigDecimal.ROUND_HALF_UP)));
		main.put("${quantityDryStt}", decimalFormatQty.format(quantityDryStt.setScale(3,BigDecimal.ROUND_HALF_UP)));
		main.put("${quantityLP}", decimalFormatQty.format(quantityLP.setScale(3,BigDecimal.ROUND_HALF_UP)));
		main.put("${quantityCIQ}", decimalFormatQty.format(quantityCIQ.setScale(3,BigDecimal.ROUND_HALF_UP)));

		// 如果两个或者多个提单的数据完全一样，显示一套数据
		distinctParameterList(map,BL);

		String incoterms = "";
		if (contractresource.getContract() != null && contractresource.getContract().getIncorterms() != null) {
			incoterms = StringUtils.ObjectToString(contractresource.getContract().getIncorterms().getName());
		} else if (contractresource.getIncoterms() != null) {
			incoterms = StringUtils.ObjectToString(contractresource.getIncoterms().getName());
		}

		if (!StringUtils.isTrimEmpty(incoterms)&&BL!=null&&BL.getDischargePort()!=null) {
			switch (incoterms) {
			case "FOB":
				break;
			case "CIF":
				incoterms += " " + StringUtils.ObjectToString(BL.getDischargePort().getName()).toUpperCase();
				break;
			case "CFR":
				incoterms += " " + StringUtils.ObjectToString(BL.getDischargePort().getName()).toUpperCase();
				break;
			default:
				incoterms += " " + StringUtils.ObjectToString(BL.getDischargePort().getName()).toUpperCase();
			}
		}

		main.put("${incoterms}", incoterms);

		String currency = "USD";
		if (contractresource.getCurrency() != null)
			currency = StringUtils.ObjectToString(contractresource.getCurrency().getName());
		else if (invoice.getCurrency() != null)
			currency = StringUtils.ObjectToString(invoice.getCurrency().getName());

		main.put("${currency}", currency);

		// Price List
		setPriceList(currency, contractCostList, map);


		List<ContractCost> proCostList = contractCostService.findByContractresourceAndCostType(contractresource,
					ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getItem(),
					ItemEnum.getInstance().COST_STATUS_UNCONFIRM.getItem());
		proCostList.addAll(contractCostService.findByContractresourceAndCostType(contractresource,
					ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getItem(),
					ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem()));
		if (proCostList.size() > 0) {
			List<ContractCost> proCostAddList = new Vector();
			proCostAddList.add(proCostList.get(0));
			setPriceList(currency, proCostAddList, map);
			main.put("${proUnitPrice}", proCostList.get(0).getUnit_price());
		}else {
			main.put("${unitPrice}", "");
		}
		

		if (contractresource.getPriceUint() != null)
			main.put("${priceUint}", StringUtils.ObjectToString(contractresource.getPriceUint().getName()));

		BigDecimal amount = invoice.getAmount();
		main.put("${grossValue}", amount);
		
		
		//Cost Detail
		List<Map<String, Object>> costDetailTmpList = new ArrayList<>();
		
		// Cost
		List<Map<String, Object>> costTmpList = new ArrayList<>();

		// String iRole = "";
		String cRole = "";
		// if (invoice.getPaymentRole() != null)
		// iRole =
		// StringUtils.ObjectToString(invoice.getPaymentRole().getName());

		BigDecimal totalShipmentValue = new BigDecimal(0);
		BigDecimal totalCargomentValue = new BigDecimal(0);
		BigDecimal inoviceAmount = new BigDecimal(0);
		for (ContractCost contractCost : contractCostList) {
			if (contractCost.getCostType() != null && (contractCost.getCostType().getId()
					.intValue() == ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId()
					|| contractCost.getCostType().getId()
							.intValue() == ItemEnum.getInstance().COST_TYPE_ADVANCE_PAYMENT.getId()
					|| contractCost.getCostType().getId()
							.intValue() == ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getId()
					|| contractCost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_FINAL
							.getId())) {
				totalCargomentValue = totalCargomentValue.add(contractCost.getAmount());
				if (contractCost.getPaymentRole() != null)
					cRole = StringUtils.ObjectToString(contractCost.getPaymentRole().getName());
				BigDecimal amountOdd = contractCost.getPayedAmount() == null ? new BigDecimal(0)
						: contractCost.getPayedAmount();

				BigDecimal amountTmp = contractCost.getAmount() == null ? new BigDecimal(0)
						: contractCost.getAmount();
				
				if ((StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName(), cRole) && contractresource.getContract().getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER )
					||((StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getName(), cRole)&& contractresource.getContract().getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_BUYER ))) {
					totalShipmentValue = totalShipmentValue.add(amountTmp);
					inoviceAmount = inoviceAmount.add(amountOdd);
				} else {
					totalShipmentValue = totalShipmentValue.subtract(amountTmp);
					inoviceAmount = inoviceAmount.subtract(amountOdd);
				}
				
				if (contractCost.getCostType()!=null && contractCost.getCostType().getId().intValue() == ItemConstants.ITEM_Final_Price_Cost && contractCost.getUnit_price()!=null ){
					String finalPriceDetail = "USD "+contractCost.getUnit_price()+"/"+contractresource.getPriceUint().getName()+" "+
							contractresource.getIncoterms().getName()+" "+
							StringUtils.ObjectToString(BL.getDischargePort()!=null?BL.getDischargePort().getName():"").toUpperCase();	
					main.put("${finalPriceDetail}", finalPriceDetail);
				}
				
				List<ContractCostDetail> costDetailList = contractCostDetailService.findByCost(contractCost);
				for(ContractCostDetail costDetail:costDetailList) {
					boolean flag = false;
					for(int i=0;i<costDetailTmpList.size();i++) {
						Map<String, Object> tmp = costDetailTmpList.get(i);
						if(tmp.get("${costDetail}").equals(costDetail.getComponentName())) {
							flag = true;
							BigDecimal costDetailValue = (BigDecimal) tmp.get("${costDetailValue}");
							costDetailValue = costDetailValue.add(costDetail.getCalculateTotalValue());
							tmp.put("${costDetailValue}", costDetailValue);
							break;
						}
					}
					if(!flag) {
						Map<String, Object> tmp = new HashMap<String, Object>();
						tmp.put("${costDetail}", costDetail.getComponentName());
						tmp.put("${costDetailValue}", costDetail.getCalculateTotalValue());
						costDetailTmpList.add(tmp);
						System.out.println("CostDetail:"+costDetail.getComponentName());
					}
				}
				
			}else{
				String type = "";
				if (contractCost.getCostType() != null && contractCost.getCostType().getName() != null)
					type = StringUtils.ObjectToString(contractCost.getCostType().getName());
	
				if (type.equals("Others"))
					type += " Cost";
	
				String costCenter = "";
	
				if (contractCost.getPaymentRole() != null)
					cRole = StringUtils.ObjectToString(contractCost.getPaymentRole().getName());
	
				BigDecimal amountOdd = contractCost.getPayedAmount() == null ? new BigDecimal(0)
						: contractCost.getPayedAmount();
	
				BigDecimal amountTmp = contractCost.getAmount() == null ? new BigDecimal(0) : contractCost.getAmount();
	
				Map<String, Object> tmp = new HashMap<String, Object>();

				String symbol = "Plus:";
				if (!StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName(), cRole))
					symbol = "Less:";
				tmp.put("${costCenter}", symbol + " " + type + " " + costCenter);
				tmp.put("${costCurrency}", currency);
				if (!StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName(), cRole))
					tmp.put("${costAmount}", decimalFormat.format(amountOdd.multiply(new BigDecimal(-1))));
				else
					tmp.put("${costAmount}", decimalFormat.format(amountOdd));
	
				if (StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName(), cRole)) {
					// totalShipmentValue = totalShipmentValue.add(amountTmp);
					inoviceAmount = inoviceAmount.add(amountOdd);
				} else {
					// totalShipmentValue = totalShipmentValue.subtract(amountTmp);
					inoviceAmount = inoviceAmount.subtract(amountOdd);
				}
				
				costTmpList.add(tmp);
			}
		}
	
		map.put("costDetailList", costDetailTmpList);
		System.out.println("costDetailTmpList:"+costDetailTmpList.size());
		
		String incotermsName = "";
		if (contractresource.getIncoterms() != null)
			incotermsName = StringUtils.ObjectToString(contractresource.getIncoterms().getName());

		BigDecimal partShipmentPCT = invoice.getPercentage() == null ? new BigDecimal(0) : invoice.getPercentage();
		if (partShipmentPCT.compareTo(new BigDecimal(100)) != 0 && inoviceAmount.compareTo(new BigDecimal(0)) != 0) {
			inoviceAmount = inoviceAmount.multiply(partShipmentPCT).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP);
		}

		// **PCT OF SHIPMENT VALUE
		if (inoviceAmount.compareTo(new BigDecimal(0)) != 0) {
			Map<String, Object> costTmp = new HashMap<String, Object>();

			if (!incotermsName.equals(""))
				costTmp.put("${costCenter}",
						partShipmentPCT.toString() + " PCT OF " + incotermsName + " VALUE OF SHIPMENT:");
			else
				costTmp.put("${costCenter}", partShipmentPCT.toString() + " PCT OF SHIPMENT:");
			costTmp.put("${costCurrency}", currency);

			costTmp.put("${costAmount}", decimalFormat.format(inoviceAmount));
			costTmpList.add(costTmp);
		}
		
		map.put("costList", costTmpList);
		main.put("${totalShipmentValue}", totalShipmentValue);
		main.put("${cargoValue}", totalCargomentValue);

		// Offset Invoice
		List<Map<String, Object>> offsetTmpList = new ArrayList<>();
		map.put("offsetInvoiceList", offsetTmpList);

		BigDecimal balanceAmount = amount;

		List<ContractInvoiceOffset> offsetList = contractInvoiceOffsetService.findByContractInvoice(invoice);
		BigDecimal offsetAmount = new BigDecimal(0);
		if (!ObjectUtils.isEmpty(offsetList)) {
			for (ContractInvoiceOffset offset : offsetList) {
				if (offset.getLinkContractInvoice() == null)
					continue;

				ContractInvoice link = offset.getLinkContractInvoice();

				String type = "Less Offset Invoice";
				if (link.getInvoiceType() != null && link.getInvoiceType().getName() != null)
					type = "Less " + link.getInvoiceType().getName();

				BigDecimal amountLess = offset.getAmount() == null ? new BigDecimal("0") : offset.getAmount();

				Map<String, Object> tmp = new HashMap<String, Object>();
				offsetTmpList.add(tmp);

				tmp.put("${offsetInvoiceRef}", type);
				tmp.put("${offsetInvoiceCurrency}", currency);
				String offRole = link.getPaymentRole().getName();
				if (!StringUtils.equals(ItemEnum.getInstance().PAYMENT_ROLE_AR.getName(), offRole))
					tmp.put("${offsetInvoiceValue}", amountLess);
				else
					tmp.put("${offsetInvoiceValue}", amountLess.multiply(new BigDecimal(-1)));

				int paymentRoleId = 0;
				if (link.getPaymentRole() != null) {
					paymentRoleId = link.getPaymentRole().getId().intValue();
				}

				if ((paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT && contractresource.getContract().getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER)||
						(paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_DEBET && contractresource.getContract().getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_BUYER )) {
					// 付款
					offsetAmount = offsetAmount.add(amountLess);
				} else {
					// 收款
					offsetAmount = offsetAmount.subtract(amountLess);
				}
			}
		}

		Map<String, Object> offsetTmp = new HashMap<String, Object>();
		// offsetTmpList.add(offsetTmp);

		offsetTmp.put("${offsetInvoiceRef}", "Offset Total Amount");
		offsetTmp.put("${offsetInvoiceCurrency}", currency);
		offsetTmp.put("${offsetInvoiceValue}", decimalFormat.format(offsetAmount));

		balanceAmount = inoviceAmount.add(offsetAmount);


		main.put("${balanceAmount}", decimalFormat.format(balanceAmount));
		String englishAmount = EnglishNumberUtil.parse(NumberUtils.toString(balanceAmount, "#0.00"));
		main.put("${englishAmount}", "(Say Total U.S. Dollars " + englishAmount);

		try {
			// 计算Price
			unitPrice(contractresource, componentNameList, parameterName, main);
		} catch (Exception e) {
			e.printStackTrace();
			return map;
		}

		main.put("${totalShipmentValue}", decimalFormat.format(totalShipmentValue));
		main.put("${cargoValue}", decimalFormat.format(totalCargomentValue));
		
		return map;
	}

	protected void setPriceList(String currency, List<ContractCost> contractCostList, Map<String, Object> map) {
		if (map == null || ObjectUtils.isEmpty(contractCostList))
			return;

		String currentName = "";

		Map<String, List<Map<String, String>>> analysisList = new HashMap<>();

		for (ContractCost cost : contractCostList) {
			if (cost.getCostType() == null)
				continue;

			List<ContractCostDetail> detailList = contractCostDetailService.findByCost(cost);
			if (ObjectUtils.isEmpty(detailList))
				continue;

			if (cost.getCostType().getId().intValue() == ItemConstants.ITEM_Provisional_Price_Cost)
				currentName = "provisionalPriceList";
			else if (cost.getCostType().getId().intValue() == ItemConstants.ITEM_Adjustment_Price_Cost)
				currentName = "finalPriceList";
			else if (cost.getCostType().getId().intValue() == ItemConstants.ITEM_Final_Price_Cost){
				currentName = "finalPriceList";
			}
			else
				continue;

			if (!analysisList.containsKey(currentName))
				analysisList.put(currentName, new ArrayList<Map<String, String>>());

			List<Map<String, String>> list = analysisList.get(currentName);
			for (ContractCostDetail detail : detailList) {
				String calculateFormula = StringUtils.ObjectToString(detail.getCalculateFormula());
				if (!StringUtils.isEmpty(calculateFormula)
						&& NumberUtils.toBigDecimal(calculateFormula).compareTo(new BigDecimal(0)) == 0) {
					Map<String, String> tmp = new HashMap<String, String>();
					list.add(tmp);

					/*
					 * 根据表：contract_cost_detail
					 * 中的字段“value_precision”和字段“price_component_name”的值来控制commodity Cost的精度。
					 * 对于没有的默认4位
					 */
					int precision = detail.getPrecision() == null ? 4 : detail.getPrecision();

					tmp.put("${componentName}", StringUtils.ObjectToString(detail.getComponentName()));
					tmp.put("${calculateFormula}", StringUtils.ObjectToString(detail.getCalculateFormula()));
					tmp.put("${priceCurrency}", currency);
					tmp.put("${unitValue}", NumberUtils.toString(detail.getCalculateUnitValue()));
					tmp.put("${priceCal}", StringUtils.ObjectToString(detail.getCalculateFormula()));

					if (detail != null && detail.getUomType() != null)
						tmp.put("${UOM}", "Per " + StringUtils.ObjectToString(detail.getUomType().getName()));
					else
						tmp.put("${UOM}", "");
				}
			}
		}

		map.putAll(analysisList);

		return;
	}

	protected void setParameterList(int componentType, Contractresource contractresource, Map<String, Object> map,
			Map<String, Object> main, String superName, Ladingbill bL, String componentNameList) {
		if (map == null)
			return;
		
		Boolean allPort = false;
		String unloadPort = "";

		if(componentNameList.contains("Contract")||componentNameList.contains("Load")){
			allPort = true;
		}else{
			StringTokenizer st = new StringTokenizer(componentNameList, "|");
			Vector<String> elements = new Vector<>();
			while (st.hasMoreElements()) {
				elements.addElement(st.nextToken().trim());
			}
			if (elements.size() > 2) {
				unloadPort = (String) elements.get(2);
			}
		}
			
			
		String currentName = "";

		Map<String, List<Map<String, String>>> analysisList = new HashMap<>();

		switch (componentType) {
		case ItemConstants.ITEM_COMMODITY_COMPONENT:
			currentName = "chemicalAnalysisList";
			break;
		case ItemConstants.ITEM_PHYSICAL_COMPONENT:
			currentName = "physicalAnalysisList";
			break;
		case ItemConstants.ITEM_QUANTITY_COMPONENT:
			currentName = "quantityAnalysisList";
			break;
		default:
			return;
		}

		if (contractresource == null || contractresource.getId() == null)
			return;

		Item type = new Item();
		type.setId(componentType);
		List<ResourceComponent> resourceComponentList = new Vector();
		
		resourceComponentList.addAll(resourceComponentService.findByContractresourceAndComponentType(contractresource, type));
		

		if (ObjectUtils.isEmpty(resourceComponentList))
			return;

		// 记录参数值
		List<List<BigDecimal>> arrList = new ArrayList<>();
		// 记录参数类型
		List<List<Integer>> mrkList = new ArrayList<>();
		// Map<code, index>
		Map<String, Integer> count = new HashMap<>();
		// Map<index, code>
		Map<Integer, String> key = new HashMap<>();
		// code的List<参数值>,List<参数类型>在arrList,mrkList的下标
		int index = 0;

		for (ResourceComponent component : resourceComponentList) {
			if (StringUtils.isTrimEmpty(component.getComponentValueStage()))
				continue;

			String blRef = "";
			String port = "";
			int mark = 0;
			String componentName = component.getComponentValueStage();
			if (componentName.toLowerCase().equals("contract value")) {
				blRef = "contract";
				mark = 4;
			} else {
				StringTokenizer st = new StringTokenizer(componentName, "|");
				Vector<String> elements = new Vector<>();
				while (st.hasMoreElements()) {
					elements.addElement(st.nextToken().trim());
				}

				if (elements.size() >= 2) {
					blRef = (String) elements.get(0);
					String flag = (String) elements.get(1);
					port = (String) elements.get(2);
					if (flag.equals("Load")) {
						mark = 1;
					} else if (flag.equals("Disport")) {
						mark = 2;
					} else if (flag.equals("Actual Results")) {
						mark = 3;
					}
				}
			}

			if (mark == 0)
				continue;
			
			if(mark < 4 && !blRef.equalsIgnoreCase(bL.getBlRef()) && !currentName.equalsIgnoreCase("quantityAnalysisList")){
				continue;
			}
			
			if(mark == 2 && !allPort && !componentName.contains(unloadPort)){
				continue;
			}
			
			String listName = superName + "_" + currentName + "_" + blRef.replaceAll("[^a-zA-Z0-9]", "_");
			if (!analysisList.containsKey(listName))
				analysisList.put(listName, new ArrayList<Map<String, String>>());

			String name = StringUtils.isTrimEmpty(component.getPriceComponent().getComponentFullName())
					? component.getPriceComponent().getComponentName()
					: component.getPriceComponent().getComponentFullName();

			String code = listName + "#" + name;
			BigDecimal value = component.getValue() == null ? new BigDecimal("0") : component.getValue();

			index = setList(mark, code, value, arrList, mrkList, index, count, key);

			if (mark == 4) {
				BigDecimal valueMin = component.getMinValue() == null ? new BigDecimal("0") : component.getMinValue();
				index = setList(5, code, valueMin, arrList, mrkList, index, count, key);

				BigDecimal valueMax = component.getMaxValue() == null ? new BigDecimal("0") : component.getMaxValue();
				index = setList(6, code, valueMax, arrList, mrkList, index, count, key);
			}
		}

		if (ObjectUtils.isEmpty(arrList) || ObjectUtils.isEmpty(mrkList) || arrList.size() != mrkList.size())
			return;

		if (ObjectUtils.isEmpty(count) || ObjectUtils.isEmpty(key) || count.size() != key.size())
			return;

		if (arrList.size() != count.size())
			return;

		String contractCode = "";
		int contractIndex = 0;

		List<BigDecimal> contractArr = null;
		List<Integer> contractMrk = null;

		BigDecimal quantityDryLP = new BigDecimal("0");
		BigDecimal quantityLP = new BigDecimal("0");
		BigDecimal quantityDryCIQ = new BigDecimal("0");
		BigDecimal quantityCIQ = new BigDecimal("0");
		BigDecimal quantityDryStt = new BigDecimal("0");
		
		// 循环计数
		index = 0;
		for (List<BigDecimal> arr : arrList) {
			// name + "#" + componentCode();
			String code = key.get(index);

			if (code == null)
				continue;

			if (code.split("#").length < 2)
				continue;

			// superName + "_" + currentName + "_" + blRef
			String name = code.split("#")[0];

			if (name.split("_").length < 3)
				continue;

			// 获取List<参数类型>
			List<Integer> mrk = mrkList.get(count.get(code));

			// 记录合同参数code
			contractCode = superName + "_" + currentName + "_contract" + "#" + code.split("#")[1];
			// 记录合同List<参数>的下标
			contractIndex = count.get(contractCode) == null ? -1 : count.get(contractCode);

			// 在记录提单List<参数>加入合同List<参数>
			if (contractIndex != -1 && contractIndex != index) {
				// 获取合同List<参数>
				contractArr = arrList.get(contractIndex);
				contractMrk = mrkList.get(contractIndex);

				// 加入合同List<参数>
				arr.addAll(contractArr);
				mrk.addAll(contractMrk);
			}

			if (ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
				continue;

			// 计算平均值
			BigDecimal[] value = average(arr, mrk);
			if (ObjectUtils.isEmpty(value) || value.length < 4)
				continue;

			String componentCode = key.get(index).split("#")[1];

			List<Map<String, String>> list = analysisList.get(name);
			Map<String, String> tmp = new HashMap<String, String>();
			list.add(tmp);

			switch (componentType) {
			case ItemConstants.ITEM_COMMODITY_COMPONENT:
				tmp.put("${chemicalParam}", componentCode);
				tmp.put("${chemicalValueLP}", value[0].toString());
				tmp.put("${chemicalValueCIQ}", value[1].toString());
				tmp.put("${chemicalValueStt}", value[2].toString());
				tmp.put("${chemicalValue}", value[3].toString());

				tmp.put("${chemicalValueMin}", value[4].compareTo(new BigDecimal("0")) == 0 ? "" : value[4].toString());
				tmp.put("${chemicalValueMax}", value[5].compareTo(new BigDecimal("0")) == 0 ? "" : value[5].toString());
				break;
			case ItemConstants.ITEM_PHYSICAL_COMPONENT:
				tmp.put("${physicalParam}", componentCode);
				tmp.put("${physicalValueLP}", value[0].toString());
				tmp.put("${physicalValueCIQ}", value[1].toString());
				tmp.put("${physicalValueStt}", value[2].toString());
				tmp.put("${physicalValue}", value[3].toString());
				tmp.put("${physicalValueMin}", value[4].compareTo(new BigDecimal("0")) == 0 ? "" : value[4].toString());
				tmp.put("${physicalValueMax}", value[5].compareTo(new BigDecimal("0")) == 0 ? "" : value[5].toString());
				break;
			default:
				break;
			}

			index++;
		}
		System.out.println("analysisList"+analysisList.size());
		map.putAll(analysisList);
		return;
	}

	private int setList(int mark, String code, BigDecimal value, List<List<BigDecimal>> arrList,
			List<List<Integer>> mrkList, int index, Map<String, Integer> count, Map<Integer, String> key) {
		List<BigDecimal> arr = null;
		List<Integer> mrk = null;
		if (count.containsKey(code)) {
			arr = arrList.get(count.get(code));
			mrk = mrkList.get(count.get(code));
		} else {
			arr = new ArrayList<BigDecimal>();
			arrList.add(arr);
			mrk = new ArrayList<Integer>();
			mrkList.add(mrk);

			count.put(code, index);
			key.put(index, code);

			index++;
		}

		arr.add(value);
		mrk.add(mark);

		return index;
	}

	/**
	 * 如果两个或者多个提单的数据完全一样，显示一套数据
	 * 
	 * @param map
	 * @param bL 
	 */
	@SuppressWarnings("unchecked")
	protected void distinctParameterList(Map<String, Object> map, Ladingbill bL) {
		if (ObjectUtils.isEmpty(map))
			return;

		List<String> blRefList = new ArrayList<String>();
		List<Map<String, String>> blTmpList = new ArrayList<>();

		List<Map<String, String>> tmpList = (List<Map<String, String>>) map.get("blList");
		
		if (!ObjectUtils.isEmpty(tmpList)) {
			for (Map<String, String> tmp : tmpList) {
				if (tmp.get("subiterator_name") != null) {
					if (!tmp.get("subiterator_name").equals("contract")&&tmp.get("subiterator_name").equals(bL.getBlRef())) {
						blRefList.add(tmp.get("${blRef}"));
					} else {
						blTmpList.add(tmp);
					}
				}
			}
		}

		if (blRefList.size() == 0)
			return;

		List<Map<String, String>> referList = new ArrayList<Map<String, String>>();
		List<Map<String, String>> targetList = new ArrayList<Map<String, String>>();

		Set<String> sameSet = new HashSet<>();

		for (int i = 0; i < blRefList.size(); i++) {
			if (sameSet.contains(blRefList.get(i)))
				continue;
			
			if(!blRefList.get(i).equalsIgnoreCase(bL.getBlRef())){
				continue;
			}
			
			referList.clear();
			List<Map<String, String>> chemicalList = getParameterList(map, "chemical", blRefList.get(i));
			referList.addAll(chemicalList);
			List<Map<String, String>> physicalList = getParameterList(map, "physical", blRefList.get(i));
			referList.addAll(physicalList);

			StringBuffer blRef = new StringBuffer(blRefList.get(i));

			for (int j = i + 1; j < blRefList.size(); j++) {
				targetList.clear();
				targetList.addAll(getParameterList(map, "chemical", blRefList.get(j)));
				targetList.addAll(getParameterList(map, "physical", blRefList.get(j)));

				if (equalsParameterList(referList, targetList)) {
					blRef.append(",").append(blRefList.get(j));

					sameSet.add(blRefList.get(j));
				}
			}

			Map<String, String> tmp = new HashMap<String, String>();
			blTmpList.add(tmp);

			tmp.put("${blRef}", blRef.toString());
			tmp.put("subiterator_name", blRef.toString().replaceAll(",", "_").replaceAll("/", "_"));

			System.out.println("subiterator_name:"+tmp.get("subiterator_name"));
			
			putParameterList(map, "chemical", tmp.get("subiterator_name"), chemicalList);
			putParameterList(map, "physical", tmp.get("subiterator_name"), physicalList);

		}

		map.put("blList", blTmpList);
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, String>> getParameterList(Map<String, Object> map, String componentName, String blRef) {
		List<Map<String, String>> list = new ArrayList<Map<String, String>>();
		if (map == null)
			return list;
		List<Map<String, String>> parameterList = (List<Map<String, String>>) map
				.get("blList_" + componentName + "AnalysisList_" + blRef);
		if (!ObjectUtils.isEmpty(parameterList)) {
			list.addAll(parameterList);
		}

		return list;
	}

	private void putParameterList(Map<String, Object> map, String componentName, String blRef,
			List<Map<String, String>> list) {
		if (map == null)
			return;
		map.put("blList_" + componentName + "AnalysisList_" + blRef, list);
	}

	private boolean equalsParameterList(List<Map<String, String>> referList, List<Map<String, String>> targetList) {
		if (ObjectUtils.isEmpty(referList)) {
			if (!ObjectUtils.isEmpty(targetList))
				return false;
		} else {
			if (ObjectUtils.isEmpty(targetList))
				return false;
		}

		if (ObjectUtils.isEmpty(referList))
			return true;

		if (referList.size() != targetList.size())
			return false;

		Map<String, Map<String, String>> referMap = formatMapList(referList);
		Map<String, Map<String, String>> targetMap = formatMapList(targetList);

		if (referMap.size() != targetMap.size())
			return false;

		int countSet = 0;
		for (Entry<String, Map<String, String>> entry : referMap.entrySet()) {
			String param = (String) entry.getKey();

			Map<String, String> map = targetMap.get(param);
			Map<String, String> value = (Map<String, String>) entry.getValue();

			if (ObjectUtils.isEmpty(map)) {
				if (!ObjectUtils.isEmpty(value))
					return false;
			} else {
				if (ObjectUtils.isEmpty(value))
					return false;
			}

			if (ObjectUtils.isEmpty(map)) {
				countSet++;

				continue;
			}

			if (value.size() != map.size())
				return false;

			int countMap = 0;
			for (String key : value.keySet()) {
				if (!map.containsKey(key))
					return false;

				if (value.get(key).equalsIgnoreCase(map.get(key)))
					return false;

				countMap++;
			}

			if (countMap != value.size())
				return false;

			countSet++;
		}

		if (countSet != referMap.size())
			return false;

		return true;
	}

	private Map<String, Map<String, String>> formatMapList(List<Map<String, String>> mapList) {
		Map<String, Map<String, String>> map = new HashMap<String, Map<String, String>>();

		if (ObjectUtils.isEmpty(mapList))
			return map;

		for (Map<String, String> tmp : mapList) {
			String value = "";

			for (String key : tmp.keySet()) {
				if (key.indexOf("Param") != -1) {
					value = tmp.get(key);
					break;
				}
			}

			map.put(value, tmp);
		}

		return map;
	}

	/**
	 * 平均值
	 * 
	 * @param arr
	 * @param mrk
	 * @return
	 */
	protected BigDecimal[] average(List<BigDecimal> arr, List<Integer> mrk) {
		BigDecimal aveLP = new BigDecimal(0);
		BigDecimal aveCIQ = new BigDecimal(0);
		BigDecimal aveStt = new BigDecimal(0);
		BigDecimal ave = new BigDecimal(0);
		BigDecimal aveMin = new BigDecimal(0);
		BigDecimal aveMax = new BigDecimal(0);

		if (ObjectUtils.isEmpty(arr) || ObjectUtils.isEmpty(mrk) || arr.size() != mrk.size())
			return new BigDecimal[] { aveLP, aveCIQ, aveStt, ave, aveMin, aveMax };

		BigDecimal sumLP = new BigDecimal(0);
		int countLP = 0;
		BigDecimal sumCIQ = new BigDecimal(0);
		int countCIQ = 0;
		BigDecimal sumStt = new BigDecimal(0);
		int countStt = 0;
		BigDecimal sum = new BigDecimal(0);
		int count = 0;
		BigDecimal sumMin = new BigDecimal(0);
		int countMin = 0;
		BigDecimal sumMax = new BigDecimal(0);
		int countMax = 0;
		for (int i = 0; i < arr.size(); i++) {
			switch (mrk.get(i)) {
			case 1:
				sumLP = sumLP.add(arr.get(i));
				countLP++;
				break;
			case 2:
				sumCIQ = sumCIQ.add(arr.get(i));
				countCIQ++;
				break;
			case 3:
				sumStt = sumStt.add(arr.get(i));
				countStt++;
				break;
			case 4:
				sum = sum.add(arr.get(i));
				count++;
				break;
			case 5:
				sumMin = sumMin.add(arr.get(i));
				countMin++;
				break;
			case 6:
				sumMax = sumMax.add(arr.get(i));
				countMax++;
				break;
			default:
				break;
			}
		}

		// 精确3位小数
		if (countLP > 0)
			aveLP = sumLP.divide(new BigDecimal(countLP), 3, BigDecimal.ROUND_HALF_UP);
		if (countCIQ > 0)
			aveCIQ = sumCIQ.divide(new BigDecimal(countCIQ), 3, BigDecimal.ROUND_HALF_UP);
		if (countStt > 0)
			aveStt = sumStt.divide(new BigDecimal(countStt), 3, BigDecimal.ROUND_HALF_UP);
		if (count > 0)
			ave = sum.divide(new BigDecimal(count), 3, BigDecimal.ROUND_HALF_UP);
		if (countMin > 0)
			aveMin = sumMin.divide(new BigDecimal(countMin), 3, BigDecimal.ROUND_HALF_UP);
		if (countMax > 0)
			aveMax = sumMax.divide(new BigDecimal(countMax), 3, BigDecimal.ROUND_HALF_UP);

		return new BigDecimal[] { aveLP, aveCIQ, aveStt, ave, aveMin, aveMax };
	}

	/**
	 * 计算 Unit Price
	 * 
	 * @param contractresource
	 * @param componentNameList
	 * @param main
	 */
	protected void unitPrice(Contractresource contractresource, List<String> componentNameList, String parameterName,
			Map<String, Object> main) {
		if (contractresource == null || contractresource.getId() == null)
			return;

		// This is the contract invoice.
		if (ObjectUtils.isEmpty(componentNameList)) {
			BigDecimal amount = new BigDecimal(main.get("${totalShipmentValue}").toString());

			String uint = "";
			if (contractresource.getUint() != null) {
				uint = contractresource.getUint().getName();
			}

			main.put("${priceUint}", uint);

			if (uint.toLowerCase().equals("dmt")) {
				BigDecimal quantityDry = new BigDecimal(0);
				if (contractresource.getQuantity() != null)
					quantityDry = contractresource.getQuantity();

				main.put("${quantityDry}", quantityDry.toString());

				if (quantityDry.compareTo(new BigDecimal(0)) > 0) {
					BigDecimal price = amount;
					price = price.divide(quantityDry, 2, BigDecimal.ROUND_HALF_UP);

					main.put("${unitPrice}", price.toString());
				}
			} else {
				BigDecimal quantity = new BigDecimal(0);
				if (contractresource.getQuantity() != null)
					quantity = contractresource.getQuantity();

				main.put("${quantity}", quantity.toString());

				if (quantity.compareTo(new BigDecimal(0)) > 0) {
					BigDecimal price = amount;
					price = price.divide(quantity, 2, BigDecimal.ROUND_HALF_UP);

					main.put("${unitPrice}", price.toString());
				}
			}

			return;
		}

		Item type = new Item();
		type.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);

		BigDecimal quantity = new BigDecimal(0);
		BigDecimal quantityDry = new BigDecimal(0);

		for (String componentName : componentNameList) {
			List<ResourceComponent> resourceComponentList = new Vector();
			if (!componentName.contains("|Declare|")) {
				resourceComponentList = resourceComponentService
						.findByContractresourceAndComponentTypeAndComponentName(contractresource, type, componentName);
				if (!ObjectUtils.isEmpty(resourceComponentList)) {
					for (ResourceComponent component : resourceComponentList) {
						if (component.getPriceComponent() == null)
							continue;

						String componentCode = component.getPriceComponent().getComponentCode();
						BigDecimal value = component.getValue() == null ? new BigDecimal("0") : component.getValue();
						if (componentCode.toLowerCase().equals("dmt")) {
							quantityDry = quantityDry.add(value).setScale(3, BigDecimal.ROUND_HALF_UP);
						} else if (componentCode.toLowerCase().equals("wmt")) {
							// WMT MT
							quantity = quantity.add(value).setScale(3, BigDecimal.ROUND_HALF_UP);
						}
					}
				}
			} else {
				List<Ladingbill> bllist = blResourceMappingService.findBLByResource(contractresource);
				for (Ladingbill ladingbill : bllist) {
					List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
					for (BLDDMapping bLDDMapping : bLDDMappings) {
						if (componentName.contains(ladingbill.getBlRef())
								&& componentName.contains(bLDDMapping.getDisportDeclaration().getPort().getName())) {
							quantity = bLDDMapping.getAmount();
							break;
						}
					}
					if (quantity.compareTo(new BigDecimal(0)) > 0) {
						PriceIndex priceIndexWater = priceComponentService.findByComponentCode("Moisture");
						// ResourceComponent water = resourceComponentService
						// .findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
						// contractresource, ladingbill, null, priceIndexWater, null);
						// 这里的水份需要根据Parameter Preiod来获取，而不能像上面这样处理。
						ResourceComponent water = resourceComponentService
								.findByContractresourceAndComponentNameAndPriceComponent(contractresource,
										parameterName, priceIndexWater);

						if (water != null) {
							quantityDry = quantity.multiply(new BigDecimal("100").subtract(water.getValue()))
									.divide(new BigDecimal("100"), 3, BigDecimal.ROUND_HALF_UP);
						} else {
							quantityDry = quantity;
						}
						break;
					}
				}
			}
		}

		main.put("${quantity}", quantity.toString());
		main.put("${quantityDry}", quantityDry.toString());

		// 计算 Unit Price
		String uint = StringUtils.ObjectToString(main.get("${priceUint}"));
		BigDecimal amount = (BigDecimal)(main.get("${totalShipmentValue}"));
		if (uint.toLowerCase().equals("dmt")) {
			if (quantityDry.compareTo(new BigDecimal(0)) > 0) {
				BigDecimal price = amount;
				price = price.divide(quantityDry, 2, BigDecimal.ROUND_HALF_UP);

				main.put("${unitPrice}", price.toString());
			}
		} else {
			if (quantity.compareTo(new BigDecimal(0)) > 0) {
				BigDecimal price = amount;
				price = price.divide(quantity, 2, BigDecimal.ROUND_HALF_UP);

				main.put("${unitPrice}", price.toString());
			}
		}
	}
}