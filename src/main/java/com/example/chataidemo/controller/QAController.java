package com.example.chataidemo.controller;

import com.example.chataidemo.service.QAService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/qa")
@RequiredArgsConstructor
public class QAController {

    private final QAService qaService;

    /**
     * 问答接口
     */
    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> askQuestion(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String question = request.get("question");
            if (question == null || question.trim().isEmpty()) {
                response.put("code", 400);
                response.put("msg", "问题不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            String answer = qaService.answer(question,"");
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", answer);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "服务器错误：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}