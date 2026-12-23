package com.example.notiservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailListener {
    private final MailService mailService;

    @KafkaListener(
            topics = "order-created",
            groupId = "notify-group"
    )
    public void mailListener(String email){
        mailService.sendTextMail(email, "Don hang da dat thanh cong", "Cam on ban da tin tuong va dat hang");
    }
}
