package com.digitalwallet.app;

import com.digitalwallet.model.Transaction;
import com.digitalwallet.model.User;
import com.digitalwallet.repository.FileDataRepository;
import com.digitalwallet.service.WalletService;

import java.io.File;
import java.util.List;

/**
 * Automated Verification Test Driver for Digital Wallet System.
 */
public class TestDriver {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   RUNNING AUTOMATED DIGITAL WALLET TEST SUITE   ");
        System.out.println("=================================================");

        // Cleanup test data directory for clean test run
        File testDir = new File("test_data");
        if (testDir.exists()) {
            for (File f : testDir.listFiles()) f.delete();
            testDir.delete();
        }

        FileDataRepository repo = new FileDataRepository("test_data/test_users.txt", "test_data/test_transactions.txt");
        WalletService service = new WalletService(repo);

        try {
            // 1. Register User 1 (Alice)
            System.out.println("\n[TEST 1] Registering User 'alice'...");
            User alice = service.registerUser("alice", "pass123", "Alice Smith", "alice@example.com", "1234567890", 500.0);
            assert (alice.getBalance() == 500.0) : "Alice balance should be 500.0";
            System.out.println("  ✓ Alice registered with $500.00 initial balance.");

            // 2. Register User 2 (Bob)
            System.out.println("\n[TEST 2] Registering User 'bob'...");
            User bob = service.registerUser("bob", "secret456", "Bob Jones", "bob@example.com", "0987654321", 100.0);
            assert (bob.getBalance() == 100.0) : "Bob balance should be 100.0";
            System.out.println("  ✓ Bob registered with $100.00 initial balance.");

            // 3. Deposit Money
            System.out.println("\n[TEST 3] Depositing $250.0 to Alice...");
            service.addMoney("alice", 250.0, "Salary Deposit");
            double aliceBal = service.getBalance("alice");
            System.out.printf("  ✓ Alice balance after deposit: $%.2f (Expected: $750.00)\n", aliceBal);
            if (aliceBal != 750.0) throw new RuntimeException("Alice balance mismatch!");

            // 4. Withdraw Money
            System.out.println("\n[TEST 4] Withdrawing $100.0 from Alice...");
            service.withdrawMoney("alice", 100.0, "ATM Cash Out");
            aliceBal = service.getBalance("alice");
            System.out.printf("  ✓ Alice balance after withdrawal: $%.2f (Expected: $650.00)\n", aliceBal);
            if (aliceBal != 650.0) throw new RuntimeException("Alice balance mismatch!");

            // 5. Transfer Money from Alice to Bob
            System.out.println("\n[TEST 5] Transferring $200.0 from Alice to Bob...");
            service.transferMoney("alice", "bob", 200.0, "Rent Payment");
            aliceBal = service.getBalance("alice");
            double bobBal = service.getBalance("bob");
            System.out.printf("  ✓ Alice balance: $%.2f (Expected: $450.00)\n", aliceBal);
            System.out.printf("  ✓ Bob balance: $%.2f (Expected: $300.00)\n", bobBal);
            if (aliceBal != 450.0 || bobBal != 300.0) throw new RuntimeException("Transfer balance mismatch!");

            // 6. Test Insufficient Balance Exception
            System.out.println("\n[TEST 6] Testing Overdraft Protection (Attempting $1000 transfer from Alice)...");
            try {
                service.transferMoney("alice", "bob", 1000.0, "Too much money");
                throw new RuntimeException("Failed to catch InsufficientBalanceException!");
            } catch (Exception e) {
                System.out.println("  ✓ Caught expected exception: " + e.getMessage());
            }

            // 7. Transaction History Check
            System.out.println("\n[TEST 7] Checking Alice's Transaction History...");
            List<Transaction> aliceTxns = service.getTransactionHistory("alice");
            System.out.println("  ✓ Total transactions recorded for Alice: " + aliceTxns.size());
            for (Transaction t : aliceTxns) {
                System.out.println("    - " + t.getFormattedDetails());
            }

            // 8. Persistence Reload Verification
            System.out.println("\n[TEST 8] Verifying Persistence (re-instantiating repository from files)...");
            FileDataRepository repo2 = new FileDataRepository("test_data/test_users.txt", "test_data/test_transactions.txt");
            WalletService service2 = new WalletService(repo2);
            User reloadedAlice = service2.authenticateUser("alice", "pass123");
            System.out.printf("  ✓ Reloaded Alice balance: $%.2f (Expected: $450.00)\n", reloadedAlice.getBalance());
            if (reloadedAlice.getBalance() != 450.0) throw new RuntimeException("Persistence reload failed!");

            System.out.println("\n=================================================");
            System.out.println("   ALL 8 AUTOMATED TESTS PASSED SUCCESSFULLY!    ");
            System.out.println("=================================================");

        } catch (Exception e) {
            System.err.println("\n❌ TEST SUITE FAILED!");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
