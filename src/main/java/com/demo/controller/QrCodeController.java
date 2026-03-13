package com.demo.controller;

import com.demo.service.QrCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 二维码生成Controller
 * 接收前端参数并调用服务生成二维码
 */
@RestController
@RequestMapping("/api/qrcode")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @Autowired
    public QrCodeController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    /**
     * 生成二维码接口
     * @param company 用户单位
     * @param username 用户名
     * @return 生成结果
     */
    @PostMapping("/generate")
    public Map<String, Object> generateQrCode(
            @RequestParam String company,
            @RequestParam String username) {

        Map<String, Object> result = new HashMap<>();

        String generateResult = qrCodeService.generateQrCode(company, username);

        if (generateResult.startsWith("成功")) {
            result.put("success", true);
            result.put("message", generateResult);
        } else {
            result.put("success", false);
            result.put("message", generateResult);
        }

        return result;
    }
}
