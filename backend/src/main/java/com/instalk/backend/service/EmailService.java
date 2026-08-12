package com.instalk.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

  private final JavaMailSender mailSender;

  @Value("${spring.mail.username}")
  private String debugMailUsername;

  public void sendNewPasswordEmail(String toEmail, String newPassword) {
    System.out.println(">>> DEBUG mail username dang dung: " + debugMailUsername);

    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(toEmail);
    message.setSubject("[Instalk] Mật khẩu tạm thời mới của bạn");
    message.setText(
        "Chào bạn,\n\n"
            + "Chúng tôi đã nhận được yêu cầu quên mật khẩu của bạn.\n"
            + "Dưới đây là mật khẩu tạm thời mới được cấp riêng cho tài khoản của bạn:\n\n"
            + "Mật khẩu mới: "
            + newPassword
            + "\n\n"
            + "Vì lý do bảo mật, vui lòng đăng nhập ngay bằng mật khẩu này và đổi lại mật khẩu cá nhân trong phần cài đặt tài khoản.\n\n"
            + "Trân trọng,\n"
            + "Đội ngũ Instalk.");

    mailSender.send(message);
  }
}
