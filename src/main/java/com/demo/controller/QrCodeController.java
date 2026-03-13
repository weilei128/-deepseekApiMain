package com.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qrcode")
public class QRCodeController {

    @Autowired
    private QRCodeService qrCodeService;

    @PostMapping("/generate")
    public QRCodeResponse generateQRCode(@RequestBody QRCodeRequest request) {
        return qrCodeService.generateQRCode(request);
    }
}