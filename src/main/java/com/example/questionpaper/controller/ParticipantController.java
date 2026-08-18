package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.entity.Participant;
import com.example.questionpaper.service.ParticipantService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/participant")
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    @PostMapping("/import")
    public Result<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.badRequest("请上传文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || (!name.toLowerCase().endsWith(".xlsx") && !name.toLowerCase().endsWith(".xls"))) {
            return Result.badRequest("仅支持 .xlsx 或 .xls 格式的 Excel 文件");
        }
        try {
            Map<String, Object> r = participantService.importFromExcel(file);
            return Result.success("导入完成", r);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<Participant>> list() {
        return Result.success(participantService.listAll());
    }

    @DeleteMapping("/all")
    public Result<Void> clearAll() {
        participantService.clearAll();
        return Result.success("已清空", null);
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate(HttpServletResponse response) {
        try (Workbook wb = WorkbookFactory.create(true);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("白名单");
            // 表头
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("姓名");
            header.createCell(1).setCellValue("身份证号");
            // 样式
            CellStyle style = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            style.setFont(font);
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            for (int i = 0; i < 2; i++) {
                header.getCell(i).setCellStyle(style);
            }
            sheet.setColumnWidth(0, 4000);
            sheet.setColumnWidth(1, 8000);
            // Set column B (身份证号) to TEXT format to prevent Excel converting long numbers to NUMBER
            CellStyle textStyle = wb.createCellStyle();
            textStyle.setDataFormat(wb.createDataFormat().getFormat("@"));
            sheet.setDefaultColumnStyle(1, textStyle);
            // 示例行
            Row sample = sheet.createRow(1);
            sample.createCell(0).setCellValue("张三");
            Cell idCardCell = sample.createCell(1);
            idCardCell.setCellValue("110101199001011234");
            idCardCell.setCellStyle(textStyle);
            wb.write(baos);
            byte[] bytes = baos.toByteArray();
            String filename = URLEncoder.encode("参与者白名单导入模板.xlsx", "UTF-8");
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(bytes.length)
                    .body(bytes);
        } catch (Exception e) {
            throw new RuntimeException("模板下载失败：" + e.getMessage());
        }
    }
}
