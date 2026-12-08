package application.service;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

public class ConcurrencyTest {

    public static void main(String[] args) throws Exception {

        AtmService atmService = new AtmService();

        int accountId = 1;
        String amount = "1000.00";

        // Get starting balance
        BigDecimal startingBalance =
                atmService.getBalance(accountId);

        System.out.println("===== CONCURRENT WITHDRAWAL TEST =====");

        System.out.println("Starting Balance: $" + startingBalance);
        System.out.println("Withdrawal per ATM: $" + amount);
        System.out.println("Total Requested: $2000.00");

        // Check test conditions
        if (startingBalance.compareTo(new BigDecimal("1000")) < 0
                || startingBalance.compareTo(new BigDecimal("2000")) >= 0) {

            System.out.println("Starting balance is not suitable for this test.");
            return;
        }

        CountDownLatch startSignal = new CountDownLatch(1);

        // Create withdrawal task
        Runnable withdrawalTask = () -> {

            String threadName =
                    Thread.currentThread().getName();

            try {

                startSignal.await();

                System.out.println(threadName
                        + " requesting withdrawal: $" + amount);

                BigDecimal newBalance =
                        atmService.withdraw(accountId, amount);

                System.out.println(threadName
                        + " - Withdrawal successful!");

                System.out.println(threadName
                        + " - Balance after withdrawal: $"
                        + newBalance);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (Exception e) {

                System.out.println(threadName
                        + " - Withdrawal failed: "
                        + e.getMessage());
            }
        };

        // Create two threads
        Thread atm1 = new Thread(withdrawalTask, "ATM-1");
        Thread atm2 = new Thread(withdrawalTask, "ATM-2");

        // Start both threads
        atm1.start();
        atm2.start();

        // Release both threads
        startSignal.countDown();

        // Wait for both threads to finish
        atm1.join();
        atm2.join();

        // Get final balance
        BigDecimal finalBalance =
                atmService.getBalance(accountId);

        System.out.println("-----------------------------------");

        System.out.println("Final Balance: $" + finalBalance);

        BigDecimal expectedBalance =
                startingBalance.subtract(new BigDecimal(amount));

        if (finalBalance.compareTo(expectedBalance) == 0) {

            System.out.println("TEST PASSED: Overdraft prevented.");

        } else {

            System.out.println("TEST FAILED: Unexpected balance.");
        }

        System.out.println("===================================");
    }
}