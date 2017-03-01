package com.bpt.service;

import java.io.File;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import com.bpt.repository.ReportRepository;
import com.bpt.util.StringUtils;

@Repository
@Service("reportService")
public class ReportService {
	@Autowired
	private ReportRepository reportRepository;
	/**
	 * sql语句存放路径
	 */
	private static final String PATH = Thread.currentThread().getContextClassLoader().getResource("").toString()
			.replace("file:", "") + File.separator;

	public List<Map<String, Object>> findMapObj(String fileName) {
		String path = StringUtils.file2String(new File(PATH + fileName), "UTF-8");
		return reportRepository.findMapObj(path);
	}
}
