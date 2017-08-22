package com.bpt.util.downloader;
 
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
 
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlCursor;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
 
import com.bpt.configure.FtpHelper;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
 
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class StreamSourceAsWordTemplateImpl implements StreamSourceAsWordTemplate {
 
    private Map<String, Object> map;
    private String templateName;
    @Autowired
    private ApplicationContext context;
    
    public void initData(Map<String, Object> map, String templateName) {
        this.map = map;
        this.templateName = templateName;
    }
 
    @Override
    public InputStream getStream() {
        ByteArrayOutputStream source = new ByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        
        try {
            // 从FTP服务器读取模板文件
            FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/Template/");
            ftpHelper.retrieveFile(templateName, source);
            // 将文件与数据整合
            fillDoc(new ByteArrayInputStream(source.toByteArray()), target, map);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return new ByteArrayInputStream(target.toByteArray());
    }
    
    public void fillDoc(InputStream soruce, OutputStream target, Map<String, Object> map) throws IOException {
        // 通过流来创建文件，扩展型高些
        XWPFDocument doc = new XWPFDocument(soruce);
        // 获取文件中表格的迭代器
        Iterator<XWPFTable> tables = doc.getTablesIterator();
        int i = 0;
        while (tables.hasNext()) {
            XWPFTable table = tables.next();
            if (i == 0) {
                fillTabel(doc, table, map);
            }
            i++;
        }
        
        fillParagraph(doc, doc.getParagraphs(), map);
        
        // 将处理过的文档写入到输出流中
        doc.write(target);
    }
    
    private void fillTabel(XWPFDocument doc, XWPFTable table, Map<String, Object> obj) {
        List<XWPFTableRow> rows = table.getRows();
        for (XWPFTableRow row : rows) {
            List<XWPFTableCell> cells = row.getTableCells();
            for (XWPFTableCell cell : cells) {
                // String key = cell.getText();
                // System.out.println("cell :" + key);
                fillParagraph(doc, cell.getParagraphs(), obj);
            }
        }
    }
 
    private void fillParagraph(XWPFDocument doc, List<XWPFParagraph> paragraphs, Map<String, Object> obj) {
        for (XWPFParagraph paragraph : paragraphs) {
            List<XWPFRun> runs = paragraph.getRuns();
            boolean variableB = false;
            String variableS = "";
            for (XWPFRun run : runs) {
                String key = run.text();
                
                Matcher matcher = Pattern.compile("\\$\\{[^\\$\\{]+\\}").matcher(key);
                while (matcher.find()) {
                    Object value = obj.get(matcher.group());
                    String variable = matcher.group().replaceAll("[\\$\\{\\}]", "");
                    
                    key = replaceRun(doc, key, variable, value, paragraph, run);
                }
 
                if (!variableB) {
                    int count = 0;
                    Matcher matcherStrat = Pattern.compile("\\$\\{[^\\$\\{]*$").matcher(key);
                    while (matcherStrat.find()) {
                        variableB = true;
                        variableS += matcherStrat.group();
                        
                        count ++;
                    }
                    
                    if (variableB && count > 0) {
                        key = matcherStrat.replaceAll("");
                        run.setText(key, 0);
                        
                        continue;
                    }
                }
                
                if (variableB && variableS.length() > 0) {
                    Matcher matcherEnd = Pattern.compile("^[^\\$\\{]*\\}").matcher(key);
                    while (matcherEnd.find()) {
                        variableB = false;
                        variableS += matcherEnd.group();
                    }
                    
                    if (variableB) {
                        variableS += key;
                        run.setText("", 0);
                        
                        continue;
                    } else {
                        String value = replaceValue(doc, obj.get(variableS), paragraph, run);
                        
                        key = matcherEnd.replaceAll("");
                        
                        variableS = "";
                        Matcher matcherStrat = Pattern.compile("\\$\\{[^\\$\\{]*$").matcher(key);
                        while (matcherStrat.find()) {
                            variableB = true;
                            variableS += matcherStrat.group();
                        }
                        
                        if (variableB) {
                            key = matcherStrat.replaceAll("");
                        }
                        
                        run.setText(value + key, 0);
                        
                        continue;
                    }
                }
            
                run.setText(key, 0);
                
                continue;
            }
        }
    }
    
    @SuppressWarnings("unchecked")
    private String replaceRun(XWPFDocument doc, String key, String variable, Object value, XWPFParagraph paragraph, XWPFRun run) {
        Matcher matcher = Pattern.compile("\\$\\{" + variable + "\\}").matcher(key);
        if (value != null) {
            if (value instanceof String) {
                key = matcher.replaceAll((String) value);
            } else if (value instanceof List) {
                if (!ObjectUtils.isEmpty(value)) {
                    List<Object> list = (List<Object>) value;
                    
                    int row = list.size();
                    int col = 1;
                    Object obj = list.get(0);
                    if (obj instanceof String[]) {
                        if (list.size() <= 2) {
                            key = matcher.replaceAll("");
                            
                            return key;
                        } else {
                            String[] arr = (String[]) obj;
                            row = list.size() - 1;
                            col = arr.length;
                        }
                    }
                    
                    XWPFTable table = insertNewTable(doc, run, row, col);
                    // 样式
                    CTTblPr tablePr = getTableCTTblPr(table); 
                    // 宽度
                    tablePr.getTblW().setType(STTblWidth.DXA);
                    tablePr.getTblW().setW(new BigInteger("9000"));
                    // 无边框
                    tablePr.unsetTblBorders();
                    
                    if (table != null) {
                        fillTable(paragraph, run, table, list);
                    }
                }
                
                key = matcher.replaceAll("");
            }
        } else {
            key = matcher.replaceAll("");
        }
        
        return key;
    }
    
    @SuppressWarnings("unchecked")
    private String replaceValue(XWPFDocument doc, Object value, XWPFParagraph paragraph, XWPFRun run) {
        if (value != null) {
            if (value instanceof String) {
                return (String) value;
            } else if (value instanceof List) {
                if (!ObjectUtils.isEmpty(value)) {
                    List<Object> list = (List<Object>) value;
                    
                    int row = list.size();
                    int col = 1;
                    Object obj = list.get(0);
                    if (obj instanceof String[]) {
                        if (list.size() <= 2) {
                            return "";
                        } else {
                            String[] arr = (String[]) obj;
                            row = list.size() - 1;
                            col = arr.length;
                        }
                    }
                    
                    XWPFTable table = insertNewTable(doc, run, row, col);
                    
                    if (table != null) {
                        fillTable(paragraph, run, table, list);
                    }
                }
                
                return "";
            }
        } else {
            return "";
        }
        
        return "";
    }
    
    /**
     * 在某个段落起始处插入表格
     * 
     * @param run
     * @param row
     * @param col
     * @return
     */
    public XWPFTable insertNewTable(XWPFDocument doc, XWPFRun run, int row, int col) {
        XmlCursor cursor = ((XWPFParagraph) run.getParent()).getCTP().newCursor();
        if (isCursorInBody(cursor)) {
            String uri = CTTbl.type.getName().getNamespaceURI();
            String localPart = "tbl";
            cursor.beginElement(localPart, uri);
            cursor.toParent();
 
            CTTbl t = (CTTbl) cursor.getObject();
            
            XWPFTable newT = new XWPFTable(t, doc, row, col);
            XmlCursor tableCursor = t.newCursor();
            
            try {
                cursor.toCursor(tableCursor);
                cursor.toEndToken();
                return newT;
            } finally {
                tableCursor.dispose();
            }
        }
        
        return null;
    }
 
    private boolean isCursorInBody(XmlCursor cursor) {
        XmlCursor verify = cursor.newCursor();
        verify.toParent();
        try {
            return true;// (verify.getObject() == this.getDocument().getBody());
        } finally {
            verify.dispose();
        }
    }
    
    /** 
     * @Description: 得到Table的CTTblPr,不存在则新建 
     */  
    public CTTblPr getTableCTTblPr(XWPFTable table) {  
        CTTbl ttbl = table.getCTTbl();  
        CTTblPr tblPr = ttbl.getTblPr() == null ? ttbl.addNewTblPr() : ttbl.getTblPr();  
        return tblPr;  
    }
 
    private void fillTable(XWPFParagraph paragraph, XWPFRun run, XWPFTable table, List<Object> list) {
        // 样式
        CTTblPr tablePr = getTableCTTblPr(table); 
        // 宽度
        tablePr.getTblW().setType(STTblWidth.DXA);
        
        Object obj = list.get(0);
        
        String[] w = null;
        
        int col = 1;
        int i = 0;
        if (obj instanceof String[]) {
            w  = (String[]) obj;
            col = w.length;
            i = 1;
        } else {
            tablePr.getTblW().setW(new BigInteger("9000"));
            // 无边框
            tablePr.unsetTblBorders();
        }
        
        int r = 0;
        for (; i < list.size(); i ++, r ++) {
            XWPFTableRow row = table.getRow(r);
            
            if (obj instanceof String[]) {
                String[] arr = (String[]) list.get(i);
                for (int j = 0; j < col; j ++) {
                    XWPFTableCell cell = row.getCell(j);
                    
                    String tcW = StringUtils.isTrimEmpty(w[j]) ? "1000" : w[j];
                    cell.getCTTc().addNewTcPr().addNewTcW().setW(new BigInteger(tcW));
                    
//                    XWPFParagraph newP = cell.addParagraph();
//                    newP.getCTP().setPPr(paragraph.getCTP().getPPr());
                    
//                    XWPFRun newR = newP.createRun();
                    
                    String str = j < arr.length ? arr[j] : "";
//                    newR.setText(str, 0);
                    
                    cell.setText(str);
                    
//                    newR.setFontFamily(run.getFontFamily());
//                    newR.setFontSize(run.getFontSize());
                }
            } else {
                XWPFTableCell cell = row.getCell(0);
                
                XWPFParagraph newP = cell.addParagraph();
                newP.getCTP().setPPr(paragraph.getCTP().getPPr());
                
                XWPFRun newR = newP.createRun();
                newR.setText((String) list.get(i), 0);
                
                newR.setFontFamily(run.getFontFamily());
                newR.setFontSize(run.getFontSize());
            }
        }
    }
}