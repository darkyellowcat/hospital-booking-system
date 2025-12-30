package com.flyinghorse.hospital.service;

import com.flyinghorse.hospital.dto.AppointmentVO;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFontFactory.EmbeddingStrategy;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报告服务类
 * 
 * @author 开发团队
 */
@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final AppointmentService appointmentService;
    
    /**
     * 生成月度统计报告PDF
     */
    public byte[] generateMonthlyReport(int year, int month) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        
        // 创建中文字体
        PdfFont font = null;
        Exception lastException = null;
        
        // 方法1: 尝试使用Windows系统字体文件
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("win")) {
            String windowsFontPath = System.getenv("WINDIR");
            if (windowsFontPath == null) {
                windowsFontPath = "C:\\Windows";
            }
            windowsFontPath += "\\Fonts\\";
            
            // 尝试多个常见的中文字体文件
            String[] chineseFonts = {
                "simsun.ttc",      // 宋体
                "simhei.ttf",      // 黑体
                "simli.ttf",       // 隶书
                "simkai.ttf",      // 楷体
                "msyh.ttc",        // 微软雅黑
                "msyhbd.ttc"       // 微软雅黑 Bold
            };
            
            for (String fontFile : chineseFonts) {
                String fullPath = windowsFontPath + fontFile;
                java.io.File fontFileObj = new java.io.File(fullPath);
                if (fontFileObj.exists() && fontFileObj.canRead()) {
                    try {
                        font = PdfFontFactory.createFont(fullPath, PdfEncodings.IDENTITY_H, EmbeddingStrategy.PREFER_EMBEDDED);
                        System.out.println("成功加载系统字体: " + fullPath);
                        break;
                    } catch (Exception e) {
                        System.err.println("加载字体文件失败: " + fullPath + " - " + e.getMessage());
                        lastException = e;
                        continue;
                    }
                }
            }
        }
        
        // 方法2: 如果系统字体加载失败，尝试使用iTextPDF内置的中文字体（需要font-asian依赖）
        if (font == null) {
            try {
                // 使用iTextPDF内置的中文字体
                font = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H", EmbeddingStrategy.PREFER_EMBEDDED);
                System.out.println("成功加载iTextPDF内置字体: STSong-Light");
            } catch (Exception e) {
                System.err.println("加载iTextPDF内置字体失败: " + e.getMessage());
                lastException = e;
            }
        }
        
        // 方法3: 如果都失败，使用标准字体（无法显示中文，但至少不会报错）
        if (font == null) {
            System.err.println("所有中文字体加载方法都失败，使用标准字体（中文将无法显示）");
            if (lastException != null) {
                lastException.printStackTrace();
            }
            try {
                font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
                System.err.println("警告：使用Helvetica字体，中文内容将无法正确显示！");
            } catch (Exception e) {
                throw new RuntimeException("无法创建任何字体", e);
            }
        }
        
        Document document = new Document(pdf);
        // 设置文档默认字体
        document.setFont(font);
        
        // 验证字体是否成功加载并输出信息
        if (font == null) {
            throw new RuntimeException("字体加载失败，无法生成PDF");
        }
        try {
            String fontName = font.getFontProgram().getFontNames().getFontName();
            System.out.println("使用的字体名称: " + fontName);
        } catch (Exception e) {
            System.out.println("无法获取字体名称，但字体对象已创建");
        }
        
        // 标题
        Paragraph title = new Paragraph("飞马星球医院预约挂号系统月度统计报告")
                .setFont(font)
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);
        
        // 报告时间
        String reportTime = String.format("%d年%d月", year, month);
        Paragraph timeInfo = new Paragraph("报告时间：" + reportTime)
                .setFont(font)
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(30);
        document.add(timeInfo);
        
        // 计算指定月份的开始和结束时间
        LocalDateTime startDateTime = LocalDateTime.of(year, month, 1, 0, 0, 0);
        // 计算该月的最后一天
        int lastDayOfMonth = startDateTime.toLocalDate().lengthOfMonth();
        LocalDateTime endDateTime = LocalDateTime.of(year, month, lastDayOfMonth, 23, 59, 59);
        
        System.out.println("生成月度报告 - 查询条件: " + year + "年" + month + "月");
        System.out.println("日期范围: " + startDateTime + " 至 " + endDateTime);
        
        // 直接查询指定月份的预约记录（管理员可以看到所有预约，所以doctorId传null）
        List<AppointmentVO> monthlyAppointments = appointmentService.getAppointmentsByCondition(
                null,  // appointmentNo
                null,  // patientName
                null,  // doctorName
                null,  // status
                startDateTime,  // startDate
                endDateTime,    // endDate
                null   // doctorId (null表示查询所有医生的预约)
        );
        
        System.out.println("生成月度报告 - 查询到的预约记录数: " + monthlyAppointments.size());
        
        // 输出前5条预约的时间信息用于调试
        if (monthlyAppointments.size() > 0) {
            System.out.println("前5条预约记录的时间信息:");
            for (int i = 0; i < Math.min(5, monthlyAppointments.size()); i++) {
                AppointmentVO apt = monthlyAppointments.get(i);
                if (apt.getAppointmentTime() != null) {
                    System.out.println("  预约" + (i+1) + ": " + apt.getAppointmentNo() + 
                        " - " + apt.getAppointmentTime() + 
                        " (年=" + apt.getAppointmentTime().getYear() + 
                        ", 月=" + apt.getAppointmentTime().getMonthValue() + ")");
                } else {
                    System.out.println("  预约" + (i+1) + ": " + apt.getAppointmentNo() + " - appointmentTime为null");
                }
            }
        } else {
            System.out.println("警告: 指定月份没有查询到任何预约记录！");
            // 检查数据库中是否有任何预约记录
            List<AppointmentVO> allAppointments = appointmentService.getAllAppointments();
            System.out.println("数据库中总预约记录数: " + allAppointments.size());
            if (allAppointments.size() > 0) {
                System.out.println("前5条预约记录的时间信息（用于对比）:");
                for (int i = 0; i < Math.min(5, allAppointments.size()); i++) {
                    AppointmentVO apt = allAppointments.get(i);
                    if (apt.getAppointmentTime() != null) {
                        System.out.println("  预约" + (i+1) + ": " + apt.getAppointmentNo() + 
                            " - " + apt.getAppointmentTime() + 
                            " (年=" + apt.getAppointmentTime().getYear() + 
                            ", 月=" + apt.getAppointmentTime().getMonthValue() + ")");
                    }
                }
            }
        }
        
        // 各科室预约量统计
        Map<String, Long> departmentStats = monthlyAppointments.stream()
                .collect(Collectors.groupingBy(
                        apt -> apt.getDepartmentName() != null ? apt.getDepartmentName() : "未知科室",
                        Collectors.counting()
                ));
        
        // 医生工作量统计
        Map<String, Long> doctorStats = monthlyAppointments.stream()
                .collect(Collectors.groupingBy(
                        apt -> apt.getDoctorName() != null ? apt.getDoctorName() : "未知医生",
                        Collectors.counting()
                ));
        
        // 状态统计
        Map<String, Long> statusStats = monthlyAppointments.stream()
                .collect(Collectors.groupingBy(
                        AppointmentVO::getStatus,
                        Collectors.counting()
                ));
        
        // 科室预约量统计表
        document.add(new Paragraph("一、各科室预约量统计").setFont(font).setFontSize(16).setBold().setMarginTop(20));
        if (departmentStats.isEmpty()) {
            document.add(new Paragraph("暂无数据").setFont(font).setFontSize(12).setMarginBottom(10));
        } else {
            Table deptTable = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
            deptTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("科室名称").setFont(font).setBold()));
            deptTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("预约数量").setFont(font).setBold()));
            
            for (Map.Entry<String, Long> entry : departmentStats.entrySet()) {
                deptTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(entry.getKey()).setFont(font)));
                deptTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getValue())).setFont(font)));
            }
            document.add(deptTable);
        }
        
        // 医生工作量统计表
        document.add(new Paragraph("二、医生工作量统计").setFont(font).setFontSize(16).setBold().setMarginTop(20));
        if (doctorStats.isEmpty()) {
            document.add(new Paragraph("暂无数据").setFont(font).setFontSize(12).setMarginBottom(10));
        } else {
            Table doctorTable = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
            doctorTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("医生姓名").setFont(font).setBold()));
            doctorTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("预约数量").setFont(font).setBold()));
            
            for (Map.Entry<String, Long> entry : doctorStats.entrySet()) {
                doctorTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(entry.getKey()).setFont(font)));
                doctorTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getValue())).setFont(font)));
            }
            document.add(doctorTable);
        }
        
        // 状态统计表
        document.add(new Paragraph("三、预约状态统计").setFont(font).setFontSize(16).setBold().setMarginTop(20));
        if (statusStats.isEmpty()) {
            document.add(new Paragraph("暂无数据").setFont(font).setFontSize(12).setMarginBottom(10));
        } else {
            Table statusTable = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
            statusTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("状态").setFont(font).setBold()));
            statusTable.addHeaderCell(new com.itextpdf.layout.element.Cell().add(new Paragraph("数量").setFont(font).setBold()));
            
            for (Map.Entry<String, Long> entry : statusStats.entrySet()) {
                statusTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(entry.getKey()).setFont(font)));
                statusTable.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(entry.getValue())).setFont(font)));
            }
            document.add(statusTable);
        }
        
        // 总计
        Paragraph total = new Paragraph(String.format("总计：%d条预约记录", monthlyAppointments.size()))
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setTextAlignment(TextAlignment.RIGHT);
        document.add(total);
        
        // 生成时间
        Paragraph generateTime = new Paragraph("报告生成时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .setFont(font)
                .setFontSize(10)
                .setMarginTop(30)
                .setTextAlignment(TextAlignment.RIGHT);
        document.add(generateTime);
        
        document.close();
        return baos.toByteArray();
    }
}

