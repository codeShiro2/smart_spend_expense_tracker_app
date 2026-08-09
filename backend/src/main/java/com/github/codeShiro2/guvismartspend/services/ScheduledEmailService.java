package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class ScheduledEmailService {
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    String previousMonth = YearMonth.now()
            .minusMonths(1)
            .toString();

    @Scheduled(cron = "0 0 0 1 * *")
    public void sendMonthlyReports() {
        userRepository.findAll().forEach(user -> {
            emailService.sendMonthlyReports(user.getEmail(), expenseService.getForMonth(user.getId(), previousMonth));
        });
    }

//    @Scheduled(fixedRate = 60000)
//    public void sendMonthlyReports() {
//
//        System.out.println("MONTHLY REPORT JOB STARTED");
//
//        userRepository.findAll().forEach(user -> {
//            System.out.println("Sending report to: " + user.getEmail());
//            emailService.sendMonthlyReports(user.getEmail());
//        });
//    }

}