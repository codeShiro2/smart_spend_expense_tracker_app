package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.entity.Expense;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions;
import com.github.codeShiro2.guvismartspend.repository.UserRepository;
import com.github.codeShiro2.guvismartspend.util.ExcelGenerator;
import com.github.codeShiro2.guvismartspend.util.PdfGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final AsyncEmailService asyncEmailService;
    private final UserRepository userRepository;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendOTPMail(String email, String otp){
        String subject = "Email Verification OTP";

        String body = """
                Your verification code is:
                
                %S
                
                This OTP is valid for 5 mins.
                
                If you did not request this, you can safely ignore this email.
                """.formatted(otp);

        asyncEmailService.sendEmail(email, subject, body);
    }

    public void sendMonthlyReports(String email, List<Expense> expenses) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new Exceptions.ResourceNotFoundException("User not found: " + email));

        String previousMonth = YearMonth.now()
                .minusMonths(1)
                .toString();

        byte[] pdf = PdfGenerator.generateExpenseReport(
                expenses.stream()
                        .map(Expense::toString)
                        .toList()
        );

        byte[] excel = ExcelGenerator.generateExpenseReport(
                expenses.stream()
                        .map(Expense::toString)
                        .toList()
        );

        String subject = "Monthly Expense Report - " + previousMonth;

        String body = """
            Hello,

            Your monthly expense report is ready.

            Please find your PDF and Excel reports attached.

            Regards,
            SmartSpend
            """;

        asyncEmailService.sendEmail(
                email,
                subject,
                body,
                pdf,
                excel
        );
    }
}
