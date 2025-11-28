package com.example.myapplication;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.mail.*;
import javax.mail.internet.*;

public class GMailSender {

    // ⚠️ REPLACE WITH YOUR EMAIL AND APP PASSWORD
    private final String sender_email = "talalrashid508@gmail.com";
    private final String sender_password = "aojw glaw rqol ggqz";

    public void sendEmail(Context context, String recipientEmail, String subject, String body) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props, new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(sender_email, sender_password);
                    }
                });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(sender_email));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject(subject);
                message.setText(body);

                Transport.send(message);

                // Show Success on Main Thread
                handler.post(() -> Toast.makeText(context, "Email Sent to " + recipientEmail, Toast.LENGTH_SHORT).show());

            } catch (MessagingException e) {
                e.printStackTrace();
                handler.post(() -> Toast.makeText(context, "Failed to send email.", Toast.LENGTH_SHORT).show());
            }
        });
    }
}