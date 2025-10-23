package fpt.edu.vn.pizzaapp_prm392.services;

import android.os.AsyncTask;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * EmailService - Gửi email OTP tới người dùng
 */
public class EmailService extends AsyncTask<Void, Void, Boolean> {
    
    // Email configuration
    private static final String SENDER_EMAIL = "mailmatecs1@gmail.com";
    private static final String SENDER_NAME = "MAILMate Team";
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SMTP_USERNAME = "mailmatecs1@gmail.com";
    private static final String SMTP_PASSWORD = "gzselksfvkvxxoyf";
    
    private String recipientEmail;
    private String otp;
    private String userEmail;
    private EmailCallback callback;
    
    public interface EmailCallback {
        void onSuccess();
        void onFailure(String error);
    }
    
    public EmailService(String recipientEmail, String otp, String userEmail, EmailCallback callback) {
        this.recipientEmail = recipientEmail;
        this.otp = otp;
        this.userEmail = userEmail;
        this.callback = callback;
    }
    
    @Override
    protected Boolean doInBackground(Void... voids) {
        try {
            // Setup email properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.connectiontimeout", 5000);
            props.put("mail.smtp.timeout", 5000);
            
            // Create session
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SMTP_USERNAME, SMTP_PASSWORD);
                }
            });
            
            // Create message
            Message message = new MimeMessage(session);
            try {
                message.setFrom(new InternetAddress(SENDER_EMAIL, SENDER_NAME));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                return false; // Indicate failure if encoding is not supported
            }
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("🍕 PizzaApp - Mã xác thực đặt lại mật khẩu");
            
            // Create HTML email content
            String htmlContent = buildEmailContent(otp, userEmail);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            // Send email
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    protected void onPostExecute(Boolean result) {
        super.onPostExecute(result);
        if (result) {
            if (callback != null) {
                callback.onSuccess();
            }
        } else {
            if (callback != null) {
                callback.onFailure("Gửi email thất bại. Vui lòng kiểm tra kết nối internet.");
            }
        }
    }
    
    /**
     * Tạo HTML content cho email
     */
    private String buildEmailContent(String otp, String userEmail) {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <style>\n" +
                "        body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f5f5f5; margin: 0; padding: 0; }\n" +
                "        .container { max-width: 600px; margin: 20px auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); overflow: hidden; }\n" +
                "        .header { background: linear-gradient(135deg, #FF6B6B 0%, #EE5A4A 100%); color: white; padding: 30px 20px; text-align: center; }\n" +
                "        .header h1 { margin: 0; font-size: 28px; }\n" +
                "        .header p { margin: 5px 0 0 0; font-size: 14px; opacity: 0.9; }\n" +
                "        .content { padding: 30px 20px; }\n" +
                "        .greeting { font-size: 16px; color: #333; margin-bottom: 20px; }\n" +
                "        .otp-section { background-color: #f9f9f9; border: 2px dashed #FF6B6B; border-radius: 8px; padding: 20px; margin: 20px 0; text-align: center; }\n" +
                "        .otp-label { font-size: 14px; color: #666; margin-bottom: 10px; }\n" +
                "        .otp-code { font-size: 32px; font-weight: bold; color: #FF6B6B; letter-spacing: 4px; font-family: 'Courier New', monospace; margin: 10px 0; }\n" +
                "        .otp-expiry { font-size: 12px; color: #FF9800; margin-top: 10px; }\n" +
                "        .info-box { background-color: #E3F2FD; border-left: 4px solid #2196F3; padding: 15px; margin: 20px 0; border-radius: 4px; }\n" +
                "        .info-box p { margin: 0; font-size: 14px; color: #1565C0; }\n" +
                "        .warning-box { background-color: #FFF3E0; border-left: 4px solid #FF9800; padding: 15px; margin: 20px 0; border-radius: 4px; }\n" +
                "        .warning-box p { margin: 0; font-size: 14px; color: #E65100; }\n" +
                "        .footer { background-color: #f5f5f5; padding: 20px; text-align: center; border-top: 1px solid #ddd; }\n" +
                "        .footer p { margin: 5px 0; font-size: 12px; color: #999; }\n" +
                "        .divider { height: 1px; background-color: #ddd; margin: 20px 0; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <!-- Header -->\n" +
                "        <div class=\"header\">\n" +
                "            <h1>🍕 PizzaApp</h1>\n" +
                "            <p>Đặt lại mật khẩu của bạn</p>\n" +
                "        </div>\n" +
                "        \n" +
                "        <!-- Content -->\n" +
                "        <div class=\"content\">\n" +
                "            <p class=\"greeting\">Xin chào,</p>\n" +
                "            \n" +
                "            <p>Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản của mình trên PizzaApp. Vui lòng sử dụng mã xác thực bên dưới để tiếp tục.</p>\n" +
                "            \n" +
                "            <!-- OTP Section -->\n" +
                "            <div class=\"otp-section\">\n" +
                "                <div class=\"otp-label\">Mã xác thực của bạn:</div>\n" +
                "                <div class=\"otp-code\">" + otp + "</div>\n" +
                "                <div class=\"otp-expiry\">⏱️ Mã này sẽ hết hạn trong 10 phút</div>\n" +
                "            </div>\n" +
                "            \n" +
                "            <!-- Info Box -->\n" +
                "            <div class=\"info-box\">\n" +
                "                <p><strong>ℹ️ Thông tin tài khoản:</strong></p>\n" +
                "                <p>Email: " + userEmail + "</p>\n" +
                "            </div>\n" +
                "            \n" +
                "            <!-- Warning Box -->\n" +
                "            <div class=\"warning-box\">\n" +
                "                <p><strong>⚠️ Lưu ý bảo mật:</strong></p>\n" +
                "                <p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này. Đừng chia sẻ mã này với bất kỳ ai.</p>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class=\"divider\"></div>\n" +
                "            \n" +
                "            <p style=\"font-size: 14px; color: #666;\">Nếu bạn gặp vấn đề, vui lòng liên hệ với chúng tôi qua email support.</p>\n" +
                "        </div>\n" +
                "        \n" +
                "        <!-- Footer -->\n" +
                "        <div class=\"footer\">\n" +
                "            <p>&copy; 2025 PizzaApp. Tất cả quyền được bảo lưu.</p>\n" +
                "            <p>Đây là email tự động, vui lòng không trả lời trực tiếp.</p>\n" +
                "            <p>📧 support@pizzaapp.com | 🌐 www.pizzaapp.com</p>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}
